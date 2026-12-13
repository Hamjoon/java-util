package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class InstantConversionsTest {

    /** Helper creates a Converter whose options use UTC for both ZoneId and TimeZone. */
    private static Converter utcConverter() {
        // The library provides a public constructor Converter(ConverterOptions)
        // and ConverterOptions is expected to have setters for zoneId and timeZone.
        ConverterOptions options = new ConverterOptions();
        // assume the following setters exist – they are part of the public API of the library
        options.setZoneId(ZoneId.of("UTC"));
        options.setTimeZone(TimeZone.getTimeZone("UTC"));
        return new Converter(options);
    }

    @Test
    public void testToMapTypical() {
        Instant instant = Instant.parse("2023-03-15T12:34:56.123456789Z");
        Map<String, Object> map = InstantConversions.toMap(instant, utcConverter());

        assertEquals(2, map.size());
        assertTrue(map.containsKey("seconds"));
        assertTrue(map.containsKey("nanos"));
        assertEquals(instant.getEpochSecond(), map.get("seconds"));
        assertEquals(instant.getNano(), map.get("nanos"));
    }

    @Test
    public void testToMapEdgeNegativeInstant() {
        Instant instant = Instant.ofEpochSecond(-10, 500_000_000); // -10.5 seconds
        Map<String, Object> map = InstantConversions.toMap(instant, utcConverter());

        assertEquals(-10L, map.get("seconds"));
        assertEquals(500_000_000, map.get("nanos"));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullInstant() {
        InstantConversions.toMap(null, utcConverter());
    }

    @Test
    public void testToZonedDateTimeTypical() {
        Instant instant = Instant.parse("2022-01-01T00:00:00Z");
        ZonedDateTime zdt = InstantConversions.toZonedDateTime(instant, utcConverter());

        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(instant, zdt.toInstant());
    }

    @Test
    public void testToOffsetDateTimeTypical() {
        Instant instant = Instant.parse("2022-06-30T15:45:30.250Z");
        OffsetDateTime odt = InstantConversions.toOffsetDateTime(instant, utcConverter());

        // UTC offset is +00:00
        assertEquals(ZoneOffset.UTC, odt.getOffset());
        assertEquals(instant, odt.toInstant());
    }

    @Test
    public void testToLongTypical() {
        Instant instant = Instant.ofEpochMilli(1_600_000_000_123L);
        long millis = InstantConversions.toLong(instant, utcConverter());

        assertEquals(1_600_000_000_123L, millis);
    }

    @Test
    public void testToLongNegative() {
        Instant instant = Instant.ofEpochSecond(-5, 0);
        long millis = InstantConversions.toLong(instant, utcConverter());

        assertEquals(-5_000L, millis);
    }

    @Test(expected = NullPointerException.class)
    public void testToLongNull() {
        InstantConversions.toLong(null, utcConverter());
    }

    @Test
    public void testToDoubleTypical() {
        Instant instant = Instant.parse("2021-12-31T23:59:59.999999999Z");
        double d = InstantConversions.toDouble(instant, utcConverter());

        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;
        assertEquals(expected, d, 1e-12);
    }

    @Test
    public void testToDoubleNegative() {
        Instant instant = Instant.ofEpochSecond(-2, 250_000_000);
        double d = InstantConversions.toDouble(instant, utcConverter());

        double expected = -2 + 0.25;
        assertEquals(expected, d, 1e-12);
    }

    @Test
    public void testToAtomicLongTypical() {
        Instant instant = Instant.ofEpochMilli(42L);
        AtomicLong atomic = InstantConversions.toAtomicLong(instant, utcConverter());

        assertEquals(42L, atomic.get());
    }

    @Test
    public void testToTimestampTypical() {
        Instant instant = Instant.ofEpochMilli(1_234_567_890L);
        Timestamp ts = InstantConversions.toTimestamp(instant, utcConverter());

        assertEquals(1_234_567_890L, ts.getTime());
    }

    @Test
    public void testToSqlDateTypical() {
        Instant instant = Instant.ofEpochMilli(9_999L);
        java.sql.Date sqlDate = InstantConversions.toSqlDate(instant, utcConverter());

        assertEquals(9_999L, sqlDate.getTime());
    }

    @Test
    public void testToDateTypical() {
        Instant instant = Instant.ofEpochMilli(123_456L);
        Date date = InstantConversions.toDate(instant, utcConverter());

        assertEquals(123_456L, date.getTime());
    }

    @Test
    public void testToCalendarTypical() {
        Instant instant = Instant.ofEpochMilli(8_765_432_100L);
        Calendar cal = InstantConversions.toCalendar(instant, utcConverter());

        assertEquals(8_765_432_100L, cal.getTimeInMillis());
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test
    public void testToBigIntegerTypical() {
        Instant instant = Instant.ofEpochSecond(1_000L, 123_456_789);
        BigInteger bi = InstantConversions.toBigInteger(instant, utcConverter());

        BigInteger expected = BigInteger.valueOf(1_000L).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(123_456_789));
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigIntegerNegative() {
        Instant instant = Instant.ofEpochSecond(-2, 500_000_000);
        BigInteger bi = InstantConversions.toBigInteger(instant, utcConverter());

        // -2 seconds + 0.5 sec = -1.5 seconds => -1_500_000_000 nanoseconds
        BigInteger expected = BigInteger.valueOf(-2L).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(500_000_000));
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigDecimalTypical() {
        Instant instant = Instant.ofEpochSecond(3, 250_000_000);
        BigDecimal bd = InstantConversions.toBigDecimal(instant, utcConverter());

        BigDecimal expected = BigDecimal.valueOf(3).add(BigDecimal.valueOf(0.25));
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToLocalDateTimeTypical() {
        Instant instant = Instant.parse("2020-02-29T12:34:56.789Z");
        LocalDateTime ldt = InstantConversions.toLocalDateTime(instant, utcConverter());

        assertEquals(LocalDateTime.of(2020, 2, 29, 12, 34, 56, 789_000_000), ldt);
    }

    @Test
    public void testToLocalDateTypical() {
        Instant instant = Instant.parse("1999-12-31T23:59:59Z");
        LocalDate ld = InstantConversions.toLocalDate(instant, utcConverter());

        assertEquals(LocalDate.of(1999, 12, 31), ld);
    }

    @Test
    public void testToLocalTimeTypical() {
        Instant instant = Instant.parse("2000-01-01T00:00:01.001Z");
        LocalTime lt = InstantConversions.toLocalTime(instant, utcConverter());

        assertEquals(LocalTime.of(0, 0, 1, 1_000_000), lt);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateTimeNull() {
        InstantConversions.toLocalDateTime(null, utcConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateNull() {
        InstantConversions.toLocalDate(null, utcConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTimeNull() {
        InstantConversions.toLocalTime(null, utcConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTimeNull() {
        InstantConversions.toZonedDateTime(null, utcConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToOffsetDateTimeNull() {
        InstantConversions.toOffsetDateTime(null, utcConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToBigIntegerNull() {
        InstantConversions.toBigInteger(null, utcConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalNull() {
        InstantConversions.toBigDecimal(null, utcConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestampNull() {
        InstantConversions.toTimestamp(null, utcConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToSqlDateNull() {
        InstantConversions.toSqlDate(null, utcConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToDateNull() {
        InstantConversions.toDate(null, utcConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendarNull() {
        InstantConversions.toCalendar(null, utcConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullConverter() {
        Instant instant = Instant.now();
        InstantConversions.toMap(instant, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToZonedDateTimeNullConverter() {
        Instant instant = Instant.now();
        InstantConversions.toZonedDateTime(instant, null);
    }

    // Additional edge: maximum nanosecond value
    @Test
    public void testMaxNanosConversion() {
        Instant instant = Instant.ofEpochSecond(0, 999_999_999);
        Map<String, Object> map = InstantConversions.toMap(instant, utcConverter());
        assertEquals(0L, map.get("seconds"));
        assertEquals(999_999_999, map.get("nanos"));

        double d = InstantConversions.toDouble(instant, utcConverter());
        assertEquals(0.999_999_999, d, 1e-12);
    }
}
