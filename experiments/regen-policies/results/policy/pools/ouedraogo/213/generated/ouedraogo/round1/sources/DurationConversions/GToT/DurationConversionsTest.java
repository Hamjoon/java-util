package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.MapConversions;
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

    // Helper to obtain a minimal Converter instance – the conversion methods do not use it.
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    /* ----------------------------------------------------------------------
     *  toMap tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToMapBasic() {
        Duration d = Duration.ofSeconds(10, 500_000_000); // 10.5 seconds
        Map<?, ?> map = DurationConversions.toMap(d, CONVERTER);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(MapConversions.DURATION));
        assertEquals(d.toString(), map.get(MapConversions.DURATION));
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithInvalidObject() {
        // Passing a non‑Duration should cause a ClassCastException
        DurationConversions.toMap("not a duration", CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToMapWithNull() {
        DurationConversions.toMap(null, CONVERTER);
    }

    /* ----------------------------------------------------------------------
     *  toLong tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToLongBasic() {
        Duration d = Duration.ofMillis(1234);
        long millis = DurationConversions.toLong(d, CONVERTER);
        assertEquals(1234L, millis);
    }

    @Test
    public void testToLongNegative() {
        Duration d = Duration.ofSeconds(-5, -200_000_000); // -5.2 seconds
        long millis = DurationConversions.toLong(d, CONVERTER);
        assertEquals(-5200L, millis);
    }

    @Test(expected = ArithmeticException.class)
    public void testToLongOverflow() {
        // Duration larger than Long.MAX_VALUE milliseconds triggers overflow
        Duration d = Duration.ofSeconds(Long.MAX_VALUE / 1000 + 1);
        DurationConversions.toLong(d, CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToLongInvalidObject() {
        DurationConversions.toLong(42, CONVERTER);
    }

    /* ----------------------------------------------------------------------
     *  toAtomicLong tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToAtomicLongBasic() {
        Duration d = Duration.ofSeconds(2, 250_000_000); // 2.25 s = 2250 ms
        AtomicLong a = DurationConversions.toAtomicLong(d, CONVERTER);
        assertEquals(2250L, a.get());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLongInvalidObject() {
        DurationConversions.toAtomicLong(new Object(), CONVERTER);
    }

    /* ----------------------------------------------------------------------
     *  toBigInteger tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToBigIntegerBasic() {
        Duration d = Duration.ofSeconds(3, 400_000_000); // 3.4 s = 3_400_000_000 ns
        BigInteger bi = DurationConversions.toBigInteger(d, CONVERTER);
        BigInteger expected = BigInteger.valueOf(3).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(400_000_000L));
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigIntegerNegative() {
        Duration d = Duration.ofSeconds(-1, -500_000_000); // -1.5 s = -1_500_000_000 ns
        BigInteger bi = DurationConversions.toBigInteger(d, CONVERTER);
        BigInteger expected = BigInteger.valueOf(-1).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(-500_000_000L));
        assertEquals(expected, bi);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigIntegerInvalidObject() {
        DurationConversions.toBigInteger(Boolean.TRUE, CONVERTER);
    }

    /* ----------------------------------------------------------------------
     *  toDouble tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToDoubleBasic() {
        Duration d = Duration.ofSeconds(5, 250_000_000); // 5.25 s
        double val = DurationConversions.toDouble(d, CONVERTER);
        assertEquals(5.25, val, 0.000_001);
    }

    @Test
    public void testToDoubleLarge() {
        Duration d = Duration.ofSeconds(Long.MAX_VALUE / 1_000_000_000L, 0);
        double val = DurationConversions.toDouble(d, CONVERTER);
        // The double representation may lose precision but should be finite and positive
        assertTrue(Double.isFinite(val));
        assertTrue(val > 0);
    }

    @Test(expected = ClassCastException.class)
    public void testToDoubleInvalidObject() {
        DurationConversions.toDouble(new Object(), CONVERTER);
    }

    /* ----------------------------------------------------------------------
     *  toBigDecimal tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToBigDecimalBasic() {
        Duration d = Duration.ofSeconds(7, 123_456_789);
        BigDecimal bd = DurationConversions.toBigDecimal(d, CONVERTER);
        BigDecimal expected = new BigDecimal("7.123456789");
        assertEquals(0, bd.compareTo(expected));
    }

    @Test
    public void testToBigDecimalNegative() {
        Duration d = Duration.ofSeconds(-2, -300_000_000);
        BigDecimal bd = DurationConversions.toBigDecimal(d, CONVERTER);
        BigDecimal expected = new BigDecimal("-2.3");
        assertEquals(0, bd.compareTo(expected));
    }

    @Test(expected = ClassCastException.class)
    public void testToBigDecimalInvalidObject() {
        DurationConversions.toBigDecimal(null, CONVERTER);
    }

    /* ----------------------------------------------------------------------
     *  toTimestamp tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToTimestampBasic() {
        Duration d = Duration.ofSeconds(1, 500_000_000); // 1.5 s after epoch
        Timestamp ts = DurationConversions.toTimestamp(d, CONVERTER);
        Instant expected = Instant.EPOCH.plus(d);
        assertEquals(Timestamp.from(expected), ts);
    }

    @Test
    public void testToTimestampNegative() {
        Duration d = Duration.ofSeconds(-2, -250_000_000); // 2.25 s before epoch
        Timestamp ts = DurationConversions.toTimestamp(d, CONVERTER);
        Instant expected = Instant.EPOCH.plus(d);
        assertEquals(Timestamp.from(expected), ts);
    }

    @Test(expected = ClassCastException.class)
    public void testToTimestampInvalidObject() {
        DurationConversions.toTimestamp(12345, CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestampNull() {
        DurationConversions.toTimestamp(null, CONVERTER);
    }
}
