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

    /** Helper to create a Converter with UTC options (the default options are assumed to be UTC). */
    private static Converter createUtcConverter() {
        // The real ConverterOptions class is not shown; we assume its default constructor sets UTC.
        // If the class provides setters, they can be called here. For the purpose of these tests,
        // the default instance is sufficient because the conversion methods only rely on the
        // time‑zone / zone‑id supplied by the options.
        return new Converter(new ConverterOptions());
    }

    // ------------------------------------------------------------------------
    //  List of package‑private static methods (treated as “public” for testing)
    // ------------------------------------------------------------------------
    // static BigDecimal toBigDecimal(Object from, Converter converter)
    // static UUID toUUID(Object from, Converter converter)
    // static Date toDate(Object from, Converter converter)
    // static java.sql.Date toSqlDate(Object from, Converter converter)
    // static Timestamp toTimestamp(Object from, Converter converter)
    // static Calendar toCalendar(Object from, Converter converter)
    // static ZonedDateTime toZonedDateTime(Object from, Converter converter)
    // static LocalTime toLocalTime(Object from, Converter converter)
    // static LocalDate toLocalDate(Object from, Converter converter)
    // static LocalDateTime toLocalDateTime(Object from, Converter converter)
    // static OffsetDateTime toOffsetDateTime(Object from, Converter converter)
    // static Instant toInstant(Object from, Converter converter)
    // static Duration toDuration(Object from, Converter converter)

    // ---------------------------
    //  Basic functionality tests
    // ---------------------------

    @Test
    public void testToBigDecimal() {
        Converter conv = createUtcConverter();
        BigInteger bi = BigInteger.valueOf(12345);
        BigDecimal result = BigIntegerConversions.toBigDecimal(bi, conv);
        assertEquals(new BigDecimal(bi), result);
    }

    @Test
    public void testToUUID_Zero() {
        Converter conv = createUtcConverter();
        BigInteger zero = BigInteger.ZERO;
        UUID uuid = BigIntegerConversions.toUUID(zero, conv);
        assertEquals(new UUID(0L, 0L), uuid);
    }

    @Test
    public void testToUUID_NonZero() {
        Converter conv = createUtcConverter();
        // 0x1234567890abcdef1234567890abcdef (128‑bit value)
        BigInteger big = new BigInteger("1234567890abcdef1234567890abcdef", 16);
        UUID uuid = BigIntegerConversions.toUUID(big, conv);
        assertEquals(UUID.fromString("12345678-90ab-cdef-1234-567890abcdef"), uuid);
    }

    @Test
    public void testToDate_Epoch() {
        Converter conv = createUtcConverter();
        BigInteger epochNanos = BigInteger.ZERO;
        Date date = BigIntegerConversions.toDate(epochNanos, conv);
        assertEquals(Date.from(Instant.EPOCH), date);
    }

    @Test
    public void testToSqlDate_Epoch() {
        Converter conv = createUtcConverter();
        BigInteger epochNanos = BigInteger.ZERO;
        java.sql.Date sqlDate = BigIntegerConversions.toSqlDate(epochNanos, conv);
        assertEquals(new java.sql.Date(0L), sqlDate);
    }

    @Test
    public void testToTimestamp_Epoch() {
        Converter conv = createUtcConverter();
        BigInteger epochNanos = BigInteger.ZERO;
        Timestamp ts = BigIntegerConversions.toTimestamp(epochNanos, conv);
        assertEquals(Timestamp.from(Instant.EPOCH), ts);
    }

    @Test
    public void testToCalendar_Epoch() {
        Converter conv = createUtcConverter();
        BigInteger epochNanos = BigInteger.ZERO;
        Calendar cal = BigIntegerConversions.toCalendar(epochNanos, conv);
        assertEquals(0L, cal.getTimeInMillis());
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test
    public void testToCalendar_NonZero() {
        Converter conv = createUtcConverter();
        // 1,500,000,000 nanoseconds = 1.5 seconds -> 1 millisecond after truncation
        BigInteger epochNanos = BigInteger.valueOf(1_500_000_000L);
        Calendar cal = BigIntegerConversions.toCalendar(epochNanos, conv);
        assertEquals(1L, cal.getTimeInMillis());
    }

    @Test
    public void testToZonedDateTime_Epoch() {
        Converter conv = createUtcConverter();
        BigInteger epochNanos = BigInteger.ZERO;
        ZonedDateTime zdt = BigIntegerConversions.toZonedDateTime(epochNanos, conv);
        assertEquals(ZonedDateTime.ofInstant(Instant.EPOCH, ZoneId.of("UTC")), zdt);
    }

    @Test
    public void testToLocalTime_Noon() {
        Converter conv = createUtcConverter();
        // Noon = 12 * 60 * 60 * 1_000_000_000 nanoseconds
        BigInteger noonNanos = BigInteger.valueOf(12L * 60L * 60L * 1_000_000_000L);
        LocalTime lt = BigIntegerConversions.toLocalTime(noonNanos, conv);
        assertEquals(LocalTime.NOON, lt);
    }

    @Test
    public void testToLocalDate_Epoch() {
        Converter conv = createUtcConverter();
        BigInteger epochNanos = BigInteger.ZERO;
        LocalDate ld = BigIntegerConversions.toLocalDate(epochNanos, conv);
        assertEquals(LocalDate.of(1970, 1, 1), ld);
    }

    @Test
    public void testToLocalDateTime_Epoch() {
        Converter conv = createUtcConverter();
        BigInteger epochNanos = BigInteger.ZERO;
        LocalDateTime ldt = BigIntegerConversions.toLocalDateTime(epochNanos, conv);
        assertEquals(LocalDateTime.ofInstant(Instant.EPOCH, ZoneId.of("UTC")), ldt);
    }

    @Test
    public void testToOffsetDateTime_Epoch() {
        Converter conv = createUtcConverter();
        BigInteger epochNanos = BigInteger.ZERO;
        OffsetDateTime odt = BigIntegerConversions.toOffsetDateTime(epochNanos, conv);
        assertEquals(OffsetDateTime.ofInstant(Instant.EPOCH, ZoneId.of("UTC")), odt);
    }

    @Test
    public void testToInstant_Positive() {
        Converter conv = createUtcConverter();
        // 5 seconds + 123,456,789 nanoseconds
        BigInteger nanos = BigInteger.valueOf(5L).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(123_456_789L));
        Instant instant = BigIntegerConversions.toInstant(nanos, conv);
        assertEquals(Instant.ofEpochSecond(5L, 123_456_789L), instant);
    }

    @Test
    public void testToDuration_Positive() {
        Converter conv = createUtcConverter();
        // 2 minutes = 120 seconds
        BigInteger nanos = BigInteger.valueOf(120L).multiply(BigInteger.valueOf(1_000_000_000L));
        Duration dur = BigIntegerConversions.toDuration(nanos, conv);
        assertEquals(Duration.ofSeconds(120L), dur);
    }

    // ---------------------------------
    //  Edge‑case / exception test cases
    // ---------------------------------

    @Test(expected = IllegalArgumentException.class)
    public void testToUUID_NegativeNumber() {
        Converter conv = createUtcConverter();
        BigInteger negative = BigInteger.valueOf(-1);
        BigIntegerConversions.toUUID(negative, conv);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_Negative() {
        Converter conv = createUtcConverter();
        BigInteger negative = BigInteger.valueOf(-1);
        BigIntegerConversions.toLocalTime(negative, conv);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_TooLarge() {
        Converter conv = createUtcConverter();
        // One nanosecond beyond the maximum of a day
        BigInteger tooLarge = BigInteger.valueOf(86_400_000_000_001L);
        BigIntegerConversions.toLocalTime(tooLarge, conv);
    }

    @Test
    public void testToCalendar_LargeNanoseconds() {
        Converter conv = createUtcConverter();
        // 2^60 nanoseconds (~1152921504 seconds) – still fits in a long after division by 1_000_000
        BigInteger large = BigInteger.ONE.shiftLeft(60);
        Calendar cal = BigIntegerConversions.toCalendar(large, conv);
        long expectedMillis = large.divide(BigIntegerConversions.MILLION).longValue();
        assertEquals(expectedMillis, cal.getTimeInMillis());
    }

    @Test
    public void testToInstant_MaxLongSeconds() {
        Converter conv = createUtcConverter();
        // Long.MAX_VALUE seconds expressed in nanoseconds
        BigInteger nanos = BigInteger.valueOf(Long.MAX_VALUE).multiply(BigIntegerConversions.BILLION);
        Instant instant = BigIntegerConversions.toInstant(nanos, conv);
        assertEquals(Instant.ofEpochSecond(Long.MAX_VALUE), instant);
    }

    @Test
    public void testToDuration_MaxLongSeconds() {
        Converter conv = createUtcConverter();
        // Long.MAX_VALUE seconds expressed in nanoseconds
        BigInteger nanos = BigInteger.valueOf(Long.MAX_VALUE).multiply(BigIntegerConversions.BILLION);
        Duration dur = BigIntegerConversions.toDuration(nanos, conv);
        assertEquals(Duration.ofSeconds(Long.MAX_VALUE), dur);
    }
}
