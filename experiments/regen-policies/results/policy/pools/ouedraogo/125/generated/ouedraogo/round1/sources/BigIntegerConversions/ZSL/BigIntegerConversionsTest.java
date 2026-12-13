package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Before;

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

    private Converter converter;
    private ZoneId defaultZoneId;
    private TimeZone defaultTimeZone;

    @Before
    public void setUp() {
        // Assuming ConverterOptions has a public no‑arg constructor that provides sensible defaults
        ConverterOptions options = new ConverterOptions();
        converter = new Converter(options);
        defaultZoneId = options.getZoneId();
        defaultTimeZone = options.getTimeZone();
    }

    // ------------------------------------------------------------------------
    // toBigDecimal
    // ------------------------------------------------------------------------
    @Test
    public void testToBigDecimal() {
        BigInteger bi = new BigInteger("12345678901234567890");
        BigDecimal expected = new BigDecimal(bi);
        BigDecimal result = BigIntegerConversions.toBigDecimal(bi, converter);
        assertEquals("BigDecimal conversion must match", expected, result);
    }

    // ------------------------------------------------------------------------
    // toUUID
    // ------------------------------------------------------------------------
    @Test
    public void testToUUID_ValidPositiveNumber() {
        // Use a known UUID string
        String uuidString = "123e4567-e89b-12d3-a456-426655440000";
        UUID expected = UUID.fromString(uuidString);

        // Strip hyphens and parse as a 128‑bit unsigned integer
        String hex = uuidString.replace("-", "");
        BigInteger bi = new BigInteger(hex, 16);

        UUID result = BigIntegerConversions.toUUID(bi, converter);
        assertEquals("UUID conversion must produce the original UUID", expected, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_NegativeNumberThrows() {
        BigInteger negative = BigInteger.valueOf(-1);
        BigIntegerConversions.toUUID(negative, converter);
    }

    // ------------------------------------------------------------------------
    // toInstant (used by many other methods)
    // ------------------------------------------------------------------------
    @Test
    public void testToInstant() {
        Instant now = Instant.now().truncatedTo(ChronoUnit.NANOS);
        BigInteger nanos = BigInteger.valueOf(now.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(now.getNano()));

        Instant result = BigIntegerConversions.toInstant(nanos, converter);
        assertEquals("Instant conversion must be equal", now, result);
    }

    // ------------------------------------------------------------------------
    // toDate
    // ------------------------------------------------------------------------
    @Test
    public void testToDate() {
        Instant instant = Instant.parse("2023-01-02T03:04:05.123456789Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));

        Date expected = Date.from(instant);
        Date result = BigIntegerConversions.toDate(nanos, converter);
        assertEquals("Date conversion must match Instant", expected, result);
    }

    // ------------------------------------------------------------------------
    // toSqlDate
    // ------------------------------------------------------------------------
    @Test
    public void testToSqlDate() {
        Instant instant = Instant.parse("2021-12-31T23:59:59.000Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION);

        java.sql.Date expected = java.sql.Date.from(instant);
        java.sql.Date result = BigIntegerConversions.toSqlDate(nanos, converter);
        assertEquals("SQL Date conversion must match", expected, result);
    }

    // ------------------------------------------------------------------------
    // toTimestamp
    // ------------------------------------------------------------------------
    @Test
    public void testToTimestamp() {
        Instant instant = Instant.parse("2000-01-01T00:00:00.999999999Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));

        Timestamp expected = Timestamp.from(instant);
        Timestamp result = BigIntegerConversions.toTimestamp(nanos, converter);
        assertEquals("Timestamp conversion must match", expected, result);
    }

    // ------------------------------------------------------------------------
    // toCalendar
    // ------------------------------------------------------------------------
    @Test
    public void testToCalendar() {
        // Choose a moment with a known epoch milli value
        long epochMilli = 1_600_000_123_456L; // arbitrary
        BigInteger nanos = BigInteger.valueOf(epochMilli).multiply(BigIntegerConversions.MILLION);

        Calendar cal = BigIntegerConversions.toCalendar(nanos, converter);
        assertEquals("Calendar millis must match", epochMilli, cal.getTimeInMillis());
        assertEquals("Calendar timezone must be the one from options", defaultTimeZone, cal.getTimeZone());
    }

    // ------------------------------------------------------------------------
    // toZonedDateTime
    // ------------------------------------------------------------------------
    @Test
    public void testToZonedDateTime() {
        Instant instant = Instant.parse("2022-05-04T12:34:56.789Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));

        ZonedDateTime expected = instant.atZone(defaultZoneId);
        ZonedDateTime result = BigIntegerConversions.toZonedDateTime(nanos, converter);
        assertEquals("ZonedDateTime conversion must match", expected, result);
    }

    // ------------------------------------------------------------------------
    // toLocalTime
    // ------------------------------------------------------------------------
    @Test
    public void testToLocalTime_Valid() {
        // 10:15:30.123456789
        long nanosOfDay = ((10L * 3600) + (15L * 60) + 30L) * 1_000_000_000L + 123_456_789L;
        BigInteger bi = BigInteger.valueOf(nanosOfDay);

        LocalTime expected = LocalTime.of(10, 15, 30, 123_456_789);
        LocalTime result = BigIntegerConversions.toLocalTime(bi, converter);
        assertEquals("LocalTime conversion must match", expected, result);
    }

    @Test
    public void testToLocalTime_NegativeThrows() {
        BigInteger negative = BigInteger.valueOf(-1);
        try {
            BigIntegerConversions.toLocalTime(negative, converter);
            fail("Expected IllegalArgumentException for negative nanos");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be >= 0"));
        }
    }

    @Test
    public void testToLocalTime_TooLargeThrows() {
        // One nanosecond beyond a day
        BigInteger tooLarge = BigInteger.valueOf(86_400_000_000_000L);
        try {
            BigIntegerConversions.toLocalTime(tooLarge, converter);
            fail("Expected IllegalArgumentException for out‑of‑range nanos");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be >= 0 && <= 86399999999999"));
        }
    }

    // ------------------------------------------------------------------------
    // toLocalDate
    // ------------------------------------------------------------------------
    @Test
    public void testToLocalDate() {
        LocalDate expected = LocalDate.of(2020, Month.FEBRUARY, 29);
        ZonedDateTime zdt = expected.atStartOfDay(defaultZoneId);
        Instant instant = zdt.toInstant();
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION);

        LocalDate result = BigIntegerConversions.toLocalDate(nanos, converter);
        assertEquals("LocalDate conversion must match", expected, result);
    }

    // ------------------------------------------------------------------------
    // toLocalDateTime
    // ------------------------------------------------------------------------
    @Test
    public void testToLocalDateTime() {
        LocalDateTime expected = LocalDateTime.of(1999, 12, 31, 23, 59, 59, 999_000_000);
        ZonedDateTime zdt = expected.atZone(defaultZoneId);
        Instant instant = zdt.toInstant();
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));

        LocalDateTime result = BigIntegerConversions.toLocalDateTime(nanos, converter);
        assertEquals("LocalDateTime conversion must match", expected, result);
    }

    // ------------------------------------------------------------------------
    // toOffsetDateTime
    // ------------------------------------------------------------------------
    @Test
    public void testToOffsetDateTime() {
        OffsetDateTime expected = OffsetDateTime.of(2015, 6, 30, 12, 0, 0, 0, ZoneOffset.ofHours(-5));
        // Convert to Instant, then to nanos
        Instant instant = expected.toInstant();
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));

        OffsetDateTime result = BigIntegerConversions.toOffsetDateTime(nanos, converter);
        assertEquals("OffsetDateTime conversion must match", expected, result);
    }

    // ------------------------------------------------------------------------
    // toDuration
    // ------------------------------------------------------------------------
    @Test
    public void testToDuration() {
        Duration expected = Duration.ofDays(2).plusHours(3).plusMinutes(4).plusSeconds(5).plusNanos(678_901_234);
        long totalNanos = expected.getSeconds() * 1_000_000_000L + expected.getNano();
        BigInteger nanos = BigInteger.valueOf(totalNanos);

        Duration result = BigIntegerConversions.toDuration(nanos, converter);
        assertEquals("Duration conversion must match", expected, result);
    }
}
