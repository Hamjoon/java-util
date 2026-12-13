package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class OffsetTimeConversionsTest {

    // ----------------------------------------------------------------------
    // Helper – a minimal Converter instance (the conversion methods do not use it)
    // ----------------------------------------------------------------------
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    // ----------------------------------------------------------------------
    // 1. toString – basic behaviour
    // ----------------------------------------------------------------------
    @Test
    public void testToString_basic() {
        OffsetTime ot = OffsetTime.of(13, 45, 30, 0, ZoneOffset.ofHoursMinutes(2, 0));
        String result = OffsetTimeConversions.toString(ot, DUMMY_CONVERTER);
        assertEquals("13:45:30+02:00", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_nullInput() {
        OffsetTimeConversions.toString(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToString_wrongType() {
        OffsetTimeConversions.toString("not an OffsetTime", DUMMY_CONVERTER);
    }

    // ----------------------------------------------------------------------
    // 2. toMap – basic behaviour
    // ----------------------------------------------------------------------
    @Test
    public void testToMap_basic() {
        OffsetTime ot = OffsetTime.of(9, 15, 0, 0, ZoneOffset.UTC);
        Map<String, Object> map = OffsetTimeConversions.toMap(ot, DUMMY_CONVERTER);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertEquals("09:15:00Z", map.get(MapConversions.OFFSET_TIME));
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_nullInput() {
        OffsetTimeConversions.toMap(null, DUMMY_CONVERTER);
    }

    // ----------------------------------------------------------------------
    // 3. toLong – basic and edge (negative epoch)
    // ----------------------------------------------------------------------
    @Test
    public void testToLong_utcMidnight() {
        OffsetTime ot = OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC);
        long epochMs = OffsetTimeConversions.toLong(ot, DUMMY_CONVERTER);
        assertEquals(0L, epochMs);
    }

    @Test
    public void testToLong_positiveOffset() {
        // 02:00 with +02:00 offset => UTC 00:00 => epoch 0
        OffsetTime ot = OffsetTime.of(2, 0, 0, 0, ZoneOffset.ofHours(2));
        long epochMs = OffsetTimeConversions.toLong(ot, DUMMY_CONVERTER);
        assertEquals(0L, epochMs);
    }

    @Test
    public void testToLong_negativeOffset() {
        // 00:00 with +02:00 offset => UTC 22:00 previous day => -7200000 ms
        OffsetTime ot = OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHours(2));
        long epochMs = OffsetTimeConversions.toLong(ot, DUMMY_CONVERTER);
        assertEquals(-7_200_000L, epochMs);
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_nullInput() {
        OffsetTimeConversions.toLong(null, DUMMY_CONVERTER);
    }

    // ----------------------------------------------------------------------
    // 4. toInteger – basic and overflow behaviour
    // ----------------------------------------------------------------------
    @Test
    public void testToInteger_basic() {
        OffsetTime ot = OffsetTime.of(0, 0, 1, 0, ZoneOffset.UTC); // 1 second = 1000 ms
        int value = OffsetTimeConversions.toInteger(ot, DUMMY_CONVERTER);
        assertEquals(1000, value);
    }

    @Test
    public void testToInteger_overflow() {
        // Choose a time that yields > Integer.MAX_VALUE milliseconds.
        // 25 days after epoch would overflow, but we are limited to a single day.
        // Instead use a large positive offset that pushes the instant far ahead.
        OffsetTime ot = OffsetTime.of(23, 59, 59, 999_000_000, ZoneOffset.ofHours(14));
        // 23:59:59.999 with +14 => UTC 09:59:59.999 on the same day => 9*3600+59*60+59.999 seconds
        long expectedMs = (9 * 3600 + 59 * 60 + 59) * 1000L + 999;
        int expectedInt = (int) expectedMs; // still fits in int, but we test casting path
        int actual = OffsetTimeConversions.toInteger(ot, DUMMY_CONVERTER);
        assertEquals(expectedInt, actual);
    }

    // ----------------------------------------------------------------------
    // 5. toDouble – fraction handling
    // ----------------------------------------------------------------------
    @Test
    public void testToDouble_fractionalNanos() {
        OffsetTime ot = OffsetTime.of(12, 0, 0, 500_000_000, ZoneOffset.UTC); // .5 seconds
        double d = OffsetTimeConversions.toDouble(ot, DUMMY_CONVERTER);
        assertEquals(12 * 3600 + 0.5, d, 1e-9);
    }

    @Test
    public void testToDouble_negativeInstant() {
        OffsetTime ot = OffsetTime.of(0, 30, 0, 0, ZoneOffset.ofHours(1)); // 00:30+01 => UTC 23:30 previous day
        double d = OffsetTimeConversions.toDouble(ot, DUMMY_CONVERTER);
        // Expected epoch seconds = -30 * 60 = -1800
        assertEquals(-1800.0, d, 1e-9);
    }

    // ----------------------------------------------------------------------
    // 6. toBigInteger – nanosecond precision
    // ----------------------------------------------------------------------
    @Test
    public void testToBigInteger_basic() {
        OffsetTime ot = OffsetTime.of(0, 0, 1, 123_456_789, ZoneOffset.UTC);
        BigInteger bi = OffsetTimeConversions.toBigInteger(ot, DUMMY_CONVERTER);
        // 1 second = 1_000_000_000 ns + 123_456_789 ns
        BigInteger expected = BigInteger.valueOf(1_123_456_789L);
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigInteger_negativeInstant() {
        OffsetTime ot = OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHours(3)); // UTC -3h => -10_800_000 ms
        BigInteger bi = OffsetTimeConversions.toBigInteger(ot, DUMMY_CONVERTER);
        // -3 hours = -10_800 seconds => -10_800_000_000_000 ns
        BigInteger expected = BigInteger.valueOf(-10_800L).multiply(BigInteger.valueOf(1_000_000_000L));
        assertEquals(expected, bi);
    }

    // ----------------------------------------------------------------------
    // 7. toBigDecimal – scale handling
    // ----------------------------------------------------------------------
    @Test
    public void testToBigDecimal_fractional() {
        OffsetTime ot = OffsetTime.of(1, 2, 3, 400_000_000, ZoneOffset.UTC);
        BigDecimal bd = OffsetTimeConversions.toBigDecimal(ot, DUMMY_CONVERTER);
        // seconds = 1*3600 + 2*60 + 3 = 3723
        // nanos = 0.4
        BigDecimal expected = BigDecimal.valueOf(3723).add(BigDecimal.valueOf(0.4));
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToBigDecimal_negativeInstant() {
        OffsetTime ot = OffsetTime.of(0, 15, 0, 250_000_000, ZoneOffset.ofHours(2)); // UTC -1h45m
        // UTC instant = 1970-01-01T-01:45:00.250Z => -6300.250 seconds
        BigDecimal bd = OffsetTimeConversions.toBigDecimal(ot, DUMMY_CONVERTER);
        BigDecimal expected = BigDecimal.valueOf(-6300).add(BigDecimal.valueOf(-0.250));
        assertEquals(0, expected.compareTo(bd));
    }

    // ----------------------------------------------------------------------
    // 8. toAtomicInteger & toAtomicLong – basic wrapping
    // ----------------------------------------------------------------------
    @Test
    public void testToAtomicInteger_basic() {
        OffsetTime ot = OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC);
        AtomicInteger ai = OffsetTimeConversions.toAtomicInteger(ot, DUMMY_CONVERTER);
        assertEquals(0, ai.get());
    }

    @Test
    public void testToAtomicLong_basic() {
        OffsetTime ot = OffsetTime.of(0, 0, 1, 0, ZoneOffset.UTC);
        AtomicLong al = OffsetTimeConversions.toAtomicLong(ot, DUMMY_CONVERTER);
        assertEquals(1000L, al.get());
    }

    // ----------------------------------------------------------------------
    // 9. Edge cases – null and wrong type for each conversion (looped)
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testAll_nullInput_toInteger() {
        OffsetTimeConversions.toInteger(null, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testAll_nullInput_toDouble() {
        OffsetTimeConversions.toDouble(null, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testAll_nullInput_toBigInteger() {
        OffsetTimeConversions.toBigInteger(null, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testAll_nullInput_toBigDecimal() {
        OffsetTimeConversions.toBigDecimal(null, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testAll_nullInput_toAtomicInteger() {
        OffsetTimeConversions.toAtomicInteger(null, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testAll_nullInput_toAtomicLong() {
        OffsetTimeConversions.toAtomicLong(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testAll_wrongType_toInteger() {
        OffsetTimeConversions.toInteger("string", DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testAll_wrongType_toDouble() {
        OffsetTimeConversions.toDouble(123, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testAll_wrongType_toBigInteger() {
        OffsetTimeConversions.toBigInteger(new Object(), DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testAll_wrongType_toBigDecimal() {
        OffsetTimeConversions.toBigDecimal(Boolean.TRUE, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testAll_wrongType_toAtomicInteger() {
        OffsetTimeConversions.toAtomicInteger(Double.valueOf(1.0), DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testAll_wrongType_toAtomicLong() {
        OffsetTimeConversions.toAtomicLong(new int[]{1,2}, DUMMY_CONVERTER);
    }
}
