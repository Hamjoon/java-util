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

    // ----------------------------------------------------------------------
    // Helper – builds a Converter with deterministic UTC based options
    // ----------------------------------------------------------------------
    private static Converter utcConverter() {
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions class provides setters for time zone / zone id.
        // If the actual API differs, adjust accordingly.
        options.setTimeZone(TimeZone.getTimeZone("UTC"));
        options.setZoneId(ZoneId.of("UTC"));
        return new Converter(options);
    }

    // ----------------------------------------------------------------------
    // toBigDecimal
    // ----------------------------------------------------------------------
    @Test
    public void testToBigDecimal() {
        BigInteger source = new BigInteger("12345678901234567890");
        BigDecimal expected = new BigDecimal(source);
        BigDecimal actual = BigIntegerConversions.toBigDecimal(source, utcConverter());
        assertEquals(expected, actual);
    }

    // ----------------------------------------------------------------------
    // toUUID – normal and edge values
    // ----------------------------------------------------------------------
    @Test
    public void testToUUID_Zero() {
        BigInteger source = BigInteger.ZERO;
        UUID uuid = BigIntegerConversions.toUUID(source, utcConverter());
        assertEquals("00000000-0000-0000-0000-000000000000", uuid.toString());
    }

    @Test
    public void testToUUID_One() {
        BigInteger source = BigInteger.ONE;
        UUID uuid = BigIntegerConversions.toUUID(source, utcConverter());
        assertEquals("00000000-0000-0000-0000-000000000001", uuid.toString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_Negative() {
        BigInteger source = new BigInteger("-1");
        BigIntegerConversions.toUUID(source, utcConverter());
    }

    // ----------------------------------------------------------------------
    // toInstant – basic conversion
    // ----------------------------------------------------------------------
    @Test
    public void testToInstant() {
        // 1.5 seconds = 1_500_000_000 nanoseconds
        BigInteger nanos = BigInteger.valueOf(1_500_000_000L);
        Instant expected = Instant.ofEpochSecond(1, 500_000_000);
        Instant actual = BigIntegerConversions.toInstant(nanos, utcConverter());
        assertEquals(expected, actual);
    }

    // ----------------------------------------------------------------------
    // toDate / toSqlDate / toTimestamp – derived from toInstant
    // ----------------------------------------------------------------------
    @Test
    public void testToDate() {
        BigInteger nanos = BigInteger.valueOf(2_000_000_000L); // 2 seconds
        Date expected = Date.from(Instant.ofEpochSecond(2, 0));
        Date actual = BigIntegerConversions.toDate(nanos, utcConverter());
        assertEquals(expected, actual);
    }

    @Test
    public void testToSqlDate() {
        BigInteger nanos = BigInteger.valueOf(86_400_000_000_000L); // exactly one day
        java.sql.Date expected = new java.sql.Date(86_400_000L); // millis in a day
        java.sql.Date actual = BigIntegerConversions.toSqlDate(nanos, utcConverter());
        assertEquals(expected, actual);
    }

    @Test
    public void testToTimestamp() {
        BigInteger nanos = BigInteger.valueOf(3_000_000_001L); // 3.000000001 seconds
        Timestamp expected = Timestamp.from(Instant.ofEpochSecond(3, 1));
        Timestamp actual = BigIntegerConversions.toTimestamp(nanos, utcConverter());
        assertEquals(expected, actual);
    }

    // ----------------------------------------------------------------------
    // toCalendar – nanoseconds to milliseconds, respecting timezone
    // ----------------------------------------------------------------------
    @Test
    public void testToCalendar() {
        // 123.456 seconds => 123456 milliseconds
        BigInteger nanos = BigInteger.valueOf(123_456_000_000L);
        Calendar cal = BigIntegerConversions.toCalendar(nanos, utcConverter());

        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(123_456L, cal.getTimeInMillis());
    }

    // ----------------------------------------------------------------------
    // Zoned/Local/Offset date‑time conversions
    // ----------------------------------------------------------------------
    @Test
    public void testToZonedDateTime() {
        // Epoch nanoseconds = 0 => 1970‑01‑01T00:00Z
        BigInteger nanos = BigInteger.ZERO;
        ZonedDateTime expected = Instant.EPOCH.atZone(ZoneId.of("UTC"));
        ZonedDateTime actual = BigIntegerConversions.toZonedDateTime(nanos, utcConverter());
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDate() {
        // 2020‑02‑29 (leap day) at midnight UTC
        Instant instant = Instant.parse("2020-02-29T00:00:00Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION);
        LocalDate expected = LocalDate.of(2020, 2, 29);
        LocalDate actual = BigIntegerConversions.toLocalDate(nanos, utcConverter());
        assertEquals(expected, actual);
    }

    @Test
    public void testToLocalDateTime() {
        // 2021‑12‑31T23:59:59.123456789Z
        Instant instant = Instant.parse("2021-12-31T23:59:59.123456789Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        LocalDateTime expected = LocalDateTime.of(2021, 12, 31, 23, 59, 59, 123_456_789);
        LocalDateTime actual = BigIntegerConversions.toLocalDateTime(nanos, utcConverter());
        assertEquals(expected, actual);
    }

    @Test
    public void testToOffsetDateTime() {
        // same instant as above, offset should be +00:00
        Instant instant = Instant.parse("2022-01-01T12:34:56.789Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        OffsetDateTime expected = instant.atOffset(ZoneOffset.UTC);
        OffsetDateTime actual = BigIntegerConversions.toOffsetDateTime(nanos, utcConverter());
        assertEquals(expected, actual);
    }

    // ----------------------------------------------------------------------
    // toLocalTime – valid and invalid ranges
    // ----------------------------------------------------------------------
    @Test
    public void testToLocalTime_Zero() {
        BigInteger nanos = BigInteger.ZERO;
        LocalTime expected = LocalTime.MIDNIGHT;
        assertEquals(expected, BigIntegerConversions.toLocalTime(nanos, utcConverter()));
    }

    @Test
    public void testToLocalTime_Max() {
        // 86_399_999_999_999 ns = 23:59:59.999999999
        BigInteger nanos = BigInteger.valueOf(86_399_999_999_999L);
        LocalTime expected = LocalTime.of(23, 59, 59, 999_999_999);
        assertEquals(expected, BigIntegerConversions.toLocalTime(nanos, utcConverter()));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_Negative() {
        BigInteger nanos = new BigInteger("-1");
        BigIntegerConversions.toLocalTime(nanos, utcConverter());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_TooLarge() {
        // 24 hours in nanoseconds – just outside the valid range
        BigInteger nanos = BigInteger.valueOf(86_400_000_000_000L);
        BigIntegerConversions.toLocalTime(nanos, utcConverter());
    }

    // ----------------------------------------------------------------------
    // toDuration – nanoseconds to Duration
    // ----------------------------------------------------------------------
    @Test
    public void testToDuration() {
        // 5 seconds + 250_000_123 nanoseconds
        BigInteger nanos = BigInteger.valueOf(5).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(250_000_123L));
        Duration expected = Duration.ofSeconds(5, 250_000_123);
        Duration actual = BigIntegerConversions.toDuration(nanos, utcConverter());
        assertEquals(expected, actual);
    }
}
