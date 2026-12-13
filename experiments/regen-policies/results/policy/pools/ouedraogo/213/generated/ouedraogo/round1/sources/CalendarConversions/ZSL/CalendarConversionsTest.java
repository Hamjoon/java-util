package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CalendarConversions;
import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class CalendarConversionsTest {

    /** Helper creates a Converter that works with UTC zone. */
    private static Converter createUtcConverter() {
        // Build a ConverterOptions that uses UTC for both ZoneId and TimeZone.
        // The real library provides setters – we use them here.
        ConverterOptions options = new ConverterOptions();
        options.setZoneId(ZoneId.of("UTC"));
        options.setTimeZone(TimeZone.getTimeZone("UTC"));
        return new Converter(options);
    }

    /** Helper creates a Calendar fixed at the supplied epoch milli in the supplied time‑zone. */
    private static Calendar calendarAt(long epochMilli, TimeZone tz) {
        Calendar cal = Calendar.getInstance(tz);
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    @Test
    public void testToLong() {
        long epoch = 1622505600123L; // 2021‑06‑01T00:00:00.123Z
        Calendar cal = calendarAt(epoch, TimeZone.getTimeZone("UTC"));
        Converter conv = createUtcConverter();

        Long result = CalendarConversions.toLong(cal, conv);
        assertEquals(Long.valueOf(epoch), result);
    }

    @Test
    public void testToAtomicLong() {
        long epoch = 1622505600456L;
        Calendar cal = calendarAt(epoch, TimeZone.getTimeZone("UTC"));
        Converter conv = createUtcConverter();

        AtomicLong result = CalendarConversions.toAtomicLong(cal, conv);
        assertEquals(epoch, result.get());
    }

    @Test
    public void testToDouble() {
        long epoch = 1_600_000_000_000L; // exact seconds = 1_600_000_000
        Calendar cal = calendarAt(epoch, TimeZone.getTimeZone("UTC"));
        Converter conv = createUtcConverter();

        double result = CalendarConversions.toDouble(cal, conv);
        assertEquals(1_600_000_000.0, result, 0.000_001);
    }

    @Test
    public void testToBigDecimal() {
        long epoch = 1_234_567_890_123L;
        Calendar cal = calendarAt(epoch, TimeZone.getTimeZone("UTC"));
        Converter conv = createUtcConverter();

        // The library divides by BigDecimalConversions.GRAND (1_000_000)
        BigDecimal expected = new BigDecimal(epoch).divide(BigDecimalConversions.GRAND);
        BigDecimal actual = CalendarConversions.toBigDecimal(cal, conv);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToBigInteger() {
        long epoch = 1_111_222_333L;
        Calendar cal = calendarAt(epoch, TimeZone.getTimeZone("UTC"));
        Converter conv = createUtcConverter();

        BigInteger expected = BigInteger.valueOf(epoch * 1_000_000L);
        BigInteger actual = CalendarConversions.toBigInteger(cal, conv);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDate() {
        long epoch = 1_600_123_456_789L;
        Calendar cal = calendarAt(epoch, TimeZone.getTimeZone("UTC"));
        Converter conv = createUtcConverter();

        Date date = CalendarConversions.toDate(cal, conv);
        assertEquals(new Date(epoch), date);
    }

    @Test
    public void testToSqlDate() {
        // 2022‑01‑15T12:34:56Z -> local date 2022‑01‑15 (UTC)
        long epoch = Instant.parse("2022-01-15T12:34:56Z").toEpochMilli();
        Calendar cal = calendarAt(epoch, TimeZone.getTimeZone("UTC"));
        Converter conv = createUtcConverter();

        java.sql.Date sqlDate = CalendarConversions.toSqlDate(cal, conv);
        assertEquals(java.sql.Date.valueOf("2022-01-15"), sqlDate);
    }

    @Test
    public void testToTimestamp() {
        long epoch = 1_600_999_999_999L;
        Calendar cal = calendarAt(epoch, TimeZone.getTimeZone("UTC"));
        Converter conv = createUtcConverter();

        Timestamp ts = CalendarConversions.toTimestamp(cal, conv);
        assertEquals(epoch, ts.getTime());
    }

    @Test
    public void testToInstant() {
        long epoch = 1_500_000_000_000L;
        Calendar cal = calendarAt(epoch, TimeZone.getTimeZone("UTC"));
        Converter conv = createUtcConverter();

        Instant instant = CalendarConversions.toInstant(cal, conv);
        assertEquals(Instant.ofEpochMilli(epoch), instant);
    }

    @Test
    public void testToZonedDateTime() {
        long epoch = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
        TimeZone tz = TimeZone.getTimeZone("America/New_York");
        Calendar cal = calendarAt(epoch, tz);
        Converter conv = createUtcConverter();

        ZonedDateTime zdt = CalendarConversions.toZonedDateTime(cal, conv);
        assertEquals(ZoneId.of("America/New_York"), zdt.getZone());
        assertEquals(Instant.ofEpochMilli(epoch), zdt.toInstant());
    }

    @Test
    public void testToLocalDateTime() {
        long epoch = 1_600_000_000_000L;
        TimeZone tz = TimeZone.getTimeZone("Europe/Paris");
        Calendar cal = calendarAt(epoch, tz);
        Converter conv = createUtcConverter();

        LocalDateTime ldt = CalendarConversions.toLocalDateTime(cal, conv);
        ZonedDateTime expectedZdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epoch), tz.toZoneId());
        assertEquals(expectedZdt.toLocalDateTime(), ldt);
    }

    @Test
    public void testToOffsetDateTime() {
        long epoch = 1_600_000_000_000L;
        TimeZone tz = TimeZone.getTimeZone("Asia/Kolkata"); // +05:30
        Calendar cal = calendarAt(epoch, tz);
        Converter conv = createUtcConverter();

        OffsetDateTime odt = CalendarConversions.toOffsetDateTime(cal, conv);
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(tz.getOffset(epoch) / 1000);
        assertEquals(expectedOffset, odt.getOffset());
        assertEquals(Instant.ofEpochMilli(epoch), odt.toInstant());
    }

    @Test
    public void testToLocalDate() {
        long epoch = 1_600_000_000_000L;
        TimeZone tz = TimeZone.getTimeZone("Australia/Sydney");
        Calendar cal = calendarAt(epoch, tz);
        Converter conv = createUtcConverter();

        LocalDate ld = CalendarConversions.toLocalDate(cal, conv);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epoch), tz.toZoneId());
        assertEquals(zdt.toLocalDate(), ld);
    }

    @Test
    public void testToLocalTime() {
        long epoch = 1_600_000_001_234L; // some milliseconds into the second
        TimeZone tz = TimeZone.getTimeZone("Europe/London");
        Calendar cal = calendarAt(epoch, tz);
        Converter conv = createUtcConverter();

        LocalTime lt = CalendarConversions.toLocalTime(cal, conv);
        ZonedDateTime zdt = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epoch), tz.toZoneId());
        assertEquals(zdt.toLocalTime(), lt);
    }

    @Test
    public void testCloneIndependence() {
        Calendar original = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        original.setTimeInMillis(1_600_000_000_000L);
        Converter conv = createUtcConverter();

        Calendar cloned = CalendarConversions.clone(original, conv);
        // Change original
        original.setTimeInMillis(2_000_000_000_000L);
        // Verify cloned remains unchanged
        assertEquals(1_600_000_000_000L, cloned.getTimeInMillis());
    }

    @Test
    public void testCreate() {
        long epoch = 1_234_567_890_123L;
        Converter conv = createUtcConverter();

        Calendar created = CalendarConversions.create(epoch, conv);
        assertEquals(TimeZone.getTimeZone("UTC"), created.getTimeZone());
        assertEquals(epoch, created.getTimeInMillis());
    }

    @Test
    public void testToYear() {
        long epoch = Instant.parse("2023-04-15T00:00:00Z").toEpochMilli();
        Calendar cal = calendarAt(epoch, TimeZone.getTimeZone("UTC"));
        Converter conv = createUtcConverter();

        Year year = CalendarConversions.toYear(cal, conv);
        assertEquals(Year.of(2023), year);
    }

    @Test
    public void testToYearMonth() {
        long epoch = Instant.parse("2021-12-31T23:59:59Z").toEpochMilli();
        Calendar cal = calendarAt(epoch, TimeZone.getTimeZone("UTC"));
        Converter conv = createUtcConverter();

        YearMonth ym = CalendarConversions.toYearMonth(cal, conv);
        assertEquals(YearMonth.of(2021, 12), ym);
    }

    @Test
    public void testToMonthDay() {
        long epoch = Instant.parse("1999-02-28T12:00:00Z").toEpochMilli();
        Calendar cal = calendarAt(epoch, TimeZone.getTimeZone("UTC"));
        Converter conv = createUtcConverter();

        MonthDay md = CalendarConversions.toMonthDay(cal, conv);
        assertEquals(MonthDay.of(2, 28), md);
    }

    @Test
    public void testToStringWithOffsetZone() {
        // Use a zone that is a pure offset (e.g., UTC) – the formatter should omit the [] part.
        long epoch = Instant.parse("2022-03-01T10:15:30Z").toEpochMilli();
        Calendar cal = calendarAt(epoch, TimeZone.getTimeZone("UTC"));
        Converter conv = createUtcConverter();

        String iso = CalendarConversions.toString(cal, conv);
        // Expected pattern: 2022-03-01T10:15:30[.fraction]Z
        assertThat(iso, matchesPattern("^2022-03-01T10:15:30(\\.\\d{1,9})?Z$"));
    }

    @Test
    public void testToStringWithRegionZone() {
        // Use a region based zone – formatter should include the zone id in [].
        long epoch = Instant.parse("2022-07-04T14:00:00Z").toEpochMilli();
        TimeZone tz = TimeZone.getTimeZone("America/Los_Angeles");
        Calendar cal = calendarAt(epoch, tz);
        Converter conv = createUtcConverter();

        String iso = CalendarConversions.toString(cal, conv);
        // Expected pattern includes offset and zone id inside brackets.
        assertThat(iso, matchesPattern("^2022-07-04T07:00:00(\\.\\d{1,9})?\\-07:00\\[America/Los_Angeles\\]$"));
    }

    @Test
    public void testToMapContainsCalendarString() {
        long epoch = 1_600_000_000_000L;
        Calendar cal = calendarAt(epoch, TimeZone.getTimeZone("UTC"));
        Converter conv = createUtcConverter();

        Map<String, Object> map = CalendarConversions.toMap(cal, conv);
        assertTrue(map.containsKey(MapConversions.CALENDAR));
        Object value = map.get(MapConversions.CALENDAR);
        assertTrue(value instanceof String);
        // Verify that the string is the same as toString()
        assertEquals(CalendarConversions.toString(cal, conv), value);
    }
}
