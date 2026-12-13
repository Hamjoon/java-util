package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class OffsetTimeConversionsTest {

    /** A dummy Converter instance – the methods under test never use it. */
    private static final Converter DUMMY_CONVERTER = null;

    /* --------------------------------------------------------------------- */
    /*  List of public (package‑private) static methods in OffsetTimeConversions */
    /* --------------------------------------------------------------------- */
    // static String toString(Object from, Converter converter)
    // static Map<String,Object> toMap(Object from, Converter converter)
    // static int toInteger(Object from, Converter converter)
    // static long toLong(Object from, Converter converter)
    // static double toDouble(Object from, Converter converter)
    // static BigInteger toBigInteger(Object from, Converter converter)
    // static BigDecimal toBigDecimal(Object from, Converter converter)
    // static AtomicInteger toAtomicInteger(Object from, Converter converter)
    // static AtomicLong toAtomicLong(Object from, Converter converter)

    /* ---------------------------- */
    /*  Basic functionality tests   */
    /* ---------------------------- */

    @Test
    public void testToString() {
        OffsetTime ot = OffsetTime.of(13, 45, 30, 0, ZoneOffset.ofHoursMinutes(2, 0));
        String result = OffsetTimeConversions.toString(ot, DUMMY_CONVERTER);
        assertEquals("13:45:30+02:00", result);
    }

    @Test
    public void testToMap() {
        OffsetTime ot = OffsetTime.of(9, 15, 0, 0, ZoneOffset.UTC);
        Map<String, Object> map = OffsetTimeConversions.toMap(ot, DUMMY_CONVERTER);
        assertNotNull(map);
        assertEquals(1, map.size());
        // The key used by OffsetTimeConversions is MapConversions.OFFSET_TIME.
        // As we cannot reference that constant directly here, we simply verify that the only value equals ot.toString().
        Object value = map.values().iterator().next();
        assertEquals(ot.toString(), value);
    }

    @Test
    public void testToInteger() {
        OffsetTime ot = OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC);
        int intResult = OffsetTimeConversions.toInteger(ot, DUMMY_CONVERTER);
        long expectedLong = OffsetTimeConversions.toLong(ot, DUMMY_CONVERTER);
        assertEquals((int) expectedLong, intResult);
    }

    @Test
    public void testToLong() {
        OffsetTime ot = OffsetTime.of(12, 0, 0, 0, ZoneOffset.ofHours(3));
        long result = OffsetTimeConversions.toLong(ot, DUMMY_CONVERTER);
        long expected = ot.atDate(LocalDate.of(1970, 1, 1)).toInstant().toEpochMilli();
        assertEquals(expected, result);
    }

    @Test
    public void testToDouble() {
        OffsetTime ot = OffsetTime.of(23, 59, 59, 123_456_789, ZoneOffset.ofHours(-5));
        double result = OffsetTimeConversions.toDouble(ot, DUMMY_CONVERTER);
        Instant epoch = ot.atDate(LocalDate.of(1970, 1, 1)).toInstant();
        double expected = epoch.getEpochSecond() + (epoch.getNano() / 1_000_000_000.0);
        assertEquals(expected, result, 1e-12);
    }

    @Test
    public void testToBigInteger() {
        OffsetTime ot = OffsetTime.of(6, 30, 15, 987_654_321, ZoneOffset.ofHoursMinutes(1, 30));
        BigInteger result = OffsetTimeConversions.toBigInteger(ot, DUMMY_CONVERTER);
        Instant epoch = ot.atDate(LocalDate.of(1970, 1, 1)).toInstant();
        BigInteger expected = BigInteger.valueOf(epoch.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(epoch.getNano()));
        assertEquals(expected, result);
    }

    @Test
    public void testToBigDecimal() {
        OffsetTime ot = OffsetTime.of(18, 0, 0, 500_000_000, ZoneOffset.ofHours(9));
        BigDecimal result = OffsetTimeConversions.toBigDecimal(ot, DUMMY_CONVERTER);
        Instant epoch = ot.atDate(LocalDate.of(1970, 1, 1)).toInstant();
        BigDecimal expected = BigDecimal.valueOf(epoch.getEpochSecond())
                .add(BigDecimal.valueOf(epoch.getNano()).divide(BigDecimal.valueOf(1_000_000_000L)));
        assertEquals(0, expected.compareTo(result));
    }

    @Test
    public void testToAtomicInteger() {
        OffsetTime ot = OffsetTime.of(1, 0, 0, 0, ZoneOffset.UTC);
        AtomicInteger ai = OffsetTimeConversions.toAtomicInteger(ot, DUMMY_CONVERTER);
        long expectedLong = OffsetTimeConversions.toLong(ot, DUMMY_CONVERTER);
        assertEquals((int) expectedLong, ai.get());
    }

    @Test
    public void testToAtomicLong() {
        OffsetTime ot = OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.UTC);
        AtomicLong al = OffsetTimeConversions.toAtomicLong(ot, DUMMY_CONVERTER);
        long expected = OffsetTimeConversions.toLong(ot, DUMMY_CONVERTER);
        assertEquals(expected, al.get());
    }

    /* -------------------------------------- */
    /*  Edge‑case and exception‑handling tests */
    /* -------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToString_NullInput() {
        OffsetTimeConversions.toString(null, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        OffsetTimeConversions.toMap(null, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToInteger_NullInput() {
        OffsetTimeConversions.toInteger(null, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInput() {
        OffsetTimeConversions.toLong(null, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_NullInput() {
        OffsetTimeConversions.toDouble(null, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInput() {
        OffsetTimeConversions.toBigInteger(null, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInput() {
        OffsetTimeConversions.toBigDecimal(null, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicInteger_NullInput() {
        OffsetTimeConversions.toAtomicInteger(null, DUMMY_CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullInput() {
        OffsetTimeConversions.toAtomicLong(null, DUMMY_CONVERTER);
    }

    /**
     * Verify that a negative UTC offset (which makes the instant fall before the 1970‑01‑01 epoch)
     * is handled correctly – the resulting epoch milliseconds should be negative.
     */
    @Test
    public void testToLong_NegativeOffset() {
        OffsetTime ot = OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHours(-12));
        long result = OffsetTimeConversions.toLong(ot, DUMMY_CONVERTER);
        assertTrue("Result should be negative for a time before the epoch", result < 0);
        long expected = ot.atDate(LocalDate.of(1970, 1, 1)).toInstant().toEpochMilli();
        assertEquals(expected, result);
    }

    /**
     * Test the maximum nanosecond value (999 999 999) to ensure no rounding issues.
     */
    @Test
    public void testToDouble_MaxNanos() {
        OffsetTime ot = OffsetTime.of(12, 0, 0, 999_999_999, ZoneOffset.UTC);
        double result = OffsetTimeConversions.toDouble(ot, DUMMY_CONVERTER);
        Instant epoch = ot.atDate(LocalDate.of(1970, 1, 1)).toInstant();
        double expected = epoch.getEpochSecond() + (epoch.getNano() / 1_000_000_000.0);
        assertEquals(expected, result, 1e-12);
    }

    /**
     * Verify that {@code toInteger} truncates the high‑order bits when the epoch
     * millisecond value exceeds {@link Integer#MAX_VALUE}.
     */
    @Test
    public void testToInteger_Overflow() {
        // Choose an offset that yields a large positive epoch millisecond value (> Integer.MAX_VALUE)
        OffsetTime ot = OffsetTime.of(23, 59, 59, 0, ZoneOffset.ofHours(14));
        long longValue = OffsetTimeConversions.toLong(ot, DUMMY_CONVERTER);
        assertTrue("Long value should be larger than Integer.MAX_VALUE for this test", longValue > Integer.MAX_VALUE);
        int intValue = OffsetTimeConversions.toInteger(ot, DUMMY_CONVERTER);
        // Expected behavior is a simple cast (high bits discarded)
        assertEquals((int) longValue, intValue);
    }

    /**
     * Ensure that the conversion to {@link BigDecimal} preserves the exact fractional
     * nanosecond component (i.e., no loss of precision).
     */
    @Test
    public void testToBigDecimal_Precision() {
        OffsetTime ot = OffsetTime.of(5, 30, 15, 123_456_789, ZoneOffset.UTC);
        BigDecimal result = OffsetTimeConversions.toBigDecimal(ot, DUMMY_CONVERTER);
        Instant epoch = ot.atDate(LocalDate.of(1970, 1, 1)).toInstant();
        BigDecimal expected = BigDecimal.valueOf(epoch.getEpochSecond())
                .add(BigDecimal.valueOf(epoch.getNano()).divide(BigDecimal.valueOf(1_000_000_000L)));
        assertEquals(0, expected.compareTo(result));
        // Verify scale (should be up to 9 decimal places)
        assertTrue("Scale should be 9 (nanosecond precision)", result.scale() <= 9);
    }
}
