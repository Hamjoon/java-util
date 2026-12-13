package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.sql.Timestamp;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DoubleConversions}.
 *
 * The tests cover:
 * <ul>
 *   <li>basic happy‑path conversions for every static method</li>
 *   <li>edge‑case handling (negative values, values exceeding a day, rounding of nanoseconds)</li>
 *   <li>exception scenarios where the conversion logic is expected to throw {@link IllegalArgumentException}</li>
 * </ul>
 *
 * The test class lives in the same package as {@code DoubleConversions} so it can
 * invoke the package‑private static methods directly.
 */
public class DoubleConversionsTest
{
    /** A reusable {@link Converter} with default options (system default ZoneId/TimeZone). */
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    /* --------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToInstant_Basic()
    {
        // 1625097600.123456789 seconds = 2021‑07‑01T00:00:00.123456789Z
        Double d = 1625097600.123456789;
        Instant instant = DoubleConversions.toInstant(d, CONVERTER);
        assertEquals(1625097600L, instant.getEpochSecond());
        // the nanosecond part is rounded by Math.round()
        assertEquals(123_456_789, instant.getNano());
    }

    @Test
    public void testToDate_Basic()
    {
        // 1.5 seconds since epoch => 1500 ms => Date representing 1970‑01‑01T00:00:01.500Z
        Double d = 1.5;
        Date date = DoubleConversions.toDate(d, CONVERTER);
        assertEquals(1500L, date.getTime());
    }

    @Test
    public void testToSqlDate_Basic()
    {
        // 0 seconds => 1970‑01‑01 (UTC) -> LocalDate depends on zone, we use system default
        Double d = 0.0;
        java.sql.Date sqlDate = DoubleConversions.toSqlDate(d, CONVERTER);
        // The expected LocalDate is the epoch day in the converter's zone
        LocalDate expected = Instant.ofEpochSecond(0L)
                .atZone(CONVERTER.getOptions().getZoneId())
                .toLocalDate();
        assertEquals(java.sql.Date.valueOf(expected), sqlDate);
    }

    @Test
    public void testToCalendar_Basic()
    {
        // 2.75 seconds => 2750 ms
        Double d = 2.75;
        Calendar cal = DoubleConversions.toCalendar(d, CONVERTER);
        assertEquals(2750L, cal.getTimeInMillis());
        // Verify the calendar uses the converter's time zone
        assertEquals(CONVERTER.getOptions().getTimeZone(), cal.getTimeZone());
    }

    @Test
    public void testToLocalTime_Basic()
    {
        // 3661.5 seconds = 01:01:01.500
        Double d = 3661.5;
        LocalTime lt = DoubleConversions.toLocalTime(d, CONVERTER);
        assertEquals(LocalTime.of(1, 1, 1, 500_000_000), lt);
    }

    @Test
    public void testToLocalDate_Basic()
    {
        // 0 seconds => epoch day
        Double d = 0.0;
        LocalDate ld = DoubleConversions.toLocalDate(d, CONVERTER);
        LocalDate expected = Instant.ofEpochSecond(0L)
                .atZone(CONVERTER.getOptions().getZoneId())
                .toLocalDate();
        assertEquals(expected, ld);
    }

    @Test
    public void testToLocalDateTime_Basic()
    {
        // 1609459200.0 seconds = 2021‑01‑01T00:00:00Z
        Double d = 1609459200.0;
        LocalDateTime ldt = DoubleConversions.toLocalDateTime(d, CONVERTER);
        LocalDateTime expected = Instant.ofEpochSecond(1609459200L)
                .atZone(CONVERTER.getOptions().getZoneId())
                .toLocalDateTime();
        assertEquals(expected, ldt);
    }

    @Test
    public void testToZonedDateTime_Basic()
    {
        Double d = 1609459200.0;
        ZonedDateTime zdt = DoubleConversions.toZonedDateTime(d, CONVERTER);
        ZonedDateTime expected = Instant.ofEpochSecond(1609459200L)
                .atZone(CONVERTER.getOptions().getZoneId());
        assertEquals(expected, zdt);
    }

    @Test
    public void testToOffsetTime_Basic()
    {
        // 12:34:56.789 => 45296.789 seconds
        Double d = 12 * 3600 + 34 * 60 + 56.789;
        OffsetTime ot = DoubleConversions.toOffsetTime(d, CONVERTER);
        // Build the expected OffsetTime using the same zone offset
        ZoneId zone = CONVERTER.getOptions().getZoneId();
        OffsetTime expected = OffsetTime.ofInstant(Instant.ofEpochSecond(45296L, 789_000_000L), zone);
        assertEquals(expected, ot);
    }

    @Test
    public void testToOffsetDateTime_Basic()
    {
        Double d = 1609459200.0;
        OffsetDateTime odt = DoubleConversions.toOffsetDateTime(d, CONVERTER);
        OffsetDateTime expected = Instant.ofEpochSecond(1609459200L)
                .atZone(CONVERTER.getOptions().getZoneId())
                .toOffsetDateTime();
        assertEquals(expected, odt);
    }

    @Test
    public void testToTimestamp_Basic()
    {
        Double d = 1609459200.123; // 2021‑01‑01T00:00:00.123Z
        Timestamp ts = DoubleConversions.toTimestamp(d, CONVERTER);
        Timestamp expected = Timestamp.from(Instant.ofEpochSecond(1609459200L, 123_000_000L));
        assertEquals(expected, ts);
    }

    @Test
    public void testToDuration_Basic()
    {
        Double d = 12345.678901234; // 12345 seconds + 678_901_234 nanoseconds
        Duration dur = DoubleConversions.toDuration(d, CONVERTER);
        Duration expected = Duration.ofSeconds(12345L, 678_901_234L);
        assertEquals(expected, dur);
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case & exception tests                                          */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_NegativeSeconds()
    {
        Double d = -1.0;
        DoubleConversions.toLocalTime(d, CONVERTER);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_ExceedsOneDay()
    {
        // 24 hours + 1 second => 86401 seconds, which is out of range
        Double d = 86401.0;
        DoubleConversions.toLocalTime(d, CONVERTER);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_NegativeSeconds()
    {
        Double d = -0.5;
        DoubleConversions.toOffsetTime(d, CONVERTER);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_ExceedsOneDay()
    {
        Double d = 86400.0; // exactly 24h, but OffsetTime.ofInstant works; however the method mirrors LocalTime validation
        // The implementation uses the same error message, so we expect an exception for > 86399.999...
        DoubleConversions.toOffsetTime(d + 0.001, CONVERTER);
    }

    @Test
    public void testToInstant_RoundingEdge()
    {
        // Value whose fractional part leads to .5 nanoseconds after multiplication,
        // forcing Math.round to round up.
        Double d = 10.0000000005; // fractional part = 5e-10 * 1_000_000_000 = 0.5
        Instant instant = DoubleConversions.toInstant(d, CONVERTER);
        // Expected nanos = 1 (rounded up)
        assertEquals(1, instant.getNano());
    }

    @Test
    public void testToDuration_Negative()
    {
        Double d = -5.75; // -5 seconds and -750_000_000 nanos
        Duration dur = DoubleConversions.toDuration(d, CONVERTER);
        Duration expected = Duration.ofSeconds(-5L, -750_000_000L);
        assertEquals(expected, dur);
    }

    @Test
    public void testToCalendar_TimeZoneEffect()
    {
        // Use a converter with a non‑default time zone to verify the calendar respects it.
        ConverterOptions opts = new ConverterOptions();
        opts.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        opts.setZoneId(ZoneId.of("UTC"));
        Converter utcConverter = new Converter(opts);

        Double d = 0.0; // epoch
        Calendar cal = DoubleConversions.toCalendar(d, utcConverter);
        assertEquals(java.util.TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(0L, cal.getTimeInMillis());
    }

    @Test
    public void testToSqlDate_TimeZoneShift()
    {
        // Create a converter set to a zone that is ahead of UTC by 2 hours.
        ConverterOptions opts = new ConverterOptions();
        opts.setZoneId(ZoneId.of("Etc/GMT-2")); // UTC+2
        Converter converter = new Converter(opts);

        // 0 seconds since epoch => 1970‑01‑01T02:00:00+02:00 => local date still 1970‑01‑01
        java.sql.Date sqlDate = DoubleConversions.toSqlDate(0.0, converter);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(1970, 1, 1)), sqlDate);
    }

    /* --------------------------------------------------------------------- */
    /*  Helper methods (none needed – all tests are self‑contained)           */
    /* --------------------------------------------------------------------- */
}
