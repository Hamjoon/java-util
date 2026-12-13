package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toDate_Test {

    /**
     * Converter instance used for the tests – created once per test method.
     */
    private Converter converter;

    /**
     * Simple mock converter that delegates to a lambda.
     */
//     private static abstract class MockConverter extends Converter {

        MockConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object src, Class<?> target) {
//             return convertImpl(src, target);
//         }

        protected abstract Object convertImpl(Object src, Class<?> target);
    }

    @BeforeAll
    static void beforeAll() {
        // Force UTC to make temporal conversions deterministic.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class provides a no‑arg constructor.
//         converter = new Converter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        converter = null;
    }

    /**
     * Executes the method under test.
     */
    private static Date toDate(Object from, Converter conv) {
        return NumberConversions.toDate(from, conv);
    }

    private static Stream<Arguments> numericSource() {
        return Stream.of(// Integer
        Arguments.of(Integer.valueOf(12_345), 12_345L), // Long
        Arguments.of(Long.valueOf(9_876_543_210L), 9_876_543_210L), // Double (truncated)
        Arguments.of(Double.valueOf(12_345.67), 12_345L), // BigDecimal (exact)
        Arguments.of(new BigDecimal("1234567890123"), 1_234_567_890_123L), // BigInteger (possible overflow, but we forward the long value)
        Arguments.of(new BigInteger("987654321098765432"), 987_654_321_098_765_432L), // Short
        Arguments.of(Short.valueOf((short) 42), 42L), // Float (truncated)
        Arguments.of(Float.valueOf(1_234.56f), 1_234L), // Byte
        Arguments.of(Byte.valueOf((byte) 55), 55L), // AtomicLong
        Arguments.of(new AtomicLong(7_777L), 7_777L), // AtomicInteger
        Arguments.of(new AtomicInteger(5_555), 5_555L), // Long.MAX_VALUE
        Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE), // Long.MIN_VALUE
        Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE), // BigDecimal with fraction (truncated)
        Arguments.of(new BigDecimal("12345.9876"), 12_345L));
    }

    private static Stream<Arguments> stringParsingSource() {
        return Stream.of(// 2021‑01‑01T00:00:00Z
        Arguments.of("1609459200000", 1_609_459_200_000L), // 1969‑12‑31T00:00:00Z
        Arguments.of("-86400000", -86_400_000L), // whitespace trimmed
        Arguments.of("   9876   ", 9_876L), // leading plus
        Arguments.of("+12345", 12_345L));
    }

    @Test
    void toDate_givenLong_returnsDateWithSameEpochMillis() {
        Long epochMillis = 1_622_548_800_000L;
        Date result = NumberConversions.toDate(epochMillis, converter);
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(epochMillis.longValue(), result.getTime(), "Date time should match the supplied epoch milliseconds");
    }

    @Test
    void toDate_givenNull_returnsEpochZeroDate() {
        Object source = null;
        Date result = NumberConversions.toDate(source, converter);
        assertNotNull(result, "Resulting Date should not be null even for null input");
        assertEquals(0L, result.getTime(), "Null input should be converted to a Date representing epoch start (time = 0)");
    }

    @Test
    void toDate_givenInteger_returnsDateWithSameEpochMillis() {
        Integer epochMillis = Integer.valueOf(1_600_000_000);
        Date result = NumberConversions.toDate(epochMillis, converter);
        assertNotNull(result);
        assertEquals(epochMillis.longValue(), result.getTime(), "Integer input should be treated as milliseconds since epoch");
    }

    @Test
    void toDate_nullFrom_nullConverter_returnsEpochZero() {
        Date result = toDate(null, null);
        assertNotNull(result);
        assertEquals(0L, result.getTime(), "Both arguments null should yield Date(0)");
    }

    @Test
    void toDate_nullFrom_customConverterReturningNull_returnsEpochZero() {
        Converter nullReturning = mock(Converter.class);
        when(nullReturning.convert(any(), any())).thenReturn(null);
        Date result = toDate(null, nullReturning);
        assertNotNull(result);
        assertEquals(0L, result.getTime(), "Null source with a converter that returns null should still yield Date(0)");
    }

    @Test
    void toDate_nullFrom_customConverterSuppliesLong() {
        Converter supplyingLong = mock(Converter.class);
        when(supplyingLong.convert(any(), any())).thenReturn(123_456L);
        Date result = toDate(null, supplyingLong);
        assertEquals(123_456L, result.getTime(), "Custom converter should provide the long value even when source is null");
    }

    @Test
    void toDate_stringFrom_customConverterReturnsStringLength() {
        Converter lengthConverter = mock(Converter.class);
        when(lengthConverter.convert(any(), any())).thenAnswer(invocation -> {
            String src = (String) invocation.getArgument(0);
            return src.length();
        });
        Date result = toDate("9876543210", lengthConverter);
        assertEquals(10L, result.getTime(), "Custom converter should override default parsing and return string length");
    }

    @Test
    void toDate_stringFrom_customConverterReturnsIncompatibleType_throwsIllegalArgumentException() {
        Converter badConverter = mock(Converter.class);
        when(badConverter.convert(any(), any())).thenReturn(Boolean.TRUE);
        assertThrows(IllegalArgumentException.class, () -> toDate("123", badConverter), "Converter returning incompatible type should cause IllegalArgumentException");
    }

    @Test
    void toDate_stringFrom_customConverterThrowsRuntimeException_propagates() {
        Converter explodingConverter = mock(Converter.class);
        when(explodingConverter.convert(any(), any())).thenThrow(new RuntimeException("conversion failed"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> toDate("any", explodingConverter));
        assertEquals("conversion failed", ex.getMessage());
    }

    @ParameterizedTest(name = "{index}: from={0} => expectedMillis={1}")
    @MethodSource("numericSource")
    void toDate_numericTypes(Object from, long expectedMillis) {
        Date result = toDate(from, null);
        assertEquals(expectedMillis, result.getTime(), () -> "Numeric conversion failed for input: " + from);
    }

    @ParameterizedTest(name = "{index}: string=\"{0}\" => expected={1}")
    @MethodSource("stringParsingSource")
    void toDate_stringParsing(String input, long expectedMillis) {
        Date result = toDate(input, null);
        assertEquals(expectedMillis, result.getTime(), "String parsing failed for: \"" + input + "\"");
    }

    @Test
    void toDate_stringNotNumeric_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> toDate("not-a-number", null));
    }

    @Test
    void toDate_emptyString_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> toDate("", null));
    }

    @Test
    void toDate_givenDate_returnsSameInstant() {
        Date src = new Date(5_000L);
        Date result = toDate(src, null);
        assertEquals(5_000L, result.getTime());
    }

    @Test
    void toDate_givenCalendar_returnsSameInstant() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(12_345L);
        Date result = toDate(cal, null);
        assertEquals(12_345L, result.getTime());
    }

    @Test
    void toDate_givenInstant_returnsSameInstant() {
        Instant instant = Instant.ofEpochMilli(123_456_789L);
        Date result = toDate(instant, null);
        assertEquals(123_456_789L, result.getTime());
    }

    @Test
    void toDate_givenLocalDateTime_interpretedAsUTC() {
        LocalDateTime ldt = LocalDateTime.of(1970, 1, 1, 0, 0, 10);
        Date result = toDate(ldt, null);
        assertEquals(10_000L, result.getTime(), "LocalDateTime should be treated as UTC for conversion");
    }

    @Test
    void toDate_givenLocalDate_startOfDayUTC() {
        LocalDate ld = LocalDate.of(1970, 1, 2);
        Date result = toDate(ld, null);
        assertEquals(86_400_000L, result.getTime(), "LocalDate should be start‑of‑day UTC");
    }

    @Test
    void toDate_givenZonedDateTime_UTC() {
        ZonedDateTime zdt = ZonedDateTime.of(1970, 1, 1, 0, 0, 20, 0, ZoneOffset.UTC);
        Date result = toDate(zdt, null);
        assertEquals(20_000L, result.getTime());
    }

    @Test
    void toDate_givenOffsetDateTime_UTC() {
        OffsetDateTime odt = OffsetDateTime.of(1970, 1, 1, 0, 0, 30, 0, ZoneOffset.UTC);
        Date result = toDate(odt, null);
        assertEquals(30_000L, result.getTime());
    }

    @Test
    void toDate_givenLocalTime_interpretedOnEpochDayUTC() {
        LocalTime lt = LocalTime.of(12, 34, 56);
        // 12:34:56 = 45296 seconds = 45_296_000 ms
        Date result = toDate(lt, null);
        assertEquals(45_296_000L, result.getTime(), "LocalTime should map to the epoch day at the same wall‑clock time");
    }

    @Test
    void toDate_givenOffsetTime_interpretedOnEpochDayUTC() {
        OffsetTime ot = OffsetTime.of(12, 0, 0, 0, ZoneOffset.ofHours(-5));
        // 12:00-05:00 = 17:00 UTC => 61_200_000 ms
        Date result = toDate(ot, null);
        assertEquals(61_200_000L, result.getTime());
    }

    @Test
    void toDate_givenYear_startOfYearUTC() {
        Year year = Year.of(1970);
        Date result = toDate(year, null);
        assertEquals(0L, result.getTime(), "Year 1970 should map to epoch start");
    }

    @Test
    void toDate_givenZonedDateTime_NonUTCZone() {
        ZonedDateTime zdt = ZonedDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneId.of("America/New_York"));
        Date result = toDate(zdt, null);
        // New York is UTC‑05:00 in winter, so epoch +5h = 18_000_000 ms
        assertEquals(18_000_000L, result.getTime(), "ZonedDateTime with offset -05:00 should be 5h after epoch");
    }

    @Test
    void toDate_givenInstantNegative() {
        Instant instant = Instant.ofEpochMilli(-12_345L);
        Date result = toDate(instant, null);
        assertEquals(-12_345L, result.getTime());
    }

    @Test
    void toDate_givenSqlDate() {
        java.sql.Date sqlDate = java.sql.Date.valueOf("2022-03-15");
        Date result = toDate(sqlDate, null);
        // 2022‑03‑15T00:00:00Z = 1647302400000 ms
        assertEquals(1_647_302_400_000L, result.getTime());
    }

    @Test
    void toDate_givenTimestamp() {
        Timestamp ts = Timestamp.valueOf("2022-03-15 12:34:56.789");
        Date result = toDate(ts, null);
        // 2022‑03‑15T12:34:56.789Z = 1647359696789 ms
        assertEquals(1_647_359_696_789L, result.getTime());
    }

    @Test
    void toDate_givenUnsupportedObject_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> toDate(new Object(), null));
    }

    @Test
    void toDate_givenDuration_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> toDate(Duration.ofSeconds(10), null));
    }

    @Test
    void toDate_givenAtomicBoolean_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> toDate(new AtomicBoolean(true), null));
    }

    @Test
    void toDate_givenNaN_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> toDate(Double.NaN, null));
    }

    @Test
    void toDate_givenPositiveInfinity_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> toDate(Double.POSITIVE_INFINITY, null));
    }

    @Test
    void toDate_givenBigDecimalOverflow_throwsArithmeticException() {
        // Long.MAX_VALUE + 1
        BigDecimal tooBig = new BigDecimal("9223372036854775808");
        assertThrows(ArithmeticException.class, () -> toDate(tooBig, null));
    }

    @Test
    void toDate_givenBigIntegerOverflow_throwsArithmeticException() {
        // Long.MAX_VALUE + 1
        BigInteger tooBig = new BigInteger("9223372036854775808");
        assertThrows(ArithmeticException.class, () -> toDate(tooBig, null));
    }

    @Test
    void toDate_givenStringOverflow_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> toDate("9223372036854775808", null));
    }
}