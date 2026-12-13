package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toSqlDate_Test {

    /**
     * Shared {@link Converter} used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract – use a mock for the test.
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        converter = new Converter(options);
    }

    private static Stream<Arguments> successfulConversionProvider() {
        return Stream.of(// Primitive long zero
        Arguments.of(0L, 0L, "Long zero should map to epoch start", null), // Integer value (numeric widening)
        Arguments.of(12345, 12345L, "Integer 12345 should be treated as milliseconds", null), // Numeric String
        Arguments.of("1609459200000", 1609459200000L, "String representing epoch millis", null), // Existing java.util.Date
        Arguments.of(new java.util.Date(1622505600000L), 1622505600000L, "java.util.Date instance should be passed through unchanged", null), // java.sql.Timestamp (nanoseconds truncated)
        Arguments.of(Timestamp.valueOf("2022-12-31 23:59:59.123"), 1672531199123L, "Timestamp should be truncated to milliseconds", null), // java.time.Instant
        Arguments.of(Instant.ofEpochMilli(1672531199123L), 1672531199123L, "Instant should map directly to epoch millis", null), // LocalDateTime (assumed UTC)
        Arguments.of(LocalDateTime.of(2023, 3, 15, 12, 30, 45), 1678888245000L, "LocalDateTime interpreted as UTC", null), // Long.MAX_VALUE (far future)
        Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE, "Maximum long value should be accepted", null), // Negative one day offset
        Arguments.of(-86400000L, -86400000L, "Negative epoch millis (one day before epoch)", null), // BigDecimal with integral value
        Arguments.of(new BigDecimal("1609459200000"), 1609459200000L, "BigDecimal representing whole millis", null), // BigInteger with integral value
        Arguments.of(new BigInteger("1609459200000"), 1609459200000L, "BigInteger representing whole millis", null), // AtomicLong
        Arguments.of(new AtomicLong(1609459200000L), 1609459200000L, "AtomicLong holding epoch millis", null), // Calendar in America/Los_Angeles (non‑UTC)
        Arguments.of(createLosAngelesCalendar(2022, Calendar.MAY, 10, 15, 30, 0), 1652219400000L, "Calendar in LA zone should be converted via its instant", null), // ZonedDateTime in New York
        Arguments.of(ZonedDateTime.of(2022, 5, 10, 15, 30, 0, 0, ZoneId.of("America/New_York")), 1652219400000L, "ZonedDateTime with zone should be converted to UTC epoch", null), // OffsetDateTime with -04:00 offset
        Arguments.of(OffsetDateTime.of(2022, 5, 10, 15, 30, 0, 0, ZoneOffset.ofHours(-4)), 1652219400000L, "OffsetDateTime should be converted to UTC epoch", null), // LocalDate (start‑of‑day UTC)
        Arguments.of(LocalDate.of(2022, 5, 10), 1652140800000L, "LocalDate interpreted as start‑of‑day UTC", null), // java.sql.Date (subclass of java.util.Date)
        Arguments.of(java.sql.Date.valueOf("2023-01-01"), 1672531200000L, "java.sql.Date should be passed through unchanged", null), // Double value (truncated)
        Arguments.of(12345.678D, 12345L, "Double should be truncated to whole milliseconds", null), // Custom converter that parses a plain date string
        Arguments.of("2021-07-01", 1625097600000L, "Custom converter parses ISO date string to epoch millis", mockReturning(1625097600000L)));
    }

    private static Calendar createLosAngelesCalendar(int year, int month, int day, int hour, int minute, int second) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"));
        cal.set(year, month, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

//     private static Stream<Arguments> failureConversionProvider() {
//         return Stream.of(// Null source – the implementation attempts to delegate to toLong which throws NPE
//         Arguments.of(null, null, NullPointerException.class, "Null source should trigger NullPointerException"), // Unsupported Boolean source
//         Arguments.of(Boolean.TRUE, null, ConversionException.class, "Boolean source should cause ConversionException"), // BigDecimal with fractional part
//         Arguments.of(new BigDecimal("12345.678"), null, ConversionException.class, "BigDecimal with fraction should cause ConversionException"), // BigInteger overflow (greater than Long.MAX_VALUE)
//         Arguments.of(new BigInteger("9223372036854775808"), null, ConversionException.class, "BigInteger exceeding Long.MAX_VALUE should cause ConversionException"), // String representing overflowed long
//         Arguments.of("9223372036854775808", null, ConversionException.class, "String overflow should cause ConversionException"), // Instant that overflows when adding 1 ms to Long.MAX_VALUE
//         Arguments.of(Instant.ofEpochMilli(Long.MAX_VALUE).plusMillis(1), null, ConversionException.class, "Instant overflow should cause ConversionException"), // LocalDateTime far beyond representable range
//         Arguments.of(LocalDateTime.of(10_000, 1, 1, 0, 0, 0), null, ConversionException.class, "Far‑future LocalDateTime should cause ConversionException"), // Custom converter returning null (leads to NPE in toLong)
//         Arguments.of("2022-01-01", mockReturning(null), NullPointerException.class, "Custom converter returning null should cause NPE"), // Custom converter returning unsupported type (Boolean)
//         Arguments.of("2022-01-01", mockReturning(Boolean.TRUE), ConversionException.class, "Custom converter returning Boolean should cause ConversionException"), // Array source (int[])
//         Arguments.of(new int[] { 1, 2, 3 }, null, ConversionException.class, "Array source should cause ConversionException"), // Empty Map source
//         Arguments.of(Collections.emptyMap(), null, ConversionException.class, "Map source should cause ConversionException"), // LocalTime (no date information)
//         Arguments.of(LocalTime.of(12, 34, 56), null, ConversionException.class, "LocalTime without date should cause ConversionException"), // Empty string (cannot be parsed)
//         Arguments.of("", null, ConversionException.class, "Empty string should cause ConversionException"), // ISO‑8601 date‑time string not a plain number
//         Arguments.of("2021-12-31T23:59:59Z", null, ConversionException.class, "ISO‑8601 date‑time string should cause ConversionException"), // Custom converter that deliberately throws ConversionException
//         Arguments.of("not-a-date", mockThrowing(new ConversionException("cannot convert")), ConversionException.class, "Custom converter throwing ConversionException should propagate"));
//     }

    private static Converter mockReturning(Object result) {
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(Mockito.any(), Mockito.any())).thenReturn(result);
        return mock;
    }

    private static Converter mockThrowing(RuntimeException ex) {
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(Mockito.any(), Mockito.any())).thenThrow(ex);
        return mock;
    }

    @Test
    void toSqlDate_fromJavaUtilDate_returnsEquivalentSqlDate() {
        // GIVEN
        java.util.Date now = new java.util.Date();
        long expectedMillis = now.getTime();
        // WHEN
        java.sql.Date sqlDate = InstantConversions.toSqlDate(now, converter);
        // THEN
        assertNotNull(sqlDate, "Result should not be null");
        assertEquals(expectedMillis, sqlDate.getTime(), "SQL Date should contain the same epoch milliseconds as the source java.util.Date");
    }

    @Test
    void toSqlDate_fromInstant_returnsEquivalentSqlDate() {
        // GIVEN
        Instant instant = Instant.now();
        long expectedMillis = instant.toEpochMilli();
        // WHEN
        java.sql.Date sqlDate = InstantConversions.toSqlDate(instant, converter);
        // THEN
        assertNotNull(sqlDate);
        assertEquals(expectedMillis, sqlDate.getTime(), "SQL Date should contain the same epoch milliseconds as the source Instant");
    }

    @Test
    void toSqlDate_fromLong_returnsSqlDateWithSameInstant() {
        // GIVEN
        long epochMillis = System.currentTimeMillis();
        // WHEN
        java.sql.Date sqlDate = InstantConversions.toSqlDate(epochMillis, converter);
        // THEN
        assertNotNull(sqlDate);
        assertEquals(epochMillis, sqlDate.getTime(), "SQL Date should contain the same epoch milliseconds as the source Long value");
    }

    @Test
    void toSqlDate_fromCalendar_returnsSqlDateWithSameInstant() {
        // GIVEN
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(Instant.now().toEpochMilli());
        long expectedMillis = cal.getTimeInMillis();
        // WHEN
        java.sql.Date sqlDate = InstantConversions.toSqlDate(cal, converter);
        // THEN
        assertNotNull(sqlDate);
        assertEquals(expectedMillis, sqlDate.getTime(), "SQL Date should contain the same epoch milliseconds as the source Calendar");
    }

    @Test
    void toSqlDate_fromNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        java.sql.Date sqlDate = InstantConversions.toSqlDate(source, converter);
        // THEN
        // The conversion contract of Converter is to return null for null inputs for reference types.
        assertNull(sqlDate, "Converting a null source should yield a null SQL Date");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("successfulConversionProvider")
    void toSqlDate_successfulConversions(Object from, long expectedMillis, String description, Converter customConverter) {
        // WHEN
        java.sql.Date sqlDate = InstantConversions.toSqlDate(from, customConverter != null ? customConverter : converter);
        // THEN
        assertNotNull(sqlDate, "Result should not be null for: " + description);
        assertEquals(expectedMillis, sqlDate.getTime(), () -> "Incorrect epoch millis for case: " + description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("failureConversionProvider")
    void toSqlDate_expectedFailures(Object from, Converter customConverter, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN
        assertThrows(expectedException, () -> InstantConversions.toSqlDate(from, customConverter != null ? customConverter : converter), () -> "Expected exception for case: " + description);
    }
}