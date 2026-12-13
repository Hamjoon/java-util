package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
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

    // Helper that returns a dummy Converter – the implementation under test does not use it.
    private Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMap_positiveDuration() {
        Duration dur = Duration.ofSeconds(12, 345_000_000); // PT12.345S
        Map<String, Object> map = DurationConversions.toMap(dur, dummyConverter());

        assertNotNull(map);
        assertEquals(1, map.size());
        // The map key is defined in MapConversions.DURATION
        assertTrue(map.containsKey(MapConversions.DURATION));
        assertEquals(dur.toString(), map.get(MapConversions.DURATION));
    }

    @Test
    public void testToMap_zeroDuration() {
        Duration dur = Duration.ZERO;
        Map<String, Object> map = DurationConversions.toMap(dur, dummyConverter());

        assertEquals(dur.toString(), map.get(MapConversions.DURATION));
    }

    @Test
    public void testToLong_variousDurations() {
        // Positive duration
        Duration pos = Duration.ofSeconds(3, 500_000_000); // 3.5 seconds
        assertEquals(3500L, DurationConversions.toLong(pos, dummyConverter()));

        // Zero duration
        assertEquals(0L, DurationConversions.toLong(Duration.ZERO, dummyConverter()));

        // Negative duration
        Duration neg = Duration.ofSeconds(-2, -250_000_000); // -2.25 seconds
        assertEquals(-2250L, DurationConversions.toLong(neg, dummyConverter()));
    }

    @Test
    public void testToAtomicLong() {
        Duration dur = Duration.ofMillis(1234);
        AtomicLong atomic = DurationConversions.toAtomicLong(dur, dummyConverter());

        assertNotNull(atomic);
        assertEquals(1234L, atomic.get());
    }

    @Test
    public void testToBigInteger() {
        // 5 seconds + 123,456,789 nanoseconds = 5_123_456_789 nanoseconds
        Duration dur = Duration.ofSeconds(5, 123_456_789);
        BigInteger expected = BigInteger.valueOf(5L).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(123_456_789L));
        assertEquals(expected, DurationConversions.toBigInteger(dur, dummyConverter()));

        // Zero duration
        assertEquals(BigInteger.ZERO, DurationConversions.toBigInteger(Duration.ZERO, dummyConverter()));

        // Negative duration
        Duration neg = Duration.ofSeconds(-3, -250_000_000);
        BigInteger expectedNeg = BigInteger.valueOf(-3L).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(-250_000_000L));
        assertEquals(expectedNeg, DurationConversions.toBigInteger(neg, dummyConverter()));
    }

    @Test
    public void testToDouble_andToBigDecimal() {
        // 2 seconds + 250,000,000 nanoseconds = 2.25 seconds
        Duration dur = Duration.ofSeconds(2, 250_000_000);
        double expectedDouble = 2.25d;

        double actualDouble = DurationConversions.toDouble(dur, dummyConverter());
        assertEquals(expectedDouble, actualDouble, 0.000_000_001);

        BigDecimal actualBigDecimal = DurationConversions.toBigDecimal(dur, dummyConverter());
        assertEquals(BigDecimal.valueOf(expectedDouble), actualBigDecimal);
    }

    @Test
    public void testToDouble_precisionEdgeCases() {
        // Very small duration: 0 seconds + 1 nanosecond
        Duration dur = Duration.ofNanos(1);
        double expected = 1e-9;
        assertEquals(expected, DurationConversions.toDouble(dur, dummyConverter()), 1e-15);
    }

    @Test
    public void testToTimestamp() {
        // Zero duration -> epoch timestamp
        Timestamp tsZero = DurationConversions.toTimestamp(Duration.ZERO, dummyConverter());
        assertEquals(Timestamp.from(Instant.EPOCH), tsZero);

        // Positive duration: 1 second + 500 ms
        Duration dur = Duration.ofSeconds(1).plusMillis(500);
        Timestamp expected = Timestamp.from(Instant.EPOCH.plus(dur));
        assertEquals(expected, DurationConversions.toTimestamp(dur, dummyConverter()));
    }

    @Test
    public void testToTimestamp_negativeDuration() {
        // Negative duration: -2 seconds
        Duration dur = Duration.ofSeconds(-2);
        Timestamp expected = Timestamp.from(Instant.EPOCH.plus(dur));
        assertEquals(expected, DurationConversions.toTimestamp(dur, dummyConverter()));
    }
}
