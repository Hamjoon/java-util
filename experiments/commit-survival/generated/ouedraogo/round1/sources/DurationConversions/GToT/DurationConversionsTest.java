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
import static org.hamcrest.Matchers.*;

public class DurationConversionsTest {

    // -----------------------------------------------------------------------
    // Helper – a minimal Converter instance (the conversion methods ignore it)
    // -----------------------------------------------------------------------
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    // -----------------------------------------------------------------------
    // 1. toMap
    // -----------------------------------------------------------------------
    @Test
    public void testToMap_basicPositiveDuration() {
        Duration d = Duration.ofSeconds(10, 123_456_789);
        Map<String, Object> map = DurationConversions.toMap(d, DUMMY_CONVERTER);

        assertNotNull(map);
        assertEquals(2, map.size());
        assertThat(map, hasEntry("seconds", 10L));
        assertThat(map, hasEntry("nanos", 123_456_789));
    }

    @Test
    public void testToMap_zeroAndNegativeDuration() {
        // zero duration
        Duration zero = Duration.ZERO;
        Map<String, Object> zeroMap = DurationConversions.toMap(zero, DUMMY_CONVERTER);
        assertThat(zeroMap, hasEntry("seconds", 0L));
        assertThat(zeroMap, hasEntry("nanos", 0));

        // negative duration (e.g., -5 seconds and -200 nanoseconds)
        Duration negative = Duration.ofSeconds(-5, -200);
        Map<String, Object> negMap = DurationConversions.toMap(negative, DUMMY_CONVERTER);
        // Duration normalises the sign: -5 seconds -200 nanos => -5 seconds -200 nanos becomes -5 seconds -200 nanos
        // but Java's Duration stores nanos as positive offset within the second, so we check the raw values.
        assertThat(negMap, hasEntry("seconds", -5L));
        assertThat(negMap, hasEntry("nanos", -200));
    }

    // -----------------------------------------------------------------------
    // 2. toLong
    // -----------------------------------------------------------------------
    @Test
    public void testToLong_basic() {
        Duration d = Duration.ofSeconds(2, 500_000_000); // 2.5 seconds
        long millis = DurationConversions.toLong(d, DUMMY_CONVERTER);
        assertEquals(2500L, millis);
    }

    @Test
    public void testToLong_negativeAndEdgeValues() {
        Duration negative = Duration.ofSeconds(-1, -750_000_000); // -1.75 seconds
        long millis = DurationConversions.toLong(negative, DUMMY_CONVERTER);
        // Duration.toMillis truncates toward zero, so -1750 ms becomes -1750
        assertEquals(-1750L, millis);

        // Very large duration that still fits in long milliseconds
        Duration large = Duration.ofSeconds(Long.MAX_VALUE / 1000, 0);
        long expected = large.toMillis(); // rely on JDK calculation
        assertEquals(expected, DurationConversions.toLong(large, DUMMY_CONVERTER));
    }

    // -----------------------------------------------------------------------
    // 3. toAtomicLong
    // -----------------------------------------------------------------------
    @Test
    public void testToAtomicLong_basic() {
        Duration d = Duration.ofSeconds(3, 250_000_000); // 3.25 seconds
        AtomicLong atomic = DurationConversions.toAtomicLong(d, DUMMY_CONVERTER);
        assertEquals(3250L, atomic.get());
    }

    @Test
    public void testToAtomicLong_negative() {
        Duration d = Duration.ofSeconds(-2, -500_000_000); // -2.5 seconds
        AtomicLong atomic = DurationConversions.toAtomicLong(d, DUMMY_CONVERTER);
        assertEquals(-2500L, atomic.get());
    }

    // -----------------------------------------------------------------------
    // 4. toBigInteger
    // -----------------------------------------------------------------------
    @Test
    public void testToBigInteger_basic() {
        Duration d = Duration.ofSeconds(4, 123_456_789);
        BigInteger bi = DurationConversions.toBigInteger(d, DUMMY_CONVERTER);
        BigInteger expected = BigInteger.valueOf(4L).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(123_456_789L));
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigInteger_negativeAndLarge() {
        // Negative duration
        Duration negative = Duration.ofSeconds(-1, -1);
        BigInteger biNeg = DurationConversions.toBigInteger(negative, DUMMY_CONVERTER);
        BigInteger expectedNeg = BigInteger.valueOf(-1L).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(-1L));
        assertEquals(expectedNeg, biNeg);

