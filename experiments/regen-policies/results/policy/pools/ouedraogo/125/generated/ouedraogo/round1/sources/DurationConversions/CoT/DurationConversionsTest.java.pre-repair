package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;

public class DurationConversionsTest {

    // a minimal, usable Converter instance – the class under test never uses it
    private final Converter converter = new Converter(new ConverterOptions());

    /* -----------------------------------------------------------
     *  BASIC FUNCTIONALITY TESTS
     * ----------------------------------------------------------- */

    @Test
    public void testToMapBasic() {
        Duration d = Duration.ofSeconds(5, 123_456_789);
        Map<String, Object> map = DurationConversions.toMap(d, converter);
        assertEquals("Map should contain exactly two entries", 2, map.size());
        assertEquals("seconds field", 5L, map.get("seconds"));
        assertEquals("nanos field", 123_456_789, map.get("nanos"));
    }

    @Test
    public void testToLongBasic() {
        Duration d = Duration.ofSeconds(2, 500_000_000); // 2.5 seconds
        long millis = DurationConversions.toLong(d, converter);
        assertEquals(2500L, millis);
    }

    @Test
    public void testToAtomicLongBasic() {
        Duration d = Duration.ofSeconds(3, 250_000_000); // 3.25 seconds
        AtomicLong al = DurationConversions.toAtomicLong(d, converter);
        assertEquals(3250L, al.get());
    }

    @Test
    public void testToBigIntegerBasic() {
        Duration d = Duration.ofSeconds(4, 12);
        BigInteger bi = DurationConversions.toBigInteger(d, converter);
        // 4 seconds = 4,000,000,000 ns + 12 ns = 4,000,000,012 ns
        assertEquals(BigInteger.valueOf(4_000_000_012L), bi);
    }

    @Test
    public void testToDoubleBasic() {
        Duration d = Duration.ofSeconds(1, 500_000_000); // 1.5 seconds
        double val = DurationConversions.toDouble(d, converter);
        assertEquals(1.5, val, 0.000000001);
    }

    @Test
    public void testToBigDecimalBasic() {
        Duration d = Duration.ofSeconds(0, 250_000_000); // 0.25 seconds
        BigDecimal bd = DurationConversions.toBigDecimal(d, converter);
        assertEquals(new BigDecimal("0.25"), bd);
    }

    @Test
    public void testToTimestampBasic() {
        Duration d = Duration.ofSeconds(10, 0);
        Timestamp ts = DurationConversions.toTimestamp(d, converter);
        Timestamp expected = Timestamp.from(Instant.EPOCH.plusSeconds(10));
        assertEquals(expected, ts);
    }

    /* -----------------------------------------------------------
     *  EDGE CASE / EXCEPTION TESTS
     * ----------------------------------------------------------- */

    // ---------- toMap edge cases ----------
    @Test(expected = NullPointerException.class)
    public void testToMapNullArgument() {
        DurationConversions.toMap(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWrongTypeArgument() {
        DurationConversions.toMap("not a duration", converter);
    }

    // ---------- toLong edge cases ----------
    @Test(expected = ArithmeticException.class)
    public void testToLongOverflow() {
        // Duration.ofSeconds(Long.MAX_VALUE) would overflow when multiplied by 1000
        Duration huge = Duration.ofSeconds(Long.MAX_VALUE / 1000 + 1);
        DurationConversions.toLong(huge, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLongNullArgument() {
        DurationConversions.toLong(null, converter);
    }

    // ---------- toAtomicLong edge cases ----------
    @Test
    public void testToAtomicLongNegative() {
        Duration d = Duration.ofSeconds(-2, -300_000_000); // -2.3 seconds
        AtomicLong al = DurationConversions.toAtomicLong(d, converter);
        assertEquals(-2300L, al.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLongNullArgument() {
        DurationConversions.toAtomicLong(null, converter);
    }

    // ---------- toBigInteger edge cases ----------
    @Test
    public void testToBigIntegerNegative() {
        Duration d = Duration.ofSeconds(-1, -500);
        BigInteger bi = DurationConversions.toBigInteger(d, converter);
        // -1 second = -1_000_000_000 ns, plus -500 ns = -1_000_000_500 ns
        assertEquals(BigInteger.valueOf(-1_000_000_500L), bi);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigIntegerNullArgument() {
        DurationConversions.toBigInteger(null, converter);
    }

    // ---------- toDouble edge cases ----------
    @Test
    public void testToDoubleFractionalNanos() {
        Duration d = Duration.ofSeconds(0, 123_456); // 0.000123456 seconds
        double val = DurationConversions.toDouble(d, converter);
        assertEquals(0.000123456, val, 1e-12);
    }

    @Test(expected = NullPointerException.class)
    public void testToDoubleNullArgument() {
        DurationConversions.toDouble(null, converter);
    }

    // ---------- toBigDecimal edge cases ----------
    @Test
    public void testToBigDecimalFractionalNanos() {
        Duration d = Duration.ofSeconds(0, 987_654_321);
        BigDecimal bd = DurationConversions.toBigDecimal(d, converter);
        assertEquals(new BigDecimal("0.987654321"), bd);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalNullArgument() {
        DurationConversions.toBigDecimal(null, converter);
    }

    // ---------- toTimestamp edge cases ----------
    @Test(expected = DateTimeException.class)
    public void testToTimestampBeyondInstantMax() {
        // Instant.MAX is about year 292278994‑08‑17; adding a huge duration overflows
        Duration tooBig = Duration.ofSeconds(Long.MAX_VALUE);
        DurationConversions.toTimestamp(tooBig, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestampNullArgument() {
        DurationConversions.toTimestamp(null, converter);
    }

    // ---------- generic wrong‑type checks ----------
    @Test(expected = ClassCastException.class)
    public void testToLongWrongType() {
        DurationConversions.toLong(12345, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLongWrongType() {
        DurationConversions.toAtomicLong(new Object(), converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigIntegerWrongType() {
        DurationConversions.toBigInteger(Boolean.TRUE, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToDoubleWrongType() {
        DurationConversions.toDouble(new CompactMap<>(), converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigDecimalWrongType() {
        DurationConversions.toBigDecimal(new java.util.ArrayList<>(), converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToTimestampWrongType() {
        DurationConversions.toTimestamp("not a duration", converter);
    }
}
