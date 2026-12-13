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

    /** Helper to create a Converter with a specific ZoneId/TimeZone */
    private static Converter createConverter(ZoneId zoneId) {
        // ConverterOptions is not shown, but it is expected to have a constructor
        // that allows us to set the time zone/zone id.  If such a constructor does not
        // exist we fall back to the default constructor and rely on the system defaults.
        ConverterOptions options;
        try {
            // try a constructor that accepts a ZoneId (most common in this library)
            options = new ConverterOptions(zoneId);
        } catch (Throwable ignored) {
            // fallback – use the no‑arg constructor (system defaults)
            options = new ConverterOptions();
        }
        return new Converter(options);
    }

    /** -------------------- toInstant -------------------- */
    @Test
    public void testToInstant_WithFractionalSeconds() {
        Converter converter = createConverter(ZoneId.of("UTC"));
        Double value = 1622557745.123456789; // known epoch second + fraction
        Instant expected = Instant.ofEpochSecond(1622557745L, 123_456_789L);
        Instant actual = DoubleConversions.toInstant(value, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToInstant_NegativeEpoch() {
        Converter converter = createConverter(ZoneId.of("UTC"));
        Double value = -10.75; // -10 seconds and 0.75 fractional part
        // -10 seconds => -10, fractional part => -0.75 * 1_000_000_000 = -750_000_000,
        // but Math.round will round to -750_000_000
        Instant expected = Instant.ofEpochSecond(-10L, -750_000_000L);
        Instant actual = DoubleConversions.toInstant(value, converter);
        assertEquals(expected, actual);
    }

    /** -------------------- toDate -------------------- */
    @Test
    public void testToDate_BasicConversion() {
        Converter converter = createConverter(ZoneId.of("UTC"));
        Double value = 1.5; // 1.5 seconds after epoch => 1500 ms
        Date expected = new Date(1500L);
        Date actual = DoubleConversions.toDate(value, converter);
        assertEquals(expected, actual);
    }

    /** -------------------- toSqlDate -------------------- */
    @Test
    public void testToSqlDate_BasicConversion() {
        Converter converter = createConverter(ZoneId.of("UTC"));
        Double value = 86400.0; // exactly one day => 86_400_000 ms
        java.sql.Date expected = new java.sql.Date(86_400_000L);
        java.sql.Date actual = (java.sql.Date) DoubleConversions.toSqlDate(value, converter);
        assertEquals(expected, actual);
    }

    /** -------------------- toCalendar -------------------- */
    @Test
    public void testToCalendar_UsesConverterTimeZone() {
        ZoneId zoneId = ZoneId.of("America/New_York");
        TimeZone tz = TimeZone.getTimeZone(zoneId);
        ConverterOptions options = new ConverterOptions();
        // Assuming ConverterOptions has a setter for TimeZone – use reflection when unavailable
        try {
            java.lang.reflect.Field f = ConverterOptions.class.getDeclaredField("timeZone");
            f.setAccessible(true);
            f.set(options, tz);
        } catch (Exception ignored) {
            // If the field does not exist, the default system time zone will be used;
            // the test will still verify the calendar epoch millis.
        }
        Converter converter = new Converter(options);

        Double seconds = 12345.678; // 12 345.678 seconds after epoch
        long expectedMillis = (long) (seconds * 1000L);
        Calendar cal = DoubleConversions.toCalendar(seconds, converter);
        assertEquals(tz, cal.getTimeZone());
        assertEquals(expectedMillis, cal.getTimeInMillis());
    }

    /** -------------------- toLocalTime -------------------- */
    @Test
    public void testToLocalTime_Midday() {
        Converter converter = createConverter(ZoneId.of("UTC"));
        Double seconds = 12 * 3600.0 + 34.567890123; // 12:00:34.567890123
        LocalTime expected = LocalTime.of(12, 0, 34, 567_890_123);
        LocalTime actual = DoubleConversions.toLocalTime(seconds, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTime_EdgeMaximum() {
        Converter converter = createConverter(ZoneId.of("UTC"));
        Double seconds = 86_399.999_999_999; // one nanosecond before midnight
        LocalTime expected = LocalTime.of(23, 59, 59, 999_999_999);
        LocalTime actual = DoubleConversions.toLocalTime(seconds, converter);
        assertEquals(expected, actual);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_OutOfRange_TooLarge() {
        Converter converter = createConverter(ZoneId.of("UTC"));
        Double seconds = 86_400.0; // exactly 24:00:00 – invalid
        DoubleConversions.toLocalTime(seconds, converter);
    }

    /** -------------------- toLocalDate -------------------- */
    @Test
    public void testToLocalDate_UTC() {
        Converter converter = createConverter(ZoneId.of("UTC"));
        // 2021‑06‑01T00:00:00Z => epoch seconds = 1622505600
        Double seconds = 1_622_505_600.0;
        LocalDate expected = LocalDate.of(2021, 6, 1);
        LocalDate actual = DoubleConversions.toLocalDate(seconds, converter);
        assertEquals(expected, actual);
    }

    /** -------------------- toLocalDateTime -------------------- */
    @Test
    public void testToLocalDateTime_WithZoneOffset() {
        // Use a zone with a non‑zero offset to ensure the conversion respects the zone.
        Converter converter = createConverter(ZoneId.of("Europe/Paris")); // UTC+2 (summer)
        // 2021‑12‑31 22:00:00 UTC => epoch seconds = 1640997600
        Double seconds = 1_640_997_600.0;
        // In Paris (UTC+1 at that date), the local date‑time should be 2021‑12‑31T23:00
        LocalDateTime expected = LocalDateTime.of(2021, 12, 31, 23, 0);
        LocalDateTime actual = DoubleConversions.toLocalDateTime(seconds, converter);
        assertEquals(expected, actual);
    }

    /** -------------------- toZonedDateTime -------------------- */
    @Test
    public void testToZonedDateTime_ZoneIdApplied() {
        ZoneId zoneId = ZoneId.of("Asia/Tokyo"); // UTC+9
        Converter converter = createConverter(zoneId);
        // 2022‑01‑01 00:00:00 UTC => epoch seconds = 1640995200
        Double seconds = 1_640_995_200.0;
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochSecond(1_640_995_200L), zoneId);
        ZonedDateTime actual = DoubleConversions.toZonedDateTime(seconds, converter);
        assertEquals(expected, actual);
    }

    /** -------------------- toOffsetDateTime -------------------- */
    @Test
    public void testToOffsetDateTime_OffsetMatchesZone() {
        ZoneId zoneId = ZoneId.of("America/Los_Angeles"); // UTC‑8 (standard)
        Converter converter = createConverter(zoneId);
        // 2022‑03‑13 10:00:00 UTC => epoch seconds = 1647156000
        Double seconds = 1_647_156_000.0;
        OffsetDateTime expected = Instant.ofEpochSecond(1_647_156_000L).atZone(zoneId).toOffsetDateTime();
        OffsetDateTime actual = DoubleConversions.toOffsetDateTime(seconds, converter);
        assertEquals(expected, actual);
    }

    /** -------------------- toTimestamp -------------------- */
    @Test
    public void testToTimestamp_MatchesInstant() {
        Converter converter = createConverter(ZoneId.of("UTC"));
        Double seconds = 1_600_000_000.123; // includes fractional part
        Instant instant = Instant.ofEpochSecond(1_600_000_000L, 123_000_000L);
        Timestamp expected = Timestamp.from(instant);
        Timestamp actual = DoubleConversions.toTimestamp(seconds, converter);
        assertEquals(expected, actual);
    }

    /** -------------------- toDuration -------------------- */
    @Test
    public void testToDuration_WithNanoseconds() {
        Converter converter = createConverter(ZoneId.of("UTC"));
        Double value = 12345.678901234; // 12345 seconds + 0.678901234 sec
        long expectedSeconds = 12_345L;
        long expectedNanos = 678_901_234L;
        Duration expected = Duration.ofSeconds(expectedSeconds, expectedNanos);
        Duration actual = DoubleConversions.toDuration(value, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDuration_NegativeValue() {
        Converter converter = createConverter(ZoneId.of("UTC"));
        Double value = -5.5; // -5 seconds and -0.5 sec => -5 seconds, -500_000_000 nanos
        long expectedSeconds = -5L;
        long expectedNanos = -500_000_000L;
        Duration expected = Duration.ofSeconds(expectedSeconds, expectedNanos);
        Duration actual = DoubleConversions.toDuration(value, converter);
        assertEquals(expected, actual);
    }
}
