package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class DoubleConversionsTest {

    /** Helper to build a Converter that uses UTC for all time‑zone related conversions. */
    private static Converter utcConverter() {
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions class in the library provides setters for time‑zone and zone‑id.
        // If the actual API differs, adjust accordingly.
        options.setTimeZone(TimeZone.getTimeZone("UTC"));
        options.setZoneId(ZoneId.of("UTC"));
        return new Converter(options);
    }

    /** Helper to build a Converter that uses a custom time‑zone (e.g., America/New_York). */
    private static Converter zoneConverter(String zoneId) {
        ConverterOptions options = new ConverterOptions();
        options.setTimeZone(TimeZone.getTimeZone(zoneId));
        options.setZoneId(ZoneId.of(zoneId));
        return new Converter(options);
    }

    /* ---------- toInstant ---------- */

    @Test
    public void toInstantWholeAndFractionalSeconds() {
        Converter c = utcConverter();
        Double d = 1.5; // 1 second + 0.5 sec
        Instant instant = DoubleConversions.toInstant(d, c);
        assertEquals(1L, instant.getEpochSecond());
        assertEquals(500_000_000L, instant.getNano());
    }

    @Test
    public void toInstantRoundingEdgeCases() {
        Converter c = utcConverter();

        // 0.0000000004 seconds -> less than half a nanosecond, rounds to 0
        Double d1 = 0.0000000004;
        Instant i1 = DoubleConversions.toInstant(d1, c);
        assertEquals(0L, i1.getEpochSecond());
        assertEquals(0L, i1.getNano());

        // 0.0000000006 seconds -> rounds to 1 nanosecond
        Double d2 = 0.0000000006;
        Instant i2 = DoubleConversions.toInstant(d2, c);
        assertEquals(0L, i2.getEpochSecond());
        assertEquals(1L, i2.getNano());

        // Large value with fraction
        Double d3 = 123456789.123456789;
        Instant i3 = DoubleConversions.toInstant(d3, c);
        assertEquals(123456789L, i3.getEpochSecond());
        // 0.123456789 * 1_000_000_000 = 123,456,789 ns (rounded)
        assertEquals(123_456_789L, i3.getNano());
    }

    /* ---------- toDate ---------- */

    @Test
    public void toDateFromDoubleSeconds() {
        Converter c = utcConverter();
        Double d = 2.0; // 2 seconds => 2000 ms
        Date date = DoubleConversions.toDate(d, c);
        assertEquals(2000L, date.getTime());
    }

    @Test
    public void toDateFractionalSecondsTruncate() {
        Converter c = utcConverter();
        Double d = 2.999; // 2.999 seconds => 2999 ms (fraction truncated by cast)
        Date date = DoubleConversions.toDate(d, c);
        assertEquals(2999L, date.getTime());
    }

    /* ---------- toSqlDate ---------- */

    @Test
    public void toSqlDateSameEpochMillis() {
        Converter c = utcConverter();
        Double d = 1.0; // 1 second => 1000 ms
        java.sql.Date sqlDate = (java.sql.Date) DoubleConversions.toSqlDate(d, c);
        assertEquals(1000L, sqlDate.getTime());
    }

    /* ---------- toCalendar ---------- */

    @Test
    public void toCalendarUtc() {
        Converter c = utcConverter();
        Double d = 0.0; // epoch start
        Calendar cal = DoubleConversions.toCalendar(d, c);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(0L, cal.getTimeInMillis());
    }

    @Test
    public void toCalendarWithDifferentZone() {
        Converter c = zoneConverter("America/New_York");
        // 0 seconds = 1970‑01‑01T00:00:00Z, which is 1969‑12‑31 19:00:00 in New York (standard time)
        Calendar cal = DoubleConversions.toCalendar(0.0, c);
        assertEquals(TimeZone.getTimeZone("America/New_York"), cal.getTimeZone());
        // Calendar stores epoch millis, which is still 0 irrespective of zone
        assertEquals(0L, cal.getTimeInMillis());
    }

    /* ---------- toLocalTime ---------- */

    @Test
    public void toLocalTimeMidnight() {
        Converter c = utcConverter();
        Double d = 0.0;
        LocalTime lt = DoubleConversions.toLocalTime(d, c);
        assertEquals(LocalTime.MIDNIGHT, lt);
    }

    @Test
    public void toLocalTimeTypicalValue() {
        Converter c = utcConverter();
        // 12:34:56.789 = 12*3600 + 34*60 + 56.789 = 45296.789 seconds
        Double d = 45296.789;
        LocalTime lt = DoubleConversions.toLocalTime(d, c);
        assertEquals(LocalTime.of(12, 34, 56, 789_000_000), lt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void toLocalTimeNegativeThrows() {
        Converter c = utcConverter();
        Double d = -1.0;
        DoubleConversions.toLocalTime(d, c);
    }

    @Test(expected = IllegalArgumentException.class)
    public void toLocalTimeBeyondOneDayThrows() {
        Converter c = utcConverter();
        Double d = 86_400.0; // exactly 24h, out of range (max 86399.999... )
        DoubleConversions.toLocalTime(d, c);
    }

    /* ---------- toLocalDate / toLocalDateTime / toZonedDateTime / toOffsetDateTime ---------- */

    @Test
    public void toZonedDateTimeAndDerivedTypes() {
        Converter c = utcConverter();
        // 2021‑03‑14 15:09:26 UTC => epoch seconds 1615738166
        Double d = 1615738166.0;
        ZonedDateTime zdt = DoubleConversions.toZonedDateTime(d, c);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(2021, zdt.getYear());
        assertEquals(Month.MARCH, zdt.getMonth());
        assertEquals(14, zdt.getDayOfMonth());
        assertEquals(15, zdt.getHour());
        assertEquals(9, zdt.getMinute());
        assertEquals(26, zdt.getSecond());

        LocalDate ld = DoubleConversions.toLocalDate(d, c);
        assertEquals(LocalDate.of(2021, 3, 14), ld);

        LocalDateTime ldt = DoubleConversions.toLocalDateTime(d, c);
        assertEquals(LocalDateTime.of(2021, 3, 14, 15, 9, 26), ldt);

        OffsetDateTime odt = DoubleConversions.toOffsetDateTime(d, c);
        assertEquals(zdt.toOffsetDateTime(), odt);
    }

    @Test
    public void toZonedDateTimeWithNonUtcZone() {
        Converter c = zoneConverter("Asia/Tokyo"); // UTC+9
        // Epoch second 0 = 1970‑01‑01T00:00:00Z => 1970‑01‑01T09:00:00+09:00 in Tokyo
        Double d = 0.0;
        ZonedDateTime zdt = DoubleConversions.toZonedDateTime(d, c);
        assertEquals(ZoneId.of("Asia/Tokyo"), zdt.getZone());
        assertEquals(LocalDateTime.of(1970, 1, 1, 9, 0, 0), zdt.toLocalDateTime());
    }

    /* ---------- toTimestamp ---------- */

    @Test
    public void toTimestampMatchesInstant() {
        Converter c = utcConverter();
        Double d = 12345.678;
        Timestamp ts = DoubleConversions.toTimestamp(d, c);
        Instant expected = DoubleConversions.toInstant(d, c);
        assertEquals(Timestamp.from(expected), ts);
    }

    /* ---------- toDuration ---------- */

    @Test
    public void toDurationWholeAndFractional() {
        Converter c = utcConverter();
        Double d = 5.000000001; // 5 seconds + 1 nanosecond
        Duration dur = DoubleConversions.toDuration(d, c);
        assertEquals(5L, dur.getSeconds());
        assertEquals(1L, dur.getNano());
    }

    @Test
    public void toDurationRoundingDownFraction() {
        Converter c = utcConverter();
        Double d = 2.999999999; // just under 3 seconds
        Duration dur = DoubleConversions.toDuration(d, c);
        assertEquals(2L, dur.getSeconds());
        // (0.999999999 * 1_000_000_000) = 999_999_999 ns (truncated by cast)
        assertEquals(999_999_999L, dur.getNano());
    }

    @Test
    public void toDurationNegativeValue() {
        Converter c = utcConverter();
        Double d = -3.5;
        Duration dur = DoubleConversions.toDuration(d, c);
        // Duration.ofSeconds handles negative seconds and nanoAdjustment correctly.
        assertEquals(-3L, dur.getSeconds());
        assertEquals(-500_000_000L, dur.getNano());
    }
}
