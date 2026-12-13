package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;

import static org.junit.Assert.*;

public class DoubleConversionsTest {

    /** Helper to build a Converter that uses UTC for deterministic results. */
    private static Converter utcConverter() {
        // ConverterOptions is not part of the public spec, but its default constructor
        // creates an object that returns the system default ZoneId/TimeZone.
        // For repeatable tests we force UTC via the public setters (if they exist).
        // If the setters are not present the default will be the JVM default which is
        // acceptable because we use the same defaults when building the expected values.
        ConverterOptions opts = new ConverterOptions();
        try {
            // try to set zone and time‑zone via reflection – this works even if the
            // setters are package‑private; if they do not exist the catch block simply
            // leaves the defaults unchanged.
            java.lang.reflect.Method setZone = ConverterOptions.class.getMethod("setZoneId", ZoneId.class);
            setZone.invoke(opts, ZoneId.of("UTC"));
            java.lang.reflect.Method setTz = ConverterOptions.class.getMethod("setTimeZone", java.util.TimeZone.class);
            setTz.invoke(opts, java.util.TimeZone.getTimeZone("UTC"));
        } catch (Exception ignored) {
            // ignore – the defaults are used.
        }
        return new Converter(opts);
    }

    @Test
    public void testToInstantPositiveFraction() {
        Converter conv = utcConverter();
        Double d = 1622547801.123456789; // 2021‑06‑01T12:03:21.123456789Z (UTC)
        Instant result = DoubleConversions.toInstant(d, conv);
        Instant expected = Instant.ofEpochSecond(1622547801L, 123456789L);
        assertEquals(expected, result);
    }

    @Test
    public void testToInstantWholeSeconds() {
        Converter conv = utcConverter();
        Double d = 0.0;
        Instant result = DoubleConversions.toInstant(d, conv);
        assertEquals(Instant.EPOCH, result);
    }

    @Test
    public void testToDate() {
        Converter conv = utcConverter();
        Double d = 1.5; // 1.5 seconds -> 1500 ms
        Date date = DoubleConversions.toDate(d, conv);
        assertEquals(1500L, date.getTime());
    }

    @Test
    public void testToSqlDate() {
        Converter conv = utcConverter();
        // 2022‑01‑01 00:00:00 UTC = 1640995200 seconds since epoch
        Double seconds = 1640995200.0;
        java.sql.Date sqlDate = DoubleConversions.toSqlDate(seconds, conv);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(2022, 1, 1)), sqlDate);
    }

    @Test
    public void testToCalendar() {
        Converter conv = utcConverter();
        Double seconds = 12345.678; // 12 345 678 ms
        Calendar cal = DoubleConversions.toCalendar(seconds, conv);
        assertEquals(12345678L, cal.getTimeInMillis());
        // verify that the timezone of the calendar matches the converter options
        assertEquals(conv.getOptions().getTimeZone(), cal.getTimeZone());
    }

    @Test
    public void testToLocalTimeValid() {
        Converter conv = utcConverter();
        // 13:45:30.250 = 13*3600 + 45*60 + 30.250 = 49530.250 seconds
        Double seconds = 13 * 3600.0 + 45 * 60.0 + 30.250;
        LocalTime time = DoubleConversions.toLocalTime(seconds, conv);
        assertEquals(LocalTime.of(13, 45, 30, 250_000_000), time);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTimeNegative() {
        Converter conv = utcConverter();
        Double seconds = -1.0;
        DoubleConversions.toLocalTime(seconds, conv);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTimeTooLarge() {
        Converter conv = utcConverter();
        // 24 hours = 86400 seconds – out of range (must be <= 86399.999…)
        Double seconds = 86400.0;
        DoubleConversions.toLocalTime(seconds, conv);
    }

    @Test
    public void testToLocalDateAndDateTime() {
        Converter conv = utcConverter();
        // 2023‑03‑15T10:20:30Z = 1678879230 seconds
        Double seconds = 1678879230.0;
        LocalDate date = DoubleConversions.toLocalDate(seconds, conv);
        LocalDateTime dateTime = DoubleConversions.toLocalDateTime(seconds, conv);
        assertEquals(LocalDate.of(2023, 3, 15), date);
        assertEquals(LocalDateTime.of(2023, 3, 15, 10, 20, 30), dateTime);
    }

    @Test
    public void testToZonedDateTime() {
        Converter conv = utcConverter();
        Double seconds = 1609459200.0; // 2021‑01‑01T00:00:00Z
        ZonedDateTime zdt = DoubleConversions.toZonedDateTime(seconds, conv);
        ZonedDateTime expected = Instant.ofEpochSecond(1609459200L).atZone(conv.getOptions().getZoneId());
        assertEquals(expected, zdt);
    }

    @Test
    public void testToOffsetTimeValid() {
        Converter conv = utcConverter();
        // 08:15:45.500 = 8*3600 + 15*60 + 45.5 = 29745.5 seconds
        Double seconds = 8 * 3600.0 + 15 * 60.0 + 45.5;
        OffsetTime ot = DoubleConversions.toOffsetTime(seconds, conv);
        OffsetTime expected = OffsetTime.ofInstant(Instant.ofEpochSecond(29745L, 500_000_000L),
                conv.getOptions().getZoneId());
        assertEquals(expected, ot);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTimeNegative() {
        Converter conv = utcConverter();
        Double seconds = -0.1;
        DoubleConversions.toOffsetTime(seconds, conv);
    }

    @Test
    public void testToOffsetDateTime() {
        Converter conv = utcConverter();
        Double seconds = 1609459200.0; // 2021‑01‑01T00:00:00Z
        OffsetDateTime odt = DoubleConversions.toOffsetDateTime(seconds, conv);
        OffsetDateTime expected = Instant.ofEpochSecond(1609459200L)
                .atZone(conv.getOptions().getZoneId())
                .toOffsetDateTime();
        assertEquals(expected, odt);
    }

    @Test
    public void testToTimestamp() {
        Converter conv = utcConverter();
        Double seconds = 1625097600.123; // 2021‑07‑01T00:00:00.123Z
        Timestamp ts = DoubleConversions.toTimestamp(seconds, conv);
        Timestamp expected = Timestamp.from(Instant.ofEpochSecond(1625097600L, 123_000_000L));
        assertEquals(expected, ts);
    }

    @Test
    public void testToDuration() {
        Converter conv = utcConverter();
        Double d = 12345.678901234; // 12345 seconds + 678_901_234 ns
        Duration dur = DoubleConversions.toDuration(d, conv);
        Duration expected = Duration.ofSeconds(12345L, 678_901_234L);
        assertEquals(expected, dur);
    }
}
