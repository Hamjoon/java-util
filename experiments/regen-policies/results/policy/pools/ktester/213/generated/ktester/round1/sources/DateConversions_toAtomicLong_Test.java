package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.atomic.AtomicLong;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DateConversions_toAtomicLong_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use the constructor that accepts ConverterOptions – the default options instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the test tidy.
        converter = null;
    }

    private static Stream<Arguments> standardNumericProvider() {
        return Stream.of(Arguments.of("Convert Integer to AtomicLong", 12345, 12345L), Arguments.of("Convert Long to AtomicLong", 9876543210L, 9876543210L), Arguments.of("Convert Double to AtomicLong (truncates)", 3.14159, 3L));
    }

    private static Stream<Arguments> stringNumericProvider() {
        return Stream.of(Arguments.of("Plain decimal string", "123456789", 123456789L), Arguments.of("Negative numeric string", "-42", -42L), Arguments.of("String with surrounding whitespace", "  77  ", 77L));
    }

    private static Stream<Arguments> dateTimeProvider() {
        return Stream.of(// java.util.Date
        Arguments.of("Date instance", new Date(Instant.parse("2023-01-01T12:00:00Z").toEpochMilli()), 1672574400000L), // java.util.Calendar
        Arguments.of("Calendar instance", new GregorianCalendar(TimeZone.getTimeZone("UTC")) {

            {
                setTimeInMillis(Instant.parse("2022-12-31T23:59:59Z").toEpochMilli());
            }
        }, 1672531199000L), // java.time.Instant
        Arguments.of("Instant instance", Instant.ofEpochMilli(1_609_459_200_123L), 1_609_459_200_123L), // java.time.LocalDateTime (system default zone assumed UTC for test stability)
        Arguments.of("LocalDateTime instance", LocalDateTime.of(2020, 5, 15, 10, 30, 45), LocalDateTime.of(2020, 5, 15, 10, 30, 45).atZone(ZoneOffset.UTC).toInstant().toEpochMilli()), // java.time.LocalDate
        Arguments.of("LocalDate instance", LocalDate.of(2022, 10, 5), LocalDate.of(2022, 10, 5).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()), // java.time.LocalTime
        Arguments.of("LocalTime instance", LocalTime.of(13, 45, 30, 123_000_000), Duration.between(LocalTime.MIDNIGHT, LocalTime.of(13, 45, 30, 123_000_000)).toMillis()), // java.time.YearMonth
        Arguments.of("YearMonth instance", YearMonth.of(2021, 2), YearMonth.of(2021, 2).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()), // java.time.Year
        Arguments.of("Year instance", Year.of(2020), Year.of(2020).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()), // java.time.ZonedDateTime (UTC)
        Arguments.of("ZonedDateTime UTC", ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC), ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC).toInstant().toEpochMilli()), // java.time.OffsetDateTime (UTC)
        Arguments.of("OffsetDateTime UTC", OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC), OffsetDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC).toInstant().toEpochMilli()), // java.sql.Timestamp
        Arguments.of("SQL Timestamp", Timestamp.valueOf("2023-03-15 12:34:56.789"), Timestamp.valueOf("2023-03-15 12:34:56.789").toInstant().toEpochMilli()));
    }

    private static Stream<Arguments> bigNumberProvider() {
        return Stream.of(// BigDecimal with fractional part (truncated)
        Arguments.of("BigDecimal with fraction", new BigDecimal("1234567890123456789.99"), 1_234_567_890_123_456_789L), // BigInteger too large for long
        Arguments.of("BigInteger overflow", new BigInteger("98765432109876543210"), IllegalArgumentException.class), // BigDecimal overflow
        Arguments.of("BigDecimal overflow", new BigDecimal("9223372036854775808"), IllegalArgumentException.class));
    }

    private static Stream<Arguments> stringEdgeProvider() {
        return Stream.of(Arguments.of("Decimal string truncates", "123.987", 123L), Arguments.of("Explicit plus sign", "+42", 42L), Arguments.of("Scientific notation", "1e6", 1_000_000L), Arguments.of("Leading zeros", "0000123", 123L), Arguments.of("Empty string", "", IllegalArgumentException.class), Arguments.of("Whitespace only", "   ", IllegalArgumentException.class), Arguments.of("Overflow string", "9223372036854775808", IllegalArgumentException.class));
    }

    @Test
    void toAtomicLong_fromLong() {
        Long source = 12345L;
        AtomicLong result = DateConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(source.longValue(), result.get());
    }

    @Test
    void toAtomicLong_fromInteger() {
        Integer source = 987;
        AtomicLong result = DateConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(source.longValue(), result.get());
    }

    @Test
    void toAtomicLong_fromStringNumber() {
        String source = "55555";
        AtomicLong result = DateConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(55_555L, result.get());
    }

    @Test
    void toAtomicLong_fromDate() {
        // a fixed epoch millis
        Date source = new Date(1_600_000_000_000L);
        AtomicLong result = DateConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        assertEquals(source.getTime(), result.get());
    }

    @Test
    void toAtomicLong_fromCalendar() {
        Calendar cal = new GregorianCalendar();
        cal.setTimeInMillis(1_610_000_000_000L);
        AtomicLong result = DateConversions.toAtomicLong(cal, converter);
        assertNotNull(result);
        assertEquals(cal.getTimeInMillis(), result.get());
    }

    @Test
    void toAtomicLong_fromAtomicLong() {
        AtomicLong source = new AtomicLong(42L);
        AtomicLong result = DateConversions.toAtomicLong(source, converter);
        assertNotNull(result);
        // The conversion should preserve the numeric value.
        assertEquals(42L, result.get());
    }

    @Test
    void toAtomicLong_fromNull_returnsZero() {
        AtomicLong result = DateConversions.toAtomicLong(null, converter);
        assertNotNull(result);
        // According to Converter contract, null source yields 0 for primitive numbers.
        assertEquals(0L, result.get());
    }

    @Test
    void toAtomicLong_fromUnsupportedType_throwsException() {
        // no conversion rule for Object → long
        Object unsupported = new Object();
        assertThrows(RuntimeException.class, () -> DateConversions.toAtomicLong(unsupported, converter));
    }

    // ---------- Standard numeric conversions ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("standardNumericProvider")
    void standardNumericConversions(String description, Object input, long expected) {
        AtomicLong result = DateConversions.toAtomicLong(input, converter);
        assertEquals(expected, result.get(), description);
    }

    // ---------- String numeric conversions ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringNumericProvider")
    void stringNumericConversions(String description, String input, long expected) {
        AtomicLong result = DateConversions.toAtomicLong(input, converter);
        assertEquals(expected, result.get(), description);
    }

    // ---------- Date and time conversions ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("dateTimeProvider")
    void dateTimeConversions(String description, Object input, long expected) {
        AtomicLong result = DateConversions.toAtomicLong(input, converter);
        assertEquals(expected, result.get(), description);
    }

    // ---------- Big number conversions ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("bigNumberProvider")
    void bigNumberConversions(String description, Object input, Object expected) {
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            // Expect exception
            assertThrows((Class<? extends Throwable>) expected, () -> DateConversions.toAtomicLong(input, converter), description);
        } else {
            long expectedLong = ((Number) expected).longValue();
            AtomicLong result = DateConversions.toAtomicLong(input, converter);
            assertEquals(expectedLong, result.get(), description);
        }
    }

    // ---------- String edge cases ----------
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("stringEdgeProvider")
    void stringEdgeCases(String description, String input, Object expected) {
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            assertThrows((Class<? extends Throwable>) expected, () -> DateConversions.toAtomicLong(input, converter), description);
        } else {
            long expectedLong = ((Number) expected).longValue();
            AtomicLong result = DateConversions.toAtomicLong(input, converter);
            assertEquals(expectedLong, result.get(), description);
        }
    }

    // ---------- Custom converter usage ----------
    @Test
    void customConverter_returnsLong() {
        // Mock a Converter that always returns 5555L when asked to convert to Long
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Long.class))).thenReturn(5555L);
        AtomicLong result = DateConversions.toAtomicLong("any-input", mockConverter);
        assertEquals(5555L, result.get());
    }

    @Test
    void customConverter_throwsIllegalArgumentException() {
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Long.class))).thenThrow(new IllegalArgumentException("bad conversion"));
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toAtomicLong("any-input", mockConverter));
    }

    @Test
    void customConverter_returnsNull_isInvalid() {
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Long.class))).thenReturn(null);
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toAtomicLong("any-input", mockConverter));
    }

    @Test
    void customConverter_returnsInvalidType() {
        Converter mockConverter = mock(Converter.class);
        // Return a Boolean – not coercible to long
        when(mockConverter.convert(any(), eq(Long.class))).thenReturn(// forced cast to satisfy compiler
        (Long) (Object) Boolean.TRUE);
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toAtomicLong("any-input", mockConverter));
    }

    @Test
    void customConverter_throwsUncheckedException_propagates() {
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(Long.class))).thenThrow(new NullPointerException("NPE from converter"));
        assertThrows(NullPointerException.class, () -> DateConversions.toAtomicLong("any-input", mockConverter));
    }

    // ---------- Unsupported array type ----------
    @Test
    void unsupportedArray_throwsException() {
        int[] array = new int[] { 1, 2, 3 };
        assertThrows(IllegalArgumentException.class, () -> DateConversions.toAtomicLong(array, converter));
    }

    // ---------- AtomicLong identity ----------
    @Test
    void atomicLongIdentity() {
        AtomicLong source = new AtomicLong(777L);
        AtomicLong result = DateConversions.toAtomicLong(source, converter);
        assertEquals(777L, result.get());
    }
}