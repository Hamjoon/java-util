package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.time.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

@ExtendWith(MockitoExtension.class)
class DurationConversions_toBigInteger_Test {

    /**
     * Mocked Converter – not used by the method under test but required by the signature.
     */
    @Mock
    private Converter converter;

    // ---------- Normal Cases ----------
    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(Arguments.of(Duration.ofSeconds(5, 123_456_789), "5123456789", "Positive seconds and nanoseconds are correctly converted to total nanoseconds as a BigInteger."), Arguments.of(Duration.ofSeconds(0, 0), "0", "Zero duration yields a BigInteger value of 0."), Arguments.of(Duration.ofSeconds(-3, -500_000_000), "-3500000000", "Negative seconds with negative nanoseconds produce a negative total nanoseconds."));
    }

    // ---------- Edge Cases ----------
    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(// Long.MAX_VALUE seconds + 999,999,999 nanos
        Arguments.of(// Expected = Long.MAX_VALUE * 1_000_000_000 + 999_999_999
        Duration.ofSeconds(Long.MAX_VALUE, 999_999_999L), new BigInteger(Long.toString(Long.MAX_VALUE)).multiply(BigIntegerConversions.BILLION).add(BigInteger.valueOf(999_999_999L)).toString(), "Maximum long seconds combined with maximum nanoseconds; the method should handle overflow by using BigInteger arithmetic."), // Long.MIN_VALUE seconds + -999,999,999 nanos
        Arguments.of(Duration.ofSeconds(Long.MIN_VALUE, -999_999_999L), new BigInteger(Long.toString(Long.MIN_VALUE)).multiply(BigIntegerConversions.BILLION).add(BigInteger.valueOf(-999_999_999L)).toString(), "Minimum long seconds combined with minimum nanoseconds; verifies correct handling of large negative values."));
    }

    // ---------- Mixed Sign Cases ----------
    private static Stream<Arguments> mixedSignCasesProvider() {
        return Stream.of(Arguments.of(Duration.ofSeconds(-2, 500_000_000), "-1500000000", "Negative seconds with positive nanoseconds are normalized and the total nanoseconds reflect the mixed sign correctly."), Arguments.of(Duration.ofSeconds(3, -250_000_000), "2750000000", "Positive seconds with negative nanoseconds are normalized (2 s 750 ms) and converted to the correct total nanoseconds."), Arguments.of(Duration.ofSeconds(-3, 250_000_000), "-2750000000", "Negative seconds with positive nanoseconds that cross the second boundary produce the expected negative total nanoseconds."));
    }

    // ---------- Normalization Cases ----------
    private static Stream<Arguments> normalizationCasesProvider() {
        return Stream.of(Arguments.of(Duration.ofSeconds(0, 2_000_000_000L), "2000000000", "Nanosecond adjustment larger than 1 billion is normalized to whole seconds; 2 s 0 ns yields 2 000 000 000 nanoseconds."), Arguments.of(Duration.ofSeconds(0, -2_000_000_000L), "-2000000000", "Negative nanosecond adjustment larger than 1 billion is normalized to negative whole seconds."));
    }

    // ---------- Large Nanosecond Adjustment Cases ----------
    private static Stream<Arguments> largeNanosecondAdjustmentProvider() {
        return Stream.of(Arguments.of(Duration.ofSeconds(Long.MAX_VALUE, 0), new BigInteger(Long.toString(Long.MAX_VALUE)).multiply(BigIntegerConversions.BILLION).toString(), "Maximum long seconds with zero nanoseconds produce a huge positive BigInteger (seconds × 1 billion)."), Arguments.of(Duration.ofSeconds(Long.MIN_VALUE, 0), new BigInteger(Long.toString(Long.MIN_VALUE)).multiply(BigIntegerConversions.BILLION).toString(), "Minimum long seconds with zero nanoseconds produce a huge negative BigInteger."));
    }

    // ---------- Boundary Seconds Cases ----------
    private static Stream<Arguments> boundarySecondsProvider() {
        return Stream.of(Arguments.of(Duration.ofSeconds(10, 0), "10000000000", "Simple positive seconds with zero nanoseconds convert to seconds × 1 billion."), Arguments.of(Duration.ofSeconds(0, 250_000_000), "250000000", "Zero seconds with a positive nanosecond part yields the nanosecond value directly."));
    }

    // ---------- Converter Parameter Cases ----------
    private static Stream<Arguments> converterParameterProvider() {
        // Simple custom Converter implementation – the method does not use it.
        Converter dummyConverter = new Converter(new ConverterOptions() {
        });
        return Stream.of(Arguments.of(Duration.ofSeconds(4, 400_000_000), "4400000000", dummyConverter, "A non‑null Converter instance is ignored by the method; conversion result matches the pure Duration calculation."), Arguments.of(Duration.ofNanos(Long.MAX_VALUE), Long.toString(Long.MAX_VALUE), null, "Duration created from the maximum long nanosecond value converts to the same BigInteger value."), Arguments.of(Duration.ofNanos(Long.MIN_VALUE), Long.toString(Long.MIN_VALUE), null, "Duration created from the minimum long nanosecond value converts to the corresponding negative BigInteger."));
    }

    // ---------- Exception Cases ----------
    private static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(Arguments.of("not a duration", ClassCastException.class, "Passing an object that is not a Duration should result in a ClassCastException."), Arguments.of(null, NullPointerException.class, "Passing null as the source object should cause a NullPointerException when casting to Duration."));
    }

    @Test
    void toBigInteger_zeroDuration_returnsZero() {
        // GIVEN
        Duration duration = Duration.ZERO;
        // WHEN
        BigInteger result = DurationConversions.toBigInteger(duration, converter);
        // THEN
        assertEquals(BigInteger.ZERO, result, "Zero duration should produce a zero BigInteger");
    }

    @Test
    void toBigInteger_positiveDuration_secondsOnly() {
        // GIVEN
        Duration duration = Duration.ofSeconds(123L);
        // WHEN
        BigInteger result = DurationConversions.toBigInteger(duration, converter);
        // THEN
        BigInteger expected = BigInteger.valueOf(123L).multiply(BigIntegerConversions.BILLION);
        assertEquals(expected, result, "Positive seconds should be converted to nanoseconds");
    }

    @Test
    void toBigInteger_positiveDuration_withNanos() {
        // GIVEN
        Duration duration = Duration.ofSeconds(5L).plusNanos(250L);
        // WHEN
        BigInteger result = DurationConversions.toBigInteger(duration, converter);
        // THEN
        BigInteger expected = BigInteger.valueOf(5L).multiply(BigIntegerConversions.BILLION).add(BigInteger.valueOf(250L));
        assertEquals(expected, result, "Seconds and nanos should be combined correctly");
    }

    @Test
    void toBigInteger_negativeDuration_secondsOnly() {
        // GIVEN
        Duration duration = Duration.ofSeconds(-42L);
        // WHEN
        BigInteger result = DurationConversions.toBigInteger(duration, converter);
        // THEN
        BigInteger expected = BigInteger.valueOf(-42L).multiply(BigIntegerConversions.BILLION);
        assertEquals(expected, result, "Negative seconds should be converted to negative nanoseconds");
    }

    @Test
    void toBigInteger_negativeDuration_withNanos() {
        // GIVEN
        Duration duration = Duration.ofSeconds(-3L).minusNanos(500L);
        // WHEN
        BigInteger result = DurationConversions.toBigInteger(duration, converter);
        // THEN
        BigInteger expected = BigInteger.valueOf(-3L).multiply(BigIntegerConversions.BILLION).subtract(BigInteger.valueOf(500L));
        assertEquals(expected, result, "Negative seconds with negative nanos should be combined correctly");
    }

    @Test
    void toBigInteger_nonDuration_throwsClassCastException() {
        // GIVEN
        Object notADuration = "I am not a Duration";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> DurationConversions.toBigInteger(notADuration, converter), "Passing a non‑Duration object should result in a ClassCastException");
    }

    @Test
    void toBigInteger_nullFrom_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> DurationConversions.toBigInteger(null, converter), "Passing null as the source object should cause a NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalCasesProvider")
    void testNormalCases(Duration from, String expectedStr, String description) {
        BigInteger result = DurationConversions.toBigInteger(from, null);
        BigInteger expected = new BigInteger(expectedStr);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("edgeCasesProvider")
    void testEdgeCases(Duration from, String expectedStr, String description) {
        BigInteger result = DurationConversions.toBigInteger(from, null);
        BigInteger expected = new BigInteger(expectedStr);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("mixedSignCasesProvider")
    void testMixedSignCases(Duration from, String expectedStr, String description) {
        BigInteger result = DurationConversions.toBigInteger(from, null);
        BigInteger expected = new BigInteger(expectedStr);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalizationCasesProvider")
    void testNormalizationCases(Duration from, String expectedStr, String description) {
        BigInteger result = DurationConversions.toBigInteger(from, null);
        BigInteger expected = new BigInteger(expectedStr);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("largeNanosecondAdjustmentProvider")
    void testLargeNanosecondAdjustmentCases(Duration from, String expectedStr, String description) {
        BigInteger result = DurationConversions.toBigInteger(from, null);
        BigInteger expected = new BigInteger(expectedStr);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("boundarySecondsProvider")
    void testBoundarySecondsCases(Duration from, String expectedStr, String description) {
        BigInteger result = DurationConversions.toBigInteger(from, null);
        BigInteger expected = new BigInteger(expectedStr);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("converterParameterProvider")
    void testConverterParameterCases(Duration from, String expectedStr, Converter conv, String description) {
        BigInteger result = DurationConversions.toBigInteger(from, conv);
        BigInteger expected = new BigInteger(expectedStr);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionCasesProvider")
    void testExceptionCases(Object from, Class<? extends Throwable> exceptionClass, String description) {
        assertThrows(exceptionClass, () -> DurationConversions.toBigInteger(from, null), description);
    }
}
