package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toAtomicLong_Test {

    /**
     * Shared Converter used by all test cases.
     */
    private static Converter converter;

    /**
     * Shared default {@link Converter} used for the majority of test cases.
     */
    private static Converter defaultConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The library now requires a ConverterOptions instance, but for testing we can use the
        // no‑arg constructor of Converter which provides default options.
//         converter = new Converter();
//         defaultConverter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static references – tidy.
        converter = null;
        defaultConverter = null;
    }

    private static Stream<Arguments> successCases() {
        return Stream.of(// null source → 0
        Arguments.of(null, null, 0L, "null source with default converter returns 0"), // primitive/wrapper numbers
        Arguments.of(123L, null, 123L, "Long instance is returned unchanged"), Arguments.of(42, null, 42L, "Integer is converted to long"), Arguments.of(3.14, null, 3L, "Double is truncated to its integral part"), Arguments.of("9876543210", null, 9876543210L, "Numeric String is parsed"), // boolean values
        Arguments.of(true, null, 1L, "Boolean true → 1"), Arguments.of(false, null, 0L, "Boolean false → 0"), // date‑time types
        Arguments.of(LocalDate.of(1970, 1, 2), null, 86_400_000L, "LocalDate 1970‑01‑02 → epoch milliseconds of midnight UTC"), Arguments.of(LocalDateTime.of(1970, 1, 1, 0, 0, 1), null, 1_000L, "LocalDateTime 1970‑01‑01T00:00:01 → epoch milliseconds"), Arguments.of(new Date(123_456_789L), null, 123_456_789L, "java.util.Date → its millisecond timestamp"), Arguments.of(createUtcCalendar(5_555_555L), null, 5_555_555L, "Calendar (UTC) → timeInMillis"), Arguments.of(Instant.ofEpochMilli(9_999_999L), null, 9_999_999L, "Instant → epoch milliseconds"), Arguments.of(BigDecimal.valueOf(12_345.67), null, 12_345L, "BigDecimal is truncated to long"), Arguments.of(BigInteger.valueOf(9_876_543_210L), null, 9_876_543_210L, "BigInteger → long value"), // whitespace / sign handling in strings
        Arguments.of("   42   ", null, 42L, "String with surrounding whitespace is trimmed"), Arguments.of("+123", null, 123L, "String with explicit plus sign is parsed"), Arguments.of("-456", null, -456L, "String with minus sign yields negative long"), // smaller numeric wrappers
        Arguments.of(Byte.valueOf((byte) 7), null, 7L, "Byte → long"), Arguments.of(Short.valueOf((short) 9), null, 9L, "Short → long"), Arguments.of(Float.valueOf(12.34f), null, 12L, "Float is truncated to long"), // SQL types
        Arguments.of(Timestamp.valueOf("2023-01-01 12:34:56.789"), null, 1_672_576_496_789L, "Timestamp → epoch milliseconds"), Arguments.of(java.sql.Date.valueOf("2023-01-02"), null, 1_672_617_600_000L, "SQL Date → midnight UTC epoch milliseconds"), // zone‑aware date‑time
        Arguments.of(ZonedDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(2)), null, -7_200_000L, "ZonedDateTime +02:00 offset → -7 200 000 ms"), Arguments.of(OffsetDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.ofHours(-5)), null, 18_000_000L, "OffsetDateTime -05:00 offset → 18 000 000 ms"), // custom converter scenarios
        Arguments.of(true, createMockConverterReturning(5), 5L, "Custom converter returns Integer 5 for Boolean true"), Arguments.of(null, createMockConverterReturning("123"), 123L, "Custom converter returns numeric String \"123\" for null source"));
    }

    private static Stream<Arguments> exceptionCases() {
        return Stream.of(// malformed numeric strings
        Arguments.of("not-a-number", null, "Non‑numeric String → IllegalArgumentException"), Arguments.of("0xFF", null, "Hexadecimal String not supported → IllegalArgumentException"), // unsupported types
        Arguments.of(new Object(), null, "Arbitrary Object → IllegalArgumentException"), Arguments.of(new Object[] { 1L, 2L }, null, "Array type → IllegalArgumentException"), Arguments.of(new StringBuilder("123"), null, "StringBuilder (CharSequence) → IllegalArgumentException"), Arguments.of(Year.of(2023), null, "Year → IllegalArgumentException"), Arguments.of(MonthDay.of(12, 25), null, "MonthDay → IllegalArgumentException"), Arguments.of(new AtomicLong(42L), null, "AtomicLong (not a Number) → IllegalArgumentException"), // time‑only types
        Arguments.of(LocalTime.of(1, 2, 3, 4_000_000), null, "LocalTime has no date component → IllegalArgumentException"), Arguments.of(java.sql.Time.valueOf("12:34:56"), null, "java.sql.Time (time‑only) → IllegalArgumentException"), // special floating‑point values
        Arguments.of(Double.NaN, null, "Double.NaN → IllegalArgumentException"), Arguments.of(Double.POSITIVE_INFINITY, null, "Double.POSITIVE_INFINITY → IllegalArgumentException"), Arguments.of(Float.NaN, null, "Float.NaN → IllegalArgumentException"), // custom converter returning null / unsupported / non‑numeric
        Arguments.of(null, createMockConverterReturning(null), "Custom converter returns null → IllegalArgumentException"), Arguments.of(null, createMockConverterReturning(new Object()), "Custom converter returns unsupported Object → IllegalArgumentException"), Arguments.of(null, createMockConverterReturning("abc"), "Custom converter returns non‑numeric String \"abc\" → IllegalArgumentException"));
    }

    /**
     * Creates a {@link Calendar} instance set to UTC with the specified epoch millisecond value.
     */
    private static Calendar createUtcCalendar(long epochMilli) {
        Calendar cal = GregorianCalendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    /**
     * Returns a mock {@link Converter} that, regardless of the arguments, always returns
     * {@code value}.  This is sufficient for the tests because {@code LocalDateConversions}
     * ultimately asks the converter to produce a value that can be interpreted as a {@code long}.
     *
     * @param value the value the mock should return
     * @return a Mockito mock of {@link Converter}
     */
    private static Converter createMockConverterReturning(Object value) {
        Converter mock = mock(Converter.class);
        // The real Converter has a generic convert method; we stub any invocation.
        when(mock.convert(any(), any())).thenReturn(value);
        // Let other methods fall through (default Mockito behaviour returns defaults).
        return mock;
    }

    @Test
    void toAtomicLong_fromLong_returnsSameValue() {
        Long source = 123L;
        AtomicLong result = LocalDateConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(123L, result.get());
    }

    @Test
    void toAtomicLong_fromInteger_isConvertedToLong() {
        Integer source = 45;
        AtomicLong result = LocalDateConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(45L, result.get());
    }

    @Test
    void toAtomicLong_fromStringNumeric_isParsed() {
        String source = "67";
        AtomicLong result = LocalDateConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(67L, result.get());
    }

    @Test
    void toAtomicLong_fromDate_isEpochMilli() {
        // 2023‑01‑01T00:00:00Z → epoch milliseconds = 1672531200000
        Date source = Date.from(java.time.Instant.parse("2023-01-01T00:00:00Z"));
        AtomicLong result = LocalDateConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(1672531200000L, result.get());
    }

    @Test
    void toAtomicLong_fromCalendar_isEpochMilli() {
        Calendar cal = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
        cal.setTime(Date.from(java.time.Instant.parse("2022-12-31T12:34:56Z")));
        AtomicLong result = LocalDateConversions.toAtomicLong(cal, converter);
        assertNotNull(result);
        assertEquals(cal.getTimeInMillis(), result.get());
    }

    @Test
    void toAtomicLong_fromLocalDate_isEpochDay() {
        // LocalDate 1970‑01‑02 → epoch day = 1
        LocalDate source = LocalDate.of(1970, 1, 2);
        AtomicLong result = LocalDateConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(1L, result.get());
    }

    @Test
    void toAtomicLong_fromLocalDateTime_isEpochSecond() {
        // 1970‑01‑01T00:00:01 → epoch second = 1
        LocalDateTime source = LocalDateTime.ofEpochSecond(1, 0, ZoneOffset.UTC);
        AtomicLong result = LocalDateConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(1L, result.get());
    }

    @Test
    void toAtomicLong_fromNull_returnsZero() {
        AtomicLong result = LocalDateConversions.toAtomicLong(null, converter);
        assertNotNull(result);
        // The library returns 0 for primitive‑type conversions when the source is null.
        assertEquals(0L, result.get());
    }

    @ParameterizedTest(name = "{index}: {4}")
    @MethodSource("successCases")
    void toAtomicLong_success(Object from, Converter converter, long expected, String description) {
        // Use the provided converter or fall back to the default one.
        Converter used = (converter != null) ? converter : defaultConverter;
        AtomicLong result = LocalDateConversions.toAtomicLong(from, used);
        assertNotNull(result, "Resulting AtomicLong must not be null");
        assertEquals(expected, result.get(), description);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("exceptionCases")
    void toAtomicLong_exceptions(Object from, Converter converter, String description) {
        Converter used = (converter != null) ? converter : defaultConverter;
        assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toAtomicLong(from, used), description);
    }
}