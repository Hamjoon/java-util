package com.cedarsoftware.util.convert;

import java.math.BigInteger;
import java.time.Duration;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DurationConversions_toBigInteger_Test {

    @Mock
    private Converter // not used by the method, but required by signature
    mockConverter;

    private AutoCloseable mocks;

    // A simple dummy implementation of Converter – the actual methods are irrelevant for these tests
//     private static class DummyConverter extends Converter {
        // No additional implementation needed
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise @Mock fields
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release mock resources
        if (mocks != null) {
            mocks.close();
        }
    }

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(// Zero duration
        arguments("Zero duration should be converted to a BigInteger value of 0", Duration.ZERO, "0"), // Positive whole‑seconds duration (5 s)
        arguments("Positive whole‑seconds duration (5 s) → 5 × 10⁹ nanoseconds", Duration.ofSeconds(5), "5000000000"), // Positive seconds with nanosecond part (2 s + 250 ms)
        arguments("Positive seconds with nanosecond part (2 s + 250 ms)", Duration.ofSeconds(2, 250_000_000L), "2250000000"), // Negative whole‑seconds duration (‑3 s)
        arguments("Negative whole‑seconds duration (‑3 s)", Duration.ofSeconds(-3), "-3000000000"), // Negative duration with nanosecond adjustment
        arguments("Negative duration with nanosecond adjustment (‑2 s, ‑500 ms)", Duration.ofSeconds(-2, -500_000_000L), "-2500000000"), // Maximum long seconds plus maximal nanoseconds
        arguments("Maximum long seconds plus maximal nanoseconds", Duration.ofSeconds(Long.MAX_VALUE, 999_999_999L), new BigInteger(Long.toString(Long.MAX_VALUE)).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(999_999_999L)).toString()));
    }

    private static Stream<Arguments> edgeConversionProvider() {
        return Stream.of(// Zero seconds with a single nanosecond
        arguments("Zero seconds with a single nanosecond should yield 1", Duration.ofSeconds(0, 1), "1"), // Zero seconds with a negative nanosecond adjustment
        arguments("Zero seconds with a negative nanosecond adjustment normalises to –1 nanosecond", Duration.ofSeconds(0, -1), "-1"));
    }

    private static Stream<Arguments> largeValueProvider() {
        return Stream.of(// Maximum positive seconds without nanoseconds
        arguments("Maximum positive seconds without nanoseconds", Duration.ofSeconds(Long.MAX_VALUE), new BigInteger(Long.toString(Long.MAX_VALUE)).multiply(BigInteger.valueOf(1_000_000_000L)).toString()), // Minimum (most negative) seconds without nanoseconds
        arguments("Minimum (most negative) seconds without nanoseconds", Duration.ofSeconds(Long.MIN_VALUE), new BigInteger(Long.toString(Long.MIN_VALUE)).multiply(BigInteger.valueOf(1_000_000_000L)).toString()), // Maximum long nanoseconds expressed via Duration.ofNanos
        arguments("Maximum long nanoseconds expressed via Duration.ofNanos", Duration.ofNanos(Long.MAX_VALUE), Long.toString(Long.MAX_VALUE)), // Minimum long nanoseconds expressed via Duration.ofNanos
        arguments("Minimum long nanoseconds expressed via Duration.ofNanos", Duration.ofNanos(Long.MIN_VALUE), Long.toString(Long.MIN_VALUE)));
    }

    private static Stream<Arguments> normalizationProvider() {
        return Stream.of(// Negative nanosecond adjustment normalises to -1 second + 1 ns
        arguments("Negative nanosecond adjustment normalises to -1 second + 1 ns", Duration.ofSeconds(0, -999_999_999L), "-999999999"), // 1 second minus 500 ms normalises to 0 seconds + 500 ms
        arguments("1 second minus 500 ms normalises to 0 seconds + 500 ms", Duration.ofSeconds(1, -500_000_000L), "500000000"), // -1 second plus 500 ms normalises to -0.5 seconds
        arguments("-1 second plus 500 ms normalises to -0.5 seconds", Duration.ofSeconds(-1, 500_000_000L), "-500000000"), // Maximum seconds with a -1 nanosecond adjustment
        arguments("Maximum seconds with a -1 nanosecond adjustment normalises correctly", Duration.ofSeconds(Long.MAX_VALUE, -1L), new BigInteger(Long.toString(Long.MAX_VALUE - 1)).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(999_999_999L)).toString()), // Minimum seconds with a +1 nanosecond adjustment
        arguments("Minimum seconds with a +1 nanosecond adjustment", Duration.ofSeconds(Long.MIN_VALUE, 1L), new BigInteger(Long.toString(Long.MIN_VALUE)).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.ONE).toString()));
    }

    @Test
    void toBigInteger_positiveSecondsAndNanos() {
        // given
        Duration duration = Duration.ofSeconds(5, 123_456_789L);
        BigInteger expected = BigInteger.valueOf(5L).multiply(BigInteger.valueOf(1_000_000_000L)).add(BigInteger.valueOf(123_456_789L));
        // when
        BigInteger result = DurationConversions.toBigInteger(duration, mockConverter);
        // then
        assertEquals(expected, result);
    }

    @Test
    void toBigInteger_zeroDuration() {
        // given
        Duration duration = Duration.ofSeconds(0, 0);
        BigInteger expected = BigInteger.ZERO;
        // when
        BigInteger result = DurationConversions.toBigInteger(duration, mockConverter);
        // then
        assertEquals(expected, result);
    }

    @Test
    void toBigInteger_negativeSecondsAndNanos() {
        // given
        // Duration.ofSeconds can accept negative seconds; nanos may be negative as well and will be normalized.
        Duration duration = Duration.ofSeconds(-3, -250_000_000L);
        long totalNanos = duration.getSeconds() * 1_000_000_000L + duration.getNano();
        BigInteger expected = BigInteger.valueOf(totalNanos);
        // when
        BigInteger result = DurationConversions.toBigInteger(duration, mockConverter);
        // then
        assertEquals(expected, result);
    }

    @Test
    void toBigInteger_throwsClassCastException_whenNotDuration() {
        // given
        Object notADuration = "not a duration";
        // when / then
        assertThrows(ClassCastException.class, () -> DurationConversions.toBigInteger(notADuration, mockConverter));
    }

    @Test
    void toBigInteger_throwsNullPointerException_whenNullInput() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> DurationConversions.toBigInteger(nullObj, mockConverter));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalConversionProvider")
    void toBigInteger_normalConversions(String description, Duration input, String expectedStr) {
        // given
        BigInteger expected = new BigInteger(expectedStr);
        // when
        BigInteger result = DurationConversions.toBigInteger(input, mockConverter);
        // then
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeConversionProvider")
    void toBigInteger_edgeConversions(String description, Duration input, String expectedStr) {
        BigInteger expected = new BigInteger(expectedStr);
        BigInteger result = DurationConversions.toBigInteger(input, mockConverter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("largeValueProvider")
    void toBigInteger_largeValues(String description, Duration input, String expectedStr) {
        BigInteger expected = new BigInteger(expectedStr);
        BigInteger result = DurationConversions.toBigInteger(input, mockConverter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalizationProvider")
    void toBigInteger_normalizationEdges(String description, Duration input, String expectedStr) {
        BigInteger expected = new BigInteger(expectedStr);
        BigInteger result = DurationConversions.toBigInteger(input, mockConverter);
        assertEquals(expected, result, description);
    }

    @Test
    void toBigInteger_ignoresNonNullConverter() {
        // given
        Duration duration = Duration.ofSeconds(3);
        BigInteger expected = BigInteger.valueOf(3L).multiply(BigInteger.valueOf(1_000_000_000L));
        // when
        BigInteger result = DurationConversions.toBigInteger(duration, mockConverter);
        // then
        assertEquals(expected, result, "Converter instance should be ignored in conversion");
    }
}