package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.UUID;

import static org.junit.Assert.*;

public class BigDecimalConversionsTest {

    /** Helper that creates a Converter whose options use UTC – this makes all time‑zone dependent tests deterministic. */
    private static Converter utcConverter() {
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions class in the library provides setters for time‑zone and zone‑id.
        // If the API differs, adjust the calls accordingly.
        options.setTimeZone(TimeZone.getTimeZone("UTC"));
        options.setZoneId(ZoneId.of("UTC"));
        return new Converter(options);
    }

    @Test
    public void testToCalendar() {
        Converter converter = utcConverter();
        BigDecimal seconds = new BigDecimal("123.456"); // 123.456 seconds
        Calendar cal = BigDecimalConversions.toCalendar(seconds, converter);
        // 1 second = 1000 ms → expected millis = 123456
        assertEquals(123456L, cal.getTimeInMillis());
        // Calendar must be in the same time‑zone as the converter options
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test
    public void testToInstantWholeAndFractional() {
        Converter converter = utcConverter();
        BigDecimal input = new BigDecimal("10.5"); // 10 seconds + 0.5 s
        Instant instant = BigDecimalConversions.toInstant(input, converter);
        assertEquals(10L, instant.getEpochSecond());
        assertEquals(500_000_000L, instant.getNano());
    }

    @Test
    public void testToInstantNegativeFraction() {
        Converter converter = utcConverter();
        // -2.25 seconds → epoch second -3, nanos 750 000 000 (because remainder is negative)
        BigDecimal input = new BigDecimal("-2.25");
        Instant instant = BigDecimalConversions.toInstant(input, converter);
        assertEquals(-3L, instant.getEpochSecond());
        assertEquals(750_000_000L, instant.getNano());
    }

    @Test
    public void testToDuration() {
        Converter converter = utcConverter();
        BigDecimal input = new BigDecimal("3.123456789");
        Duration duration = BigDecimalConversions.toDuration(input, converter);
        assertEquals(3L, duration.getSeconds());
        assertEquals(123_456_789L, duration.getNano());
    }

    @Test
    public void testToLocalTimeValidValues() {
        Converter converter = utcConverter();

        // Midnight
        BigDecimal midnight = BigDecimal.ZERO;
        LocalTime ltMidnight = BigDecimalConversions.toLocalTime(midnight, converter);
        assertEquals(LocalTime.MIDNIGHT, ltMidnight);

        // One second after midnight -> 1 000 000 000 nanos
        BigDecimal oneSecond = new BigDecimal("1");
        LocalTime ltOneSec = BigDecimalConversions.toLocalTime(oneSecond, converter);
        assertEquals(LocalTime.ofSecondOfDay(1), ltOneSec);

        // Max allowed value: 86399.999999999 (the last nanosecond of the day)
        BigDecimal max = new BigDecimal("86399.999999999");
        LocalTime ltMax = BigDecimalConversions.toLocalTime(max, converter);
        assertEquals(LocalTime.of(23, 59, 59, 999_999_999), ltMax);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTimeBelowZero() {
        Converter converter = utcConverter();
        BigDecimal negative = new BigDecimal("-0.000000001");
        BigDecimalConversions.toLocalTime(negative, converter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTimeAboveMax() {
        Converter converter = utcConverter();
        BigDecimal tooLarge = new BigDecimal("86400"); // exactly one day, which is out of range
        BigDecimalConversions.toLocalTime(tooLarge, converter);
    }

    @Test
    public void testToLocalDateAndDateTime() {
        Converter converter = utcConverter();

        // 0 seconds → 1970‑01‑01T00:00:00Z
        BigDecimal epoch = BigDecimal.ZERO;

        LocalDate date = BigDecimalConversions.toLocalDate(epoch, converter);
        assertEquals(LocalDate.of(1970, 1, 1), date);

        LocalDateTime dateTime = BigDecimalConversions.toLocalDateTime(epoch, converter);
        assertEquals(LocalDateTime.of(1970, 1, 1, 0, 0), dateTime);
    }

    @Test
    public void testToZonedAndOffsetDateTime() {
        Converter converter = utcConverter();

        // 1622548800 seconds = 2021‑06‑01T12:00:00Z
        BigDecimal seconds = new BigDecimal("1622548800");
        ZonedDateTime zdt = BigDecimalConversions.toZonedDateTime(seconds, converter);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(LocalDateTime.of(2021, 6, 1, 12, 0), zdt.toLocalDateTime());

        OffsetDateTime odt = BigDecimalConversions.toOffsetDateTime(seconds, converter);
        assertEquals(ZoneOffset.UTC, odt.getOffset());
        assertEquals(LocalDateTime.of(2021, 6, 1, 12, 0), odt.toLocalDateTime());
    }

    @Test
    public void testToDateAndSqlDateAndTimestamp() {
        Converter converter = utcConverter();

        // 1 second after epoch → 1000 ms
        BigDecimal oneSec = new BigDecimal("1");
        Date date = BigDecimalConversions.toDate(oneSec, converter);
        assertEquals(1000L, date.getTime());

        java.sql.Date sqlDate = BigDecimalConversions.toSqlDate(oneSec, converter);
        assertEquals(1000L, sqlDate.getTime());

        Timestamp ts = BigDecimalConversions.toTimestamp(oneSec, converter);
        assertEquals(1000L, ts.getTime());
    }

    @Test
    public void testToBigInteger() {
        BigDecimal bd = new BigDecimal("12345.678");
        BigInteger bi = BigDecimalConversions.toBigInteger(bd, null);
        // toBigInteger truncates toward zero
        assertEquals(new BigInteger("12345"), bi);
    }

    @Test
    public void testToStringStripsTrailingZeros() {
        BigDecimal bd = new BigDecimal("123.45000");
        String result = BigDecimalConversions.toString(bd, null);
        assertEquals("123.45", result);

        // Whole number should have no decimal point
        assertEquals("1000", BigDecimalConversions.toString(new BigDecimal("1000.0"), null));
    }

    @Test
    public void testToUUIDFromZero() {
        // Zero as a BigDecimal should become the nil UUID (all zeros)
        BigDecimal zero = BigDecimal.ZERO;
        UUID uuid = BigDecimalConversions.toUUID(zero, null);
        assertEquals(new UUID(0L, 0L), uuid);
    }

    @Test
    public void testSecondsAndNanosToDouble() {
        // 5 seconds + 250 ms = 5.25
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(5L, 250_000_000L);
        assertEquals(new BigDecimal("5.25"), result);

        // 0 seconds + 1 nanosecond = 0.000000001
        BigDecimal tiny = BigDecimalConversions.secondsAndNanosToDouble(0L, 1L);
        assertEquals(new BigDecimal("0.000000001"), tiny);
    }
}
