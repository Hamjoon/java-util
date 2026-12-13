package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.Assert.*;

public class CalendarConversionsTest {

    /**
     * List of static conversion methods in CalendarConversions (package‑private):
     *
     * Long               toLong(Object from, Converter converter)
     * AtomicLong         toAtomicLong(Object from, Converter converter)
     * double             toDouble(Object from, Converter converter)
     * BigDecimal         toBigDecimal(Object from, Converter converter)
     * BigInteger         toBigInteger(Object from, Converter converter)
     * Date               toDate(Object from, Converter converter)
     * java.sql.Date      toSqlDate(Object from, Converter converter)
     * Timestamp          toTimestamp(Object from, Converter converter)
     * Instant            toInstant(Object from, Converter converter)
     * ZonedDateTime      toZonedDateTime(Object from, Converter converter)
     * LocalDateTime      toLocalDateTime(Object from, Converter converter)
     * OffsetDateTime     toOffsetDateTime(Object from, Converter converter)
     * LocalDate          toLocalDate(Object from, Converter converter)
     * LocalTime          toLocalTime(Object from, Converter converter)
     * Calendar           clone(Object from, Converter converter)
     * Calendar           create(long epochMilli, Converter converter)
     * Year               toYear(Object from, Converter converter)
     * YearMonth          toYearMonth(Object from, Converter converter)
     * MonthDay           toMonthDay(Object from, Converter converter)
     * String             toString(Object from, Converter converter)
     * Map<String,Object> toMap(Object from, Converter converter)
     */

    // -----------------------------------------------------------------------
    // Helper methods
    // -----------------------------------------------------------------------

    /** Creates a Converter with default options (system default zone & time‑zone). */
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    /** Creates a Calendar set to the supplied epoch milli and the supplied TimeZone. */
    private static Calendar calendarAt(long epochMilli, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    /** Returns a Calendar for the given instant in the given ZoneId. */
    private static Calendar calendarAt(Instant instant, ZoneId zone) {
        return calendarAt(instant.toEpochMilli(), TimeZone.getTimeZone(zone));
    }

    // -----------------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testToLong() {
        long now = System.currentTimeMillis();
        Calendar cal = calendarAt(now, TimeZone.getDefault());
        Long result = CalendarConversions.toLong(cal, defaultConverter());
        assertEquals(Long.valueOf(now), result);
    }

    @Test
    public void testToAtomicLong() {
        long now = System.currentTimeMillis();
        Calendar cal = calendarAt(now, TimeZone.getDefault());
        AtomicLong result = CalendarConversions.toAtomicLong(cal, defaultConverter());
        assertEquals(now, result.get());
    }

    @Test
    public void testToDouble() {
        long now = System.currentTimeMillis();
        Calendar cal = calendarAt(now, TimeZone.getDefault());
        double result = CalendarConversions.toDouble(cal, defaultConverter());
        assertEquals(now / 1000.0, result, 0.000001);
    }

    @Test
    public void testToBigDecimal() {
        long now = System.currentTimeMillis();
        Calendar cal = calendarAt(now, TimeZone.getDefault());

        // BigDecimalConversions.GRAND is the divisor used by the implementation.
        // We obtain the expected value by calling the method under test and
        // comparing with the same calculation that the production code performs.
        BigDecimal expected = new BigDecimal(now).divide(BigDecimalConversions.GRAND);
        BigDecimal result = CalendarConversions.toBigDecimal(cal, defaultConverter());
        assertEquals(0, expected.compareTo(result));
    }

    @Test
    public void testToBigInteger() {
        long now = System.currentTimeMillis();
        Calendar cal = calendarAt(now, TimeZone.getDefault());
        BigInteger expected = BigInteger.valueOf(now * 1_000_000L);
        BigInteger result = CalendarConversions.toBigInteger(cal, defaultConverter());
        assertEquals(expected, result);
    }

    @Test
    public void testToDate() {
        long now = System.currentTimeMillis();
        Calendar cal = calendarAt(now, TimeZone.getDefault());
        Date result = CalendarConversions.toDate(cal, defaultConverter());
        assertEquals(new Date(now), result);
    }

    @Test
    public void testToSqlDate() {
        // Use a known date to avoid daylight‑saving surprises.
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(2023, Calendar.JANUARY, 15, 0, 0, 0);
        java.sql.Date sqlDate = CalendarConversions.toSqlDate(cal, defaultConverter());
        assertEquals(java.sql.Date.valueOf(LocalDate.of(2023, 1, 15)), sqlDate);
    }

    @Test
    public void testToTimestamp() {
        long now = System.currentTimeMillis();
        Calendar cal = calendarAt(now, TimeZone.getDefault());
        Timestamp ts = CalendarConversions.toTimestamp(cal, defaultConverter());
        assertEquals(now, ts.getTime());
    }

