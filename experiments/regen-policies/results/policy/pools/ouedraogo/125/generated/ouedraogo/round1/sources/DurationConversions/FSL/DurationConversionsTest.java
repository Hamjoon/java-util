package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class DurationConversionsTest {

    // Helper to create a dummy Converter – the implementation under test does not use it.
    private static Converter dummyConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMap_WithPositiveSecondsAndNanos() {
        Duration duration = Duration.ofSeconds(1234, 567_890_123);
        Map<String, Object> map = DurationConversions.toMap(duration, dummyConverter());

        assertNotNull(map);
        assertEquals(2, map.size());
        assertTrue(map.containsKey("seconds"));
        assertTrue(map.containsKey("nanos"));
        assertEquals(1234L, map.get("seconds"));
        assertEquals(567_890_123, map.get("nanos"));
    }

    @Test
    public void testToMap_WithZeroDuration() {
        Duration duration = Duration.ZERO;
        Map<String, Object> map = DurationConversions.toMap(duration, dummyConverter());

        assertEquals(0L, map.get("seconds"));
        assertEquals(0, map.get("nanos"));
    }

    @Test
    public void testToMap_WithNegativeDuration() {
        // -5 seconds and -300 nanoseconds (Duration normalises the sign)
        Duration duration = Duration.ofSeconds(-5, -300);
        Map<String, Object> map = DurationConversions.toMap(duration, dummyConverter());

        // Normalised values: -5 seconds and 999_999_700 nanos
        assertEquals(-5L, map.get("seconds"));
        assertEquals(999_999_700, map.get("nanos"));
    }

    @Test
    public void testToLong_ConvertsToMillis() {
        Duration duration = Duration.ofSeconds(10, 500_000_000); // 10.5 seconds
        long millis = DurationConversions.toLong(duration, dummyConverter());

        assertEquals(10_500L, millis);
    }

    @Test
    public void testToLong_WithNegativeDuration() {
        Duration duration = Duration.ofSeconds(-2, -250_000_000); // -2.25 seconds
        long millis = DurationConversions.toLong(duration, dummyConverter());

        // Duration rounds toward zero when converting to millis
        assertEquals(-2_250L, millis);
    }

    @Test
    public void testToAtomicLong_ProducesAtomicLongWithSameMillis() {
        Duration duration = Duration.ofSeconds(3, 123_456_789);
        AtomicLong atomic = DurationConversions.toAtomicLong(duration, dummyConverter());

        assertEquals(DurationConversions.toLong(duration, dummyConverter()), atomic.get());
    }

    @Test
    public void testToBigInteger_ConvertsToNanoseconds() {
        Duration duration = Duration.ofSeconds(2, 250_000_000); // 2.25 seconds
        BigInteger result = DurationConversions.toBigInteger(duration, dummyConverter());

        // Expected: 2 * 1_000_000_000 + 250_000_000 = 2_250_000_000
        BigInteger expected = BigInteger.valueOf(2L).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(250_000_000L));
        assertEquals(expected, result);
    }

    @Test
    public void testToBigInteger_WithLargeSeconds() {
        long largeSeconds = Long.MAX_VALUE / 2;
        Duration duration = Duration.ofSeconds(largeSeconds, 999_999_999);
        BigInteger result = DurationConversions.toBigInteger(duration, dummyConverter());

        BigInteger expected = BigInteger.valueOf(largeSeconds).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(999_999_999L));
        assertEquals(expected, result);
    }

    @Test
    public void testToDouble_ConvertsToDoubleSeconds() {
        Duration duration = Duration.ofSeconds(7, 125_000_000); // 7.125 seconds
        double d = DurationConversions.toDouble(duration, dummyConverter());

        assertEquals(7.125, d, 0.000_000_001);
    }

    @Test
    public void testToDouble_WithNegativeDuration() {
        Duration duration = Duration.ofSeconds(-3, -500_000_000); // -3.5 seconds
        double d = DurationConversions.toDouble(duration, dummyConverter());

        assertEquals(-3.5, d, 0.000_000_001);
    }

    @Test
    public void testToBigDecimal_ConvertsToBigDecimalSeconds() {
        Duration duration = Duration.ofSeconds(1, 333_333_333); // 1.333333333 seconds
        BigDecimal bd = DurationConversions.toBigDecimal(duration, dummyConverter());

        BigDecimal expected = BigDecimal.valueOf(1).add(BigDecimal.valueOf(333_333_333, 9));
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToTimestamp_ProducesCorrectInstant() {
        Duration duration = Duration.ofSeconds(5, 250_000_000); // 5.25 seconds after epoch
        Timestamp ts = DurationConversions.toTimestamp(duration, dummyConverter());

        Instant expected = Instant.EPOCH.plus(duration);
        assertEquals(expected.toEpochMilli(), ts.getTime());
        assertEquals(expected.getNano(), ts.getNanos());
    }

    @Test
    public void testToTimestamp_WithNegativeDuration() {
        Duration duration = Duration.ofSeconds(-2, -750_000_000); // -2.75 seconds before epoch
        Timestamp ts = DurationConversions.toTimestamp(duration, dummyConverter());

        Instant expected = Instant.EPOCH.plus(duration);
        assertEquals(expected.toEpochMilli(), ts.getTime());
        assertEquals(expected.getNano(), ts.getNanos());
    }
}
