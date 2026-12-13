package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;

public class DurationConversionsTest {

    // -----------------------------------------------------------------------
    // toMap
    // -----------------------------------------------------------------------
    @Test
    public void testToMapZeroDuration() {
        Duration d = Duration.ZERO;
        Map<String, Object> map = DurationConversions.toMap(d, null);
        assertTrue(map instanceof CompactLinkedMap);
        assertEquals(0L, map.get("seconds"));
        assertEquals(0, map.get("nanos"));
    }

    @Test
    public void testToMapPositiveDuration() {
        Duration d = Duration.ofSeconds(123, 456_789_123);
        Map<String, Object> map = DurationConversions.toMap(d, null);
        assertEquals(123L, map.get("seconds"));
        assertEquals(456_789_123, map.get("nanos"));
    }

    @Test
    public void testToMapNegativeDuration() {
        // Duration normalises negative nanos, so we use ofSeconds with negative seconds only
        Duration d = Duration.ofSeconds(-10, -250_000_000);
        // Normalised: -10 seconds -250,000,000 nanos = -11 seconds +750,000,000 nanos
        Duration norm = d.normalized();
        Map<String, Object> map = DurationConversions.toMap(norm, null);
        assertEquals(-11L, map.get("seconds"));
        assertEquals(750_000_000, map.get("nanos"));
    }

    // -----------------------------------------------------------------------
    // toLong
    // -----------------------------------------------------------------------
    @Test
    public void testToLongVariousDurations() {
        Duration d1 = Duration.ofMillis(1_234);
        assertEquals(1_234L, DurationConversions.toLong(d1, null));

        Duration d2 = Duration.ofSeconds(2, 500_000_000); // 2.5 seconds = 2500 ms
        assertEquals(2_500L, DurationConversions.toLong(d2, null));

        Duration d3 = Duration.ofSeconds(-3, -250_000_000); // -3.25 s = -3250 ms
        assertEquals(-3_250L, DurationConversions.toLong(d3, null));
    }

    // -----------------------------------------------------------------------
    // toAtomicLong
    // -----------------------------------------------------------------------
    @Test
    public void testToAtomicLongMatchesToLong() {
        Duration d = Duration.ofSeconds(5, 250_000_000); // 5.25 s = 5250 ms
        AtomicLong al = DurationConversions.toAtomicLong(d, null);
        assertEquals(DurationConversions.toLong(d, null), al.get());
    }

    // -----------------------------------------------------------------------
    // toBigInteger
    // -----------------------------------------------------------------------
    @Test
    public void testToBigIntegerZero() {
        Duration d = Duration.ZERO;
        BigInteger bi = DurationConversions.toBigInteger(d, null);
        assertEquals(BigInteger.ZERO, bi);
    }

    @Test
    public void testToBigIntegerPositive() {
        Duration d = Duration.ofSeconds(2, 123_456_789);
        // expected = 2 * 1_000_000_000 + 123_456_789
        BigInteger expected = BigInteger.valueOf(2L).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(123_456_789L));
        assertEquals(expected, DurationConversions.toBigInteger(d, null));
    }

    @Test
    public void testToBigIntegerNegative() {
        Duration d = Duration.ofSeconds(-4, -500_000_000); // normalised to -5 +500_000_000
        Duration norm = d.normalized();
        BigInteger expected = BigInteger.valueOf(norm.getSeconds())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(norm.getNano()));
        assertEquals(expected, DurationConversions.toBigInteger(norm, null));
    }

    // -----------------------------------------------------------------------
    // toDouble
    // -----------------------------------------------------------------------
    @Test
    public void testToDoubleSimple() {
        Duration d = Duration.ofSeconds(3, 250_000_000); // 3.25 s
        double actual = DurationConversions.toDouble(d, null);
        assertEquals(3.25, actual, 1e-12);
    }

    @Test
    public void testToDoubleLargeSeconds() {
        Duration d = Duration.ofSeconds(1_000_000, 0);
        double actual = DurationConversions.toDouble(d, null);
        assertEquals(1_000_000.0, actual, 0.0);
    }

    @Test
    public void testToDoubleNegative() {
        Duration d = Duration.ofSeconds(-2, -750_000_000); // normalises to -3 +250_000_000
        Duration norm = d.normalized();
        double expected = norm.getSeconds() + norm.getNano() / 1_000_000_000.0;
        double actual = DurationConversions.toDouble(norm, null);
        assertEquals(expected, actual, 1e-12);
    }

    // -----------------------------------------------------------------------
    // toBigDecimal
    // -----------------------------------------------------------------------
    @Test
    public void testToBigDecimalMatchesDouble() {
        Duration d = Duration.ofSeconds(7, 333_333_333);
        BigDecimal bd = DurationConversions.toBigDecimal(d, null);
        double expected = d.getSeconds() + d.getNano() / 1_000_000_000.0;
        assertEquals(BigDecimal.valueOf(expected), bd);
    }

    @Test
    public void testToBigDecimalZero() {
        assertEquals(BigDecimal.ZERO, DurationConversions.toBigDecimal(Duration.ZERO, null));
    }

    // -----------------------------------------------------------------------
    // toTimestamp
    // -----------------------------------------------------------------------
    @Test
    public void testToTimestampZero() {
        Timestamp ts = DurationConversions.toTimestamp(Duration.ZERO, null);
        assertEquals(Timestamp.from(Instant.EPOCH), ts);
    }

    @Test
    public void testToTimestampPositive() {
        Duration d = Duration.ofSeconds(10, 500_000_000); // 10.5 seconds after epoch
        Timestamp expected = Timestamp.from(Instant.EPOCH.plus(d));
        Timestamp actual = DurationConversions.toTimestamp(d, null);
        assertEquals(expected, actual);
    }

    @Test
    public void testToTimestampNegative() {
        Duration d = Duration.ofSeconds(-5, -250_000_000); // normalises to -6 +750_000_000
        Duration norm = d.normalized();
        Timestamp expected = Timestamp.from(Instant.EPOCH.plus(norm));
        Timestamp actual = DurationConversions.toTimestamp(norm, null);
        assertEquals(expected, actual);
    }
}