    @Test
    public void testToInstant() {
        long now = System.currentTimeMillis();
        Calendar cal = calendarAt(now, TimeZone.getDefault());
        Instant instant = CalendarConversions.toInstant(cal, defaultConverter());
        assertEquals(Instant.ofEpochMilli(now), instant);
    }

    @Test
    public void testToZonedDateTime() {
        long now = System.currentTimeMillis();
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Calendar cal = calendarAt(now, tz);
        ZonedDateTime zdt = CalendarConversions.toZonedDateTime(cal, defaultConverter());
        assertEquals(tz.toZoneId(), zdt.getZone());
        assertEquals(Instant.ofEpochMilli(now), zdt.toInstant());
    }

    @Test
    public void testToLocalDateTime() {
        Calendar cal = calendarAt(Instant.parse("2023-03-25T12:34:56.789Z"), ZoneId.of("Europe/Paris"));
        LocalDateTime ldt = CalendarConversions.toLocalDateTime(cal, defaultConverter());
        assertEquals(LocalDateTime.ofInstant(Instant.parse("2023-03-25T12:34:56.789Z"), ZoneId.of("Europe/Paris")), ldt);
    }

    @Test
    public void testToOffsetDateTime() {
        Calendar cal = calendarAt(Instant.parse("2023-06-01T08:15:30Z"), ZoneId.of("UTC"));
        OffsetDateTime odt = CalendarConversions.toOffsetDateTime(cal, defaultConverter());
        assertEquals(OffsetDateTime.ofInstant(Instant.parse("2023-06-01T08:15:30Z"), ZoneOffset.UTC), odt);
    }

    @Test
    public void testToLocalDate() {
        Calendar cal = calendarAt(Instant.parse("2022-12-31T23:59:59Z"), ZoneId.of("Asia/Tokyo"));
        LocalDate ld = CalendarConversions.toLocalDate(cal, defaultConverter());
        assertEquals(LocalDate.of(2023, 1, 1), ld); // Tokyo is +9h, rolls over to next day
    }

    @Test
    public void testToLocalTime() {
        Calendar cal = calendarAt(Instant.parse("2022-01-01T10:20:30Z"), ZoneId.of("America/Los_Angeles"));
        LocalTime lt = CalendarConversions.toLocalTime(cal, defaultConverter());
        // Los Angeles is UTC‑8 (standard time)
        assertEquals(LocalTime.of(2, 20, 30), lt);
    }

    @Test
    public void testClone() {
        Calendar original = calendarAt(123456789L, TimeZone.getDefault());
        Calendar cloned = CalendarConversions.clone(original, defaultConverter());
        assertNotSame(original, cloned);
        assertEquals(original.getTimeInMillis(), cloned.getTimeInMillis());
        assertEquals(original.getTimeZone(), cloned.getTimeZone());
    }

    @Test
    public void testCreate() {
        long epoch = 1609459200000L; // 2021‑01‑01T00:00:00Z
        Calendar created = CalendarConversions.create(epoch, defaultConverter());
        assertEquals(epoch, created.getTimeInMillis());
        // The zone should be the one supplied by the converter options (system default)
        assertEquals(ZoneId.systemDefault(), created.getTimeZone().toZoneId());
    }

    @Test
    public void testToYear() {
        Calendar cal = calendarAt(Instant.parse("2025-07-04T00:00:00Z"), ZoneId.of("UTC"));
        Year year = CalendarConversions.toYear(cal, defaultConverter());
        assertEquals(Year.of(2025), year);
    }

    @Test
    public void testToYearMonth() {
        Calendar cal = calendarAt(Instant.parse("1999-12-31T23:59:59Z"), ZoneId.of("UTC"));
        YearMonth ym = CalendarConversions.toYearMonth(cal, defaultConverter());
        assertEquals(YearMonth.of(1999, 12), ym);
    }

    @Test
    public void testToMonthDay() {
        Calendar cal = calendarAt(Instant.parse("2000-02-29T12:00:00Z"), ZoneId.of("UTC"));
        MonthDay md = CalendarConversions.toMonthDay(cal, defaultConverter());
        assertEquals(MonthDay.of(2, 29), md);
    }

    @Test
    public void testToString_WithRegionZone() {
        // Calendar in a region based zone (contains a '/')
        Calendar cal = calendarAt(Instant.parse("2023-08-15T13:45:30.123456789Z"), ZoneId.of("America/New_York"));
        String result = CalendarConversions.toString(cal, defaultConverter());

        // Expected pattern: 2023-08-15T09:45:30.123456789-04:00[America/New_York]
        // (New York is UTC‑4 in August)
        assertThat(result, Matchers.matchesPattern(
                "^2023-08-15T\\d{2}:\\d{2}:\\d{2}\\.\\d{1,9}-\\d{2}:\\d{2}\\[America/New_York\\]$"));
    }

