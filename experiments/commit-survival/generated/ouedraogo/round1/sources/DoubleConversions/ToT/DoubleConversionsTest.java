package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.sql.Timestamp;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class DoubleConversionsTest {

    /** Helper to create a Converter with a known time zone (UTC) */
    private Converter newUtcConverter() {
        // Assuming ConverterOptions has a default constructor and setters for time zone / zone id.
        // If not, the real library provides a way to set them; here we use the defaults (UTC).
        ConverterOptions options = new ConverterOptions();
        // Force UTC to make tests deterministic
        options.setTimeZone(TimeZone.getTimeZone("UTC"));
        options.setZoneId(ZoneId.of("UTC"));
        return new Converter(options);
    }

    @Test
    public void testToInstant_TypicalValue() {
        Converter converter = newUtcConverter();
        Double input = 1622548800.123456789; // 2021‑06‑01T12:00:00.123456789Z
        Instant result = DoubleConversions.toInstant(input, converter);

        assertEquals(1622548800L, result.getEpochSecond());
        assertEquals(123456789L, result.getNano());
    }

    @Test
    public void testToInstant_NegativeFractional() {
        Converter converter = newUtcConverter();
        Double input = -1.5; // -1.5 seconds relative to epoch
        Instant result = DoubleConversions.toInstant(input, converter);

        // Expected: seconds = -1, nanos = round((-0.5)*1e9) = -500_000_000
        // Instant normalises: -2 seconds + 500_000_000 nanos
        assertEquals(-2L, result.getEpochSecond());
        assertEquals(500_000_000L, result.getNano());
    }

    @Test
    public void testToDate_TypicalValue() {
        Converter converter = newUtcConverter();
        Double input = 1_600_000_000.5; // 1,600,000,000.5 seconds -> 1,600,000,000,500 ms
        Date date = DoubleConversions.toDate(input, converter);
        assertEquals(1_600_000_000_500L, date.getTime());
    }

    @Test
    public void testToSqlDate_TypicalValue() {
        Converter converter = newUtcConverter();
        Double input = 1_600_000_001.0; // exact seconds
        java.sql.Date sqlDate = (java.sql.Date) DoubleConversions.toSqlDate(input, converter);
        assertEquals(1_600_000_001_000L, sqlDate.getTime());
    }

    @Test
    public void testToCalendar_TypicalValue() {
        Converter converter = newUtcConverter();
        Double seconds = 1_600_000_001.25; // 1,600,000,001.25 seconds -> 1,600,000,001,250 ms
        Calendar cal = DoubleConversions.toCalendar(seconds, converter);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(1_600_000_001_250L, cal.getTimeInMillis());
        // Verify fields correspond to the instant
        assertEquals(2020, cal.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, cal.get(Calendar.MONTH)); // month is zero‑based
        assertEquals(19, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(3, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(33, cal.get(Calendar.MINUTE));
        assertEquals(21, cal.get(Calendar.SECOND));
        assertEquals(250, cal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testToLocalTime_TypicalValue() {
        Converter converter = newUtcConverter();
        Double seconds = 45296.123456789; // 12:34:56.123456789
        LocalTime time = DoubleConversions.toLocalTime(seconds, converter);
        assertEquals(LocalTime.of(12, 34, 56, 123_456_789), time);
    }

    @Test
    public void testToLocalTime_EdgeZero() {
        Converter converter = newUtcConverter();
        Double seconds = 0.0;
        LocalTime time = DoubleConversions.toLocalTime(seconds, converter);
        assertEquals(LocalTime.MIDNIGHT, time);
    }

    @Test
    public void testToLocalTime_EdgeMax() {
        Converter converter = newUtcConverter();
        Double seconds = 86_399.999_999_999; // just under 24 hours
        LocalTime time = DoubleConversions.toLocalTime(seconds, converter);
        // Should be 23:59:59.999999999
        assertEquals(LocalTime.of(23, 59, 59, 999_999_999), time);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_OutOfRange_Negative() {
        Converter converter = newUtcConverter();
        Double seconds = -0.1;
        DoubleConversions.toLocalTime(seconds, converter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_OutOfRange_TooLarge() {
        Converter converter = newUtcConverter();
        Double seconds = 86_400.0; // exactly 24 hours, invalid
        DoubleConversions.toLocalTime(seconds, converter);
    }

    @Test
    public void testToZonedDateTime_TypicalValue() {
        Converter converter = newUtcConverter();
        Double input = 1_640_995_200.0; // 2022‑01‑01T00:00:00Z
        ZonedDateTime zdt = DoubleConversions.toZonedDateTime(input, converter);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(2022, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
        assertEquals(0, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
    }

    @Test
    public void testToLocalDate_TypicalValue() {
        Converter converter = newUtcConverter();
        Double input = 1_640_995_200.0; // 2022‑01‑01T00:00:00Z
        LocalDate date = DoubleConversions.toLocalDate(input, converter);
        assertEquals(LocalDate.of(2022, 1, 1), date);
    }

    @Test
    public void testToLocalDateTime_TypicalValue() {
        Converter converter = newUtcConverter();
        Double input = 1_640_995_200.123; // 2022‑01‑01T00:00:00.123Z
        LocalDateTime ldt = DoubleConversions.toLocalDateTime(input, converter);
        assertEquals(LocalDateTime.of(2022, 1, 1, 0, 0, 0, 123_000_000), ldt);
    }

    @Test
    public void testToOffsetDateTime_TypicalValue() {
        Converter converter = newUtcConverter();
        Double input = 1_640_995_200.0; // 2022‑01‑01T00:00:00Z
        OffsetDateTime odt = DoubleConversions.toOffsetDateTime(input, converter);
        assertEquals(ZoneOffset.UTC, odt.getOffset());
        assertEquals(LocalDateTime.of(2022, 1, 1, 0, 0), odt.toLocalDateTime());
    }

    @Test
    public void testToTimestamp_TypicalValue() {
        Converter converter = newUtcConverter();
        Double input = 1_640_995_200.456; // 2022‑01‑01T00:00:00.456Z
        Timestamp ts = DoubleConversions.toTimestamp(input, converter);
        assertEquals(1_640_995_200_456L, ts.getTime());
        assertEquals(456_000_000, ts.getNanos());
    }

    @Test
    public void testToDuration_TypicalValue() {
        Converter converter = newUtcConverter();
        Double input = 12345.678901234; // 12345 seconds + 678,901,234 ns
        Duration duration = DoubleConversions.toDuration(input, converter);
        assertEquals(12345L, duration.getSeconds());
        assertEquals(678_901_234L, duration.getNano());
    }

    @Test
    public void testToDuration_NegativeFractional() {
        Converter converter = newUtcConverter();
        Double input = -2.75; // -2 seconds and -750,000,000 ns -> normalised to -3 seconds + 250,000,000 ns
        Duration duration = DoubleConversions.toDuration(input, converter);
        assertEquals(-3L, duration.getSeconds());
        assertEquals(250_000_000L, duration.getNano());
    }
}
