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

    /** Helper to create a dummy Converter – the implementation is not used by DurationConversions. */
    private static Converter dummyConverter() {
        // Converter requires a ConverterOptions instance; assume a public no‑arg constructor exists.
        return new Converter(new ConverterOptions());
    }

    /* -----------------------------------------------------------
     *  toMap tests
     * ----------------------------------------------------------- */

    @Test
    public void toMapTypicalValues() {
        Duration d = Duration.ofSeconds(123, 456_789);
        Map<String, Object> map = DurationConversions.toMap(d, dummyConverter());

        assertThat(map, allOf(
                hasEntry("seconds", 123L),
                hasEntry("nanos", 456_789)
        ));
        // Ensure map is a CompactLinkedMap (or at least a CompactMap)
        assertTrue(map instanceof CompactLinkedMap);
    }

    @Test
    public void toMapZeroDuration() {
        Duration d = Duration.ZERO;
        Map<String, Object> map = DurationConversions.toMap(d, dummyConverter());

        assertThat(map, allOf(
                hasEntry("seconds", 0L),
                hasEntry("nanos", 0)
        ));
    }

    @Test(expected = ClassCastException.class)
    public void toMapWithInvalidSource() {
        DurationConversions.toMap("not a duration", dummyConverter());
    }

    /* -----------------------------------------------------------
     *  toLong tests
     * ----------------------------------------------------------- */

    @Test
    public void toLongTypical() {
        Duration d = Duration.ofSeconds(5, 250_000_000); // 5.25 seconds
        long millis = DurationConversions.toLong(d, dummyConverter());
        assertEquals(5_250L, millis);
    }

    @Test
    public void toLongNegativeDuration() {
        Duration d = Duration.ofSeconds(-3, -500_000_000); // -3.5 seconds
        long millis = DurationConversions.toLong(d, dummyConverter());
        assertEquals(-3_500L, millis);
    }

    @Test(expected = ClassCastException.class)
    public void toLongInvalidSource() {
        DurationConversions.toLong(42, dummyConverter());
    }

    /* -----------------------------------------------------------
     *  toAtomicLong tests
     * ----------------------------------------------------------- */

    @Test
    public void toAtomicLongTypical() {
        Duration d = Duration.ofMillis(987);
        AtomicLong atomic = DurationConversions.toAtomicLong(d, dummyConverter());
        assertEquals(987L, atomic.get());
    }

    @Test
    public void toAtomicLongLargeValue() {
        Duration d = Duration.ofSeconds(Long.MAX_VALUE / 1000, 0); // large but still fits in long millis
        AtomicLong atomic = DurationConversions.toAtomicLong(d, dummyConverter());
        assertEquals(d.toMillis(), atomic.get());
    }

    @Test(expected = ClassCastException.class)
    public void toAtomicLongInvalidSource() {
        DurationConversions.toAtomicLong(new Object(), dummyConverter());
    }

    /* -----------------------------------------------------------
     *  toBigInteger tests
     * ----------------------------------------------------------- */

    @Test
    public void toBigIntegerTypical() {
        Duration d = Duration.ofSeconds(2, 123_456_789);
        BigInteger result = DurationConversions.toBigInteger(d, dummyConverter());

        BigInteger expected = BigInteger.valueOf(2).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(123_456_789L));
        assertEquals(expected, result);
    }

    @Test
    public void toBigIntegerNegative() {
        Duration d = Duration.ofSeconds(-1, -250_000_000);
        BigInteger result = DurationConversions.toBigInteger(d, dummyConverter());

        BigInteger expected = BigInteger.valueOf(-1).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(-250_000_000L));
        assertEquals(expected, result);
    }

    @Test(expected = ClassCastException.class)
    public void toBigIntegerInvalidSource() {
        DurationConversions.toBigInteger(Boolean.TRUE, dummyConverter());
    }

    /* -----------------------------------------------------------
     *  toDouble tests
     * ----------------------------------------------------------- */

    @Test
    public void toDoubleTypical() {
        Duration d = Duration.ofSeconds(3, 500_000_000); // 3.5 seconds
        double val = DurationConversions.toDouble(d, dummyConverter());
        assertEquals(3.5, val, 0.0);
    }

    @Test
    public void toDoublePrecisionEdge() {
        // 1 nanosecond = 1e-9 seconds
        Duration d = Duration.ofNanos(1);
        double val = DurationConversions.toDouble(d, dummyConverter());
        assertEquals(1e-9, val, 0.0);
    }

    @Test
    public void toDoubleNegative() {
        Duration d = Duration.ofSeconds(-2, -250_000_000); // -2.25 seconds
        double val = DurationConversions.toDouble(d, dummyConverter());
        assertEquals(-2.25, val, 0.0);
    }

    @Test(expected = ClassCastException.class)
    public void toDoubleInvalidSource() {
        DurationConversions.toDouble(new Object(), dummyConverter());
    }

    /* -----------------------------------------------------------
     *  toBigDecimal tests
     * ----------------------------------------------------------- */

    @Test
    public void toBigDecimalTypical() {
        Duration d = Duration.ofSeconds(4, 750_000_000); // 4.75 seconds
        BigDecimal bd = DurationConversions.toBigDecimal(d, dummyConverter());
        assertEquals(new BigDecimal("4.75"), bd);
    }

    @Test
    public void toBigDecimalVerySmall() {
        Duration d = Duration.ofNanos(1);
        BigDecimal bd = DurationConversions.toBigDecimal(d, dummyConverter());
        assertEquals(new BigDecimal("0.000000001"), bd);
    }

    @Test
    public void toBigDecimalNegative() {
        Duration d = Duration.ofSeconds(-5, -123_456_789);
        BigDecimal bd = DurationConversions.toBigDecimal(d, dummyConverter());
        BigDecimal expected = new BigDecimal("-5.123456789");
        assertEquals(0, expected.compareTo(bd));
    }

    @Test(expected = ClassCastException.class)
    public void toBigDecimalInvalidSource() {
        DurationConversions.toBigDecimal(null, dummyConverter());
    }

    /* -----------------------------------------------------------
     *  toTimestamp tests
     * ----------------------------------------------------------- */

    @Test
    public void toTimestampPositiveDuration() {
        Duration d = Duration.ofSeconds(10, 250_000_000); // 10.25 seconds after epoch
        Timestamp ts = DurationConversions.toTimestamp(d, dummyConverter());

        Instant expectedInstant = Instant.EPOCH.plus(d);
        Timestamp expectedTs = Timestamp.from(expectedInstant);
        assertEquals(expectedTs, ts);
    }

    @Test
    public void toTimestampZeroDuration() {
        Duration d = Duration.ZERO;
        Timestamp ts = DurationConversions.toTimestamp(d, dummyConverter());
        assertEquals(Timestamp.from(Instant.EPOCH), ts);
    }

    @Test
    public void toTimestampNegativeDuration() {
        Duration d = Duration.ofSeconds(-1, -500_000_000); // -1.5 seconds
        Timestamp ts = DurationConversions.toTimestamp(d, dummyConverter());

        Instant expectedInstant = Instant.EPOCH.plus(d);
        Timestamp expectedTs = Timestamp.from(expectedInstant);
        assertEquals(expectedTs, ts);
    }

    @Test(expected = ClassCastException.class)
    public void toTimestampInvalidSource() {
        DurationConversions.toTimestamp(12345, dummyConverter());
    }
}
