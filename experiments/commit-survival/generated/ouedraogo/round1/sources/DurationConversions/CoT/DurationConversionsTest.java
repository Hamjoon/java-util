package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.DateTimeException;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DurationConversionsTest {

    /** Helper to create a dummy Converter – its behaviour is not used by DurationConversions. */
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    /* --------------------- basic functionality tests --------------------- */

    @Test
    public void testToMap_basic() {
        Duration d = Duration.ofSeconds(123, 456_789_012);
        Map<String,Object> map = DurationConversions.toMap(d, dummyConverter());

        assertEquals(2, map.size());
        assertThat(map, hasEntry("seconds", (Object) 123L));
        assertThat(map, hasEntry("nanos", (Object) 456_789_012));
    }

    @Test
    public void testToLong_basic() {
        Duration d = Duration.ofSeconds(10, 500_000_000); // 10.5 seconds
        long millis = DurationConversions.toLong(d, dummyConverter());
        assertEquals(10_500L, millis);
    }

    @Test
    public void testToAtomicLong_basic() {
        Duration d = Duration.ofSeconds(2, 250_000_000); // 2.25 seconds
        AtomicLong al = DurationConversions.toAtomicLong(d, dummyConverter());
        assertEquals(2_250L, al.get());
    }

    @Test
    public void testToBigInteger_basic() {
        Duration d = Duration.ofSeconds(3, 123_456_789);
        // Expected nanoseconds = 3 * 1_000_000_000 + 123_456_789 = 3_123_456_789
        BigInteger expected = BigInteger.valueOf(3_123_456_789L);
        BigInteger result = DurationConversions.toBigInteger(d, dummyConverter());
        assertEquals(expected, result);
    }

    @Test
    public void testToDouble_basic() {
        Duration d = Duration.ofSeconds(4, 500_000_000); // 4.5 seconds
        double val = DurationConversions.toDouble(d, dummyConverter());
        assertEquals(4.5, val, 1e-12);
    }

    @Test
    public void testToBigDecimal_basic() {
        Duration d = Duration.ofSeconds(7, 250_000_000); // 7.25 seconds
        BigDecimal bd = DurationConversions.toBigDecimal(d, dummyConverter());
        assertEquals(new BigDecimal("7.25"), bd);
    }

    @Test
    public void testToTimestamp_basic() {
        Duration d = Duration.ofSeconds(1, 0); // exactly 1 second after epoch
        Timestamp ts = DurationConversions.toTimestamp(d, dummyConverter());
        assertEquals(Timestamp.from(Instant.EPOCH.plusSeconds(1)), ts);
    }

    /* --------------------- edge case / exception tests --------------------- */

    @Test
    public void testToMap_zeroDuration() {
        Duration d = Duration.ZERO;
        Map<String,Object> map = DurationConversions.toMap(d, dummyConverter());
        assertThat(map, hasEntry("seconds", (Object) 0L));
        assertThat(map, hasEntry("nanos", (Object) 0));
    }

    @Test
    public void testToMap_negativeDuration() {
        Duration d = Duration.ofSeconds(-5, -300_000_000); // -5.3 seconds
        Map<String,Object> map = DurationConversions.toMap(d, dummyConverter());
        assertThat(map, hasEntry("seconds", (Object) -5L));
        assertThat(map, hasEntry("nanos", (Object) -300_000_000));
    }

    @Test
    public void testToLong_zeroAndNegative() {
        assertEquals(0L, DurationConversions.toLong(Duration.ZERO, dummyConverter()));
        assertEquals(-5_300L, DurationConversions.toLong(Duration.ofSeconds(-5, -300_000_000), dummyConverter()));
    }

    @Test(expected = ArithmeticException.class)
    public void testToLong_overflow() {
        // Duration that exceeds Long.MAX_VALUE milliseconds
        // Long.MAX_VALUE ms ≈ 9_223_372_036_854_775_807 ms → ~9.22e18 ms → ~9.22e15 seconds
        long secondsOverflow = Long.MAX_VALUE / 1000 + 1; // this will overflow when multiplied by 1000
        Duration d = Duration.ofSeconds(secondsOverflow, 0);
        DurationConversions.toLong(d, dummyConverter()); // should throw
    }

    @Test
    public void testToAtomicLong_overflow() {
        // Same overflow scenario, but AtomicLong constructor will receive the overflowed value
        // The method itself does not throw; it propagates the ArithmeticException from toLong.
        try {
            long secondsOverflow = Long.MAX_VALUE / 1000 + 1;
            Duration d = Duration.ofSeconds(secondsOverflow, 0);
            DurationConversions.toAtomicLong(d, dummyConverter());
            fail("Expected ArithmeticException due to overflow");
        } catch (ArithmeticException ignored) {
        }
    }

    @Test
    public void testToBigInteger_negative() {
        Duration d = Duration.ofSeconds(-2, -400_000_000); // -2.4 seconds
        // Expected nanoseconds = -2 * 1_000_000_000 + (-400_000_000) = -2_400_000_000
        BigInteger expected = BigInteger.valueOf(-2_400_000_000L);
        assertEquals(expected, DurationConversions.toBigInteger(d, dummyConverter()));
    }

    @Test
    public void testToDouble_negative() {
        Duration d = Duration.ofSeconds(-3, -250_000_000); // -3.25 seconds
        double val = DurationConversions.toDouble(d, dummyConverter());
        assertEquals(-3.25, val, 1e-12);
    }

    @Test
    public void testToBigDecimal_negative() {
        Duration d = Duration.ofSeconds(-1, -500_000_000); // -1.5 seconds
        BigDecimal bd = DurationConversions.toBigDecimal(d, dummyConverter());
        assertEquals(new BigDecimal("-1.5"), bd);
    }

    @Test(expected = DateTimeException.class)
    public void testToTimestamp_overflow() {
        // Instant.MAX is  +1000000000-12-31T23:59:59.999999999Z
        // Adding a duration that pushes beyond that should throw DateTimeException
        Duration d = Duration.ofSeconds(Long.MAX_VALUE, 0); // absurdly large
        DurationConversions.toTimestamp(d, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_nullInput() {
        DurationConversions.toMap(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_nullInput() {
        DurationConversions.toLong(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_nullInput() {
        DurationConversions.toAtomicLong(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_nullInput() {
        DurationConversions.toBigInteger(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_nullInput() {
        DurationConversions.toDouble(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_nullInput() {
        DurationConversions.toBigDecimal(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestamp_nullInput() {
        DurationConversions.toTimestamp(null, dummyConverter());
    }
}
