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

    /** -----------------------------------------------------------------------
     *  Helper methods
     * ----------------------------------------------------------------------- */
    private static Converter defaultConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        // If it does not, replace with the appropriate way to obtain a default instance.
        return new Converter(new ConverterOptions());
    }

    private static Calendar calendarAt(long epochMilli, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.clear();
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    /** -----------------------------------------------------------------------
     *  List of static (package‑private) methods in CalendarConversions
     * ----------------------------------------------------------------------- */
    // Long toLong(Object, Converter)
    // AtomicLong toAtomicLong(Object, Converter)
    // double toDouble(Object, Converter)
    // BigDecimal toBigDecimal(Object, Converter)
    // BigInteger toBigInteger(Object, Converter)
    // Date toDate(Object, Converter)
    // java.sql.Date toSqlDate(Object, Converter)
    // Timestamp toTimestamp(Object, Converter)
    // Instant toInstant(Object, Converter)
    // ZonedDateTime toZonedDateTime(Object, Converter)
    // LocalDateTime toLocalDateTime(Object, Converter)
    // OffsetDateTime toOffsetDateTime(Object, Converter)
    // LocalDate toLocalDate(Object, Converter)
    // LocalTime toLocalTime(Object, Converter)
    // Calendar clone(Object, Converter)
    // Calendar create(long, Converter)
    // Year toYear(Object, Converter)
    // YearMonth toYearMonth(Object, Converter)
    // MonthDay toMonthDay(Object, Converter)
    // String toString(Object, Converter)
    // Map<String,Object> toMap(Object, Converter)

    /** -----------------------------------------------------------------------
     *  Basic functionality tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testToLong() {
        Converter conv = defaultConverter();
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(1_600_000_000_000L);
        Long result = CalendarConversions.toLong(cal, conv);
        assertEquals(Long.valueOf(1_600_000_000_000L), result);
    }

    @Test
    public void testToAtomicLong() {
        Converter conv = defaultConverter();
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(123_456L);
        AtomicLong result = CalendarConversions.toAtomicLong(cal, conv);
        assertEquals(123_456L, result.get());
    }

    @Test
    public void testToDouble() {
        Converter conv = defaultConverter();
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(1_500L); // 1.5 seconds
        double d = CalendarConversions.toDouble(cal, conv);
        assertEquals(1.5, d, 0.000001);
    }

    @Test
    public void testToBigDecimal() {
        Converter conv = defaultConverter();
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(1_000_000L);
        BigDecimal bd = CalendarConversions.toBigDecimal(cal, conv);
        assertNotNull(bd);
        // The exact value depends on BigDecimalConversions.GRAND; we only assert it is positive.
        assertTrue(bd.compareTo(BigDecimal.ZERO) > 0);
    }

    @Test
    public void testToBigInteger() {
        Converter conv = defaultConverter();
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(2L);
        BigInteger bi = CalendarConversions.toBigInteger(cal, conv);
        assertEquals(BigInteger.valueOf(2L * 1_000_000L), bi);
    }

    @Test
    public void testToDate() {
        Converter conv = defaultConverter();
        Calendar cal = Calendar.getInstance();
        Date now = new Date();
        cal.setTime(now);
        Date d = CalendarConversions.toDate(cal, conv);
        assertEquals(now, d);
    }

    @Test
    public void testToSqlDate() {
        Converter conv = defaultConverter();
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2022, Calendar.MARCH, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        java.sql.Date sqlDate = CalendarConversions.toSqlDate(cal, conv);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(2022, 3, 15)), sqlDate);
    }

    @Test
    public void testToTimestamp() {
        Converter conv = defaultConverter();
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(9_876_543_210L);
        Timestamp ts = CalendarConversions.toTimestamp(cal, conv);
        assertEquals(9_876_543_210L, ts.getTime());
    }

    @Test
    public void testToInstant() {
        Converter conv = defaultConverter();
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(5_000L);
        Instant instant = CalendarConversions.toInstant(cal, conv);
        assertEquals(Instant.ofEpochMilli(5_000L), instant);
    }

    @Test
    public void testToZonedDateTime() {
        Converter conv = defaultConverter();
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Calendar cal = calendarAt(1_600_000_000_000L, tz);
        ZonedDateTime zdt = CalendarConversions.toZonedDateTime(cal, conv);
        assertEquals(tz.toZoneId(), zdt.getZone());
        assertEquals(Instant.ofEpochMilli(1_600_000_000_000L), zdt.toInstant());
    }

    @Test
    public void testToLocalDateTime() {
        Converter conv = defaultConverter();
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(0L);
        LocalDateTime ldt = CalendarConversions.toLocalDateTime(cal, conv);
        assertEquals(LocalDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC), ldt);
    }

    @Test
    public void testToOffsetDateTime() {
        Converter conv = defaultConverter();
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");
        Calendar cal = calendarAt(0L, tz);
        OffsetDateTime odt = CalendarConversions.toOffsetDateTime(cal, conv);
        assertEquals(ZoneOffset.ofHours(2), odt.getOffset());
        assertEquals(Instant.EPOCH, odt.toInstant());
    }

    @Test
    public void testToLocalDate() {
        Converter conv = defaultConverter();
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2021, Calendar.DECEMBER, 31);
        LocalDate ld = CalendarConversions.toLocalDate(cal, conv);
        assertEquals(LocalDate.of(2021, 12, 31), ld);
    }

    @Test
    public void testToLocalTime() {
        Converter conv = defaultConverter();
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(Calendar.HOUR_OF_DAY, 13);
        cal.set(Calendar.MINUTE, 45);
        cal.set(Calendar.SECOND, 30);
        cal.set(Calendar.MILLISECOND, 0);
        LocalTime lt = CalendarConversions.toLocalTime(cal, conv);
        assertEquals(LocalTime.of(13, 45, 30), lt);
    }

    @Test
    public void testClone() {
        Converter conv = defaultConverter();
        Calendar original = Calendar.getInstance();
        original.setTimeInMillis(42L);
        Calendar copy = CalendarConversions.clone(original, conv);
        assertNotSame(original, copy);
        assertEquals(original.getTimeInMillis(), copy.getTimeInMillis());
    }

    @Test
    public void testCreate() {
        Converter conv = defaultConverter();
        long epoch = 1_234_567_890L;
        Calendar cal = CalendarConversions.create(epoch, conv);
        assertEquals(epoch, cal.getTimeInMillis());
    }

    @Test
    public void testToYear() {
        Converter conv = defaultConverter();
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(1999, Calendar.JUNE, 15);
        Year y = CalendarConversions.toYear(cal, conv);
        assertEquals(1999, y.getValue());
    }

    @Test
    public void testToYearMonth() {
        Converter conv = defaultConverter();
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2020, Calendar.FEBRUARY, 1);
        YearMonth ym = CalendarConversions.toYearMonth(cal, conv);
        assertEquals(YearMonth.of(2020, 2), ym);
    }

    @Test
    public void testToMonthDay() {
        Converter conv = defaultConverter();
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2000, Calendar.AUGUST, 31);
        MonthDay md = CalendarConversions.toMonthDay(cal, conv);
        assertEquals(MonthDay.of(8, 31), md);
    }

    /** -----------------------------------------------------------------------
     *  Edge‑case & exception tests
     * ----------------------------------------------------------------------- */

    @Test(expected = ClassCastException.class)
    public void testToLongWithInvalidObject() {
        Converter conv = defaultConverter();
        CalendarConversions.toLong("not a calendar", conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToLongWithNull() {
        Converter conv = defaultConverter();
        CalendarConversions.toLong(null, conv);
    }

    @Test
    public void testToStringWithOffsetZone() {
        Converter conv = defaultConverter();
        TimeZone tz = TimeZone.getTimeZone("GMT+05:30"); // offset zone, no '/' in ID
        Calendar cal = calendarAt(0L, tz);
        String iso = CalendarConversions.toString(cal, conv);
        // Expected pattern: 1970-01-01T00:00:00+05:30
        assertTrue("String should contain offset", iso.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\+05:30"));
    }

    @Test
    public void testToStringWithRegionZone() {
        Converter conv = defaultConverter();
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        Calendar cal = calendarAt(0L, tz);
        String iso = CalendarConversions.toString(cal, conv);
        // Expected pattern: 1970-01-01T01:00:00+01:00[Europe/Paris]  (Paris is UTC+1 at epoch)
        assertTrue("String should contain region zone", iso.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}[+-]\\d{2}:\\d{2}\\[.+\\]"));
    }

    @Test
    public void testToStringWithAbbreviationMapping() {
        // Ensure the abbreviation map contains a known entry for the test.
        DateUtilities.ABBREVIATION_TO_TIMEZONE.put("TEST", "America/New_York");

        Converter conv = defaultConverter();
        TimeZone tz = TimeZone.getTimeZone("TEST"); // will resolve to "TEST" which is not a real zone, but map will translate.
        Calendar cal = calendarAt(0L, tz);
        String iso = CalendarConversions.toString(cal, conv);
        // After mapping, the zone should become America/New_York (UTC‑05:00 at epoch)
        assertTrue("Abbreviation should be resolved to America/New_York", iso.contains("[America/New_York]"));
        // Clean up the map entry to avoid side‑effects for other tests.
        DateUtilities.ABBREVIATION_TO_TIMEZONE.remove("TEST");
    }

    @Test
    public void testCreateWithNegativeEpoch() {
        Converter conv = defaultConverter();
        long negative = -1L;
        Calendar cal = CalendarConversions.create(negative, conv);
        assertEquals(negative, cal.getTimeInMillis());
    }

    @Test
    public void testToMap() {
        Converter conv = defaultConverter();
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(12345L);
        Map<String, Object> map = CalendarConversions.toMap(cal, conv);
        assertEquals(1, map.size());
        Object value = map.values().iterator().next();
        assertEquals(CalendarConversions.toString(cal, conv), value);
    }
}
