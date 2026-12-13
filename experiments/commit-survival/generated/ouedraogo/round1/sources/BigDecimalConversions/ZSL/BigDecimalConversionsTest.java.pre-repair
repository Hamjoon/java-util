package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.BeforeClass;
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

    /** 
     * Force the JVM default time‑zone to UTC for deterministic results.
     * The {@code ConverterOptions} class (not shown) uses the default
     * {@link TimeZone} and {@link ZoneId} when no explicit values are set,
     * so fixing the default guarantees repeatable tests for date‑time
     * conversion methods.
     */
    @BeforeClass
    public static void setUpClass() {
        TimeZone utc = TimeZone.getTimeZone("UTC");
        TimeZone.setDefault(utc);
    }

    /** Helper that creates a {@link Converter} with default options. */
    private static Converter createConverter() {
        // The real library provides a public constructor that accepts a ConverterOptions instance.
        // The default constructor of ConverterOptions yields a configuration that uses the
        // JVM defaults (which we have forced to UTC above).
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToCalendar() {
        Converter converter = createConverter();
        BigDecimal seconds = new BigDecimal("2.345"); // 2.345 seconds → 2345 ms
        Calendar cal = BigDecimalConversions.toCalendar(seconds, converter);
        assertEquals(2345L, cal.getTimeInMillis());
        // verify that the calendar uses the converter's time‑zone (UTC in our test)
        assertEquals(TimeZone.getDefault(), cal.getTimeZone());
    }

    @Test
    public void testToInstantWholeAndFractionalSeconds() {
        Converter converter = createConverter();
        // 123.456789012 seconds → 123 seconds + 456,789,012 nanoseconds
        BigDecimal bd = new BigDecimal("123.456789012");
        Instant instant = BigDecimalConversions.toInstant(bd, converter);
        Instant expected = Instant.ofEpochSecond(123, 456_789_012L);
        assertEquals(expected, instant);
    }

    @Test
    public void testToDuration() {
        Converter converter = createConverter();
        BigDecimal bd = new BigDecimal("10.000000001"); // 10 seconds + 1 nanosecond
        Duration duration = BigDecimalConversions.toDuration(bd, converter);
        Duration expected = Duration.ofSeconds(10, 1);
        assertEquals(expected, duration);
    }

    @Test
    public void testToLocalTimeWithinRange() {
        Converter converter = createConverter();
        // 0.5 seconds = 500,000,000 nanoseconds → 00:00:00.500
        BigDecimal bd = new BigDecimal("0.5");
        LocalTime time = BigDecimalConversions.toLocalTime(bd, converter);
        assertEquals(LocalTime.ofNanoOfDay(500_000_000L), time);

        // maximum allowed value: 86 399.999 999 999 seconds (23:59:59.999999999)
        BigDecimal max = new BigDecimal("86399.999999999");
        LocalTime maxTime = BigDecimalConversions.toLocalTime(max, converter);
        assertEquals(LocalTime.MAX, maxTime);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTimeOutOfRangeNegative() {
        Converter converter = createConverter();
        BigDecimal negative = new BigDecimal("-0.1");
        BigDecimalConversions.toLocalTime(negative, converter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTimeOutOfRangeTooLarge() {
        Converter converter = createConverter();
        // 86 400 seconds is exactly one day, which is out of the valid range
        BigDecimal tooLarge = new BigDecimal("86400");
        BigDecimalConversions.toLocalTime(tooLarge, converter);
    }

    @Test
    public void testToZonedDateTimeAndRelatedConversions() {
        Converter converter = createConverter();
        // Use a known epoch second (e.g., 1609459200 = 2021‑01‑01T00:00:00Z)
        BigDecimal bd = new BigDecimal("1609459200");
        ZonedDateTime zdt = BigDecimalConversions.toZonedDateTime(bd, converter);
        assertEquals(Instant.ofEpochSecond(1609459200L), zdt.toInstant());
        assertEquals(ZoneId.systemDefault(), zdt.getZone());

        // LocalDate should be 2021‑01‑01
        LocalDate ld = BigDecimalConversions.toLocalDate(bd, converter);
        assertEquals(LocalDate.of(2021, 1, 1), ld);

        // LocalDateTime should be 2021‑01‑01T00:00
        LocalDateTime ldt = BigDecimalConversions.toLocalDateTime(bd, converter);
        assertEquals(LocalDateTime.of(2021, 1, 1, 0, 0), ldt);

        // OffsetDateTime should have offset UTC (because system default is UTC)
        OffsetDateTime odt = BigDecimalConversions.toOffsetDateTime(bd, converter);
        assertEquals(OffsetDateTime.ofInstant(Instant.ofEpochSecond(1609459200L), ZoneOffset.UTC), odt);
    }

    @Test
    public void testToDateAndSqlDateAndTimestamp() {
        Converter converter = createConverter();
        BigDecimal bd = new BigDecimal("0"); // epoch start
        Date date = BigDecimalConversions.toDate(bd, converter);
        assertEquals(Date.from(Instant.EPOCH), date);

        java.sql.Date sqlDate = BigDecimalConversions.toSqlDate(bd, converter);
        assertEquals(new java.sql.Date(0L), sqlDate);

        Timestamp ts = BigDecimalConversions.toTimestamp(bd, converter);
        assertEquals(Timestamp.from(Instant.EPOCH), ts);
    }

    @Test
    public void testToBigInteger() {
        Converter converter = createConverter();
        BigDecimal bd = new BigDecimal("12345678901234567890");
        BigInteger bi = BigDecimalConversions.toBigInteger(bd, converter);
        assertEquals(new BigInteger("12345678901234567890"), bi);
    }

    @Test
    public void testToStringStripTrailingZeros() {
        Converter converter = createConverter();
        // 1.2300 → "1.23"
        BigDecimal bd = new BigDecimal("1.2300");
        String s = BigDecimalConversions.toString(bd, converter);
        assertEquals("1.23", s);

        // 0.0000 → "0"
        BigDecimal zero = new BigDecimal("0.0000");
        assertEquals("0", BigDecimalConversions.toString(zero, converter));

        // Very large scale
        BigDecimal bigScale = new BigDecimal("1000.000000000");
        assertEquals("1000", BigDecimalConversions.toString(bigScale, converter));
    }

    @Test
    public void testToUUID() {
        Converter converter = createConverter();
        // Use a known UUID, convert its bits to a positive BigInteger, then back.
        UUID original = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        // Convert UUID to a 128‑bit positive BigInteger
        BigInteger bigInt = new BigInteger(1,
                ByteBuffer.allocate(16)
                        .putLong(original.getMostSignificantBits())
                        .putLong(original.getLeastSignificantBits())
                        .array());
        BigDecimal bd = new BigDecimal(bigInt);
        UUID result = BigDecimalConversions.toUUID(bd, converter);
        assertEquals(original, result);
    }

    @Test
    public void testSecondsAndNanosToDouble() {
        // 5 seconds + 250,000,000 nanoseconds = 5.25
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(5L, 250_000_000L);
        assertEquals(new BigDecimal("5.25"), result);

        // Zero case
        assertEquals(BigDecimal.ZERO, BigDecimalConversions.secondsAndNanosToDouble(0L, 0L));

        // Max nanos (999,999,999) should produce a value just under the next second
        BigDecimal nearNext = BigDecimalConversions.secondsAndNanosToDouble(10L, 999_999_999L);
        assertEquals(new BigDecimal("10.999999999"), nearNext);
    }
}
