package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.time.format.DateTimeFormatter;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DoubleConversionsTest {

    /** Helper that builds a Converter whose options return UTC ZoneId and TimeZone. */
    private static Converter utcConverter() {
        // Mock ConverterOptions (a concrete class, safe to mock)
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Mockito.when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        return new Converter(options);
    }

    @Test
    public void testToInstantWholeAndFractionalSeconds() {
        Converter converter = utcConverter();

        // 2021-06-01T12:00:00.123456789Z = 1622548800.123456789 seconds since epoch
        double input = 1622548800.123456789;
        Instant expected = Instant.ofEpochSecond(1622548800L, 123_456_789L);
        Instant actual = DoubleConversions.toInstant(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToInstantRoundingNanoseconds() {
        Converter converter = utcConverter();

        // fractional part .0000000015 -> 1.5 nanoseconds -> rounds to 2 ns
        double input = 1.0000000015;
        Instant expected = Instant.ofEpochSecond(1L, 2L);
        Instant actual = DoubleConversions.toInstant(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToInstantNegativeSeconds() {
        Converter converter = utcConverter();

        double input = -10.75; // -10 seconds and -0.75 sec = -10.75
        // Instant.ofEpochSecond handles negative seconds correctly
        Instant expected = Instant.ofEpochSecond(-10L, -750_000_000L);
        // Note: Instant normalises the nanosecond part to be positive, so we compute via method
        Instant actual = DoubleConversions.toInstant(input, converter);
        // Verify epoch second and nano component
        assertEquals(-11L, actual.getEpochSecond()); // because -10.75 rounds nanoseconds -> -750_000_000 -> normalized to -11 + 250_000_000
        assertEquals(250_000_000L, actual.getNano());
    }

    @Test
    public void testToDate() {
        Converter converter = utcConverter();

        double input = 1622548800.5; // 2021-06-01T12:00:00.5Z
        Date expected = new Date((long)(input * 1000)); // 1622548800500 ms
        Date actual = DoubleConversions.toDate(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToSqlDate() {
        Converter converter = utcConverter();

        double input = 0.0; // epoch
        java.sql.Date expected = new java.sql.Date(0L);
        java.sql.Date actual = (java.sql.Date) DoubleConversions.toSqlDate(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendarUtc() {
        Converter converter = utcConverter();

        double input = 12345.678; // seconds since epoch
        long expectedMillis = (long) (input * 1000);
        Calendar cal = DoubleConversions.toCalendar(input, converter);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(expectedMillis, cal.getTimeInMillis());
    }

    @Test
    public void testToLocalTimeTypical() {
        Converter converter = utcConverter();

        double seconds = 3600.5; // 1 hour + 0.5 sec
        LocalTime expected = LocalTime.of(1, 0, 0, 500_000_000);
        LocalTime actual = DoubleConversions.toLocalTime(seconds, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTimeZero() {
        Converter converter = utcConverter();

        double seconds = 0.0;
        LocalTime expected = LocalTime.MIDNIGHT;
        LocalTime actual = DoubleConversions.toLocalTime(seconds, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalTimeMaximum() {
        Converter converter = utcConverter();

        double seconds = 86_399.999_999_999; // one nanosecond before next day
        LocalTime expected = LocalTime.of(23, 59, 59, 999_999_999);
        LocalTime actual = DoubleConversions.toLocalTime(seconds, converter);
        assertEquals(expected, actual);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTimeBelowZero() {
        Converter converter = utcConverter();
        DoubleConversions.toLocalTime(-0.1, converter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTimeAboveMaximum() {
        Converter converter = utcConverter();
        DoubleConversions.toLocalTime(86_400.0, converter); // exactly 24h, out of range
    }

    @Test
    public void testToLocalDate() {
        Converter converter = utcConverter();

        // Use a known instant: 2022-01-02T03:04:05Z -> epoch seconds 1641085445
        double input = 1641085445.0;
        LocalDate expected = LocalDate.of(2022, 1, 2);
        LocalDate actual = DoubleConversions.toLocalDate(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime() {
        Converter converter = utcConverter();

        double input = 1641085445.123; // 2022-01-02T03:04:05.123Z
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochSecond(1641085445L, 123_000_000L), ZoneOffset.UTC);
        LocalDateTime actual = DoubleConversions.toLocalDateTime(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToZonedDateTime() {
        Converter converter = utcConverter();

        double input = 0.0; // epoch
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.EPOCH, ZoneId.of("UTC"));
        ZonedDateTime actual = DoubleConversions.toZonedDateTime(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime() {
        Converter converter = utcConverter();

        double input = 0.0; // epoch
        OffsetDateTime expected = OffsetDateTime.ofInstant(Instant.EPOCH, ZoneId.of("UTC"));
        OffsetDateTime actual = DoubleConversions.toOffsetDateTime(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToTimestamp() {
        Converter converter = utcConverter();

        double input = 1622548800.123; // 2021-06-01T12:00:00.123Z
        Instant instant = DoubleConversions.toInstant(input, converter);
        Timestamp expected = Timestamp.from(instant);
        Timestamp actual = DoubleConversions.toTimestamp(input, converter);
        assertEquals(expected, actual);
        assertEquals(expected.getTime(), actual.getTime());
        assertEquals(expected.getNanos(), actual.getNanos());
    }

    @Test
    public void testToDurationWholeAndFractional() {
        Converter converter = utcConverter();

        double input = 123.456789012; // 123 seconds + 456,789,012 nanoseconds
        Duration expected = Duration.ofSeconds(123L, 456_789_012L);
        Duration actual = DoubleConversions.toDuration(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDurationRounding() {
        Converter converter = utcConverter();

        double input = 1.0000000015; // 1 sec + 1.5 ns -> rounds to 2 ns
        Duration expected = Duration.ofSeconds(1L, 2L);
        Duration actual = DoubleConversions.toDuration(input, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDurationNegative() {
        Converter converter = utcConverter();

        double input = -5.25; // -5 seconds and -0.25 sec
        // The implementation uses cast to long for seconds and then calculates nanoAdjustment,
        // which yields -250_000_000 ns (negative). Duration.ofSeconds handles negative nanos.
        Duration expected = Duration.ofSeconds(-5L, -250_000_000L);
        Duration actual = DoubleConversions.toDuration(input, converter);
        // Normalised representation
        assertEquals(expected.getSeconds(), actual.getSeconds());
        assertEquals(expected.getNano(), actual.getNano());
    }
}