        // Very large seconds (beyond long range for millis but fine for BigInteger)
        Duration huge = Duration.ofSeconds(Long.MAX_VALUE, 999_999_999);
        BigInteger biHuge = DurationConversions.toBigInteger(huge, DUMMY_CONVERTER);
        BigInteger expectedHuge = BigInteger.valueOf(Long.MAX_VALUE).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(999_999_999L));
        assertEquals(expectedHuge, biHuge);
    }

    // -----------------------------------------------------------------------
    // 5. toDouble
    // -----------------------------------------------------------------------
    @Test
    public void testToDouble_basic() {
        Duration d = Duration.ofSeconds(5, 500_000_000); // 5.5 seconds
        double val = DurationConversions.toDouble(d, DUMMY_CONVERTER);
        assertEquals(5.5, val, 0.0);
    }

    @Test
    public void testToDouble_negativeAndPrecision() {
        Duration d = Duration.ofSeconds(-3, -250_000_000); // -3.25 seconds
        double val = DurationConversions.toDouble(d, DUMMY_CONVERTER);
        assertEquals(-3.25, val, 0.0);

        // Precision test – many nanoseconds
        Duration manyNanos = Duration.ofSeconds(0, 999_999_999);
        double many = DurationConversions.toDouble(manyNanos, DUMMY_CONVERTER);
        assertEquals(0.999_999_999, many, 1e-12);
    }

    // -----------------------------------------------------------------------
    // 6. toBigDecimal
    // -----------------------------------------------------------------------
    @Test
    public void testToBigDecimal_basic() {
        Duration d = Duration.ofSeconds(2, 250_000_000); // 2.25 seconds
        BigDecimal bd = DurationConversions.toBigDecimal(d, DUMMY_CONVERTER);
        assertEquals(new BigDecimal("2.25"), bd);
    }

    @Test
    public void testToBigDecimal_negativeAndLargeScale() {
        Duration d = Duration.ofSeconds(-1, -750_000_000); // -1.75 seconds
        BigDecimal bd = DurationConversions.toBigDecimal(d, DUMMY_CONVERTER);
        assertEquals(new BigDecimal("-1.75"), bd);

        // Large seconds to ensure scale handling
        Duration largeSec = Duration.ofSeconds(123456789L, 0);
        BigDecimal bdLarge = DurationConversions.toBigDecimal(largeSec, DUMMY_CONVERTER);
        assertEquals(new BigDecimal("123456789"), bdLarge);
    }

    // -----------------------------------------------------------------------
    // 7. toTimestamp
    // -----------------------------------------------------------------------
    @Test
    public void testToTimestamp_basic() {
        Duration d = Duration.ofSeconds(1, 0); // exactly 1 second after epoch
        Timestamp ts = DurationConversions.toTimestamp(d, DUMMY_CONVERTER);
        Timestamp expected = Timestamp.from(Instant.EPOCH.plusSeconds(1));
        assertEquals(expected, ts);
    }

    @Test
    public void testToTimestamp_withNanosAndNegative() {
        // Positive duration with nanoseconds
        Duration pos = Duration.ofSeconds(0, 123_456_789);
        Timestamp tsPos = DurationConversions.toTimestamp(pos, DUMMY_CONVERTER);
        Timestamp expectedPos = Timestamp.from(Instant.EPOCH.plusNanos(123_456_789));
        assertEquals(expectedPos, tsPos);

        // Negative duration (before epoch)
        Duration neg = Duration.ofSeconds(-2, -500_000_000); // -2.5 seconds
        Timestamp tsNeg = DurationConversions.toTimestamp(neg, DUMMY_CONVERTER);
        Timestamp expectedNeg = Timestamp.from(Instant.EPOCH.minusSeconds(2).minusNanos(500_000_000));
        assertEquals(expectedNeg, tsNeg);
    }

    // -----------------------------------------------------------------------
    // 8. Verify that passing a non‑Duration object throws ClassCastException
    //    (All conversion methods cast the input to Duration internally)
    // -----------------------------------------------------------------------
    @Test(expected = ClassCastException.class)
    public void testToMap_invalidSource() {
        DurationConversions.toMap("not a duration", DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToLong_invalidSource() {
        DurationConversions.toLong(42, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLong_invalidSource() {
        DurationConversions.toAtomicLong(new Object(), DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigInteger_invalidSource() {
        DurationConversions.toBigInteger(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToDouble_invalidSource() {
        DurationConversions.toDouble(new CompactLinkedMap<>(), DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigDecimal_invalidSource() {
        DurationConversions.toBigDecimal(Instant.now(), DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToTimestamp_invalidSource() {
        DurationConversions.toTimestamp(Boolean.TRUE, DUMMY_CONVERTER);
    }
}