    @Test
    public void testToString_WithOffsetZone() {
        // UTC (ZoneOffset) – no '/' in the zone id
        Calendar cal = calendarAt(Instant.parse("2021-12-01T00:00:00Z"), ZoneId.of("UTC"));
        String result = CalendarConversions.toString(cal, defaultConverter());

        // Expected pattern: 2021-12-01T00:00:00Z (or +00:00) with optional fraction but no brackets
        assertThat(result, Matchers.matchesPattern(
                "^2021-12-01T00:00:00(\\.0{0,9})?([+-]00:00|Z)$"));
    }

    @Test
    public void testToString_AbbreviationMapping() {
        // Some abbreviations (e.g., \"EST\") are mapped in DateUtilities.ABBREVIATION_TO_TIMEZONE.
        // We build a Calendar whose zone id is the abbreviation and verify that the
        // string uses the full zone name after conversion.
        // The abbreviation map is static; we pick one that is very likely to exist.
        // If the map does not contain the key, the test will be skipped.
        String abbreviation = "EST";
        String fullZone = DateUtilities.ABBREVIATION_TO_TIMEZONE.get(abbreviation);
        if (fullZone == null) {
            // No mapping – cannot test this branch reliably.
            return;
        }

        TimeZone tz = TimeZone.getTimeZone(abbreviation);
        Calendar cal = calendarAt(Instant.parse("2022-03-01T12:00:00Z"), tz.toZoneId());

        String result = CalendarConversions.toString(cal, defaultConverter());

        // The result should contain the full zone name inside the brackets.
        assertTrue("Result should contain full zone name " + fullZone,
                result.contains("[" + fullZone + "]"));
    }

    @Test
    public void testToMap() {
        Calendar cal = calendarAt(Instant.parse("2020-05-20T15:30:00Z"), ZoneId.of("UTC"));
        Map<String, Object> map = CalendarConversions.toMap(cal, defaultConverter());
        assertEquals(1, map.size());
        Object value = map.values().iterator().next();
        assertTrue(value instanceof String);
        // The string value must be identical to the one produced by toString().
        assertEquals(CalendarConversions.toString(cal, defaultConverter()), value);
    }

    // -----------------------------------------------------------------------
    // Edge‑case / exception tests
    // -----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        CalendarConversions.toLong(null, defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToDate_NullInput() {
        CalendarConversions.toDate(null, defaultConverter());
    }

    @Test
    public void testCreate_EpochBoundary() {
        // Test with Long.MAX_VALUE – the Calendar class can hold this value.
        Calendar cal = CalendarConversions.create(Long.MAX_VALUE, defaultConverter());
        assertEquals(Long.MAX_VALUE, cal.getTimeInMillis());
    }

    @Test
    public void testCreate_EpochZero() {
        Calendar cal = CalendarConversions.create(0L, defaultConverter());
        assertEquals(0L, cal.getTimeInMillis());
        // 0 epoch corresponds to 1970‑01‑01T00:00:00Z
        assertEquals(Instant.EPOCH, cal.toInstant());
    }

    @Test
    public void testToOffsetDateTime_NonStandardOffset() {
        // Use a time zone with a non‑hour offset (e.g., Asia/Kathmandu, +05:45)
        Calendar cal = calendarAt(Instant.parse("2023-01-01T00:00:00Z"), ZoneId.of("Asia/Kathmandu"));
        OffsetDateTime odt = CalendarConversions.toOffsetDateTime(cal, defaultConverter());
        assertEquals(OffsetDateTime.ofInstant(Instant.parse("2023-01-01T00:00:00Z"), ZoneOffset.ofHoursMinutes(5, 45)), odt);
    }

    @Test
    public void testToString_FractionalSecondsOmittedWhenZero() {
        // Calendar exactly on the second (no nano part) – formatter should omit the '.'
        Calendar cal = calendarAt(Instant.parse("2021-01-01T12:00:00Z"), ZoneId.of("UTC"));
        String result = CalendarConversions.toString(cal, defaultConverter());
        // Expect no decimal point after seconds.
        assertFalse("Result should not contain a decimal fraction", result.matches(".*\\.\\d+.*"));
    }

    @Test
    public void testToString_FractionalSecondsPresentWhenNonZero() {
        // Calendar with nano precision – formatter must emit the fraction.
        Calendar cal = calendarAt(Instant.parse("2021-01-01T12:00:00.123456789Z"), ZoneId.of("UTC"));
        String result = CalendarConversions.toString(cal, defaultConverter());
        // Expect a decimal fraction after the seconds.
        assertTrue("Result should contain a decimal fraction", result.matches(".*\\.\\d{1,9}.*"));
    }
}
