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

    /**
     * Helper that creates a {@link Converter} whose {@link ConverterOptions}
     * is forced to use UTC for both {@link java.util.TimeZone} and {@link ZoneId}.
     */
    private static Converter createUtcConverter() {
        // Ensure the JVM defaults are UTC – the ConverterOptions constructor (if any)
        // typically copies the current defaults.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // Create a fresh options instance – we assume a public no‑arg constructor exists.
        ConverterOptions options = new ConverterOptions();
        // Force the options to UTC via reflection (in case the default is not UTC).
        try {
            java.lang.reflect.Field tzField = options.getClass().getDeclaredField("timeZone");
            tzField.setAccessible(true);
            tzField.set(options, TimeZone.getTimeZone("UTC"));

            java.lang.reflect.Field zidField = options.getClass().getDeclaredField("zoneId");
            zidField.setAccessible(true);
            zidField.set(options, ZoneId.of("UTC"));
        } catch (Exception ignored) {
            // If the fields do not exist, we rely on the defaults we set above.
        }
        return new Converter(options);
    }

    @Test
    public void testToBigDecimal() {
        Converter converter = createUtcConverter();
        BigInteger bi = new BigInteger("12345678901234567890");
        BigDecimal expected = new BigDecimal(bi);
        assertEquals(expected, BigIntegerConversions.toBigDecimal(bi, converter));
    }

    @Test
    public void testToUUIDZero() {
        Converter converter = createUtcConverter();
        BigInteger zero = BigInteger.ZERO;
        UUID expected = new UUID(0L, 0L);
        assertEquals(expected, BigIntegerConversions.toUUID(zero, converter));
    }

    @Test
    public void testToUUIDFromHexString() {
        Converter converter = createUtcConverter();
        // 32‑hex‑digit value: 12345678-90ab-cdef-1234-567890abcdef
        String hex = "1234567890abcdef1234567890abcdef";
        BigInteger bi = new BigInteger(hex, 16);
        UUID expected = UUID.fromString("12345678-90ab-cdef-1234-567890abcdef");
        assertEquals(expected, BigIntegerConversions.toUUID(bi, converter));
    }

    @Test
    public void testToUUIDNegativeThrows() {
        Converter converter = createUtcConverter();
        BigInteger negative = new BigInteger("-1");
        try {
            BigIntegerConversions.toUUID(negative, converter);
            fail("Expected IllegalArgumentException for negative BigInteger");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert a negative number"));
        }
    }

    @Test
    public void testToInstant() {
        Converter converter = createUtcConverter();
        // 5 seconds + 123,456,789 nanoseconds
        BigInteger nanos = BigInteger.valueOf(5L).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(123_456_789L));
        Instant expected = Instant.ofEpochSecond(5L, 123_456_789L);
        assertEquals(expected, BigIntegerConversions.toInstant(nanos, converter));
    }

    @Test
    public void testToDateAndSqlDateAndTimestamp() {
        Converter converter = createUtcConverter();
        // 1,600,000,000 seconds (approx 2020‑09‑13T12:26:40Z) with zero nanos
        BigInteger nanos = BigInteger.valueOf(1_600_000_000L).multiply(BigIntegerConversions.BILLION);
        Instant instant = Instant.ofEpochSecond(1_600_000_000L);
        Date expectedDate = Date.from(instant);
        java.sql.Date expectedSqlDate = new java.sql.Date(instant.toEpochMilli());
        Timestamp expectedTimestamp = Timestamp.from(instant);

        assertEquals(expectedDate, BigIntegerConversions.toDate(nanos, converter));
        assertEquals(expectedSqlDate, BigIntegerConversions.toSqlDate(nanos, converter));
        assertEquals(expectedTimestamp, BigIntegerConversions.toTimestamp(nanos, converter));
    }

    @Test
    public void testToCalendarUtc() {
        Converter converter = createUtcConverter();
        // 2,500 milliseconds = 2.5 seconds
        BigInteger nanos = BigInteger.valueOf(2_500_000_000L);
        Calendar cal = BigIntegerConversions.toCalendar(nanos, converter);
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(2L, cal.getTimeInMillis()); // 2,500,000,000 ns / 1_000_000 = 2 ms (integer division)
    }

    @Test
    public void testToZonedDateTime() {
        Converter converter = createUtcConverter();
        BigInteger nanos = BigInteger.valueOf(10L).multiply(BigIntegerConversions.BILLION); // 10 seconds
        ZonedDateTime zdt = BigIntegerConversions.toZonedDateTime(nanos, converter);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(Instant.ofEpochSecond(10L), zdt.toInstant());
    }

    @Test
    public void testToLocalTimeValid() {
        Converter converter = createUtcConverter();
        // 12:34:56.789012345
        long secondsOfDay = (12 * 3600) + (34 * 60) + 56;
        long nanosOfDay = secondsOfDay * 1_000_000_000L + 789_012_345L;
        BigInteger bi = BigInteger.valueOf(nanosOfDay);
        LocalTime expected = LocalTime.of(12, 34, 56, 789_012_345);
        assertEquals(expected, BigIntegerConversions.toLocalTime(bi, converter));
    }

    @Test
    public void testToLocalTimeMidnight() {
        Converter converter = createUtcConverter();
        BigInteger zero = BigInteger.ZERO;
        assertEquals(LocalTime.MIDNIGHT, BigIntegerConversions.toLocalTime(zero, converter));
    }

    @Test
    public void testToLocalTimeOutOfRangeNegative() {
        Converter converter = createUtcConverter();
        BigInteger negative = new BigInteger("-1");
        try {
            BigIntegerConversions.toLocalTime(negative, converter);
            fail("Expected IllegalArgumentException for negative nanos");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be >= 0"));
        }
    }

    @Test
    public void testToLocalTimeOutOfRangeTooLarge() {
        Converter converter = createUtcConverter();
        // 86,400,000,000,000 nanoseconds = exactly one day (invalid, max is 86,399,999,999,999)
        BigInteger oneDay = BigInteger.valueOf(86_400_000_000_000L);
        try {
            BigIntegerConversions.toLocalTime(oneDay, converter);
            fail("Expected IllegalArgumentException for nanos >= 24h");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be >= 0"));
        }
    }

    @Test
    public void testToLocalDateAndDateTimeAndOffsetDateTime() {
        Converter converter = createUtcConverter();
        // 2021‑03‑14T15:09:26Z  => epoch seconds 1615734566
        BigInteger nanos = BigInteger.valueOf(1_615_734_566L).multiply(BigIntegerConversions.BILLION);
        ZonedDateTime zdt = BigIntegerConversions.toZonedDateTime(nanos, converter);
        assertEquals(LocalDate.of(2021, 3, 14), BigIntegerConversions.toLocalDate(nanos, converter));
        assertEquals(LocalDateTime.of(2021, 3, 14, 15, 9, 26), BigIntegerConversions.toLocalDateTime(nanos, converter));
        assertEquals(OffsetDateTime.ofInstant(Instant.ofEpochSecond(1_615_734_566L), ZoneId.of("UTC")), 
                     BigIntegerConversions.toOffsetDateTime(nanos, converter));
    }

    @Test
    public void testToDuration() {
        Converter converter = createUtcConverter();
        // 123 seconds + 456,789,012 nanoseconds
        BigInteger nanos = BigInteger.valueOf(123L).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(456_789_012L));
        Duration expected = Duration.ofSeconds(123L, 456_789_012L);
        assertEquals(expected, BigIntegerConversions.toDuration(nanos, converter));
    }
}
