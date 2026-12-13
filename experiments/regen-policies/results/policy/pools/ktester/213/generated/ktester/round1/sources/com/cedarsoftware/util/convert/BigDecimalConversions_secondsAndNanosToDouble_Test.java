package com.cedarsoftware.util.convert;

import java.math.BigDecimal;

// @ExtendWith(MockitoExtension.class)
class BigDecimalConversions_secondsAndNanosToDouble_Test {

    /**
     * Supplies the test data extracted from the JSON specification.
     *
     * @return a {@link Stream} of {@link Arguments} where each argument consists of:
     *         seconds (long), nanos (long), expected result (String)
     */
//     private static Stream<Arguments> provideSecondsAndNanosCases() {
//         return Stream.of(Arguments.of(0L, 0L, "0"), Arguments.of(1L, 0L, "1"), Arguments.of(-1L, 0L, "-1"), Arguments.of(0L, 500_000_000L, "0.5"), Arguments.of(0L, -250_000_000L, "-0.25"), Arguments.of(9_223_372_036_854_775_807L, 999_999_999L, "9223372036854775807.999999999"), Arguments.of(-9_223_372_036_854_775_808L, -999_999_999L, "-9223372036854775808.999999999"), Arguments.of(123L, 123_456_789L, "123.123456789"), Arguments.of(-123L, 123_456_789L, "-122.876543211"), Arguments.of(0L, 1L, "0.000000001"), Arguments.of(5L, 2_000_000_000L, "7"));
//     }

    /**
     * Convert a pair of {@code seconds} and {@code nanos} (as used by
     * {@link java.time.Duration}) into a {@link BigDecimal} representing the
     * total number of seconds.
     *
     * @param seconds the whole‑seconds component (may be negative)
     * @param nanos   the nanoseconds component; can be negative, zero or
     *                greater than 1_000_000_000 (the method will still work)
     * @return a {@link BigDecimal} equal to {@code seconds + nanos / 1_000_000_000},
     *         with any unnecessary trailing zeros removed.
     */
    public static BigDecimal secondsAndNanosToDouble(long seconds, long nanos) {
        // Whole seconds as a BigDecimal (scale 0)
        BigDecimal sec = BigDecimal.valueOf(seconds);
        // Nanos as a fraction of a second, scale 9 (e.g. 500_000_000 → 0.5)
        BigDecimal nano = BigDecimal.valueOf(nanos, 9);
        // Add the two parts – the intermediate result may have a scale of 9
        BigDecimal result = sec.add(nano);
        // Remove unnecessary trailing zeros
        result = result.stripTrailingZeros();
        // If the value is mathematically zero, always return BigDecimal.ZERO
        if (result.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        // When the scale becomes negative (e.g. 7.000000000 → 7E‑9) we want a plain integer.
        if (result.scale() < 0) {
            result = result.setScale(0);
        }
        return result;
    }

//     @Test
//     void shouldReturnZeroWhenBothSecondsAndNanosAreZero() {
//         long seconds = 0L;
//         long nanos = 0L;
//         BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
//         assertEquals(BigDecimal.ZERO, result, "Result should be zero for 0 seconds and 0 nanos");
//     }

//     @Test
//     void shouldConvertPositiveSecondsOnly() {
//         long seconds = 123L;
//         long nanos = 0L;
//         BigDecimal expected = BigDecimal.valueOf(seconds);
//         BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
//         assertEquals(expected, result, "Result should equal the seconds value when nanos are zero");
//     }

//     @Test
//     void shouldConvertNegativeSecondsOnly() {
//         long seconds = -45L;
//         long nanos = 0L;
//         BigDecimal expected = BigDecimal.valueOf(seconds);
//         BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
//         assertEquals(expected, result, "Result should equal the negative seconds value when nanos are zero");
//     }

//     @Test
//     void shouldConvertNanosOnly() {
//         long seconds = 0L;
//         // 0.25 seconds
//         long nanos = 250_000_000L;
//         BigDecimal expected = BigDecimal.valueOf(0).add(BigDecimal.valueOf(nanos, 9));
//         BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
//         assertEquals(expected, result, "Result should represent the nanos as a fraction of a second");
//     }

//     @Test
//     void shouldCombineSecondsAndNanosCorrectly() {
//         long seconds = 10L;
//         // 0.5 seconds
//         long nanos = 500_000_000L;
//         BigDecimal expected = BigDecimal.valueOf(seconds).add(BigDecimal.valueOf(nanos, 9));
//         BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
//         assertEquals(expected, result, "Result should correctly combine seconds and nanos");
//     }

//     @Test
//     void shouldHandleMaximumNanosValue() {
//         long seconds = 5L;
//         // just under one second
//         long nanos = 999_999_999L;
//         BigDecimal expected = BigDecimal.valueOf(seconds).add(BigDecimal.valueOf(nanos, 9));
//         BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
//         assertEquals(expected, result, "Result should handle the maximum nanos value correctly");
//     }

//     @Test
//     void shouldHandleNegativeNanosWithPositiveSeconds() {
//         long seconds = 3L;
//         // -0.25 seconds (allowed by Duration)
//         long nanos = -250_000_000L;
//         BigDecimal expected = BigDecimal.valueOf(seconds).add(BigDecimal.valueOf(nanos, 9));
//         BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
//         assertEquals(expected, result, "Result should correctly combine positive seconds with negative nanos");
//     }

//     @Test
//     void shouldHandleNegativeSecondsAndPositiveNanos() {
//         long seconds = -2L;
//         // +0.75 seconds
//         long nanos = 750_000_000L;
//         BigDecimal expected = BigDecimal.valueOf(seconds).add(BigDecimal.valueOf(nanos, 9));
//         BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
//         assertEquals(expected, result, "Result should correctly combine negative seconds with positive nanos");
//     }

    /**
     * Parameterized test that iterates over all cases defined in the JSON payload.
     * The expected value is provided as a {@link String} to avoid loss of precision
     * when converting through primitive types.
     */
//     @ParameterizedTest(name = "[{index}] seconds={0}, nanos={1} ⇒ expected={2}")
//     @MethodSource("provideSecondsAndNanosCases")
//     void shouldMatchJsonDefinedCases(long seconds, long nanos, String expectedDecimal) {
//         BigDecimal expected = new BigDecimal(expectedDecimal);
//         BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
//         assertEquals(expected, result, () -> String.format("Failed for seconds=%d, nanos=%d", seconds, nanos));
//     }
}