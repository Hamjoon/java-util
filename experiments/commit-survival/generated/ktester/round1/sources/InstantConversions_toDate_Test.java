package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toDate_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract; we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the garbage collector and isolates tests.
        converter = null;
    }

    /**
     * Supplies arguments for the various successful conversion scenarios.
     * Each argument consists of:
     *   - a description (for readability in test reports)
     *   - the source object (the "from" parameter)
     *   - the Converter to use (null when the JSON specifies null)
     *   - the expected Date result
     */
    static Stream<Arguments> successfulConversionProvider() {
        // Helper to create a Date from epoch millis
        java.util.function.LongFunction<Date> dateFrom = Date::new;
        // Calendar set to 2022-01-01T12:34:56Z (UTC)
        Calendar utcCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utcCalendar.clear();
        utcCalendar.set(2022, Calendar.JANUARY, 1, 12, 34, 56);
        Date calendarExpected = utcCalendar.getTime();
        return Stream.of(// Direct Date conversion (already covered, but kept for completeness)
        Arguments.of("Direct Date conversion", new Date(1622505600000L), null, dateFrom.apply(1622505600000L)), // Long conversion – zero
        Arguments.of("Long conversion – zero", 0L, null, dateFrom.apply(0L)), // Long conversion – positive
        Arguments.of("Long conversion – positive", 1622505600000L, null, dateFrom.apply(1622505600000L)), // Integer conversion
        Arguments.of("Integer conversion", 123456789, null, dateFrom.apply(123456789L)), // String numeric conversion – positive
        Arguments.of("String numeric conversion – positive", "1622505600000", null, dateFrom.apply(1622505600000L)), // String numeric conversion – negative
        Arguments.of("String numeric conversion – negative", "-86400000", null, dateFrom.apply(-86400000L)), // Calendar conversion
        Arguments.of("Calendar conversion (UTC)", utcCalendar, null, calendarExpected), // LocalDate conversion – epoch start
        Arguments.of("LocalDate conversion – epoch start", LocalDate.of(1970, 1, 1), null, dateFrom.apply(0L)), // LocalDate conversion – specific date
        Arguments.of("LocalDate conversion – 2021-06-01", LocalDate.of(2021, 6, 1), null, dateFrom.apply(1622505600000L)), // LocalDateTime conversion (treated as UTC)
        Arguments.of("LocalDateTime conversion (UTC)", LocalDateTime.of(2021, 6, 1, 15, 30, 45), null, dateFrom.apply(1622561445000L)), // Instant conversion
        Arguments.of("Instant conversion", Instant.ofEpochMilli(1622505600000L), null, dateFrom.apply(1622505600000L)), // ZonedDateTime conversion (America/New_York)
        Arguments.of("ZonedDateTime conversion (America/New_York)", ZonedDateTime.of(2021, 6, 1, 0, 0, 0, 0, ZoneId.of("America/New_York")), null, dateFrom.apply(1622522400000L)), // OffsetDateTime conversion (offset -04:00)
        Arguments.of("OffsetDateTime conversion (offset -04:00)", OffsetDateTime.of(2021, 6, 1, 0, 0, 0, 0, ZoneOffset.of("-04:00")), null, dateFrom.apply(1622522400000L)), // Timestamp conversion
        Arguments.of("Timestamp conversion", new Timestamp(1622505600000L), null, dateFrom.apply(1622505600000L)), // java.sql.Date conversion
        Arguments.of("java.sql.Date conversion", new java.sql.Date(1622505600000L), null, dateFrom.apply(1622505600000L)), // BigDecimal conversion
        Arguments.of("BigDecimal conversion", new BigDecimal("1622505600000"), null, dateFrom.apply(1622505600000L)), // BigInteger conversion
        Arguments.of("BigInteger conversion", new BigInteger("1622505600000"), null, dateFrom.apply(1622505600000L)), // AtomicLong conversion
        Arguments.of("AtomicLong conversion", new AtomicLong(1622505600000L), null, dateFrom.apply(1622505600000L)));
    }

    /**
     * Supplies arguments for conversion scenarios that are expected to throw.
     * Each argument consists of:
     *   - description
     *   - source object
     *   - expected exception class
     */
    static Stream<Arguments> exceptionConversionProvider() {
        return Stream.of(// Null source – according to JSON this should throw NPE
        Arguments.of("Null source object", null, NullPointerException.class), // Unsupported type (Boolean)
        Arguments.of("Unsupported type conversion (Boolean)", Boolean.TRUE, IllegalArgumentException.class), // Non‑numeric String
        Arguments.of("Non‑numeric String conversion", "not-a-number", NumberFormatException.class));
    }

    @Test
    void toDate_givenJavaUtilDate_returnsSameInstant() {
        Date source = new Date(123_456_789L);
        Date result = InstantConversions.toDate(source, converter);
        assertEquals(source, result, "Date conversion should preserve the exact instant");
    }

    @Test
    void toDate_givenLong_returnsDateWithSameEpochMillis() {
        Long source = 987_654_321L;
        Date expected = new Date(source);
        Date result = InstantConversions.toDate(source, converter);
        assertEquals(expected, result, "Long conversion should produce a Date with the same epoch milliseconds");
    }

    @Test
    void toDate_givenStringNumber_returnsDateWithParsedMillis() {
        String source = "1_000_000";
        Date expected = new Date(Long.parseLong(source.replace("_", "")));
        Date result = InstantConversions.toDate(source, converter);
        assertEquals(expected, result, "String containing a number should be parsed to a Date");
    }

    @Test
    void toDate_givenInstant_returnsDateWithSameInstant() {
        Instant source = Instant.ofEpochMilli(5_555L);
        Date expected = Date.from(source);
        Date result = InstantConversions.toDate(source, converter);
        assertEquals(expected, result, "Instant conversion should yield a Date with the same epoch milliseconds");
    }

    @Test
    void toDate_givenSqlTimestamp_returnsDateWithSameInstant() {
        Timestamp source = new Timestamp(2_000L);
        Date expected = new Date(source.getTime());
        Date result = InstantConversions.toDate(source, converter);
        assertEquals(expected, result, "SQL Timestamp conversion should produce a Date with the same epoch milliseconds");
    }

    @Test
    void toDate_givenNull_returnsEpochZeroDate() {
        // According to the conversion rules, a null source is interpreted as 0 for numeric targets.
        Date expected = new Date(0L);
        Date result = InstantConversions.toDate(null, converter);
        assertEquals(expected, result, "Null input should be converted to a Date representing epoch 0");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("successfulConversionProvider")
    void toDate_successfulConversions(String description, Object source, Converter conv, Date expected) {
        // Use the provided converter (may be null) – the method under test accepts null.
        Date result = InstantConversions.toDate(source, conv);
        assertEquals(expected, result, () -> description + ": conversion result does not match expected Date");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("exceptionConversionProvider")
    void toDate_expectedExceptions(String description, Object source, Class<? extends Throwable> expectedException) {
        // The converter parameter is not relevant for these failure cases; pass null.
        assertThrows(expectedException, () -> InstantConversions.toDate(source, null), () -> description + ": expected exception " + expectedException.getSimpleName());
    }
}
