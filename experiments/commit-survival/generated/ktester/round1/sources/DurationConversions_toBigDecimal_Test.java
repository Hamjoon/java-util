package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.time.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class DurationConversions_toBigDecimal_Test {

    @Mock
    private Converter // not used by the method but required by the signature
    mockConverter;

    private static Stream<Arguments> validDurationsProvider() {
        return Stream.of(// Zero duration
        arguments(BigDecimal.ZERO, Duration.ofSeconds(0, 0), "Zero duration should be converted to BigDecimal zero."), // Positive whole‑second duration
        arguments(new BigDecimal("5"), Duration.ofSeconds(5, 0), "Positive whole‑second duration should produce the same integer value as BigDecimal."), // Negative whole‑second duration
        arguments(new BigDecimal("-3"), Duration.ofSeconds(-3, 0), "Negative whole‑second duration should produce a negative BigDecimal."), // Half‑second fraction
        arguments(new BigDecimal("2.5"), Duration.ofSeconds(2, 500_000_000), "Duration with half‑second fraction (500 000 000 ns) should be converted to 2.5."), // Negative seconds with positive nanos (normalised)
        arguments(new BigDecimal("-1.75"), Duration.ofSeconds(-2, 250_000_000), "Negative seconds with a positive nanos part are normalized; -2 s + 250 ms = -1.75 seconds."), // Maximum long seconds
        arguments(new BigDecimal(Long.MAX_VALUE), Duration.ofSeconds(Long.MAX_VALUE, 0), "Maximum long seconds should be represented exactly as a BigDecimal."), // Minimum long seconds
        arguments(new BigDecimal(Long.MIN_VALUE), Duration.ofSeconds(Long.MIN_VALUE, 0), "Minimum long seconds should be represented exactly as a negative BigDecimal."));
    }

    private static Stream<Arguments> invalidInputsProvider() {
        return Stream.of(// Null 'from' argument
        arguments(null, NullPointerException.class, "Passing a null 'from' argument should cause a NullPointerException."), // Wrong type – not a Duration
        arguments("not a duration", ClassCastException.class, "Providing an object that is not a java.time.Duration should trigger a ClassCastException."));
    }

    @Test
    void toBigDecimal_WithPositiveSecondsAndNanos_ReturnsExpectedBigDecimal() {
        // given
        // 5.123456789 seconds
        Duration duration = Duration.ofSeconds(5, 123_456_789);
        BigDecimal expected = BigDecimalConversions.secondsAndNanosToDouble(duration.getSeconds(), duration.getNano());
        // when
        BigDecimal actual = DurationConversions.toBigDecimal(duration, mockConverter);
        // then
        assertEquals(expected, actual, "The conversion should match the result of BigDecimalConversions");
    }

    @Test
    void toBigDecimal_WithZeroDuration_ReturnsZeroBigDecimal() {
        // given
        Duration duration = Duration.ZERO;
        BigDecimal expected = BigDecimalConversions.secondsAndNanosToDouble(duration.getSeconds(), duration.getNano());
        // when
        BigDecimal actual = DurationConversions.toBigDecimal(duration, mockConverter);
        // then
        assertEquals(expected, actual, "Zero duration must be converted to zero BigDecimal");
    }

    @Test
    void toBigDecimal_WithNegativeDuration_ReturnsExpectedBigDecimal() {
        // given
        // -3.5 seconds
        Duration duration = Duration.ofSeconds(-3, -500_000_000);
        // Duration normalises negative nanos, so we rely on the actual getters
        BigDecimal expected = BigDecimalConversions.secondsAndNanosToDouble(duration.getSeconds(), duration.getNano());
        // when
        BigDecimal actual = DurationConversions.toBigDecimal(duration, mockConverter);
        // then
        assertEquals(expected, actual, "Negative duration conversion should be handled correctly");
    }

    @Test
    void toBigDecimal_NullFrom_ThrowsNullPointerException() {
        // given
        Duration from = null;
        // when / then
        assertThrows(NullPointerException.class, () -> DurationConversions.toBigDecimal(from, mockConverter));
    }

    @Test
    void toBigDecimal_InvalidType_ThrowsClassCastException() {
        // given
        Object notADuration = "I am not a Duration";
        // when / then
        assertThrows(ClassCastException.class, () -> DurationConversions.toBigDecimal(notADuration, mockConverter));
    }

    /* --------------------------------------------------------------
     *  Parameterized tests – valid Duration conversions
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{2}")
    @MethodSource("validDurationsProvider")
    void toBigDecimal_ValidDurations_ReturnsExpected(BigDecimal expected, Duration from, String description) {
        // when
        BigDecimal actual = DurationConversions.toBigDecimal(from, mockConverter);
        // then
        // Use compareTo to avoid scale differences (e.g., 5 vs 5.0)
        assertEquals(0, expected.compareTo(actual), () -> "Failed: " + description + " – expected " + expected + " but got " + actual);
    }

    /* --------------------------------------------------------------
     *  Parameterized tests – invalid inputs (exceptions)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{2}")
    @MethodSource("invalidInputsProvider")
    void toBigDecimal_InvalidInputs_Throws(Object from, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> DurationConversions.toBigDecimal(from, mockConverter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}
