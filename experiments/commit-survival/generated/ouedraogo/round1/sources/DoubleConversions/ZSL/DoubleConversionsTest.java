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

    /** Helper creates a Converter with default options (system zone / TZ). */
    private Converter createDefaultConverter() {
        // Assuming ConverterOptions has a public no‑arg constructor.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    @Test
    public void testToInstant_withFractionalSeconds() {
        Converter converter = createDefaultConverter();

        // 1622548800.123456789  == 2021‑06‑01T12:00:00.123456789Z
        double input = 1622548800.123456789;
        Instant instant = DoubleConversions.toInstant(input, converter);

        assertEquals(1622548800L, instant.getEpochSecond());
        // nanos should be rounded to nearest long
        assertEquals(123456789L, instant.getNano());
    }

    @Test
    public void testToInstant_withoutFractionalPart() {
        Converter converter = createDefaultConverter();

        double input = 0.0; // epoch start
        Instant instant = DoubleConversions.toInstant(input, converter);

        assertEquals(0L, instant.getEpochSecond());
        assertEquals(0, instant.getNano());
    }

    @Test
    public void testToDate() {
        Converter converter = createDefaultConverter();

        // 1.5 seconds -> 1500 ms
        double input = 1.5;
        Date date = DoubleConversions.toDate(input, converter);

        assertEquals(1500L, date.getTime());
    }

    @Test
    public void testToSqlDate() {
        Converter converter = createDefaultConverter();

        // 2.75 seconds -> 2750 ms
        double input = 2.75;
        java.sql.Date sqlDate = DoubleConversions.toSqlDate(input, converter);

        assertEquals(2750L, sqlDate.getTime());
    }

    @Test
    public void testToCalendar() {
        Converter converter = createDefaultConverter();

        // 12345.678 seconds -> 12 345 678 ms
        double input = 12345.678;
        Calendar cal = DoubleConversions.toCalendar(input, converter);

        assertEquals(12345678L, cal.getTimeInMillis());
        // Calendar should be using the same time‑zone as the converter options
        assertEquals(converter.getOptions().getTimeZone(), cal.getTimeZone());
    }

    @Test
    public void testToLocalTime_normalValue() {
        Converter converter = createDefaultConverter();

        // 3661.5 seconds = 1 hour, 1 minute, 1.5 seconds
        double input = 3661.5;
        LocalTime time = DoubleConversions.toLocalTime(input, converter);

        assertEquals(LocalTime.of(1, 1, 1, 500_000_000), time);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_negativeThrows() {
        Converter converter = createDefaultConverter();

        double input = -1.0;
        DoubleConversions.toLocalTime(input, converter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_exceedsDayThrows() {
        Converter converter = createDefaultConverter();

        // 86400 seconds = exactly one day, which is out of range (max 86399.999…)
        double input = 86400.0;
        DoubleConversions.toLocalTime(input, converter);
    }

    @Test
    public void testToLocalDate_andToLocalDateTime() {
        Converter converter = createDefaultConverter();

        // Epoch start
        double input = 0.0;
        LocalDate date = DoubleConversions.toLocalDate(input, converter);
        LocalDateTime dateTime = DoubleConversions.toLocalDateTime(input, converter);

        assertEquals(LocalDate.ofEpochDay(0), date);
        assertEquals(LocalDateTime.ofInstant(Instant.EPOCH, converter.getOptions().getZoneId()), dateTime);
    }

    @Test
    public void testToZonedDateTime_andOffsetDateTime() {
        Converter converter = createDefaultConverter();

        // Use a known instant
        double input = 1609459200.0; // 2021‑01‑01T00:00:00Z
        ZonedDateTime zdt = DoubleConversions.toZonedDateTime(input, converter);
        OffsetDateTime odt = DoubleConversions.toOffsetDateTime(input, converter);

        ZoneId zone = converter.getOptions().getZoneId();
        Instant expectedInstant = Instant.ofEpochSecond(1609459200L);
        assertEquals(expectedInstant.atZone(zone), zdt);
        assertEquals(expectedInstant.atZone(zone).toOffsetDateTime(), odt);
    }

    @Test
    public void testToTimestamp() {
        Converter converter = createDefaultConverter();

        double input = 1234.567; // seconds
        Timestamp ts = DoubleConversions.toTimestamp(input, converter);

        // Timestamp stores milliseconds, so we compare millis
        long expectedMillis = (long) (input * 1000);
        assertEquals(expectedMillis, ts.getTime());
    }

    @Test
    public void testToDuration() {
        Converter converter = createDefaultConverter();

        double input = 123.456789012; // 123 seconds + 456,789,012 ns
        Duration dur = DoubleConversions.toDuration(input, converter);

        assertEquals(123L, dur.getSeconds());
        assertEquals(456_789_012L, dur.getNano());
    }

    @Test
    public void testToDuration_zeroAndNegative() {
        Converter converter = createDefaultConverter();

        double zero = 0.0;
        Duration dZero = DoubleConversions.toDuration(zero, converter);
        assertEquals(Duration.ZERO, dZero);

        double negative = -5.25; // -5 seconds and -250,000,000 ns
        Duration dNeg = DoubleConversions.toDuration(negative, converter);
        // Duration.ofSeconds handles negative seconds correctly; nanos are negative as well.
        assertEquals(-5L, dNeg.getSeconds());
        assertEquals(-250_000_000L, dNeg.getNano());
    }
}
