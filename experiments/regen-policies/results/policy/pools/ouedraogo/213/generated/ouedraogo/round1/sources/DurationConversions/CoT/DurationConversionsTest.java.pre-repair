package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.BigIntegerConversions;
import com.cedarsoftware.util.convert.BigDecimalConversions;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.time.Duration;
import java.time.Instant;
import java.math.BigInteger;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

public class DurationConversionsTest {

    // The methods under test ignore the Converter, but a non‑null instance keeps the signature happy.
    private final Converter converter = new Converter(new ConverterOptions());

    /* -------------------------------------------------
       Basic “happy‑path” tests
       ------------------------------------------------- */

    @Test
    public void testToMap() {
        Duration d = Duration.ofSeconds(5, 123_456_789);
        Map result = DurationConversions.toMap(d, converter);
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(d.toString(), result.get(MapConversions.DURATION));
    }

    @Test
    public void testToLong() {
        Duration d = Duration.ofMillis(1_234);
        long ms = DurationConversions.toLong(d, converter);
        assertEquals(1_234L, ms);
    }

    @Test
    public void testToAtomicLong() {
        Duration d = Duration.ofSeconds(2);
        AtomicLong al = DurationConversions.toAtomicLong(d, converter);
        assertEquals(d.toMillis(), al.get());
    }

    @Test
    public void testToBigInteger() {
        Duration d = Duration.ofSeconds(1, 500);
        BigInteger bi = DurationConversions.toBigInteger(d, converter);
        BigInteger expected = BigInteger.valueOf(1)
                .multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(500));
        assertEquals(expected, bi);
    }

    @Test
    public void testToDouble() {
        Duration d = Duration.ofSeconds(2, 250_000_000); // 2.25 seconds
        double val = DurationConversions.toDouble(d, converter);
        assertEquals(2.25, val, 1e-9);
    }

    @Test
    public void testToBigDecimal() {
        Duration d = Duration.ofSeconds(3, 333_333_333);
        BigDecimal bd = DurationConversions.toBigDecimal(d, converter);
        BigDecimal expected = new BigDecimal("3.333333333");
        assertEquals(0, bd.compareTo(expected));
    }

    @Test
    public void testToTimestamp() {
        Duration d = Duration.ofSeconds(10);
        Timestamp ts = DurationConversions.toTimestamp(d, converter);
        Timestamp expected = Timestamp.from(Instant.EPOCH.plusSeconds(10));
        assertEquals(expected, ts);
    }

    /* -------------------------------------------------
       Edge‑case tests
       ------------------------------------------------- */

    @Test
    public void testZeroDurationConversions() {
        Duration zero = Duration.ZERO;

        assertEquals(0L, DurationConversions.toLong(zero, converter));
        assertEquals(0L, DurationConversions.toAtomicLong(zero, converter).get());
        assertEquals(BigInteger.ZERO, DurationConversions.toBigInteger(zero, converter));
        assertEquals(0.0, DurationConversions.toDouble(zero, converter), 0.0);
        assertEquals(BigDecimal.ZERO, DurationConversions.toBigDecimal(zero, converter));
        assertEquals(Timestamp.from(Instant.EPOCH), DurationConversions.toTimestamp(zero, converter));
    }

    @Test
    public void testNegativeDurationConversions() {
        // Create a negative duration: -5 seconds and -300 nanoseconds (normalized)
        Duration d = Duration.ofSeconds(-5).minusNanos(300);

        assertEquals(d.toMillis(), DurationConversions.toLong(d, converter));
        assertEquals(d.toMillis(), DurationConversions.toAtomicLong(d, converter).get());

        BigInteger expectedBi = BigInteger.valueOf(d.getSeconds())
                .multiply(BigIntegerConversions.BILLION)
                .add(BigInteger.valueOf(d.getNano()));
        assertEquals(expectedBi, DurationConversions.toBigInteger(d, converter));

        double expectedDouble = BigDecimalConversions.secondsAndNanosToDouble(d.getSeconds(), d.getNano()).doubleValue();
        assertEquals(expectedDouble, DurationConversions.toDouble(d, converter), 1e-12);

        BigDecimal expectedBd = BigDecimalConversions.secondsAndNanosToDouble(d.getSeconds(), d.getNano());
        assertEquals(0, DurationConversions.toBigDecimal(d, converter).compareTo(expectedBd));
    }

    @Test(expected = ArithmeticException.class)
    public void testToLongOverflow() {
        // Duration whose millisecond value exceeds Long.MAX_VALUE
        // Long.MAX_VALUE / 1000 gives the max seconds that still fit in millis.
        long tooManySeconds = Long.MAX_VALUE / 1000 + 1;
        Duration d = Duration.ofSeconds(tooManySeconds);
        DurationConversions.toLong(d, converter);
    }

    @Test(expected = java.time.DateTimeException.class)
    public void testToTimestampOverflow() {
        // Adding a huge duration to Instant.EPOCH will go beyond Instant.MAX
        Duration d = Duration.ofSeconds(Long.MAX_VALUE);
        DurationConversions.toTimestamp(d, converter);
    }

    /* -------------------------------------------------
       Null‑argument tests (all methods should NPE)
       ------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToMapNull() {
        DurationConversions.toMap(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLongNull() {
        DurationConversions.toLong(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLongNull() {
        DurationConversions.toAtomicLong(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigIntegerNull() {
        DurationConversions.toBigInteger(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToDoubleNull() {
        DurationConversions.toDouble(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalNull() {
        DurationConversions.toBigDecimal(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestampNull() {
        DurationConversions.toTimestamp(null, converter);
    }
}
