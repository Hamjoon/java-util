package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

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

    /** A dummy {@link Converter} – the methods under test never use it, so a mock is sufficient. */
    private static final Converter DUMMY_CONVERTER = Mockito.mock(Converter.class);

    /** Helper to create a {@link Duration} with given seconds and nanos (nanos may be negative). */
    private static Duration duration(long seconds, int nanos) {
        return Duration.ofSeconds(seconds, nanos);
    }

    @Test
    public void testToMap_WithPositiveValues() {
        Duration d = duration(10L, 123_456_789);
        Map<String, Object> map = DurationConversions.toMap(d, DUMMY_CONVERTER);

        assertNotNull(map);
        assertEquals(2, map.size());
        assertThat(map, hasKey("seconds"));
        assertThat(map, hasKey("nanos"));
        assertEquals(10L, map.get("seconds"));
        assertEquals(123_456_789, map.get("nanos"));
    }

    @Test
    public void testToMap_WithNegativeAndZeroValues() {
        Duration d = duration(-5L, -987_654_321);
        Map<String, Object> map = DurationConversions.toMap(d, DUMMY_CONVERTER);

        assertEquals(-5L, map.get("seconds"));
        assertEquals(-987_654_321, map.get("nanos"));
    }

    @Test
    public void testToLong() {
        Duration d1 = duration(0L, 0);
        Duration d2 = duration(3L, 500_000_000);          // 3.5 seconds -> 3500 ms
        Duration d3 = duration(-2L, -250_000_000);      // -2.25 seconds -> -2250 ms

        assertEquals(d1.toMillis(), DurationConversions.toLong(d1, DUMMY_CONVERTER));
        assertEquals(d2.toMillis(), DurationConversions.toLong(d2, DUMMY_CONVERTER));
        assertEquals(d3.toMillis(), DurationConversions.toLong(d3, DUMMY_CONVERTER));
    }

    @Test
    public void testToAtomicLong() {
        Duration d = duration(7L, 250_000_000); // 7.25 seconds -> 7250 ms
        AtomicLong al = DurationConversions.toAtomicLong(d, DUMMY_CONVERTER);
        assertNotNull(al);
        assertEquals(d.toMillis(), al.get());
    }

    @Test
    public void testToBigInteger() {
        // 12 seconds + 345,678,901 nanos
        Duration d = duration(12L, 345_678_901);
        BigInteger expected = BigInteger.valueOf(12L)
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(345_678_901L));

        assertEquals(expected, DurationConversions.toBigInteger(d, DUMMY_CONVERTER));

        // Negative values
        Duration dNeg = duration(-3L, -200_000_000);
        BigInteger expectedNeg = BigInteger.valueOf(-3L)
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(-200_000_000L));
        assertEquals(expectedNeg, DurationConversions.toBigInteger(dNeg, DUMMY_CONVERTER));
    }

    @Test
    public void testToDouble() {
        Duration d = duration(5L, 500_000_000); // 5.5 seconds
        double expected = 5.0 + 500_000_000.0 / 1_000_000_000.0;
        assertEquals(expected, DurationConversions.toDouble(d, DUMMY_CONVERTER), 1e-12);

        Duration dNeg = duration(-2L, -250_000_000); // -2.25 seconds
        double expectedNeg = -2.0 + (-250_000_000.0) / 1_000_000_000.0;
        assertEquals(expectedNeg, DurationConversions.toDouble(dNeg, DUMMY_CONVERTER), 1e-12);
    }

    @Test
    public void testToBigDecimal() {
        Duration d = duration(8L, 123_456_789);
        BigDecimal seconds = BigDecimal.valueOf(8L);
        BigDecimal nanos = BigDecimal.valueOf(123_456_789L)
                .divide(BigDecimal.valueOf(1_000_000_000L));
        BigDecimal expected = seconds.add(nanos);

        BigDecimal actual = DurationConversions.toBigDecimal(d, DUMMY_CONVERTER);
        assertEquals(0, expected.compareTo(actual));

        // Negative duration
        Duration dNeg = duration(-1L, -500_000_000);
        BigDecimal expectedNeg = BigDecimal.valueOf(-1L)
                .add(BigDecimal.valueOf(-500_000_000L)
                        .divide(BigDecimal.valueOf(1_000_000_000L)));
        BigDecimal actualNeg = DurationConversions.toBigDecimal(dNeg, DUMMY_CONVERTER);
        assertEquals(0, expectedNeg.compareTo(actualNeg));
    }

    @Test
    public void testToTimestamp() {
        Duration d = duration(0L, 0);
        Timestamp ts = DurationConversions.toTimestamp(d, DUMMY_CONVERTER);
        assertEquals(Timestamp.from(Instant.EPOCH), ts);

        Duration d2 = duration(2L, 250_000_000); // 2.25 seconds
        Instant expectedInstant = Instant.EPOCH.plus(d2);
        Timestamp expectedTs = Timestamp.from(expectedInstant);
        Timestamp actualTs = DurationConversions.toTimestamp(d2, DUMMY_CONVERTER);
        assertEquals(expectedTs, actualTs);
        assertEquals(expectedTs.getTime(), actualTs.getTime());
        assertEquals(expectedTs.getNanos(), actualTs.getNanos());
    }

    @Test
    public void testCompactMapImplementationDetails() {
        // Ensure that the map returned by toMap is a CompactMap (insertion‑order preserving)
        Duration d = duration(3L, 0);
        Map<String, Object> map = DurationConversions.toMap(d, DUMMY_CONVERTER);
        assertTrue(map instanceof CompactMap);
        // Insertion order: "seconds" first, then "nanos"
        assertArrayEquals(new Object[]{"seconds", "nanos"}, map.keySet().toArray());
    }
}
