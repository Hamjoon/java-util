package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_secondsAndNanosToDouble_Test {

    /**
     * Supplies the exhaustive list of test cases extracted from the JSON
     * specification.  Each {@link Arguments} entry contains:
     * <ul>
     *   <li>seconds (long)</li>
     *   <li>nanos   (long)</li>
     *   <li>expected result as a {@code String} that can be fed to {@link BigDecimal}</li>
     * </ul>
     */
    static Stream<Arguments> secondsAndNanosProvider() {
        return Stream.of(// 0 + 0
        // whole second, no nanos
        Arguments.of(0L, 0L, "0"), // half‑second fraction
        Arguments.of(1L, 0L, "1"), // negative seconds + positive nanos
        Arguments.of(0L, 500_000_000L, "0.5"), // max long seconds + max nanos (< 1 000 000 000)
        Arguments.of(-1L, 250_000_000L, "-0.75"), // min long seconds, zero nanos
        Arguments.of(Long.MAX_VALUE, 999_999_999L, "9223372036854775807.999999999"), // nanos > 1 second (treated as fraction)
        Arguments.of(Long.MIN_VALUE, 0L, "-9223372036854775808"), // negative nanos
        Arguments.of(10L, 1_500_000_000L, "11.5"), // zero seconds, negative half‑second nanos
        Arguments.of(3L, -250_000_000L, "2.75"), // exactly one‑second worth of nanos
        Arguments.of(0L, -500_000_000L, "-0.5"), // exactly negative one‑second worth of nanos
        Arguments.of(0L, 1_000_000_000L, "1"), // smallest positive nanos
        Arguments.of(0L, -1_000_000_000L, "-1"), // smallest negative nanos
        Arguments.of(0L, 1L, "0.000000001"), // both seconds and nanos negative
        Arguments.of(0L, -1L, "-0.000000001"), // typical positive seconds with non‑round nanos
        Arguments.of(-1L, -500_000_000L, "-1.5"), // near‑max seconds with negative half‑second nanos
        Arguments.of(123_456_789L, 123_456_789L, "123456789.123456789"), // near‑min seconds with positive half‑second nanos
        Arguments.of(Long.MAX_VALUE - 1, -500_000_000L, "9223372036854775805.5"), // zero seconds with max positive nanos
        Arguments.of(Long.MIN_VALUE + 1, 500_000_000L, "-9223372036854775806.5"), // negative whole‑second value with zero nanos
        Arguments.of(0L, 999_999_999L, "0.999999999"), Arguments.of(-123L, 0L, "-123"));
    }

    @Test
    void zeroSecondsAndZeroNanos_returnsZero() {
        // given
        long seconds = 0L;
        long nanos = 0L;
        // when
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        // then
        assertEquals(BigDecimal.ZERO, result, "0 seconds + 0 nanos should produce BigDecimal.ZERO");
    }

    @Test
    void positiveSecondsAndPositiveNanos_combinesCorrectly() {
        // given
        long seconds = 5L;
        // 0.25 seconds
        long nanos = 250_000_000L;
        // when
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        // then
        BigDecimal expected = new BigDecimal(seconds).add(BigDecimal.valueOf(nanos, 9));
        assertEquals(expected, result, "5 seconds + 250,000,000 nanos should equal 5.25");
    }

    @Test
    void negativeSecondsAndPositiveNanos_combinesCorrectly() {
        // given
        long seconds = -3L;
        // 0.5 seconds
        long nanos = 500_000_000L;
        // when
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        // then
        // -3 + 0.5 = -2.5
        BigDecimal expected = new BigDecimal(seconds).add(BigDecimal.valueOf(nanos, 9));
        assertEquals(expected, result, "-3 seconds + 500,000,000 nanos should equal -2.5");
    }

    @Test
    void largeValues_doNotOverflowBigDecimal() {
        // given
        long seconds = 1_234_567_890_123_456_789L;
        // < 1_000_000_000
        long nanos = 987_654_321L;
        // when
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        // then
        BigDecimal expected = new BigDecimal(seconds).add(BigDecimal.valueOf(nanos, 9));
        assertEquals(expected, result, "Large seconds and nanos should be combined without loss of precision");
    }

    @Test
    void resultMatchesDoubleConversionWhenUsedViaToDouble() {
        // given – emulate the usage pattern shown in the library
        long seconds = 12L;
        // 0.345678901 seconds
        long nanos = 345_678_901L;
        // when
        double doubleResult = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos).doubleValue();
        // then – compute the expected double directly
        double expected = seconds + nanos / 1_000_000_000.0;
        assertEquals(expected, doubleResult, 1e-12, "doubleValue() should match the raw double computation");
    }

    /* --------------------------------------------------------------------- *
     *  Parameterized test covering every JSON case for secondsAndNanosToDouble *
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] seconds={0}, nanos={1} ⇒ expected={2}")
    @MethodSource("secondsAndNanosProvider")
    void secondsAndNanosToDouble_various(long seconds, long nanos, String expected) {
        // when
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        // then
        BigDecimal expectedBD = new BigDecimal(expected);
        // Using compareTo to avoid scale differences (e.g., 0 vs 0.0)
        assertEquals(0, result.compareTo(expectedBD), () -> "seconds=" + seconds + ", nanos=" + nanos + " → expected " + expectedBD + " but got " + result);
    }
}
