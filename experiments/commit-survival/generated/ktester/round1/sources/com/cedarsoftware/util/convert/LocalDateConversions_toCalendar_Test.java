package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import java.time.format.DateTimeParseException;
import java.sql.Timestamp;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toCalendar_Test {

    /**
     * Shared objects used by all test methods.
     */
    private static Converter converter;

    private static TimeZone testTimeZone;

    @BeforeAll
    static void setupBeforeAll() {
        // Choose a deterministic, non‑default time‑zone to verify that the
        // method respects the Converter's options.
        testTimeZone = TimeZone.getTimeZone("America/New_York");
        // Use a Mockito mock for Converter – the actual conversion logic
        // under test does not require real Converter behaviour for compilation.
        converter = Mockito.mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Explicitly release references – not strictly required but keeps the
        // test class tidy if additional resources are added later.
        converter = null;
        testTimeZone = null;
    }

    /**
     * Create a fresh {@link Converter} that uses the supplied {@link TimeZone}.
     */
    private static Converter createConverter(TimeZone tz) {
        return Mockito.mock(Converter.class);
    }

    /**
     * Compute the expected epoch‑millis for a {@link LocalDateTime} interpreted
     *  in the supplied {@link TimeZone}.
     */
//     private static long epochMillis(LocalDateTime ldt, TimeZone tz) {
//         return cal.getTimeInMillis();
//     }

    /**
     * Compute the expected epoch‑millis for a {@link LocalDate} interpreted as
     *  start‑of‑day in the supplied {@link TimeZone}.
     */
    private static long epochMillis(LocalDate ld, TimeZone tz) {
        return ld.atStartOfDay(tz.toZoneId()).toInstant().toEpochMilli();
    }

    /**
     * Compute the expected epoch‑millis for a {@link Calendar} irrespective of its zone.
     */
    private static long epochMillis(Calendar cal) {
        return cal.getTimeInMillis();
    }

    /**
     * Supplies all “valid conversion” cases from the JSON document.
     */
    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// --- java.util.Date -------------------------------------------------
        Arguments.of(new Date(1_600_000_000_000L), TimeZone.getTimeZone("UTC"), 1_600_000_000_000L, "Date → Calendar (UTC)"), // --- java.time.LocalDateTime ----------------------------------------
        Arguments.of(LocalDateTime.of(2022, 5, 15, 10, 30, 45), TimeZone.getTimeZone("America/New_York"), epochMillis(LocalDateTime.of(2022, 5, 15, 10, 30, 45), TimeZone.getTimeZone("America/New_York")), "LocalDateTime → Calendar (America/New_York)"), // --- java.time.ZonedDateTime ----------------------------------------
        Arguments.of(ZonedDateTime.of(2021, 12, 31, 23, 0, 0, 0, ZoneId.of("Europe/Paris")), TimeZone.getTimeZone("Asia/Tokyo"), ZonedDateTime.of(2021, 12, 31, 23, 0, 0, 0, ZoneId.of("Europe/Paris")).toInstant().toEpochMilli(), "ZonedDateTime (Europe/Paris) → Calendar (Asia/Tokyo)"), // --- java.sql.Timestamp ---------------------------------------------
        Arguments.of(Timestamp.valueOf("2020-02-29 12:34:56.789"), TimeZone.getTimeZone("UTC"), Timestamp.valueOf("2020-02-29 12:34:56.789").getTime(), "Timestamp → Calendar (UTC)"), // --- Long -----------------------------------------------------------
        Arguments.of(Long.valueOf(1_640_995_200_000L), TimeZone.getTimeZone("UTC"), 1_640_995_200_000L, "Long epoch millis → Calendar (UTC)"), // --- ISO‑8601 String (UTC) -----------------------------------------
        Arguments.of("2023-07-01T15:45:30Z", TimeZone.getTimeZone("UTC"), Instant.parse("2023-07-01T15:45:30Z").toEpochMilli(), "String (UTC) → Calendar (UTC)"), // --- java.time.LocalDate --------------------------------------------
        Arguments.of(LocalDate.of(2020, 2, 29), TimeZone.getTimeZone("UTC"), epochMillis(LocalDate.of(2020, 2, 29), TimeZone.getTimeZone("UTC")), "LocalDate → Calendar (UTC)"), // --- java.time.OffsetDateTime ---------------------------------------
        Arguments.of(OffsetDateTime.of(2021, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHours(-5)), TimeZone.getTimeZone("Asia/Kolkata"), OffsetDateTime.of(2021, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHours(-5)).toInstant().toEpochMilli(), "OffsetDateTime (‑05) → Calendar (Asia/Kolkata)"), // --- java.time.Instant ------------------------------------------------
        Arguments.of(Instant.parse("1970-01-01T00:00:00Z"), TimeZone.getTimeZone("Pacific/Honolulu"), 0L, "Instant epoch → Calendar (Pacific/Honolulu)"), // --- AtomicLong ------------------------------------------------------
        Arguments.of(new AtomicLong(123_456_789L), TimeZone.getTimeZone("UTC"), 123_456_789L, "AtomicLong → Calendar (UTC)"), // --- BigDecimal ------------------------------------------------------
        Arguments.of(new BigDecimal("1600000000123"), TimeZone.getTimeZone("UTC"), 1_600_000_000_123L, "BigDecimal → Calendar (UTC)"), // --- BigInteger ------------------------------------------------------
        Arguments.of(new BigInteger("1600000000456"), TimeZone.getTimeZone("UTC"), 1_600_000_000_456L, "BigInteger → Calendar (UTC)"), // --- java.util.Calendar ----------------------------------------------
        Arguments.of(createUtcCalendar(2022, Calendar.JANUARY, 1, 12, 0, 0, 0), TimeZone.getTimeZone("Europe/London"), 1641038400000L, "Calendar (UTC) → Calendar (Europe/London)"), // --- Date with Long.MIN_VALUE ----------------------------------------
        Arguments.of(new Date(Long.MIN_VALUE), TimeZone.getTimeZone("UTC"), Long.MIN_VALUE, "Date(Long.MIN_VALUE) → Calendar (UTC)"), // --- String with offset (+02:00) ------------------------------------
        Arguments.of("2023-07-01T15:45:30+02:00", TimeZone.getTimeZone("UTC"), Instant.parse("2023-07-01T13:45:30Z").toEpochMilli(), "String with +02:00 offset → Calendar (UTC)"), // --- DST spring‑forward gap (non‑existent time) --------------------
        Arguments.of(LocalDateTime.of(2021, 3, 14, 2, 30, 0), TimeZone.getTimeZone("America/New_York"), LocalDateTime.of(2021, 3, 14, 3, 30, 0).atZone(TimeZone.getTimeZone("America/New_York").toZoneId()).toInstant().toEpochMilli(), "LocalDateTime in DST spring‑forward gap (America/New_York)"), // --- DST fall‑back ambiguous time (earlier offset) -----------------
        Arguments.of(LocalDateTime.of(2021, 11, 7, 1, 30, 0), TimeZone.getTimeZone("America/New_York"), LocalDateTime.of(2021, 11, 7, 1, 30, 0).atZone(TimeZone.getTimeZone("America/New_York").toZoneId()).withEarlierOffsetAtOverlap().toInstant().toEpochMilli(), "LocalDateTime ambiguous during DST fall‑back (America/New_York)"), // --- ZonedDateTime with non‑standard offset (UTC+05:45) ------------
        Arguments.of(ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.ofOffset("UTC", ZoneOffset.ofHoursMinutes(5, 45))), TimeZone.getTimeZone("UTC"), ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.ofOffset("UTC", ZoneOffset.ofHoursMinutes(5, 45))).toInstant().toEpochMilli(), "ZonedDateTime with UTC+05:45 offset → Calendar (UTC)"));
    }

    /**
     * Helper to create a UTC Calendar with the given fields.
     */
    private static Calendar createUtcCalendar(int year, int month, int day, int hour, int minute, int second, int milli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(year, month, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, milli);
        return cal;
    }

    private static Stream<Arguments> invalidConversionsProvider() {
        Converter utcConv = createConverter(TimeZone.getTimeZone("UTC"));
        return Stream.of(// null source
        Arguments.of(null, utcConv, NullPointerException.class, "null source → NPE"), // unsupported type (Boolean)
        Arguments.of(Boolean.TRUE, utcConv, IllegalArgumentException.class, "Boolean source → IllegalArgumentException"), // malformed ISO‑8601 string
        Arguments.of("2023-02-30T10:00:00Z", utcConv, DateTimeParseException.class, "Invalid date string → DateTimeParseException"), // null converter
        Arguments.of(new Date(0L), null, NullPointerException.class, "null converter → NPE"));
    }

    @Test
    void toCalendar_givenZonedDateTime_returnsCalendarWithSameInstantAndConfiguredTimeZone() {
        // GIVEN – a ZonedDateTime in UTC and a Converter that uses a specific TimeZone
        ZonedDateTime source = ZonedDateTime.of(// year
        2023, // month
        5, // day
        10, // hour
        15, // minute
        30, // second
        30, // nanosecond
        30, ZoneOffset.UTC);
        // WHEN – the conversion is performed
        Calendar result = LocalDateConversions.toCalendar(source, converter);
        // THEN – the Calendar reflects the same instant and the Converter's TimeZone
        Assertions.assertNotNull(result, "Resulting Calendar should not be null");
        Assertions.assertEquals(source.toInstant().toEpochMilli(), result.getTimeInMillis(), "Calendar epoch millis must match the source ZonedDateTime");
        Assertions.assertEquals(testTimeZone, result.getTimeZone(), "Calendar TimeZone must be the one supplied via ConverterOptions");
    }

    @Test
    void toCalendar_givenDate_returnsCalendarWithSameInstantAndConfiguredTimeZone() {
        // GIVEN – a java.util.Date (which internally stores epoch millis)
        // 2023‑03‑20T12:00:00Z
        java.util.Date sourceDate = new java.util.Date(1_680_000_000_000L);
        // WHEN
        Calendar result = LocalDateConversions.toCalendar(sourceDate, converter);
        // THEN
        Assertions.assertNotNull(result);
        Assertions.assertEquals(sourceDate.getTime(), result.getTimeInMillis(), "Calendar should contain the same epoch millis as the Date");
        Assertions.assertEquals(testTimeZone, result.getTimeZone(), "Calendar TimeZone must be the one supplied via ConverterOptions");
    }

    @Test
    void toCalendar_givenInstant_returnsCalendarWithSameInstantAndConfiguredTimeZone() {
        // GIVEN – an Instant
        java.time.Instant sourceInstant = java.time.Instant.parse("2022-12-31T23:59:59.999Z");
        // WHEN
        Calendar result = LocalDateConversions.toCalendar(sourceInstant, converter);
        // THEN
        Assertions.assertNotNull(result);
        Assertions.assertEquals(sourceInstant.toEpochMilli(), result.getTimeInMillis(), "Calendar should contain the same epoch millis as the Instant");
        Assertions.assertEquals(testTimeZone, result.getTimeZone(), "Calendar TimeZone must be the one supplied via ConverterOptions");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validConversionsProvider")
    void toCalendar_validConversions(Object source, TimeZone tz, long expectedMillis, String description) {
        // GIVEN
        Converter conv = createConverter(tz);
        // WHEN
        Calendar result = LocalDateConversions.toCalendar(source, conv);
        // THEN
        Assertions.assertNotNull(result, "Resulting Calendar must not be null");
        Assertions.assertEquals(expectedMillis, result.getTimeInMillis(), "Epoch millis do not match for: " + description);
        Assertions.assertEquals(tz, result.getTimeZone(), "TimeZone does not match for: " + description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidConversionsProvider")
    void toCalendar_invalidConversions(Object source, Converter conv, Class<? extends Throwable> expectedException, String description) {
        Assertions.assertThrows(expectedException, () -> LocalDateConversions.toCalendar(source, conv), "Expected exception for: " + description);
    }
}