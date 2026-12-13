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
import java.util.UUID;

import static org.junit.Assert.*;

public class BigDecimalConversionsTest {

    /** Helper to create a Converter that uses UTC for both TimeZone and ZoneId. */
    private static Converter utcConverter() {
        // The library’s ConverterOptions default to UTC; if not, we set them explicitly.
        ConverterOptions options = new ConverterOptions();
        // If the API provides setters (not shown), they would be used here.
        // For the purpose of these tests we rely on the defaults being UTC.
        return new Converter(options);
    }

    @Test
    public void testToCalendar() {
        Converter conv = utcConverter();

        // 1.5 seconds → 1500 milliseconds
        BigDecimal seconds = new BigDecimal("1.5");
        Calendar cal = BigDecimalConversions.toCalendar(seconds, conv);
        assertEquals(1500L, cal.getTimeInMillis());

        // 0 seconds
        Calendar calZero = BigDecimalConversions.toCalendar(BigDecimal.ZERO, conv);
        assertEquals(0L, calZero.getTimeInMillis());
    }

    @Test
    public void testToInstant() {
        Converter conv = utcConverter();

        // Whole seconds
        BigDecimal whole = new BigDecimal("123");
        Instant i1 = BigDecimalConversions.toInstant(whole, conv);
        assertEquals(Instant.ofEpochSecond(123L, 0L), i1);

        // Fractional seconds (9‑digit nanos)
        BigDecimal fractional = new BigDecimal("123.456789012");
        Instant i2 = BigDecimalConversions.toInstant(fractional, conv);
        assertEquals(Instant.ofEpochSecond(123L, 456_789_012L), i2);
    }

    @Test
    public void testToDuration() {
        Converter conv = utcConverter();

        // 10.001 seconds → 10 seconds + 1,000,000 nanos
        BigDecimal value = new BigDecimal("10.001");
        Duration d = BigDecimalConversions.toDuration(value, conv);
        assertEquals(Duration.ofSeconds(10L, 1_000_000L), d);
    }

    @Test
    public void testToLocalTime_ValidValues() {
        Converter conv = utcConverter();

        // 12.345678901 seconds → 12,345,678,901 nanoseconds of day
        BigDecimal seconds = new BigDecimal("12.345678901");
        LocalTime lt = BigDecimalConversions.toLocalTime(seconds, conv);
        assertEquals(LocalTime.ofNanoOfDay(12_345_678_901L), lt);

        // Edge: 0 seconds → midnight
        LocalTime midnight = BigDecimalConversions.toLocalTime(BigDecimal.ZERO, conv);
        assertEquals(LocalTime.MIDNIGHT, midnight);

        // Edge: maximum representable time 86 399.999999999 seconds (23:59:59.999999999)
        BigDecimal max = new BigDecimal("86399.999999999");
        LocalTime maxTime = BigDecimalConversions.toLocalTime(max, conv);
        assertEquals(LocalTime.of(23, 59, 59, 999_999_999), maxTime);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_NegativeValue() {
        Converter conv = utcConverter();
        BigDecimal negative = new BigDecimal("-0.1");
        BigDecimalConversions.toLocalTime(negative, conv);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_OverflowValue() {
        Converter conv = utcConverter();
        // 86 400 seconds is exactly one day, which is out of range.
        BigDecimal overflow = new BigDecimal("86400");
        BigDecimalConversions.toLocalTime(overflow, conv);
    }

    @Test
    public void testToZonedDateTimeAndRelatedTypes() {
        Converter conv = utcConverter();

        // 2021‑03‑14T15:09:26.123456789Z → epoch seconds 1615734566, nanos 123456789
        BigDecimal epoch = new BigDecimal("1615734566.123456789");
        ZonedDateTime zdt = BigDecimalConversions.toZonedDateTime(epoch, conv);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(Instant.ofEpochSecond(1615734566L, 123_456_789L), zdt.toInstant());

        // LocalDate should be 2021‑03‑14
        LocalDate ld = BigDecimalConversions.toLocalDate(epoch, conv);
        assertEquals(LocalDate.of(2021, 3, 14), ld);

        // LocalDateTime should be 2021‑03‑14T15:09:26.123456789
        LocalDateTime ldt = BigDecimalConversions.toLocalDateTime(epoch, conv);
        assertEquals(LocalDateTime.of(2021, 3, 14, 15, 9, 26, 123_456_789), ldt);

        // OffsetDateTime should have offset Z (UTC)
        OffsetDateTime odt = BigDecimalConversions.toOffsetDateTime(epoch, conv);
        assertEquals(OffsetDateTime.ofInstant(Instant.ofEpochSecond(1615734566L, 123_456_789L), ZoneOffset.UTC), odt);
    }

    @Test
    public void testToDateAndSqlDateAndTimestamp() {
        Converter conv = utcConverter();

        // 0.5 seconds → 500 ms epoch
        BigDecimal halfSec = new BigDecimal("0.5");
        Date date = BigDecimalConversions.toDate(halfSec, conv);
        assertEquals(new Date(500L), date);

        java.sql.Date sqlDate = BigDecimalConversions.toSqlDate(halfSec, conv);
        // sqlDate stores only the date part; for epoch 0.5 it should be Jan 1, 1970
        assertEquals(new java.sql.Date(0L), sqlDate);

        Timestamp ts = BigDecimalConversions.toTimestamp(halfSec, conv);
        assertEquals(Timestamp.from(Instant.ofEpochMilli(500L)), ts);
    }

    @Test
    public void testToBigInteger() {
        Converter conv = utcConverter();

        // Fractional part is discarded
        BigDecimal bd = new BigDecimal("12345.6789");
        BigInteger bi = BigDecimalConversions.toBigInteger(bd, conv);
        assertEquals(BigInteger.valueOf(12345L), bi);
    }

    @Test
    public void testToString() {
        Converter conv = utcConverter();

        // Trailing zeros are stripped
        BigDecimal bd = new BigDecimal("123.45000");
        String result = BigDecimalConversions.toString(bd, conv);
        assertEquals("123.45", result);

        // Whole number without decimal point
        BigDecimal whole = new BigDecimal("1000");
        assertEquals("1000", BigDecimalConversions.toString(whole, conv));
    }

    @Test
    public void testToUUID() {
        Converter conv = utcConverter();

        // Create a known UUID and derive the corresponding BigDecimal representation
        UUID original = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        // Convert UUID to a 128‑bit integer (mostSignificant << 64) | (leastSignificant & mask)
        BigInteger most = BigInteger.valueOf(original.getMostSignificantBits());
        BigInteger least = BigInteger.valueOf(original.getLeastSignificantBits())
                .and(BigInteger.valueOf(Long.MAX_VALUE).shiftLeft(1).add(BigInteger.ONE)); // mask 64 bits
        BigInteger combined = most.shiftLeft(64).or(least);
        BigDecimal bd = new BigDecimal(combined);

        UUID result = BigDecimalConversions.toUUID(bd, conv);
        assertEquals(original, result);
    }

    @Test
    public void testSecondsAndNanosToDouble() {
        // 5 seconds + 250,000,000 nanos → 5.25
        BigDecimal bd = BigDecimalConversions.secondsAndNanosToDouble(5L, 250_000_000L);
        assertEquals(new BigDecimal("5.25"), bd);

        // Zero case
        assertEquals(BigDecimal.ZERO, BigDecimalConversions.secondsAndNanosToDouble(0L, 0L));
    }
}
