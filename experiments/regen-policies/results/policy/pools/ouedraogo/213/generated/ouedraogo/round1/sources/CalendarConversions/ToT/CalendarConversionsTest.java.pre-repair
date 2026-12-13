package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.DateUtilities;
import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.*;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class CalendarConversionsTest {

    /** Helper creates a Calendar fixed at the supplied instant in the supplied time‑zone. */
    private static Calendar calendarAt(Instant instant, ZoneId zone) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zone));
        cal.setTimeInMillis(instant.toEpochMilli());
        return cal;
    }

    /** Helper creates a Converter that uses the supplied ZoneId/TimeZone. */
    private static Converter converterWith(ZoneId zoneId) {
        // ConverterOptions is not part of the supplied source, but we assume it has a
        // constructor that accepts a ZoneId and a corresponding TimeZone.
        // If such a constructor does not exist, the default constructor will pick up
        // the system defaults which are also safe for the tests that explicitly set the
        // Calendar's zone.
        ConverterOptions options = new ConverterOptions(zoneId);
        return new Converter(options);
    }

    // -----------------------------------------------------------------------
    //  toLong / toAtomicLong / toDouble / toBigDecimal / toBigInteger
    // -----------------------------------------------------------------------

    @Test
    public void testToLong() {
        Instant instant = Instant.parse("2021-03-15T12:34:56.789Z");
        Calendar cal = calendarAt(instant, ZoneOffset.UTC);
        Converter converter = converterWith(ZoneOffset.UTC);

        Long result = CalendarConversions.toLong(cal, converter);
        assertEquals(Long.valueOf(instant.toEpochMilli()), result);
    }

    @Test
    public void testToAtomicLong() {
        Instant instant = Instant.parse("1970-01-01T00:00:01.234Z");
        Calendar cal = calendarAt(instant, ZoneOffset.UTC);
        Converter converter = converterWith(ZoneOffset.UTC);

        AtomicLong result = CalendarConversions.toAtomicLong(cal, converter);
        assertEquals(instant.toEpochMilli(), result.get());
    }

    @Test
    public void testToDouble() {
        Instant instant = Instant.parse("2000-01-01T00:00:00.000Z");
        Calendar cal = calendarAt(instant, ZoneOffset.UTC);
        Converter converter = converterWith(ZoneOffset.UTC);

        double result = CalendarConversions.toDouble(cal, converter);
        assertEquals(instant.toEpochMilli() / 1000.0, result, 0.0);
    }

    @Test
    public void testToBigDecimal() {
        Instant instant = Instant.parse("1999-12-31T23:59:59.999Z");
        Calendar cal = calendarAt(instant, ZoneOffset.UTC);
        Converter converter = converterWith(ZoneOffset.UTC);

        BigDecimal result = CalendarConversions.toBigDecimal(cal, converter);
        // BigDecimalConversions.GRAND is defined as 1_000_000_000 (i.e. 1e9) in the library.
        BigDecimal expected = new BigDecimal(instant.toEpochMilli())
                .divide(BigDecimalConversions.GRAND);
        assertEquals(0, expected.compareTo(result));
    }

    @Test
    public void testToBigInteger() {
        Instant instant = Instant.parse("2022-10-10T10:10:10.000Z");
        Calendar cal = calendarAt(instant, ZoneOffset.UTC);
        Converter converter = converterWith(ZoneOffset.UTC);

        BigInteger result = CalendarConversions.toBigInteger(cal, converter);
        BigInteger expected = BigInteger.valueOf(instant.toEpochMilli() * 1_000_000L);
        assertEquals(expected, result);
    }

    // -----------------------------------------------------------------------
    //  toDate / toSqlDate / toTimestamp
    // -----------------------------------------------------------------------

    @Test
    public void testToDate() {
        Instant instant = Instant.parse("2020-02-29T12:00:00Z");
        Calendar cal = calendarAt(instant, ZoneOffset.UTC);
        Converter converter = converterWith(ZoneOffset.UTC);

        Date result = CalendarConversions.toDate(cal, converter);
        assertEquals(Date.from(instant), result);
    }

    @Test
    public void testToSqlDate() {
        // Use a zone with a non‑UTC offset to verify conversion respects the ZoneId.
        ZoneId zone = ZoneId.of("America/New_York");
        Instant instant = Instant.parse("2021-06-01T04:30:00Z"); // 00:30 EDT
        Calendar cal = calendarAt(instant, zone);
        Converter converter = converterWith(zone);

        java.sql.Date result = CalendarConversions.toSqlDate(cal, converter);
        // The local date in New York for the given instant is 2021‑05‑31.
        assertEquals(java.sql.Date.valueOf(LocalDate.of(2021, 5, 31)), result);
    }

    @Test
    public void testToTimestamp() {
        Instant instant = Instant.parse("1995-12-25T00:00:00Z");
        Calendar cal = calendarAt(instant, ZoneOffset.UTC);
        Converter converter = converterWith(ZoneOffset.UTC);

        Timestamp ts = CalendarConversions.toTimestamp(cal, converter);
        assertEquals(instant.toEpochMilli(), ts.getTime());
    }

    // -----------------------------------------------------------------------
    //  Instant / ZonedDateTime / Local* / OffsetDateTime
    // -----------------------------------------------------------------------

    @Test
    public void testToInstant() {
        Instant instant = Instant.now();
        Calendar cal = calendarAt(instant, ZoneOffset.UTC);
        Converter converter = converterWith(ZoneOffset.UTC);

        Instant result = CalendarConversions.toInstant(cal, converter);
        assertEquals(instant, result);
    }

    @Test
    public void testToZonedDateTime() {
        ZoneId zone = ZoneId.of("Europe/Paris");
        Instant instant = Instant.parse("2022-01-01T12:00:00Z");
        Calendar cal = calendarAt(instant, zone);
        Converter converter = converterWith(zone);

        ZonedDateTime zdt = CalendarConversions.toZonedDateTime(cal, converter);
        assertEquals(zone, zdt.getZone());
        assertEquals(instant, zdt.toInstant());
    }

    @Test
    public void testToLocalDateTime() {
        ZoneId zone = ZoneId.of("Asia/Tokyo");
        Instant instant = Instant.parse("2021-12-31T15:45:30Z"); // 2022‑01‑01 00:45:30 JST
        Calendar cal = calendarAt(instant, zone);
        Converter converter = converterWith(zone);

        LocalDateTime ldt = CalendarConversions.toLocalDateTime(cal, converter);
        assertEquals(LocalDateTime.of(2022, 1, 1, 0, 45, 30), ldt);
    }

    @Test
    public void testToOffsetDateTime() {
        ZoneId zone = ZoneId.of("America/Los_Angeles"); // offset -08:00 (standard)
        Instant instant = Instant.parse("2021-07-01T12:00:00Z");
        Calendar cal = calendarAt(instant, zone);
        Converter converter = converterWith(zone);

        OffsetDateTime odt = CalendarConversions.toOffsetDateTime(cal, converter);
        ZoneOffset expectedOffset = ZoneOffset.ofHours(-7); // PDT is -07:00 in July
        assertEquals(expectedOffset, odt.getOffset());
        assertEquals(instant, odt.toInstant());
    }

    @Test
    public void testToLocalDate() {
        ZoneId zone = ZoneId.of("Australia/Sydney");
        Instant instant = Instant.parse("2020-02-28T13:00:00Z"); // 2020‑02‑29 00:00:00 +11
        Calendar cal = calendarAt(instant, zone);
        Converter converter = converterWith(zone);

        LocalDate ld = CalendarConversions.toLocalDate(cal, converter);
        assertEquals(LocalDate.of(2020, 2, 29), ld);
    }

    @Test
    public void testToLocalTime() {
        ZoneId zone = ZoneId.of("Europe/London");
        Instant instant = Instant.parse("2021-10-31T01:30:00Z"); // DST change moment
        Calendar cal = calendarAt(instant, zone);
        Converter converter = converterWith(zone);

        LocalTime lt = CalendarConversions.toLocalTime(cal, converter);
        // In London, 01:30 UTC is 01:30 GMT (offset 0) before the DST shift.
        assertEquals(LocalTime.of(1, 30, 0), lt);
    }

    // -----------------------------------------------------------------------
    //  clone / create
    // -----------------------------------------------------------------------

    @Test
    public void testClone() {
        Calendar original = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        original.setTimeInMillis(123456789L);
        Converter converter = converterWith(ZoneOffset.UTC);

        Calendar copy = CalendarConversions.clone(original, converter);
        assertNotSame(original, copy);
        assertEquals(original.getTimeInMillis(), copy.getTimeInMillis());
        assertEquals(original.getTimeZone(), copy.getTimeZone());
    }

    @Test
    public void testCreate() {
        long epoch = 1609459200123L; // 2021‑01‑01T00:00:00.123Z
        ZoneId zone = ZoneId.of("UTC");
        Converter converter = converterWith(zone);

        Calendar cal = CalendarConversions.create(epoch, converter);
        assertEquals(epoch, cal.getTimeInMillis());
        assertEquals(TimeZone.getTimeZone(zone), cal.getTimeZone());
    }

    // -----------------------------------------------------------------------
    //  Year / YearMonth / MonthDay
    // -----------------------------------------------------------------------

    @Test
    public void testToYear() {
        ZoneId zone = ZoneId.of("UTC");
        Instant instant = Instant.parse("2015-06-30T23:59:59Z");
        Calendar cal = calendarAt(instant, zone);
        Converter converter = converterWith(zone);

        Year year = CalendarConversions.toYear(cal, converter);
        assertEquals(Year.of(2015), year);
    }

    @Test
    public void testToYearMonth() {
        ZoneId zone = ZoneId.of("UTC");
        Instant instant = Instant.parse("1999-12-15T00:00:00Z");
        Calendar cal = calendarAt(instant, zone);
        Converter converter = converterWith(zone);

        YearMonth ym = CalendarConversions.toYearMonth(cal, converter);
        assertEquals(YearMonth.of(1999, 12), ym);
    }

    @Test
    public void testToMonthDay() {
        ZoneId zone = ZoneId.of("UTC");
        Instant instant = Instant.parse("2000-02-29T12:00:00Z");
        Calendar cal = calendarAt(instant, zone);
        Converter converter = converterWith(zone);

        MonthDay md = CalendarConversions.toMonthDay(cal, converter);
        assertEquals(MonthDay.of(2, 29), md);
    }

    // -----------------------------------------------------------------------
    //  toString (zone offset vs named zone) and toMap
    // -----------------------------------------------------------------------

    @Test
    public void testToString_WithZoneOffset() {
        ZoneId zone = ZoneOffset.ofHoursMinutes(-5, -30); // -05:30
        Instant instant = Instant.parse("2022-08-10T14:15:16.123456789Z");
        Calendar cal = calendarAt(instant, zone);
        Converter converter = converterWith(zone);

        String result = CalendarConversions.toString(cal, converter);
        // Expected pattern: 2022-08-10T08:45:16.123456789-05:30
        assertTrue(result.startsWith("2022-08-10T08:45:16"));
        assertTrue(result.endsWith("-05:30"));
        // Verify fractional seconds are present.
        assertTrue(result.contains(".123456789"));
    }

    @Test
    public void testToString_WithNamedZone() {
        ZoneId zone = ZoneId.of("America/New_York");
        Instant instant = Instant.parse("2021-12-31T23:00:00Z"); // 18:00 EST (offset -05:00)
        Calendar cal = calendarAt(instant, zone);
        Converter converter = converterWith(zone);

        String result = CalendarConversions.toString(cal, converter);
        // Expected pattern: 2021-12-31T18:00:00-05:00[America/New_York]
        assertTrue(result.startsWith("2021-12-31T18:00:00"));
        assertTrue(result.contains("-05:00[America/New_York]"));
    }

    @Test
    public void testToString_AbbreviationResolution() {
        // Simulate an abbreviation that maps to a real zone via DateUtilities.ABBREVIATION_TO_TIMEZONE.
        // The library contains a mapping for "EST" → "America/New_York".
        // We'll create a Calendar whose zone id is the abbreviation "EST".
        ZoneId abbrev = ZoneId.of("EST", ZoneId.SHORT_IDS); // yields a ZoneId with id "EST"
        Instant instant = Instant.parse("2022-01-01T12:00:00Z");
        Calendar cal = calendarAt(instant, abbrev);
        Converter converter = converterWith(abbrev);

        String result = CalendarConversions.toString(cal, converter);
        // The formatter should have replaced "EST" with "America/New_York".
        assertTrue(result.contains("[America/New_York]"));
    }

    @Test
    public void testToMap() {
        ZoneId zone = ZoneId.of("UTC");
        Instant instant = Instant.parse("2020-01-01T00:00:00Z");
        Calendar cal = calendarAt(instant, zone);
        Converter converter = converterWith(zone);

        Map<String, Object> map = CalendarConversions.toMap(cal, converter);
        assertEquals(1, map.size());
        // The key is defined in MapConversions.CALENDAR.
        String expectedKey = MapConversions.CALENDAR;
        assertTrue(map.containsKey(expectedKey));
        assertTrue(map.get(expectedKey) instanceof String);
        // The value should be the same as CalendarConversions.toString(...)
        assertEquals(CalendarConversions.toString(cal, converter), map.get(expectedKey));
    }

    // -----------------------------------------------------------------------
    //  Error scenario – non‑Calendar argument
    // -----------------------------------------------------------------------

    @Test(expected = ClassCastException.class)
    public void testToLong_WithInvalidSource() {
        Converter converter = converterWith(ZoneOffset.UTC);
        CalendarConversions.toLong("not a calendar", converter);
    }
}
