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

    /** Helper to build a Converter that uses UTC for both TimeZone and ZoneId. */
    private static Converter utcConverter() {
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions class provides setters for the time‑zone related values.
        // If the API differs, adjust accordingly – the goal is to guarantee UTC for deterministic tests.
        options.setTimeZone(TimeZone.getTimeZone("UTC"));
        options.setZoneId(ZoneId.of("UTC"));
        return new Converter(options);
    }

    @Test
    public void testToCalendar() {
        Converter converter = utcConverter();
        // 1.234 seconds => 1234 milliseconds
        BigDecimal seconds = new BigDecimal("1.234");
        Calendar cal = BigDecimalConversions.toCalendar(seconds, converter);
        assertEquals(1234L, cal.getTimeInMillis());
        // Verify that the calendar uses UTC (the time‑zone we supplied)
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test
    public void testToInstantWholeAndFractional() {
        Converter converter = utcConverter();
        // 123.456789012 seconds
        BigDecimal value = new BigDecimal("123.456789012");
        Instant instant = BigDecimalConversions.toInstant(value, converter);
        assertEquals(123L, instant.getEpochSecond());
        assertEquals(456_789_012L, instant.getNano());
    }

    @Test
    public void testToDuration() {
        Converter converter = utcConverter();
        BigDecimal value = new BigDecimal("10.000000001");
        Duration duration = BigDecimalConversions.toDuration(value, converter);
        assertEquals(10L, duration.getSeconds());
        assertEquals(1L, duration.getNano());
    }

    @Test
    public void testToLocalTimeValid() {
        Converter converter = utcConverter();
        // 01:02:03.004005006 = 3723.004005006 seconds since midnight
        BigDecimal seconds = new BigDecimal("3723.004005006");
        LocalTime time = BigDecimalConversions.toLocalTime(seconds, converter);
        assertEquals(LocalTime.of(1, 2, 3, 4_005_006), time);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTimeBelowZero() {
        Converter converter = utcConverter();
        BigDecimal seconds = new BigDecimal("-0.1");
        BigDecimalConversions.toLocalTime(seconds, converter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTimeAboveMax() {
        Converter converter = utcConverter();
        // One second beyond the last nanosecond of the day
        BigDecimal seconds = new BigDecimal("86400");
        BigDecimalConversions.toLocalTime(seconds, converter);
    }

    @Test
    public void testToZonedDateTimeAndRelated() {
        Converter converter = utcConverter();
        // Epoch start (1970‑01‑01T00:00:00Z)
        BigDecimal epochZero = BigDecimal.ZERO;
        ZonedDateTime zdt = BigDecimalConversions.toZonedDateTime(epochZero, converter);
        assertEquals(1970, zdt.getYear());
        assertEquals(1, zdt.getMonthValue());
        assertEquals(1, zdt.getDayOfMonth());
        assertEquals(0, zdt.getHour());
        assertEquals(0, zdt.getMinute());
        assertEquals(0, zdt.getSecond());
        assertEquals(ZoneId.of("UTC"), zdt.getZone());

        // Verify the convenience conversions delegate correctly
        assertEquals(zdt.toLocalDate(), BigDecimalConversions.toLocalDate(epochZero, converter));
        assertEquals(zdt.toLocalDateTime(), BigDecimalConversions.toLocalDateTime(epochZero, converter));
        assertEquals(zdt.toOffsetDateTime(), BigDecimalConversions.toOffsetDateTime(epochZero, converter));
    }

    @Test
    public void testToDateAndSqlDateAndTimestamp() {
        Converter converter = utcConverter();
        // 1609459200 seconds = 2021‑01‑01T00:00:00Z
        BigDecimal seconds = new BigDecimal("1609459200");
        Date date = BigDecimalConversions.toDate(seconds, converter);
        assertEquals(Instant.ofEpochSecond(1609459200L), date.toInstant());

        java.sql.Date sqlDate = BigDecimalConversions.toSqlDate(seconds, converter);
        assertEquals(Instant.ofEpochSecond(1609459200L), sqlDate.toInstant());

        Timestamp ts = BigDecimalConversions.toTimestamp(seconds, converter);
        assertEquals(Instant.ofEpochSecond(1609459200L), ts.toInstant());
    }

    @Test
    public void testToBigInteger() {
        Converter converter = utcConverter();
        BigDecimal value = new BigDecimal("12345.678");
        BigInteger bi = BigDecimalConversions.toBigInteger(value, converter);
        // toBigInteger truncates toward zero
        assertEquals(new BigInteger("12345"), bi);
    }

    @Test
    public void testToStringStripsTrailingZeros() {
        Converter converter = utcConverter();
        BigDecimal value = new BigDecimal("123.45000");
        String result = BigDecimalConversions.toString(value, converter);
        assertEquals("123.45", result);
    }

    @Test
    public void testToUUID() {
        Converter converter = utcConverter();
        // Use a known 128‑bit integer value (e.g., 0x00112233445566778899AABBCCDDEEFF)
        BigInteger bigInt = new BigInteger("00112233445566778899AABBCCDDEEFF", 16);
        BigDecimal decimal = new BigDecimal(bigInt);
        UUID uuid = BigDecimalConversions.toUUID(decimal, converter);
        // The UUID should match the one created directly from the same BigInteger via the helper conversion.
        UUID expected = BigIntegerConversions.toUUID(bigInt, converter);
        assertEquals(expected, uuid);
    }

    @Test
    public void testSecondsAndNanosToDouble() {
        // 5 seconds + 250,000,000 nanos = 5.25
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(5L, 250_000_000L);
        assertEquals(new BigDecimal("5.25"), result);
    }
}
