package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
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
import static org.hamcrest.Matchers.closeTo;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link DurationConversions}.
 *
 * The tests cover every public static conversion method in the class.
 * A real {@link Converter} instance is supplied even though the conversion methods
 * currently ignore it – this mirrors the real usage pattern of the library.
 */
public class DurationConversionsTest {

    /** Helper to create a minimal Converter instance. */
    private static Converter createConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMap_WithPositiveDuration() {
        Duration duration = Duration.ofSeconds(5, 123_456_789); // PT5.123456789S
        Converter converter = createConverter();

        Map<String, Object> result = DurationConversions.toMap(duration, converter);

        assertNotNull("Result map must not be null", result);
        assertEquals("Map should contain exactly one entry", 1, result.size());
        assertTrue("Map must contain the DURATION key", result.containsKey(MapConversions.DURATION));
        assertEquals("Map value must be the ISO‑8601 string of the duration",
                duration.toString(),
                result.get(MapConversions.DURATION));
    }

    @Test
    public void testToMap_WithZeroDuration() {
        Duration duration = Duration.ZERO;
        Converter converter = createConverter();

        Map<String, Object> result = DurationConversions.toMap(duration, converter);
        assertEquals("PT0S", result.get(MapConversions.DURATION));
    }

    @Test
    public void testToLong_PositiveDuration() {
        Duration duration = Duration.ofMinutes(2).plusSeconds(30).plusMillis(250);
        Converter converter = createConverter();

        long millis = DurationConversions.toLong(duration, converter);
        assertEquals("Millis should match Duration.toMillis()", duration.toMillis(), millis);
    }

    @Test
    public void testToLong_NegativeDuration() {
        Duration duration = Duration.ofSeconds(-10, -500_000_000); // -10.5 seconds
        Converter converter = createConverter();

        long millis = DurationConversions.toLong(duration, converter);
        assertEquals(duration.toMillis(), millis);
    }

    @Test
    public void testToAtomicLong() {
        Duration duration = Duration.ofHours(1).plusNanos(123);
        Converter converter = createConverter();

        AtomicLong atomic = DurationConversions.toAtomicLong(duration, converter);
        assertNotNull("AtomicLong must not be null", atomic);
        assertEquals(duration.toMillis(), atomic.get());
    }

    @Test
    public void testToBigInteger_Positive() {
        Duration duration = Duration.ofSeconds(3, 456_000_000); // 3.456 seconds
        Converter converter = createConverter();

        BigInteger result = DurationConversions.toBigInteger(duration, converter);

        // Expected: (seconds * 1_000_000_000) + nanos
        BigInteger expected = BigInteger.valueOf(3).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(456_000_000L));

        assertEquals("BigInteger representation must match nanoseconds calculation", expected, result);
    }

    @Test
    public void testToBigInteger_Negative() {
        Duration duration = Duration.ofSeconds(-2, -250_000_000); // -2.25 seconds
        Converter converter = createConverter();

        BigInteger result = DurationConversions.toBigInteger(duration, converter);

        // Expected: (-2 * 1_000_000_000) + (-250_000_000) = -2_250_000_000
        BigInteger expected = BigInteger.valueOf(-2).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(-250_000_000L));

        assertEquals(expected, result);
    }

    @Test
    public void testToDouble() {
        Duration duration = Duration.ofSeconds(7, 890_123_456); // 7.890123456 seconds
        Converter converter = createConverter();

        double result = DurationConversions.toDouble(duration, converter);

        double expected = duration.getSeconds() + duration.getNano() / 1_000_000_000.0;
        // Use a tolerance because double arithmetic may introduce rounding differences.
        assertThat("Double conversion should be within 1e-12 of expected", result,
                closeTo(expected, 1e-12));
    }

    @Test
    public void testToDouble_Negative() {
        Duration duration = Duration.ofSeconds(-4, -333_000_000); // -4.333 seconds
        Converter converter = createConverter();

        double result = DurationConversions.toDouble(duration, converter);
        double expected = duration.getSeconds() + duration.getNano() / 1_000_000_000.0;

        assertThat(result, closeTo(expected, 1e-12));
    }

    @Test
    public void testToBigDecimal() {
        Duration duration = Duration.ofSeconds(12, 345_678_900); // 12.3456789 seconds
        Converter converter = createConverter();

        BigDecimal result = DurationConversions.toBigDecimal(duration, converter);

        // Expected BigDecimal built from seconds + nanos/1e9
        BigDecimal expected = BigDecimal.valueOf(duration.getSeconds())
                .add(BigDecimal.valueOf(duration.getNano()).divide(BigDecimal.valueOf(1_000_000_000)));

        // BigDecimal equality respects scale, so compare using compareTo == 0
        assertEquals(0, expected.compareTo(result));
    }

    @Test
    public void testToBigDecimal_Negative() {
        Duration duration = Duration.ofSeconds(-1, -999_999_999); // -1.999999999 seconds
        Converter converter = createConverter();

        BigDecimal result = DurationConversions.toBigDecimal(duration, converter);
        BigDecimal expected = BigDecimal.valueOf(duration.getSeconds())
                .add(BigDecimal.valueOf(duration.getNano()).divide(BigDecimal.valueOf(1_000_000_000)));

        assertEquals(0, expected.compareTo(result));
    }

    @Test
    public void testToTimestamp_Positive() {
        Duration duration = Duration.ofSeconds(10, 250_000_000); // 10.25 seconds after epoch
        Converter converter = createConverter();

        Timestamp timestamp = DurationConversions.toTimestamp(duration, converter);
        Timestamp expected = Timestamp.from(Instant.EPOCH.plus(duration));

        assertEquals("Timestamp must represent epoch plus the duration", expected, timestamp);
    }

    @Test
    public void testToTimestamp_Negative() {
        Duration duration = Duration.ofSeconds(-5, -500_000_000); // -5.5 seconds before epoch
        Converter converter = createConverter();

        Timestamp timestamp = DurationConversions.toTimestamp(duration, converter);
        Timestamp expected = Timestamp.from(Instant.EPOCH.plus(duration));

        assertEquals(expected, timestamp);
    }
}
