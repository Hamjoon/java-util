package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class OffsetTimeConversionsTest {

    // a reusable Converter instance – the actual conversion logic is not used by OffsetTimeConversions
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    /** Helper to build an OffsetTime at the epoch date (1970‑01‑01) with the given fields. */
    private static OffsetTime makeOffsetTime(int hour, int minute, int second, int nano, ZoneOffset offset) {
        return OffsetTime.of(hour, minute, second, nano, offset);
    }

    @Test
    public void testToString_basic() {
        OffsetTime ot = makeOffsetTime(13, 45, 30, 0, ZoneOffset.ofHours(2));
        String result = OffsetTimeConversions.toString(ot, CONVERTER);
        assertEquals("13:45:30+02:00", result);
    }

    @Test
    public void testToString_withNanos() {
        OffsetTime ot = makeOffsetTime(9, 5, 7, 123_456_789, ZoneOffset.ofHoursMinutes(-5, -30));
        String result = OffsetTimeConversions.toString(ot, CONVERTER);
        // ISO_OFFSET_TIME prints the fraction only if non‑zero
        assertEquals("09:05:07.123456789-05:30", result);
    }

    @Test
    public void testToMap_containsOnlyOffsetTimeKey() {
        OffsetTime ot = makeOffsetTime(0, 0, 0, 0, ZoneOffset.UTC);
        Map<String, Object> map = OffsetTimeConversions.toMap(ot, CONVERTER);
        assertNotNull(map);
        assertEquals(1, map.size());
        // The constant key is defined in MapConversions
        assertTrue(map.containsKey(MapConversions.OFFSET_TIME));
        assertEquals(ot.toString(), map.get(MapConversions.OFFSET_TIME));
    }

    @Test
    public void testToLong_andToInteger_epochMillis() {
        // 00:00:00+00:00 on 1970‑01‑01 => epoch milli = 0
        OffsetTime otZero = makeOffsetTime(0, 0, 0, 0, ZoneOffset.UTC);
        long millisZero = OffsetTimeConversions.toLong(otZero, CONVERTER);
        assertEquals(0L, millisZero);
        assertEquals(0, OffsetTimeConversions.toInteger(otZero, CONVERTER));

        // 01:00:00+01:00 also maps to epoch milli = 0 (same instant)
        OffsetTime otSameInstant = makeOffsetTime(1, 0, 0, 0, ZoneOffset.ofHours(1));
        long millisSame = OffsetTimeConversions.toLong(otSameInstant, CONVERTER);
        assertEquals(0L, millisSame);
        assertEquals(0, OffsetTimeConversions.toInteger(otSameInstant, CONVERTER));

        // 12:34:56.789+02:00 -> compute expected millis
        OffsetTime ot = makeOffsetTime(12, 34, 56, 789_000_000, ZoneOffset.ofHours(2));
        long expected = ot.atDate(LocalDate.of(1970, 1, 1)).toInstant().toEpochMilli();
        assertEquals(expected, OffsetTimeConversions.toLong(ot, CONVERTER));

        // Integer conversion should just cast the long
        int expectedInt = (int) expected;
        assertEquals(expectedInt, OffsetTimeConversions.toInteger(ot, CONVERTER));
    }

    @Test
    public void testToDouble_precision() {
        // 03:15:30.250+00:00 => 3*3600 + 15*60 + 30 = 11730 seconds, plus 0.250 seconds
        OffsetTime ot = makeOffsetTime(3, 15, 30, 250_000_000, ZoneOffset.UTC);
        double result = OffsetTimeConversions.toDouble(ot, CONVERTER);
        double expected = 11730.250;
        assertEquals(expected, result, 1e-12);
    }

    @Test
    public void testToBigInteger_andBigDecimal() {
        // 22:10:05.123456789-03:00
        OffsetTime ot = makeOffsetTime(22, 10, 5, 123_456_789, ZoneOffset.ofHours(-3));
        Instant instant = ot.atDate(LocalDate.of(1970, 1, 1)).toInstant();

        // Expected BigInteger = epochSecond * 1_000_000_000 + nano
        BigInteger expectedBigInt = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));
        assertEquals(expectedBigInt, OffsetTimeConversions.toBigInteger(ot, CONVERTER));

        // Expected BigDecimal = epochSecond + nano / 1_000_000_000
        BigDecimal expectedBigDec = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano())
                        .divide(BigDecimal.valueOf(1_000_000_000L)));
        assertEquals(0, expectedBigDec.compareTo(OffsetTimeConversions.toBigDecimal(ot, CONVERTER)));
    }

    @Test
    public void testToAtomicInteger_andAtomicLong() {
        // 00:00:01+00:00 => 1000 ms
        OffsetTime ot = makeOffsetTime(0, 0, 1, 0, ZoneOffset.UTC);
        AtomicInteger ai = OffsetTimeConversions.toAtomicInteger(ot, CONVERTER);
        AtomicLong al = OffsetTimeConversions.toAtomicLong(ot, CONVERTER);

        assertEquals(1000, ai.get());
        assertEquals(1000L, al.get());

        // Verify that the atomic objects are independent instances
        ai.incrementAndGet();
        assertEquals(1001, ai.get());
        assertEquals(1000L, al.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToString_nullInput() {
        OffsetTimeConversions.toString(null, CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_nullInput() {
        OffsetTimeConversions.toMap(null, CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_nullInput() {
        OffsetTimeConversions.toLong(null, CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_nullInput() {
        OffsetTimeConversions.toDouble(null, CONVERTER);
    }
}
