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

    // Helper to create a dummy Converter – the DurationConversions methods do not use it,
    // but the API requires a non‑null instance.
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    /*** toMap ***/

    @Test
    public void testToMapWithZeroDuration() {
        Duration d = Duration.ZERO;
        Map result = DurationConversions.toMap(d, dummyConverter());

        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(0L, result.get("seconds"));
        assertEquals(0, result.get("nanos"));
    }

    @Test
    public void testToMapWithNegativeDuration() {
        Duration d = Duration.ofSeconds(-5, -123456789);
        Map result = DurationConversions.toMap(d, dummyConverter());

        // Duration normalises the sign, so -5 seconds and -123456789 nanos become -6 seconds + 876543211 nanos
        assertEquals(-6L, result.get("seconds"));
        assertEquals(876543211, result.get("nanos"));
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithInvalidInput() {
        DurationConversions.toMap("not a duration", dummyConverter());
    }

    /*** toLong ***/

    @Test
    public void testToLongPositive() {
        Duration d = Duration.ofSeconds(123, 456_000_000); // 123.456 seconds
        long expected = d.toMillis(); // 123456 ms
        assertEquals(expected, DurationConversions.toLong(d, dummyConverter()));
    }

    @Test
    public void testToLongNegative() {
        Duration d = Duration.ofSeconds(-2, -500_000_000); // -2.5 seconds
        long expected = d.toMillis(); // -2500 ms
        assertEquals(expected, DurationConversions.toLong(d, dummyConverter()));
    }

    @Test(expected = ClassCastException.class)
    public void testToLongInvalidInput() {
        DurationConversions.toLong(42, dummyConverter());
    }

    /*** toAtomicLong ***/

    @Test
    public void testToAtomicLong() {
        Duration d = Duration.ofMillis(9876);
        AtomicLong al = DurationConversions.toAtomicLong(d, dummyConverter());
        assertEquals(d.toMillis(), al.get());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLongInvalidInput() {
        DurationConversions.toAtomicLong(new Object(), dummyConverter());
    }

    /*** toBigInteger ***/

    @Test
    public void testToBigIntegerSimple() {
        Duration d = Duration.ofSeconds(2, 300);
        // 2 seconds = 2_000_000_000 nanos, plus 300 = 2_000_000_300
        BigInteger expected = BigInteger.valueOf(2L).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(300));
        assertEquals(expected, DurationConversions.toBigInteger(d, dummyConverter()));
    }

    @Test
    public void testToBigIntegerLarge() {
        long seconds = Long.MAX_VALUE / 2;
        int nanos = 999_999_999;
        Duration d = Duration.ofSeconds(seconds, nanos);
        BigInteger expected = BigInteger.valueOf(seconds).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(nanos));
        assertEquals(expected, DurationConversions.toBigInteger(d, dummyConverter()));
    }

    @Test(expected = ClassCastException.class)
    public void testToBigIntegerInvalidInput() {
        DurationConversions.toBigInteger(null, dummyConverter());
    }

    /*** toDouble ***/

    @Test
    public void testToDoubleExact() {
        Duration d = Duration.ofSeconds(3, 500_000_000); // 3.5 seconds
        double expected = 3.5;
        assertEquals(expected, DurationConversions.toDouble(d, dummyConverter()), 0.0);
    }

    @Test
    public void testToDoubleNegative() {
        Duration d = Duration.ofSeconds(-1, -250_000_000); // -1.25 seconds
        double expected = -1.25;
        assertEquals(expected, DurationConversions.toDouble(d, dummyConverter()), 0.0);
    }

    @Test(expected = ClassCastException.class)
    public void testToDoubleInvalidInput() {
        DurationConversions.toDouble(new Object(), dummyConverter());
    }

    /*** toBigDecimal ***/

    @Test
    public void testToBigDecimal() {
        Duration d = Duration.ofSeconds(7, 123_456_789);
        BigDecimal bd = DurationConversions.toBigDecimal(d, dummyConverter());
        // Expected value: seconds + nanos / 1_000_000_000
        BigDecimal expected = new BigDecimal("7.123456789");
        assertEquals(0, bd.compareTo(expected));
    }

    @Test(expected = ClassCastException.class)
    public void testToBigDecimalInvalidInput() {
        DurationConversions.toBigDecimal("oops", dummyConverter());
    }

    /*** toTimestamp ***/

    @Test
    public void testToTimestampZero() {
        Duration d = Duration.ZERO;
        Timestamp ts = DurationConversions.toTimestamp(d, dummyConverter());
        assertEquals(0L, ts.getTime());
        assertEquals(0, ts.getNanos());
    }

    @Test
    public void testToTimestampPositive() {
        Duration d = Duration.ofSeconds(5, 250_000_000); // 5.25 seconds
        Timestamp ts = DurationConversions.toTimestamp(d, dummyConverter());

        // The underlying epoch millis should be 5250 ms
        assertEquals(5250L, ts.getTime());

        // The nanos field contains the nanosecond part of the timestamp (not just the duration)
        // Timestamp stores nanos modulo 1_000_000_000, so we expect 250_000_000
        assertEquals(250_000_000, ts.getNanos());
    }

    @Test
    public void testToTimestampNegative() {
        Duration d = Duration.ofSeconds(-2, -300_000_000); // -2.3 seconds
        Timestamp ts = DurationConversions.toTimestamp(d, dummyConverter());

        // Epoch minus 2.3 seconds = -2300 ms (i.e., 1970‑01‑01T00:00:00.000 minus 2.3s)
        assertEquals(-2300L, ts.getTime());

        // The nanosecond part should be 700_000_000 (because -300_000_000 ns normalises)
        assertEquals(700_000_000, ts.getNanos());
    }

    @Test(expected = ClassCastException.class)
    public void testToTimestampInvalidInput() {
        DurationConversions.toTimestamp(12345, dummyConverter());
    }
}
