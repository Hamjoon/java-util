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

    /** Helper that builds a Converter with default options (the library supplies a no‑arg constructor for the options). */
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    // -------------------------------------------------------------------------
    // 1. toBigDecimal
    // -------------------------------------------------------------------------
    @Test
    public void testToBigDecimal_basic() {
        Converter conv = defaultConverter();
        BigInteger src = new BigInteger("12345678901234567890");
        BigDecimal result = BigIntegerConversions.toBigDecimal(src, conv);
        assertEquals(new BigDecimal(src), result);
    }

    // -------------------------------------------------------------------------
    // 2. toUUID
    // -------------------------------------------------------------------------
    @Test
    public void testToUUID_zero() {
        Converter conv = defaultConverter();
        BigInteger src = BigInteger.ZERO;
        UUID uuid = BigIntegerConversions.toUUID(src, conv);
        assertEquals(new UUID(0L, 0L), uuid);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_negativeNumberThrows() {
        Converter conv = defaultConverter();
        BigInteger src = BigInteger.valueOf(-1);
        // Should throw IllegalArgumentException because UUID cannot be built from a negative number
        BigIntegerConversions.toUUID(src, conv);
    }

    // -------------------------------------------------------------------------
    // 3. toDate, toSqlDate, toTimestamp
    // -------------------------------------------------------------------------
    @Test
    public void testToDate_andRelatedTypes() {
        Converter conv = defaultConverter();

        // 1 second = 1_000_000_000 nanoseconds
        BigInteger nanos = BigInteger.valueOf(1_000_000_000L);
        Instant expectedInstant = Instant.ofEpochSecond(1, 0);
        long expectedMillis = expectedInstant.toEpochMilli();

        Date date = BigIntegerConversions.toDate(nanos, conv);
        assertEquals(expectedMillis, date.getTime());

        java.sql.Date sqlDate = BigIntegerConversions.toSqlDate(nanos, conv);
        assertEquals(expectedMillis, sqlDate.getTime());

        Timestamp ts = BigIntegerConversions.toTimestamp(nanos, conv);
        assertEquals(expectedMillis, ts.getTime());
        assertEquals(0, ts.getNanos()); // nanos part is zero for whole‑second value
    }

    // -------------------------------------------------------------------------
    // 4. toCalendar
    // -------------------------------------------------------------------------
    @Test
    public void testToCalendar_basic() {
        Converter conv = defaultConverter();

        // Choose a value that is not a whole‑second to verify the division by 1_000_000 (nanoseconds → milliseconds)
        long millis = 1_618_034_567_890L; // arbitrary epoch ms
        BigInteger nanos = BigInteger.valueOf(millis).multiply(BigInteger.valueOf(1_000_000L));

        Calendar cal = BigIntegerConversions.toCalendar(nanos, conv);
        assertEquals(millis, cal.getTimeInMillis());
        // Verify that the calendar uses the time‑zone from the converter options
        assertEquals(conv.getOptions().getTimeZone(), cal.getTimeZone());
    }

    // -------------------------------------------------------------------------
    // 5. toZonedDateTime
    // -------------------------------------------------------------------------
    @Test
    public void testToZonedDateTime_basic() {
        Converter conv = defaultConverter();

        // 2021‑04‑01T12:34:56.789Z in nanoseconds
        Instant instant = Instant.parse("2021-04-01T12:34:56.789Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));

        ZonedDateTime zdt = BigIntegerConversions.toZonedDateTime(nanos, conv);
        assertEquals(instant, zdt.toInstant());
        assertEquals(conv.getOptions().getZoneId(), zdt.getZone());
    }

    // -------------------------------------------------------------------------
    // 6. toLocalTime
    // -------------------------------------------------------------------------
    @Test
    public void testToLocalTime_midnight() {
        Converter conv = defaultConverter();
        BigInteger nanos = BigInteger.ZERO; // 00:00:00.000000000
        LocalTime lt = BigIntegerConversions.toLocalTime(nanos, conv);
        assertEquals(LocalTime.MIDNIGHT, lt);
    }

    @Test
    public void testToLocalTime_endOfDay() {
        Converter conv = defaultConverter();
        // 23:59:59.999999999 = (24h * 60m * 60s * 1_000_000_000) - 1
        BigInteger maxNanos = BigInteger.valueOf(24L).multiply(BigInteger.valueOf(60L))
                .multiply(BigInteger.valueOf(60L)).multiply(BigIntegerConversions.BILLION)
                .subtract(BigInteger.ONE);
        LocalTime lt = BigIntegerConversions.toLocalTime(maxNanos, conv);
        assertEquals(LocalTime.of(23, 59, 59, 999_999_999), lt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_negativeThrows() {
        Converter conv = defaultConverter();
        BigInteger negative = BigInteger.valueOf(-1);
        BigIntegerConversions.toLocalTime(negative, conv);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_tooLargeThrows() {
        Converter conv = defaultConverter();
        // One nanosecond beyond the maximum allowed value
        BigInteger tooBig = BigInteger.valueOf(24L).multiply(BigInteger.valueOf(60L))
                .multiply(BigInteger.valueOf(60L)).multiply(BigIntegerConversions.BILLION);
        BigIntegerConversions.toLocalTime(tooBig, conv);
    }

    // -------------------------------------------------------------------------
    // 7. toLocalDate, toLocalDateTime, toOffsetDateTime
    // -------------------------------------------------------------------------
    @Test
    public void testDateTimeConversions() {
        Converter conv = defaultConverter();

        Instant instant = Instant.parse("2022-12-31T23:45:00Z");
        BigInteger nanos = BigInteger.valueOf(instant.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(instant.getNano()));

        LocalDate ld = BigIntegerConversions.toLocalDate(nanos, conv);
        assertEquals(LocalDate.of(2022, 12, 31), ld);

        LocalDateTime ldt = BigIntegerConversions.toLocalDateTime(nanos, conv);
        assertEquals(LocalDateTime.ofInstant(instant, conv.getOptions().getZoneId()), ldt);

        OffsetDateTime odt = BigIntegerConversions.toOffsetDateTime(nanos, conv);
        assertEquals(OffsetDateTime.ofInstant(instant, conv.getOptions().getZoneId()), odt);
    }

    // -------------------------------------------------------------------------
    // 8. toInstant
    // -------------------------------------------------------------------------
    @Test
    public void testToInstant_basic() {
        Converter conv = defaultConverter();

        Instant expected = Instant.parse("2000-01-01T00:00:00.123456789Z");
        BigInteger nanos = BigInteger.valueOf(expected.getEpochSecond()).multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(expected.getNano()));

        Instant result = BigIntegerConversions.toInstant(nanos, conv);
        assertEquals(expected, result);
    }

    // -------------------------------------------------------------------------
    // 9. toDuration
    // -------------------------------------------------------------------------
    @Test
    public void testToDuration_basic() {
        Converter conv = defaultConverter();

        Duration expected = Duration.ofDays(2).plusHours(5).plusMinutes(30).plusNanos(123456789);
        long totalNanos = expected.getSeconds() * 1_000_000_000L + expected.getNano();
        BigInteger nanos = BigInteger.valueOf(totalNanos);

        Duration result = BigIntegerConversions.toDuration(nanos, conv);
        assertEquals(expected, result);
    }

    // -------------------------------------------------------------------------
    // 10. Edge case: very large positive nanoseconds (beyond long range)
    // -------------------------------------------------------------------------
    @Test
    public void testToInstant_veryLargeValue() {
        Converter conv = defaultConverter();

        // Use a value that exceeds Long.MAX_VALUE seconds but still fits in BigInteger
        BigInteger hugeSeconds = BigInteger.valueOf(Long.MAX_VALUE).add(BigInteger.ONE);
        BigInteger nanos = hugeSeconds.multiply(BigIntegerConversions.BILLION); // no extra nanos

        Instant instant = BigIntegerConversions.toInstant(nanos, conv);
        assertEquals(hugeSeconds.longValueExact(), instant.getEpochSecond());
        assertEquals(0, instant.getNano());
    }

    // -------------------------------------------------------------------------
    // 11. Edge case: negative nanoseconds for Instant/Duration (allowed)
    // -------------------------------------------------------------------------
    @Test
    public void testToInstant_negativeNanos() {
        Converter conv = defaultConverter();

        // -1.5 seconds = -1 second and -500_000_000 nanos (Instant normalises)
        BigInteger nanos = BigInteger.valueOf(-1_500_000_000L);
        Instant instant = BigIntegerConversions.toInstant(nanos, conv);
        assertEquals(-2, instant.getEpochSecond());
        assertEquals(500_000_000, instant.getNano());
    }
}
