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
import static org.hamcrest.Matchers.*;

public class DurationConversionsTest {

    // -----------------------------------------------------------------------
    // toMap
    // -----------------------------------------------------------------------
    @Test
    public void toMap_TypicalDuration_ReturnsCorrectMap() {
        Duration duration = Duration.ofHours(2).plusMinutes(30).plusSeconds(15);
        Map<String, Object> result = DurationConversions.toMap(duration, null);

        assertNotNull(result);
        assertThat(result, hasKey(MapConversions.DURATION));
        assertEquals(duration.toString(), result.get(MapConversions.DURATION));
    }

    @Test
    public void toMap_ZeroDuration_ReturnsMapWithZeroString() {
        Duration duration = Duration.ZERO;
        Map<String, Object> result = DurationConversions.toMap(duration, null);

        assertEquals("PT0S", result.get(MapConversions.DURATION));
    }

    @Test(expected = ClassCastException.class)
    public void toMap_NonDuration_ThrowsClassCastException() {
        DurationConversions.toMap("not a duration", null);
    }

    // -----------------------------------------------------------------------
    // toLong
    // -----------------------------------------------------------------------
    @Test
    public void toLong_TypicalDuration_ReturnsMillis() {
        Duration duration = Duration.ofMinutes(3).plusMillis(250);
        long expected = duration.toMillis();
        long actual = DurationConversions.toLong(duration, null);
        assertEquals(expected, actual);
    }

    @Test
    public void toLong_NegativeDuration_ReturnsNegativeMillis() {
        Duration duration = Duration.ofSeconds(-5).minusNanos(500_000_000);
        long expected = duration.toMillis(); // should be -5500 ms
        long actual = DurationConversions.toLong(duration, null);
        assertEquals(expected, actual);
    }

    @Test(expected = ArithmeticException.class)
    public void toLong_OverflowDuration_ThrowsArithmeticException() {
        // Duration that overflows when converted to millis (> Long.MAX_VALUE)
        Duration overflow = Duration.ofSeconds(Long.MAX_VALUE / 1000 + 1);
        DurationConversions.toLong(overflow, null);
    }

    @Test(expected = ClassCastException.class)
    public void toLong_NonDuration_ThrowsClassCastException() {
        DurationConversions.toLong(12345, null);
    }

    // -----------------------------------------------------------------------
    // toAtomicLong
    // -----------------------------------------------------------------------
    @Test
    public void toAtomicLong_TypicalDuration_ReturnsAtomicLongWithMillis() {
        Duration duration = Duration.ofSeconds(10).plusNanos(500_000_000);
        AtomicLong result = DurationConversions.toAtomicLong(duration, null);
        assertEquals(duration.toMillis(), result.get());
    }

    @Test
    public void toAtomicLong_NegativeDuration_ReturnsAtomicLongWithNegativeMillis() {
        Duration duration = Duration.ofSeconds(-2).minusNanos(250_000_000);
        AtomicLong result = DurationConversions.toAtomicLong(duration, null);
        assertEquals(duration.toMillis(), result.get());
    }

    @Test(expected = ClassCastException.class)
    public void toAtomicLong_NonDuration_ThrowsClassCastException() {
        DurationConversions.toAtomicLong(new Object(), null);
    }

