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

    /** Helper to create a Converter using the system default time‑zone (UTC for deterministic tests). */
    private static Converter createUtcConverter() {
        // Build a ConverterOptions that uses UTC.  The real class may have setters;
        // if not, we fall back to the system default which is usually acceptable for the tests.
        ConverterOptions options = new ConverterOptions();
        try {
            // Try to set the time‑zone via reflection if no public API is available.
            java.lang.reflect.Field tzField = ConverterOptions.class.getDeclaredField("timeZone");
            tzField.setAccessible(true);
            tzField.set(options, TimeZone.getTimeZone("UTC"));
        } catch (Exception ignored) { /* ignore – default will be used */ }
        try {
            java.lang.reflect.Field zidField = ConverterOptions.class.getDeclaredField("zoneId");
            zidField.setAccessible(true);
            zidField.set(options, ZoneId.of("UTC"));
        } catch (Exception ignored) { /* ignore – default will be used */ }
        return new Converter(options);
    }

    @Test
    public void testToInstantWholeAndFractionalSeconds() {
        Converter converter = createUtcConverter();

        // 1 second + 0.000000001 sec => 1 ns
        Double d1 = 1.000000001;
        Instant i1 = DoubleConversions.toInstant(d1, converter);
        assertEquals(1L, i1.getEpochSecond());
        assertEquals(1L, i1.getNano());

        // Negative value with fractional part
        Double d2 = -1.5; // -1 sec and -0.5 sec fraction
        Instant i2 = DoubleConversions.toInstant(d2, converter);
        // (long)-1.5 == -1, fraction = -0.5, nanos = round(-0.5*1e9) = -500_000_000
        assertEquals(-1L, i2.getEpochSecond());
        assertEquals(-500_000_000L, i2.getNano());

        // Large value to ensure no overflow
        Double d3 = 1_600_000_000.123456789;
        Instant i3 = DoubleConversions.toInstant(d3, converter);
        assertEquals(1_600_000_000L, i3.getEpochSecond());
        assertEquals(123_456_789L, i3.getNano());
    }

    @Test
    public void testToDateAndSqlDate() {
        Converter converter = createUtcConverter();

        Double d = 1_600_000_000.75; // seconds with fraction
        Date date = DoubleConversions.toDate(d, converter);
        // Expected milliseconds = floor(seconds * 1000) = 1_600_000_000_750
        assertEquals(1_600_000_000_750L, date.getTime());

        java.sql.Date sqlDate = (java.sql.Date) DoubleConversions.toSqlDate(d, converter);
        assertEquals(1_600_000_000_750L, sqlDate.getTime());
    }

    @Test
    public void testToCalendar() {
        Converter converter = createUtcConverter();

        Double seconds = 1_600_000_000.123; // epoch seconds with fraction
        Calendar cal = DoubleConversions.toCalendar(seconds, converter);
        long expectedMillis = (long) (seconds * 1000);
        assertEquals(expectedMillis, cal.getTimeInMillis());
        // Verify that the calendar’s time‑zone is UTC (or at least matches the converter’s)
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test
    public void testToLocalTimeValidValues() {
        Converter converter = createUtcConverter();

        // Midnight
        Double dMidnight = 0.0;
        LocalTime ltMidnight = DoubleConversions.toLocalTime(dMidnight, converter);
        assertEquals(LocalTime.MIDNIGHT, ltMidnight);

        // 13:45:30.123456789
        double seconds = 13 * 3600 + 45 * 60 + 30.123456789;
        LocalTime lt = DoubleConversions.toLocalTime(seconds, converter);
        assertEquals(13, lt.getHour());
        assertEquals(45, lt.getMinute());
        assertEquals(30, lt.getSecond());
        assertEquals(123_456_789, lt.getNano());

        // Edge of day (just before 24h)
        double justBeforeMidnight = 86_399.999999999; // 23:59:59.999999999
        LocalTime ltEdge = DoubleConversions.toLocalTime(justBeforeMidnight, converter);
        assertEquals(23, ltEdge.getHour());
        assertEquals(59, ltEdge.getMinute());
        assertEquals(59, ltEdge.getSecond());
        assertEquals(999_999_999, ltEdge.getNano());
    }

    @Test
    public void testToLocalTimeOutOfRange() {
        Converter converter = createUtcConverter();

        Double tooLarge = 86_400.0; // exactly 24 hours – invalid for LocalTime
        try {
            DoubleConversions.toLocalTime(tooLarge, converter);
            fail("Expected IllegalArgumentException for value >= 86400");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be >= 0 && <= 86399.999999999"));
        }

        Double negative = -0.1;
        try {
            DoubleConversions.toLocalTime(negative, converter);
            fail("Expected IllegalArgumentException for negative value");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be >= 0 && <= 86399.999999999"));
        }
    }

    @Test
    public void testToZonedDateTimeAndRelatedConversions() {
        Converter converter = createUtcConverter();

        Double epochSeconds = 1_600_000_000.0; // 2020‑09‑13T12:26:40Z
        ZonedDateTime zdt = DoubleConversions.toZonedDateTime(epochSeconds, converter);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(Instant.ofEpochSecond(1_600_000_000L), zdt.toInstant());

        LocalDate ld = DoubleConversions.toLocalDate(epochSeconds, converter);
        assertEquals(LocalDate.ofInstant(Instant.ofEpochSecond(1_600_000_000L), ZoneId.of("UTC")), ld);

        LocalDateTime ldt = DoubleConversions.toLocalDateTime(epochSeconds, converter);
        assertEquals(LocalDateTime.ofInstant(Instant.ofEpochSecond(1_600_000_000L), ZoneId.of("UTC")), ldt);

        OffsetDateTime odt = DoubleConversions.toOffsetDateTime(epochSeconds, converter);
        assertEquals(zdt.toOffsetDateTime(), odt);
    }

    @Test
    public void testToTimestamp() {
        Converter converter = createUtcConverter();

        Double epochSeconds = 1_600_000_000.123; // includes fractional seconds
        Timestamp ts = DoubleConversions.toTimestamp(epochSeconds, converter);
        // Timestamp stores nanoseconds; compare with Instant derived timestamp
        Instant expected = DoubleConversions.toInstant(epochSeconds, converter);
        assertEquals(expected, ts.toInstant());
    }

    @Test
    public void testToDuration() {
        Converter converter = createUtcConverter();

        // Whole seconds only
        Double dWhole = 12345.0;
        Duration durWhole = DoubleConversions.toDuration(dWhole, converter);
        assertEquals(12345L, durWhole.getSeconds());
        assertEquals(0L, durWhole.getNano());

        // Fractional seconds
        Double dFrac = 12.345678901;
        Duration durFrac = DoubleConversions.toDuration(dFrac, converter);
        assertEquals(12L, durFrac.getSeconds());
        assertEquals(345_678_901L, durFrac.getNano());

        // Negative duration
        Double dNeg = -5.5;
        Duration durNeg = DoubleConversions.toDuration(dNeg, converter);
        // (long)-5.5 == -5, fraction = -0.5, nanos = -500_000_000
        assertEquals(-5L, durNeg.getSeconds());
        assertEquals(-500_000_000L, durNeg.getNano());
    }
}
