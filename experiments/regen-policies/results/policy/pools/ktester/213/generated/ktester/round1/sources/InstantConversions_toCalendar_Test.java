package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toCalendar_Test {

    /**
     * Shared {@link Converter} instance used for all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use the default Converter constructor (which applies default options).
//         converter = new Converter();
        // Force a deterministic default time‑zone for tests that rely on the system default.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference (helps GC in larger test suites).
        converter = null;
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Long 0L
        Arguments.of("Long zero (epoch start)", 0L, 0L), // Integer 12345 (auto‑boxed)
        Arguments.of("Integer 12345", 12345, 12345L), // Numeric String
        Arguments.of("String \"1609459200000\" (2021‑01‑01T00:00Z)", "1609459200000", 1_609_459_200_000L), // java.util.Date
        Arguments.of("java.util.Date(5000L)", new Date(5000L), 5000L), // java.time.Instant
        Arguments.of("Instant.ofEpochMilli(10000L)", Instant.ofEpochMilli(10_000L), 10_000L), // LocalDateTime – interpreted in the system default zone (UTC for the test)
        Arguments.of("LocalDateTime.of(2020,5,20,15,30)", LocalDateTime.of(2020, 5, 20, 15, 30), LocalDateTime.of(2020, 5, 20, 15, 30).toInstant(ZoneOffset.UTC).toEpochMilli()), // ZonedDateTime in UTC
        Arguments.of("ZonedDateTime.of(2022,12,31,23,59,59,0, ZoneOffset.UTC)", ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC), ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC).toInstant().toEpochMilli()), // BigDecimal (truncates fractional part)
        Arguments.of("BigDecimal(\"12345.67\")", new BigDecimal("12345.67"), 12_345L), // BigInteger
        Arguments.of("BigInteger(\"9876543210\")", new BigInteger("9876543210"), 9_876_543_210L), // AtomicLong
        Arguments.of("AtomicLong(55555L)", new AtomicLong(55_555L), 55_555L), // LocalDate (start of day in UTC)
        Arguments.of("LocalDate.of(1970,1,2)", LocalDate.of(1970, 1, 2), LocalDate.of(1970, 1, 2).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()), // OffsetDateTime with -05:00 offset (=> 2021‑01‑01T17:00Z)
        Arguments.of("OffsetDateTime.of(2021,1,1,12,0,0,0, ZoneOffset.ofHours(-5))", OffsetDateTime.of(2021, 1, 1, 12, 0, 0, 0, ZoneOffset.ofHours(-5)), OffsetDateTime.of(2021, 1, 1, 12, 0, 0, 0, ZoneOffset.ofHours(-5)).toInstant().toEpochMilli()), // java.sql.Timestamp
        Arguments.of("Timestamp(20000L)", new Timestamp(20_000L), 20_000L), // java.sql.Date
        Arguments.of("java.sql.Date(30000L)", new java.sql.Date(30_000L), 30_000L), // Negative epoch millis
        Arguments.of("Long -86400000L (one day before epoch)", -86_400_000L, -86_400_000L), // Long.MAX_VALUE - 1
        Arguments.of("Long.MAX_VALUE - 1", Long.MAX_VALUE - 1, Long.MAX_VALUE - 1), // Existing Calendar instance (should preserve its millis)
        Arguments.of("Calendar with timeInMillis 123456", createCalendarWithMillis(123_456L), 123_456L));
    }

    private static Calendar createCalendarWithMillis(long millis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(millis);
        return cal;
    }

    private static Stream<Arguments> exceptionScenarioProvider() {
        return Stream.of(// Null converter
        Arguments.of("Null converter should cause NPE", 12_345L, null, NullPointerException.class), // Unsupported object type
        Arguments.of("Arbitrary Object not supported", new Object(), converter, IllegalArgumentException.class), // String larger than Long.MAX_VALUE
        Arguments.of("String exceeding Long.MAX_VALUE", "9223372036854775808", converter, NumberFormatException.class), // Empty string
        Arguments.of("Empty string cannot be parsed", "", converter, NumberFormatException.class), // Float.NaN
        Arguments.of("Float.NaN is illegal", Float.NaN, converter, IllegalArgumentException.class), // Double.POSITIVE_INFINITY
        Arguments.of("Double.POSITIVE_INFINITY is illegal", Double.POSITIVE_INFINITY, converter, IllegalArgumentException.class), // List not supported
        Arguments.of("List is not a supported source type", Arrays.asList(1, 2, 3), converter, IllegalArgumentException.class), // Empty Map without INSTANT key
        Arguments.of("Empty Map without INSTANT key", new HashMap<>(), converter, IllegalArgumentException.class), // AtomicInteger (unsupported)
        Arguments.of("AtomicInteger is not handled", new java.util.concurrent.atomic.AtomicInteger(10), converter, IllegalArgumentException.class), // Non‑numeric string
        Arguments.of("Non‑numeric string should cause NumberFormatException", "not-a-number", converter, NumberFormatException.class), // Boolean value
        Arguments.of("Boolean source is illegal", true, converter, IllegalArgumentException.class));
    }

    @Test
    void toCalendar_givenInstant_returnsCalendarWithSameEpochMillis() {
        // GIVEN
        long epochMillis = 1_617_283_945_123L;
        Instant instant = Instant.ofEpochMilli(epochMillis);
        // WHEN
        Calendar cal = InstantConversions.toCalendar(instant, converter);
        // THEN
        assertNotNull(cal, "Calendar should not be null");
        assertEquals(epochMillis, cal.getTimeInMillis(), "Calendar time should match the Instant's epoch milliseconds");
    }

    @Test
    void toCalendar_givenLong_returnsCalendarWithSameEpochMillis() {
        // GIVEN
        Long epochMillis = 9_876_543_210L;
        // WHEN
        Calendar cal = InstantConversions.toCalendar(epochMillis, converter);
        // THEN
        assertNotNull(cal);
        assertEquals(epochMillis.longValue(), cal.getTimeInMillis());
    }

    @Test
    void toCalendar_givenDate_returnsCalendarWithSameEpochMillis() {
        // GIVEN
        java.util.Date date = new java.util.Date(5_000L);
        // WHEN
        Calendar cal = InstantConversions.toCalendar(date, converter);
        // THEN
        assertNotNull(cal);
        assertEquals(date.getTime(), cal.getTimeInMillis());
    }

    @Test
    void toCalendar_givenNull_returnsCalendarAtEpochZero() {
        // GIVEN
        Object nullValue = null;
        // WHEN
        Calendar cal = InstantConversions.toCalendar(nullValue, converter);
        // THEN
        assertNotNull(cal);
        assertEquals(0L, cal.getTimeInMillis(), "Null source should be converted to 0 (epoch start) per Converter null‑handling rules");
    }

    @Test
    void toCalendar_givenStringNumber_returnsCalendarWithParsedLong() {
        // GIVEN
        String numericString = "123456789";
        // WHEN
        Calendar cal = InstantConversions.toCalendar(numericString, converter);
        // THEN
        assertNotNull(cal);
        assertEquals(123_456_789L, cal.getTimeInMillis());
    }

    /* --------------------------------------------------------------
     *  Valid conversions – parameterized tests
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validConversionProvider")
    void toCalendar_validConversions(String description, Object from, long expectedMillis) {
        // WHEN
        Calendar cal = InstantConversions.toCalendar(from, converter);
        // THEN
        assertNotNull(cal, description);
        assertEquals(expectedMillis, cal.getTimeInMillis(), description + " – Calendar timeInMillis should match expected value");
    }

    /* --------------------------------------------------------------
     *  Additional conversions – special edge cases
     * -------------------------------------------------------------- */
    @Test
    void toCalendar_givenNullSource_throwsNullPointerException() {
        // GIVEN
        Object nullValue = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> InstantConversions.toCalendar(nullValue, converter), "Null source should trigger NullPointerException per conversion contract");
    }

    /* --------------------------------------------------------------
     *  Exception scenarios – parameterized tests
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionScenarioProvider")
    void toCalendar_exceptionScenarios(String description, Object from, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> InstantConversions.toCalendar(from, conv), description);
    }
}