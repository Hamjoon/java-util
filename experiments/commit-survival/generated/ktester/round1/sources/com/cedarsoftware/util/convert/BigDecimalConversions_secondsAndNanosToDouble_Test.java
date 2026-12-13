package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BigDecimalConversions_secondsAndNanosToDouble_Test {

    private static Stream<Arguments> zeroValuesProvider() {
        return Stream.of(Arguments.of(0L, 0L, "0", "Both seconds and nanos are zero; result should be BigDecimal zero."));
    }

    private static Stream<Arguments> typicalPositiveValuesProvider() {
        return Stream.of(Arguments.of(5L, 500_000_000L, "5.5", "Positive seconds with half‑second nanos; 5 + 0.5 = 5.5."), Arguments.of(123L, 1_000_000_000L, "124", "Nanos exactly one billion should add one whole second."));
    }

    private static Stream<Arguments> negativeSecondsOrNanosProvider() {
        return Stream.of(Arguments.of(-3L, 250_000_000L, "-2.75", "Negative seconds with positive nanos; -3 + 0.25 = -2.75."), Arguments.of(10L, -500_000_000L, "9.5", "Positive seconds with negative nanos; 10 - 0.5 = 9.5."), Arguments.of(123L, -1_000_000_000L, "122", "Nanos of -1 000 000 000 subtracts one whole second."));
    }

    private static Stream<Arguments> extremeLongValuesProvider() {
        return Stream.of(Arguments.of(Long.MAX_VALUE, 0L, "9223372036854775807", "Maximum long seconds with zero nanos; verifies no overflow."), Arguments.of(Long.MIN_VALUE, 0L, "-9223372036854775808", "Minimum long seconds with zero nanos; verifies handling of negative extreme."), Arguments.of(0L, Long.MAX_VALUE, "9223372036.854775807", "Maximum long nanos scaled by 10⁻⁹; results in a large fractional value."), Arguments.of(0L, Long.MIN_VALUE, "-9223372036.854775808", "Minimum long nanos (negative) scaled by 10⁻⁹; results in a large negative fractional value."));
    }

    private static Stream<Arguments> mixedLargeValuesProvider() {
        return Stream.of(Arguments.of(Long.MAX_VALUE, 500_000_000L, "9223372036854775807.5", "Maximum seconds combined with half‑second nanos; checks addition precision at extreme magnitude."), Arguments.of(Long.MIN_VALUE, -500_000_000L, "-9223372036854775808.5", "Minimum seconds combined with negative half‑second nanos; checks precision with negative extremes."));
    }

    private static Stream<Arguments> crossZeroBoundaryProvider() {
        return Stream.of(Arguments.of(-1L, 500_000_000L, "-0.5", "Negative seconds with positive half‑second nanos; result crosses zero to -0.5."), Arguments.of(-1L, 1_500_000_000L, "0.5", "Negative seconds with nanos greater than one second; -1 + 1.5 = 0.5 (crosses zero to positive)."), Arguments.of(1L, -1_500_000_000L, "-0.5", "Positive seconds with negative nanos larger than one second; 1 - 1.5 = -0.5."));
    }

    private static Stream<Arguments> nanosBeyondOneBillionProvider() {
        return Stream.of(Arguments.of(0L, 1_500_000_000L, "1.5", "Zero seconds with 1.5 seconds worth of nanos; verifies scaling > 1 second."), Arguments.of(0L, -1_500_000_000L, "-1.5", "Zero seconds with negative 1.5 seconds nanos; checks negative scaling > 1 second."));
    }

    private static Stream<Arguments> extremeSecondsWithOneBillionNanosProvider() {
        return Stream.of(Arguments.of(Long.MAX_VALUE, 1_000_000_000L, "9223372036854775808", "Maximum long seconds plus exactly one second nanos; ensures BigDecimal can represent overflow beyond long."), Arguments.of(Long.MAX_VALUE, -1_000_000_000L, "9223372036854775806", "Maximum long seconds minus one second nanos; verifies correct subtraction."), Arguments.of(Long.MIN_VALUE, 1_000_000_000L, "-9223372036854775807", "Minimum long seconds plus one second nanos; checks handling of negative extreme."), Arguments.of(Long.MIN_VALUE, -1_000_000_000L, "-9223372036854775809", "Minimum long seconds minus one second nanos; tests further negative overflow."));
    }

    private static Stream<Arguments> integerMaxNanosProvider() {
        return Stream.of(Arguments.of(12_345L, 2_147_483_647L, "12347.147483647", "Positive seconds with Integer.MAX_VALUE nanos (≈2.147 s); validates fractional addition with large int nanos."), Arguments.of(-12_345L, -2_147_483_647L, "-12347.147483647", "Negative seconds with negative Integer.MAX_VALUE nanos; checks symmetrical negative handling."));
    }

    private static Stream<Arguments> nearWholeNanosEdgeProvider() {
        return Stream.of(Arguments.of(0L, 999_999_999L, "0.999999999", "Zero seconds with nanos one less than a full second; ensures precise fractional representation."), Arguments.of(0L, -999_999_999L, "-0.999999999", "Zero seconds with negative nanos one less than a full second; verifies negative fractional precision."));
    }

    @Test
    void givenPositiveSecondsAndNanos_thenReturnsCorrectBigDecimal() {
        // given
        long seconds = 5L;
        // 0.25 seconds
        long nanos = 250_000_000L;
        // when
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        // then
        // scale 9 as per implementation
        BigDecimal expected = new BigDecimal("5.250000000");
        assertEquals(0, expected.compareTo(result), () -> "Expected " + expected + " but got " + result);
    }

    @Test
    void givenZeroSecondsAndZeroNanos_thenReturnsZero() {
        // given
        long seconds = 0L;
        long nanos = 0L;
        // when
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        // then
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void givenNegativeSecondsAndPositiveNanos_thenCrossesZeroCorrectly() {
        // given
        long seconds = -3L;
        // +0.5 seconds
        long nanos = 500_000_000L;
        // when
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        // then
        BigDecimal expected = new BigDecimal("-2.500000000");
        assertEquals(0, expected.compareTo(result), () -> "Expected " + expected + " but got " + result);
    }

    @Test
    void givenMaximumLongValues_thenHandlesWithoutOverflow() {
        // given
        long seconds = Long.MAX_VALUE;
        // just under one second
        long nanos = 999_999_999L;
        // when
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        // then
        // Expected value: Long.MAX_VALUE + 0.999999999
        BigDecimal expected = new BigDecimal(Long.MAX_VALUE).add(new BigDecimal("0.999999999"));
        assertEquals(0, expected.compareTo(result), () -> "Expected " + expected + " but got " + result);
    }

    @Test
    void givenMinimumLongValues_thenHandlesNegativeBoundary() {
        // given
        long seconds = Long.MIN_VALUE;
        long nanos = 0L;
        // when
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        // then
        BigDecimal expected = new BigDecimal(Long.MIN_VALUE);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("zeroValuesProvider")
    void testZeroValues(long seconds, long nanos, String expectedStr, String description) {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        BigDecimal expected = new BigDecimal(expectedStr);
        assertEquals(0, expected.compareTo(result), () -> "Failed: " + description + " – expected " + expected + " but got " + result);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("typicalPositiveValuesProvider")
    void testTypicalPositiveValues(long seconds, long nanos, String expectedStr, String description) {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        BigDecimal expected = new BigDecimal(expectedStr);
        assertEquals(0, expected.compareTo(result), () -> "Failed: " + description + " – expected " + expected + " but got " + result);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("negativeSecondsOrNanosProvider")
    void testNegativeSecondsOrNanos(long seconds, long nanos, String expectedStr, String description) {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        BigDecimal expected = new BigDecimal(expectedStr);
        assertEquals(0, expected.compareTo(result), () -> "Failed: " + description + " – expected " + expected + " but got " + result);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("extremeLongValuesProvider")
    void testExtremeLongValues(long seconds, long nanos, String expectedStr, String description) {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        BigDecimal expected = new BigDecimal(expectedStr);
        assertEquals(0, expected.compareTo(result), () -> "Failed: " + description + " – expected " + expected + " but got " + result);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("mixedLargeValuesProvider")
    void testMixedLargeValues(long seconds, long nanos, String expectedStr, String description) {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        BigDecimal expected = new BigDecimal(expectedStr);
        assertEquals(0, expected.compareTo(result), () -> "Failed: " + description + " – expected " + expected + " but got " + result);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("crossZeroBoundaryProvider")
    void testCrossZeroBoundary(long seconds, long nanos, String expectedStr, String description) {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        BigDecimal expected = new BigDecimal(expectedStr);
        assertEquals(0, expected.compareTo(result), () -> "Failed: " + description + " – expected " + expected + " but got " + result);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nanosBeyondOneBillionProvider")
    void testNanosBeyondOneBillion(long seconds, long nanos, String expectedStr, String description) {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        BigDecimal expected = new BigDecimal(expectedStr);
        assertEquals(0, expected.compareTo(result), () -> "Failed: " + description + " – expected " + expected + " but got " + result);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("extremeSecondsWithOneBillionNanosProvider")
    void testExtremeSecondsWithOneBillionNanos(long seconds, long nanos, String expectedStr, String description) {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        BigDecimal expected = new BigDecimal(expectedStr);
        assertEquals(0, expected.compareTo(result), () -> "Failed: " + description + " – expected " + expected + " but got " + result);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("integerMaxNanosProvider")
    void testIntegerMaxNanos(long seconds, long nanos, String expectedStr, String description) {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        BigDecimal expected = new BigDecimal(expectedStr);
        assertEquals(0, expected.compareTo(result), () -> "Failed: " + description + " – expected " + expected + " but got " + result);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nearWholeNanosEdgeProvider")
    void testNearWholeNanosEdge(long seconds, long nanos, String expectedStr, String description) {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(seconds, nanos);
        BigDecimal expected = new BigDecimal(expectedStr);
        assertEquals(0, expected.compareTo(result), () -> "Failed: " + description + " – expected " + expected + " but got " + result);
    }
}
