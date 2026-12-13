package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DurationConversionsTest {

    /** Helper to create a simple Converter instance – the methods under test ignore it. */
    private static Converter dummyConverter() {
        // ConverterOptions has a public no‑arg constructor (as per the public API), so we can create a real instance.
        // If for some reason the constructor is not available, passing null is also safe because the methods never use it.
        try {
            return new Converter(new ConverterOptions());
        } catch (Throwable t) {
            return null;
        }
    }

    @Test
    public void testToMapPositiveDuration() {
        Duration d = Duration.ofSeconds(42, 987_654_321);
        Map<String, Object> map = DurationConversions.toMap(d, dummyConverter());

        assertThat(map, instanceOf(CompactLinkedMap.class));
        assertEquals(42L, map.get("seconds"));
        assertEquals(987_654_321, map.get("nanos"));
        assertEquals(2, map.size());
    }

    @Test
    public void testToMapNegativeDuration() {
        // Normalise a negative duration: -3 seconds and -200 ms => -3.2 seconds
        Duration d = Duration.ofSeconds(-3).minusNanos(200_000_000);
        Map<String, Object> map = DurationConversions.toMap(d, dummyConverter());

        // Duration normalises the nanos to be positive and adjusts seconds accordingly
        // -3 seconds -200_000_000 ns => -4 seconds + 800_000_000 ns
        assertEquals(-4L, map.get("seconds"));
        assertEquals(800_000_000, map.get("nanos"));
    }

    @Test
    public void testToLongAndTruncation() {
        // 5 seconds + 123,456,789 ns = 5.123456789 s -> 5123 ms (fraction truncated)
        Duration d = Duration.ofSeconds(5, 123_456_789);
        long millis = DurationConversions.toLong(d, dummyConverter());
        assertEquals(5_123L, millis);

        // Negative duration truncates toward zero as well
        Duration neg = Duration.ofSeconds(-5).minusNanos(123_456_789);
        // Normalised: -6 seconds + 876_543_211 nanos => -5.123456789 s => -5123 ms
        long negMillis = DurationConversions.toLong(neg, dummyConverter());
        assertEquals(-5_123L, negMillis);
    }

    @Test
    public void testToAtomicLong() {
        Duration d = Duration.ofSeconds(2, 500_000_000); // 2.5 s -> 2500 ms
        AtomicLong al = DurationConversions.toAtomicLong(d, dummyConverter());
        assertEquals(2_500L, al.get());
    }

    @Test
    public void testToBigInteger() {
        Duration d = Duration.ofSeconds(1, 1); // 1 second + 1 ns
        BigInteger bi = DurationConversions.toBigInteger(d, dummyConverter());

        // Expected: 1 * 1_000_000_000 + 1 = 1_000_000_001
        assertEquals(BigInteger.valueOf(1_000_000_001L), bi);

        // Large value (beyond long)
        Duration large = Duration.ofSeconds(Long.MAX_VALUE, 999_999_999);
        BigInteger expected = BigInteger.valueOf(Long.MAX_VALUE).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(999_999_999L));
        assertEquals(expected, DurationConversions.toBigInteger(large, dummyConverter()));
    }

    @Test
    public void testToDouble() {
        Duration d = Duration.ofSeconds(3, 250_000_000); // 3.25 seconds
        double actual = DurationConversions.toDouble(d, dummyConverter());

        double expected = 3.0 + 250_000_000.0 / 1_000_000_000.0; // 3.25
        assertEquals(expected, actual, 1e-12);
    }

    @Test
    public void testToBigDecimal() {
        Duration d = Duration.ofSeconds(7, 333_333_333); // 7.333333333 seconds
        BigDecimal bd = DurationConversions.toBigDecimal(d, dummyConverter());

        BigDecimal expected = BigDecimal.valueOf(7).add(BigDecimal.valueOf(333_333_333, 9)); // 7.333333333
        // Use compareTo for numeric equality (scale may differ)
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToTimestamp() {
        Duration d = Duration.ofSeconds(10, 500_000_000); // 10.5 seconds
        Timestamp ts = DurationConversions.toTimestamp(d, dummyConverter());

        // Expected instant: epoch + 10.5 seconds
        Instant expectedInstant = Instant.EPOCH.plusSeconds(10).plusNanos(500_000_000);
        Timestamp expectedTs = Timestamp.from(expectedInstant);

        // Milliseconds part
        assertEquals(expectedTs.getTime(), ts.getTime());

        // Nanos part (Timestamp stores nanos modulo 1_000_000_000)
        assertEquals(expectedTs.getNanos(), ts.getNanos());
    }

    @Test
    public void testToTimestampWithNegativeDuration() {
        // -2.75 seconds
        Duration d = Duration.ofSeconds(-3).plusNanos(250_000_000); // Normalises to -2 seconds -750_000_000 ns
        Timestamp ts = DurationConversions.toTimestamp(d, dummyConverter());

        Instant expected = Instant.EPOCH.plus(d);
        Timestamp expectedTs = Timestamp.from(expected);

        assertEquals(expectedTs.getTime(), ts.getTime());
        assertEquals(expectedTs.getNanos(), ts.getNanos());
    }
}
