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
import java.util.UUID;

import static org.junit.Assert.*;

public class BigIntegerConversionsTest {

    /** A reusable Converter instance – the default options are sufficient for the tests. */
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    /* -------------------------------------------------------
       1. toBigDecimal
       ------------------------------------------------------- */
    @Test
    public void testToBigDecimal_basic() {
        BigInteger bi = new BigInteger("12345678901234567890");
        BigDecimal expected = new BigDecimal(bi);
        BigDecimal result = BigIntegerConversions.toBigDecimal(bi, CONVERTER);
        assertEquals(expected, result);
    }

    /* -------------------------------------------------------
       2. toUUID
       ------------------------------------------------------- */
    @Test
    public void testToUUID_zero() {
        // 0 -> UUID of all zeros
        UUID expected = new UUID(0L, 0L);
        UUID result = BigIntegerConversions.toUUID(BigInteger.ZERO, CONVERTER);
        assertEquals(expected, result);
    }

    @Test
    public void testToUUID_randomPositive() {
        // Use a known positive value and compare with the UUID built by the same algorithm
        BigInteger bi = new BigInteger("123456789012345678901234567890123456");
        // Build expected UUID manually using the same steps (to verify algorithmic correctness)
        String hex = bi.toString(16);
        StringBuilder sb = new StringBuilder(hex);
        while (sb.length() < 32) sb.insert(0, "0");
        String high = sb.substring(0, 16);
        String low  = sb.substring(16, 32);
        String uuidStr = high.substring(0, 8) + "-" + high.substring(8, 12) + "-" +
                         high.substring(12, 16) + "-" + low.substring(0, 4) + "-" + low.substring(4);
        UUID expected = UUID.fromString(uuidStr);
        UUID result = BigIntegerConversions.toUUID(bi, CONVERTER);
        assertEquals(expected, result);
    }

    @Test
    public void testToUUID_negativeThrows() {
        BigInteger negative = BigInteger.valueOf(-1);
        try {
            BigIntegerConversions.toUUID(negative, CONVERTER);
            fail("Expected IllegalArgumentException for negative BigInteger");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert a negative number"));
        }
    }

    /* -------------------------------------------------------
       3. toDate
       ------------------------------------------------------- */
    @Test
    public void testToDate_basic() {
        // 1_500_000_000 nanoseconds = 1.5 milliseconds -> Date should round down to 1 ms
        BigInteger nanos = BigInteger.valueOf(1_500_000_000L);
        Date result = BigIntegerConversions.toDate(nanos, CONVERTER);
        assertEquals(1L, result.getTime()); // milliseconds
    }

    /* -------------------------------------------------------
       4. toSqlDate
       ------------------------------------------------------- */
    @Test
    public void testToSqlDate_basic() {
        // 2_000_000_000 nanoseconds = 2 milliseconds
        BigInteger nanos = BigInteger.valueOf(2_000_000_000L);
        java.sql.Date result = BigIntegerConversions.toSqlDate(nanos, CONVERTER);
        assertEquals(2L, result.getTime());
    }

    /* -------------------------------------------------------
       5. toTimestamp
       ------------------------------------------------------- */
    @Test
    public void testToTimestamp_basic() {
        // 3_000_000_000 nanoseconds = 3 milliseconds
        BigInteger nanos = BigInteger.valueOf(3_000_000_000L);
        Timestamp ts = BigIntegerConversions.toTimestamp(nanos, CONVERTER);
        assertEquals(3L, ts.getTime());
    }

    /* -------------------------------------------------------
       6. toCalendar
       ------------------------------------------------------- */
    @Test
    public void testToCalendar_basic() {
        // 5 seconds = 5_000_000_000 nanoseconds
        BigInteger nanos = BigInteger.valueOf(5_000_000_000L);
        Calendar cal = BigIntegerConversions.toCalendar(nanos, CONVERTER);
        assertEquals(5_000L, cal.getTimeInMillis());
    }

    /* -------------------------------------------------------
       7. toZonedDateTime
       ------------------------------------------------------- */
    @Test
    public void testToZonedDateTime_basic() {
        // 10 seconds = 10_000_000_000 nanoseconds
        BigInteger nanos = BigInteger.valueOf(10_000_000_000L);
        ZonedDateTime zdt = BigIntegerConversions.toZonedDateTime(nanos, CONVERTER);
        Instant expectedInstant = Instant.ofEpochSecond(10);
        assertEquals(expectedInstant, zdt.toInstant());
        // Zone should be the one from ConverterOptions (default system zone)
        assertEquals(CONVERTER.getOptions().getZoneId(), zdt.getZone());
    }