    // -----------------------------------------------------------------------
    // toBigInteger
    // -----------------------------------------------------------------------
    @Test
    public void toBigInteger_TypicalDuration_ReturnsNanosecondsAsBigInteger() {
        Duration duration = Duration.ofSeconds(3).plusNanos(123_456_789);
        BigInteger expected = BigInteger.valueOf(3L).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(123_456_789L));
        assertEquals(expected, DurationConversions.toBigInteger(duration, null));
    }

    @Test
    public void toBigInteger_NegativeDuration_ReturnsNegativeNanoseconds() {
        Duration duration = Duration.ofSeconds(-1).minusNanos(250_000_000);
        BigInteger expected = BigInteger.valueOf(-1L).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(-250_000_000L));
        assertEquals(expected, DurationConversions.toBigInteger(duration, null));
    }

    @Test(expected = ClassCastException.class)
    public void toBigInteger_NonDuration_ThrowsClassCastException() {
        DurationConversions.toBigInteger(Boolean.TRUE, null);
    }

    // -----------------------------------------------------------------------
    // toDouble
    // -----------------------------------------------------------------------
    @Test
    public void toDouble_TypicalDuration_ReturnsExactDoubleSeconds() {
        Duration duration = Duration.ofSeconds(7).plusNanos(500_000_000);
        double expected = 7.5; // 7 seconds + 0.5 seconds
        double actual = DurationConversions.toDouble(duration, null);
        assertEquals(expected, actual, 0.0);
    }

    @Test
    public void toDouble_NegativeDuration_ReturnsNegativeDoubleSeconds() {
        Duration duration = Duration.ofSeconds(-3).minusNanos(250_000_000);
        double expected = -3.25;
        double actual = DurationConversions.toDouble(duration, null);
        assertEquals(expected, actual, 0.0);
    }

    @Test(expected = ClassCastException.class)
    public void toDouble_NonDuration_ThrowsClassCastException() {
        DurationConversions.toDouble(new int[]{1,2,3}, null);
    }

    // -----------------------------------------------------------------------
    // toBigDecimal
    // -----------------------------------------------------------------------
    @Test
    public void toBigDecimal_TypicalDuration_ReturnsExactBigDecimalSeconds() {
        Duration duration = Duration.ofSeconds(2).plusNanos(250_000_000);
        BigDecimal expected = BigDecimal.valueOf(2.25);
        BigDecimal actual = DurationConversions.toBigDecimal(duration, null);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void toBigDecimal_NegativeDuration_ReturnsNegativeBigDecimalSeconds() {
        Duration duration = Duration.ofSeconds(-5).minusNanos(750_000_000);
        BigDecimal expected = BigDecimal.valueOf(-5.75);
        BigDecimal actual = DurationConversions.toBigDecimal(duration, null);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test(expected = ClassCastException.class)
    public void toBigDecimal_NonDuration_ThrowsClassCastException() {
        DurationConversions.toBigDecimal("string", null);
    }

    // -----------------------------------------------------------------------
    // toTimestamp
    // -----------------------------------------------------------------------
    @Test
    public void toTimestamp_PositiveDuration_ReturnsCorrectTimestamp() {
        Duration duration = Duration.ofSeconds(1).plusMillis(500);
        Timestamp ts = DurationConversions.toTimestamp(duration, null);
        Instant expectedInstant = Instant.EPOCH.plus(duration);
        assertEquals(Timestamp.from(expectedInstant), ts);
    }

    @Test
    public void toTimestamp_NegativeDuration_ReturnsTimestampBeforeEpoch() {
        Duration duration = Duration.ofSeconds(-2).minusNanos(250_000_000);
        Timestamp ts = DurationConversions.toTimestamp(duration, null);
        Instant expectedInstant = Instant.EPOCH.plus(duration);
        assertEquals(Timestamp.from(expectedInstant), ts);
    }

    @Test(expected = ClassCastException.class)
    public void toTimestamp_NonDuration_ThrowsClassCastException() {
        DurationConversions.toTimestamp(42L, null);
    }

    // -----------------------------------------------------------------------
    // Miscellaneous edge cases
    // -----------------------------------------------------------------------
    @Test
    public void allMethods_HandleMaxDurationWherePossible() {
        // Max seconds that still fits into long milliseconds (Long.MAX_VALUE)
        long maxSeconds = Long.MAX_VALUE / 1000;
        Duration duration = Duration.ofSeconds(maxSeconds);
        // toLong should succeed (exact fit)
        assertEquals(duration.toMillis(), DurationConversions.toLong(duration, null));

        // toAtomicLong should also succeed
        assertEquals(duration.toMillis(), DurationConversions.toAtomicLong(duration, null).get());

        // toBigInteger should succeed (nanoseconds may be huge but BigInteger can hold it)
        BigInteger bi = DurationConversions.toBigInteger(duration, null);
        BigInteger expectedBi = BigInteger.valueOf(maxSeconds).multiply(BigInteger.valueOf(1_000_000_000L));
        assertEquals(expectedBi, bi);
    }
}
