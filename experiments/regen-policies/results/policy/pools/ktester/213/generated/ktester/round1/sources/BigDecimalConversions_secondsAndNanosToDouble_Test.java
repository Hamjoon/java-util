package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_secondsAndNanosToDouble_Test {

    /**
     * Supplies the test data extracted from the JSON specification.
     *
     * @return a {@link Stream} of {@link Arguments} where each argument consists of:
     *         seconds (long), nanos (long), expected result (String)
     */
    private static Stream<Arguments> provideSecondsAndNanosCases() {
        return Stream.of(// Both seconds and nanos are zero
        Arguments.of(0L, 0L, "0"), // Only whole seconds
        Arguments.of(1L, 0L, "1"), // Half‑second represented by nanos
        Arguments.of(0L, 500_000_000L, "0.5"), // Negative whole seconds
        Arguments.of(-1L, 0L, "-1"), // Negative nanos only
        Arguments.of(0L, -250_000_000L, "-0.25"), // Maximum long seconds with maximum positive nanos
        Arguments.of(9_223_372_036_854_775_807L, 999_999_999L, "9223372036854775807.999999999"), // Minimum long seconds with maximum negative nanos
        Arguments.of(-9_223_372_036_854_775_808L, -999_999_999L, "-9223372036854775808.999999999"), // Typical positive seconds and nanos
        Arguments.of(123L, 123_456_789L, "123.123456789"), // Negative seconds with positive nanos (adds fractional part to negative base)
        Arguments.of(-123L, 123_456_789L, "-122.876543211"), // Smallest non‑zero nanos (scale 9)
        Arguments.of(0L, 1L, "0.000000001"), // Nanos exceeding one second (2 000 000 000 ns = 2 seconds)
        Arguments.of(5L, 2_000_000_000L, "7"));
    }

    @Test
    void shouldReturnZeroWhenBothSecondsAndNanosAreZero() {
        // given
        long seconds = 0L;
        long nanos = 0L;
        // when
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        // then
        assertEquals(BigDecimal.ZERO, result, "Result should be zero for 0 seconds and 0 nanos");
    }

    @Test
    void shouldConvertPositiveSecondsOnly() {
        // given
        long seconds = 123L;
        long nanos = 0L;
        BigDecimal expected = BigDecimal.valueOf(seconds);
        // when
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        // then
        assertEquals(expected, result, "Result should equal the seconds value when nanos are zero");
    }

    @Test
    void shouldConvertNegativeSecondsOnly() {
        // given
        long seconds = -45L;
        long nanos = 0L;
        BigDecimal expected = BigDecimal.valueOf(seconds);
        // when
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        // then
        assertEquals(expected, result, "Result should equal the negative seconds value when nanos are zero");
    }

    @Test
    void shouldConvertNanosOnly() {
        // given
        long seconds = 0L;
        // 0.25 seconds
        long nanos = 250_000_000L;
        BigDecimal expected = BigDecimal.valueOf(0).add(BigDecimal.valueOf(nanos, 9));
        // when
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        // then
        assertEquals(expected, result, "Result should represent the nanos as a fraction of a second");
    }

    @Test
    void shouldCombineSecondsAndNanosCorrectly() {
        // given
        long seconds = 10L;
        // 0.5 seconds
        long nanos = 500_000_000L;
        BigDecimal expected = BigDecimal.valueOf(seconds).add(BigDecimal.valueOf(nanos, 9));
        // when
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        // then
        assertEquals(expected, result, "Result should correctly combine seconds and nanos");
    }

    @Test
    void shouldHandleMaximumNanosValue() {
        // given
        long seconds = 5L;
        // just under one second
        long nanos = 999_999_999L;
        BigDecimal expected = BigDecimal.valueOf(seconds).add(BigDecimal.valueOf(nanos, 9));
        // when
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        // then
        assertEquals(expected, result, "Result should handle the maximum nanos value correctly");
    }

    @Test
    void shouldHandleNegativeNanosWithPositiveSeconds() {
        // given
        long seconds = 3L;
        // -0.25 seconds (allowed by Duration)
        long nanos = -250_000_000L;
        // BigDecimal.valueOf(nanos, 9) yields a negative fraction
        BigDecimal expected = BigDecimal.valueOf(seconds).add(BigDecimal.valueOf(nanos, 9));
        // when
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        // then
        assertEquals(expected, result, "Result should correctly combine positive seconds with negative nanos");
    }

    @Test
    void shouldHandleNegativeSecondsAndPositiveNanos() {
        // given
        long seconds = -2L;
        // +0.75 seconds
        long nanos = 750_000_000L;
        BigDecimal expected = BigDecimal.valueOf(seconds).add(BigDecimal.valueOf(nanos, 9));
        // when
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        // then
        assertEquals(expected, result, "Result should correctly combine negative seconds with positive nanos");
    }

    /**
     * Parameterized test that iterates over all cases defined in the JSON payload.
     * The expected value is provided as a {@link String} to avoid loss of precision
     * when converting through primitive types.
     */
    @ParameterizedTest(name = "[{index}] seconds={0}, nanos={1} ⇒ expected={2}")
    @MethodSource("provideSecondsAndNanosCases")
    void shouldMatchJsonDefinedCases(long seconds, long nanos, String expectedDecimal) {
        // Arrange
        BigDecimal expected = new BigDecimal(expectedDecimal);
        // Act
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        // Assert
        assertEquals(expected, result, () -> String.format("Failed for seconds=%d, nanos=%d", seconds, nanos));
    }
}