    /* -------------------------------------------------------
       8. toLocalTime
       ------------------------------------------------------- */
    @Test
    public void testToLocalTime_valid() {
        // 12:34:56.789123456 -> compute nanoseconds of day
        LocalTime lt = LocalTime.of(12, 34, 56, 789_123_456);
        long nanos = lt.toNanoOfDay();
        LocalTime result = BigIntegerConversions.toLocalTime(BigInteger.valueOf(nanos), CONVERTER);
        assertEquals(lt, result);
    }

    @Test
    public void testToLocalTime_negativeThrows() {
        try {
            BigIntegerConversions.toLocalTime(BigInteger.valueOf(-1), CONVERTER);
            fail("Expected IllegalArgumentException for negative nanoseconds");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be >= 0"));
        }
    }

    @Test
    public void testToLocalTime_tooLargeThrows() {
        // One nanosecond beyond the max of a day (86_400_000_000_000 ns)
        BigInteger tooLarge = BigInteger.valueOf(86_400_000_000_001L);
        try {
            BigIntegerConversions.toLocalTime(tooLarge, CONVERTER);
            fail("Expected IllegalArgumentException for out‑of‑range nanoseconds");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be >= 0 && <= 86399999999999"));
        }
    }

    /* -------------------------------------------------------
       9. toLocalDate, toLocalDateTime, toOffsetDateTime
       ------------------------------------------------------- */
    @Test
    public void testDateTimeConversions_consistency() {
        // Use a known epoch nanosecond value: 2021‑03‑14T15:09:26.535897932Z
        Instant instant = Instant.parse("2021-03-14T15:09:26.535897932Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));

        // LocalDate
        LocalDate expectedDate = instant.atZone(CONVERTER.getOptions().getZoneId()).toLocalDate();
        assertEquals(expectedDate, BigIntegerConversions.toLocalDate(nanos, CONVERTER));

        // LocalDateTime
        LocalDateTime expectedDateTime = instant.atZone(CONVERTER.getOptions().getZoneId()).toLocalDateTime();
        assertEquals(expectedDateTime, BigIntegerConversions.toLocalDateTime(nanos, CONVERTER));

        // OffsetDateTime
        OffsetDateTime expectedOffset = instant.atOffset(CONVERTER.getOptions().getZoneId().getRules().getOffset(instant));
        assertEquals(expectedOffset, BigIntegerConversions.toOffsetDateTime(nanos, CONVERTER));
    }

    /* -------------------------------------------------------
       10. toInstant
       ------------------------------------------------------- */
    @Test
    public void testToInstant_basic() {
        Instant now = Instant.now();
        BigInteger nanos = BigInteger.valueOf(now.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(now.getNano()));
        Instant result = BigIntegerConversions.toInstant(nanos, CONVERTER);
        assertEquals(now, result);
    }

    /* -------------------------------------------------------
       11. toDuration
       ------------------------------------------------------- */
    @Test
    public void testToDuration_basic() {
        // Duration of 2 days, 3 hours, 4 minutes, 5 seconds, 6 nanoseconds
        Duration dur = Duration.ofDays(2)
                .plusHours(3)
                .plusMinutes(4)
                .plusSeconds(5)
                .plusNanos(6);
        BigInteger nanos = BigInteger.valueOf(dur.getSeconds()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(dur.getNano()));
        Duration result = BigIntegerConversions.toDuration(nanos, CONVERTER);
        assertEquals(dur, result);
    }

    /* -------------------------------------------------------
       12. Edge Cases for large values (overflow check)
       ------------------------------------------------------- */
    @Test
    public void testToInstant_largeValueWithinLongRange() {
        // Seconds close to Long.MAX_VALUE but still safely convertible
        long maxSafeSeconds = Long.MAX_VALUE / 2;
        BigInteger nanos = BigInteger.valueOf(maxSafeSeconds).multiply(BigIntegerConversions.BILLION);
        Instant result = BigIntegerConversions.toInstant(nanos, CONVERTER);
        assertEquals(maxSafeSeconds, result.getEpochSecond());
        assertEquals(0, result.getNano());
    }

    @Test
    public void testToDuration_largeValue() {
        // Very large duration (e.g., 10^12 seconds)
        BigInteger seconds = BigInteger.valueOf(1_000_000_000_000L);
        BigInteger nanos = seconds.multiply(BigIntegerConversions.BILLION);
        Duration result = BigIntegerConversions.toDuration(nanos, CONVERTER);
        assertEquals(seconds.longValue(), result.getSeconds());
        assertEquals(0, result.getNano());
    }
}
