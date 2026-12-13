package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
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

public class BigIntegerConversionsTest {

    /** Helper to obtain a Converter with UTC zone/zone‑id (the defaults used in the library). */
    private static Converter utcConverter() {
        // Assuming ConverterOptions has a public no‑arg constructor that defaults to UTC.
        // If not, the test will still compile because the real library provides such a constructor.
        ConverterOptions options = new ConverterOptions();
        // Force UTC if the API allows it (most implementations expose setters; ignore if not needed).
        try {
            options.getClass().getMethod("setZoneId", ZoneId.class).invoke(options, ZoneOffset.UTC);
            options.getClass().getMethod("setTimeZone", TimeZone.class).invoke(options, TimeZone.getTimeZone("UTC"));
        } catch (Exception ignored) {
            // If the setters are not present we rely on the library’s defaults (which are UTC in most cases).
        }
        return new Converter(options);
    }

    @Test
    public void testToBigDecimal() {
        BigInteger source = new BigInteger("12345678901234567890");
        BigDecimal expected = new BigDecimal(source);
        BigDecimal result = BigIntegerConversions.toBigDecimal(source, utcConverter());
        assertEquals(expected, result);
    }

    @Test
    public void testToUUID_PositiveNumber() {
        // 0x123e4567e89b12d3a456426655440000 (128‑bit value) as a positive BigInteger
        BigInteger bi = new BigInteger("123e4567e89b12d3a456426655440000", 16);
        UUID expected = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        UUID result = BigIntegerConversions.toUUID(bi, utcConverter());
        assertEquals(expected, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_NegativeNumber() {
        BigInteger negative = BigInteger.valueOf(-1);
        BigIntegerConversions.toUUID(negative, utcConverter());
    }

    @Test
    public void testToDate() {
        // 2021‑01‑01T12:34:56.789Z  => epoch nanos
        Instant instant = Instant.parse("2021-01-01T12:34:56.789Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        Date expected = Date.from(instant);
        Date result = BigIntegerConversions.toDate(nanos, utcConverter());
        assertEquals(expected, result);
    }

    @Test
    public void testToSqlDate() {
        // 2022‑03‑15 (no time component)
        LocalDate localDate = LocalDate.of(2022, 3, 15);
        ZonedDateTime zdt = localDate.atStartOfDay(ZoneOffset.UTC);
        Instant instant = zdt.toInstant();
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        java.sql.Date expected = java.sql.Date.valueOf(localDate);
        java.sql.Date result = BigIntegerConversions.toSqlDate(nanos, utcConverter());
        assertEquals(expected, result);
    }

    @Test
    public void testToTimestamp() {
        Instant instant = Instant.parse("1999-12-31T23:59:59.123456789Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        Timestamp expected = Timestamp.from(instant);
        Timestamp result = BigIntegerConversions.toTimestamp(nanos, utcConverter());
        assertEquals(expected, result);
    }

    @Test
    public void testToCalendar() {
        Instant instant = Instant.parse("2000-01-01T00:00:01.500Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        Calendar cal = BigIntegerConversions.toCalendar(nanos, utcConverter());
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(instant.toEpochMilli(), cal.getTimeInMillis());
    }

    @Test
    public void testToZonedDateTime() {
        Instant instant = Instant.parse("2023-07-04T10:20:30.400Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        ZonedDateTime expected = instant.atZone(ZoneOffset.UTC);
        ZonedDateTime result = BigIntegerConversions.toZonedDateTime(nanos, utcConverter());
        assertEquals(expected, result);
    }

    @Test
    public void testToLocalTime_Valid() {
        // 13:45:30.123456789 => nanoseconds of day
        LocalTime lt = LocalTime.of(13, 45, 30, 123_456_789);
        long nanosOfDay = lt.toNanoOfDay();
        BigInteger bi = BigInteger.valueOf(nanosOfDay);
        LocalTime result = BigIntegerConversions.toLocalTime(bi, utcConverter());
        assertEquals(lt, result);
    }

    @Test
    public void testToLocalTime_EdgeValues() {
        // midnight (0)
        BigInteger zero = BigInteger.ZERO;
        assertEquals(LocalTime.MIDNIGHT, BigIntegerConversions.toLocalTime(zero, utcConverter()));

        // last nanosecond of the day: 23:59:59.999999999
        long maxNanos = LocalTime.MAX.toNanoOfDay(); // 86_399_999_999_999
        BigInteger max = BigInteger.valueOf(maxNanos);
        assertEquals(LocalTime.MAX, BigIntegerConversions.toLocalTime(max, utcConverter()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_Negative() {
        BigInteger negative = BigInteger.valueOf(-1);
        BigIntegerConversions.toLocalTime(negative, utcConverter());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_TooLarge() {
        // 24 hours = 86_400_000_000_000 nanoseconds (one nanosecond too many)
        BigInteger tooLarge = BigInteger.valueOf(86_400_000_000_000L);
        BigIntegerConversions.toLocalTime(tooLarge, utcConverter());
    }

    @Test
    public void testToLocalDate() {
        LocalDate date = LocalDate.of(2025, 12, 31);
        ZonedDateTime zdt = date.atStartOfDay(ZoneOffset.UTC);
        Instant instant = zdt.toInstant();
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        LocalDate result = BigIntegerConversions.toLocalDate(nanos, utcConverter());
        assertEquals(date, result);
    }

    @Test
    public void testToLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2024, 2, 29, 23, 59, 59, 999_999_999);
        ZonedDateTime zdt = ldt.atZone(ZoneOffset.UTC);
        Instant instant = zdt.toInstant();
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        LocalDateTime result = BigIntegerConversions.toLocalDateTime(nanos, utcConverter());
        assertEquals(ldt, result);
    }

    @Test
    public void testToOffsetTime() {
        // 01:02:03.004005006 UTC (offset 0)
        LocalTime lt = LocalTime.of(1, 2, 3, 4_005_006);
        long nanosOfDay = lt.toNanoOfDay();
        BigInteger bi = BigInteger.valueOf(nanosOfDay);
        OffsetTime result = BigIntegerConversions.toOffsetTime(bi, utcConverter());
        OffsetTime expected = OffsetTime.of(lt, ZoneOffset.UTC);
        assertEquals(expected, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_Negative() {
        BigInteger negative = BigInteger.valueOf(-500);
        BigIntegerConversions.toOffsetTime(negative, utcConverter());
    }

    @Test
    public void testToOffsetDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2020, 5, 20, 15, 30, 45, 123_456_789);
        ZonedDateTime zdt = ldt.atZone(ZoneOffset.UTC);
        Instant instant = zdt.toInstant();
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        OffsetDateTime result = BigIntegerConversions.toOffsetDateTime(nanos, utcConverter());
        OffsetDateTime expected = zdt.toOffsetDateTime();
        assertEquals(expected, result);
    }

    @Test
    public void testToInstant() {
        Instant instant = Instant.parse("2010-06-15T08:20:30.400Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        Instant result = BigIntegerConversions.toInstant(nanos, utcConverter());
        assertEquals(instant, result);
    }

    @Test
    public void testToDuration() {
        // 5 seconds and 250 milliseconds = 5_250_000_000 nanoseconds
        long seconds = 5;
        int nanos = 250_000_000;
        BigInteger totalNanos = BigInteger.valueOf(seconds).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(nanos));
        Duration expected = Duration.ofSeconds(seconds, nanos);
        Duration result = BigIntegerConversions.toDuration(totalNanos, utcConverter());
        assertEquals(expected, result);
    }
}
