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

    /** Helper creates a Converter that works in UTC – the safest zone for deterministic tests. */
    private static Converter utcConverter() {
        ConverterOptions options = new ConverterOptions();
        // The real library provides setters – we assume they exist.
        options.setTimeZone(TimeZone.getTimeZone("UTC"));
        options.setZoneId(ZoneId.of("UTC"));
        return new Converter(options);
    }

    @Test
    public void testToBigDecimal() {
        BigInteger bi = new BigInteger("12345678901234567890");
        BigDecimal expected = new BigDecimal(bi);
        BigDecimal actual = BigIntegerConversions.toBigDecimal(bi, utcConverter());
        assertEquals(expected, actual);
    }

    @Test
    public void testToUUID_PositiveNumber() {
        // 128‑bit positive number
        BigInteger bi = new BigInteger("1234567890abcdef1234567890abcdef", 16);
        UUID uuid = BigIntegerConversions.toUUID(bi, utcConverter());

        // Build expected string manually (same algorithm as the method)
        String hex = bi.toString(16);
        while (hex.length() < 32) hex = "0" + hex;
        String high = hex.substring(0, 16);
        String low = hex.substring(16);
        String expectedString = high.substring(0, 8) + "-" +
                high.substring(8, 12) + "-" +
                high.substring(12, 16) + "-" +
                low.substring(0, 4) + "-" +
                low.substring(4);
        assertEquals(UUID.fromString(expectedString), uuid);
    }

    @Test
    public void testToUUID_NegativeNumberThrows() {
        BigInteger negative = new BigInteger("-1");
        try {
            BigIntegerConversions.toUUID(negative, utcConverter());
            fail("Expected IllegalArgumentException for negative BigInteger");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("negative number"));
        }
    }

    @Test
    public void testToUUID_PadsWithLeadingZeros() {
        // Small number that needs padding to 32 hex chars
        BigInteger bi = BigInteger.valueOf(0x1L);
        UUID uuid = BigIntegerConversions.toUUID(bi, utcConverter());

        // Expected UUID is all zeros except the last digit = 1
        String expected = "00000000-0000-0000-0000-000000000001";
        assertEquals(UUID.fromString(expected), uuid);
    }

    @Test
    public void testToInstantAndDateConversions() {
        // 2.5 seconds = 2_500_000_000 nanoseconds
        BigInteger nanos = BigInteger.valueOf(2_500_000_000L);
        Instant instant = BigIntegerConversions.toInstant(nanos, utcConverter());
        assertEquals(2L, instant.getEpochSecond());
        assertEquals(500_000_000, instant.getNano());

        Date date = BigIntegerConversions.toDate(nanos, utcConverter());
        assertEquals(Date.from(instant), date);

        java.sql.Date sqlDate = BigIntegerConversions.toSqlDate(nanos, utcConverter());
        // sqlDate drops the time‑of‑day; it should be epoch day 0 (1970‑01‑01)
        assertEquals(0L, sqlDate.getTime());

        Timestamp timestamp = BigIntegerConversions.toTimestamp(nanos, utcConverter());
        assertEquals(instant, timestamp.toInstant());
    }

    @Test
    public void testToCalendar() {
        // 1,234,567,890,123,456,789 nanoseconds = 1,234,567,890,123 ms
        BigInteger nanos = new BigInteger("1234567890123456789");
        Calendar cal = BigIntegerConversions.toCalendar(nanos, utcConverter());

        long expectedMillis = nanos.divide(BigIntegerConversions.MILLION).longValue();
        assertEquals(expectedMillis, cal.getTimeInMillis());
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test
    public void testToZonedDateTime() {
        // 3 seconds = 3_000_000_000 nanoseconds
        BigInteger nanos = BigInteger.valueOf(3_000_000_000L);
        ZonedDateTime zdt = BigIntegerConversions.toZonedDateTime(nanos, utcConverter());

        Instant expectedInstant = Instant.ofEpochSecond(3);
        ZonedDateTime expected = expectedInstant.atZone(ZoneId.of("UTC"));
        assertEquals(expected, zdt);
    }

    @Test
    public void testToLocalTime_Valid() {
        // 10:15:30.123456789 = 10*3600 + 15*60 + 30 seconds + 123456789 nanos
        long nanosOfDay = ((10 * 3600) + (15 * 60) + 30) * 1_000_000_000L + 123_456_789L;
        BigInteger bi = BigInteger.valueOf(nanosOfDay);
        LocalTime lt = BigIntegerConversions.toLocalTime(bi, utcConverter());

        LocalTime expected = LocalTime.of(10, 15, 30, 123_456_789);
        assertEquals(expected, lt);
    }

    @Test
    public void testToLocalTime_NegativeThrows() {
        BigInteger negative = BigInteger.valueOf(-1);
        try {
            BigIntegerConversions.toLocalTime(negative, utcConverter());
            fail("Expected IllegalArgumentException for negative nanoseconds");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be >= 0"));
        }
    }

    @Test
    public void testToLocalTime_TooLargeThrows() {
        // 24 hours = 86_400_000_000_000 nanoseconds (exclusive upper bound)
        BigInteger tooLarge = BigInteger.valueOf(86_400_000_000_000L);
        try {
            BigIntegerConversions.toLocalTime(tooLarge, utcConverter());
            fail("Expected IllegalArgumentException for nanoseconds exceeding a day");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be >= 0 && <= 86399999999999"));
        }
    }

    @Test
    public void testToLocalDate() {
        // Epoch nanoseconds for 2022‑03‑14T12:34:56Z
        Instant instant = Instant.parse("2022-03-14T12:34:56Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        LocalDate ld = BigIntegerConversions.toLocalDate(nanos, utcConverter());
        assertEquals(LocalDate.of(2022, 3, 14), ld);
    }

    @Test
    public void testToLocalDateTime() {
        Instant instant = Instant.parse("1999-12-31T23:59:59.999999999Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));
        LocalDateTime ldt = BigIntegerConversions.toLocalDateTime(nanos, utcConverter());
        assertEquals(LocalDateTime.of(1999, 12, 31, 23, 59, 59, 999_999_999), ldt);
    }

    @Test
    public void testToOffsetDateTime() {
        Instant instant = Instant.parse("2000-01-01T00:00:00Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION);
        OffsetDateTime odt = BigIntegerConversions.toOffsetDateTime(nanos, utcConverter());
        assertEquals(OffsetDateTime.ofInstant(instant, ZoneOffset.UTC), odt);
    }

    @Test
    public void testToInstant_EdgeCases() {
        // Zero nanoseconds
        BigInteger zero = BigInteger.ZERO;
        Instant iZero = BigIntegerConversions.toInstant(zero, utcConverter());
        assertEquals(Instant.EPOCH, iZero);

        // Large value: 2^63 nanoseconds (about 9,223 seconds)
        BigInteger large = BigInteger.ONE.shiftLeft(63);
        Instant iLarge = BigIntegerConversions.toInstant(large, utcConverter());
        BigInteger[] parts = large.divideAndRemainder(BigIntegerConversions.BILLION);
        assertEquals(parts[0].longValue(), iLarge.getEpochSecond());
        assertEquals(parts[1].intValue(), iLarge.getNano());
    }

    @Test
    public void testToDuration() {
        // 5 seconds and 250 milliseconds = 5_250_000_000 nanoseconds
        BigInteger nanos = BigInteger.valueOf(5_250_000_000L);
        Duration d = BigIntegerConversions.toDuration(nanos, utcConverter());
        assertEquals(Duration.ofSeconds(5, 250_000_000), d);
    }

    @Test
    public void testToDuration_LargeValue() {
        // 1 day = 86_400 seconds = 86_400_000_000_000 nanoseconds
        BigInteger nanos = BigInteger.valueOf(86_400_000_000_000L);
        Duration d = BigIntegerConversions.toDuration(nanos, utcConverter());
        assertEquals(Duration.ofDays(1), d);
    }
}
