package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.Duration;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DurationConversions_toBigDecimal_Test {

    /**
     * A reusable {@link Converter} instance – not actually used by the method under test.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter constructor requires a ConverterOptions instance, which is abstract.
        // Instead we create a mock Converter – the conversion logic does not depend on it.
        converter = Mockito.mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Helper to compute the expected {@link BigDecimal} from seconds and nanos.
     */
    private static BigDecimal expectedBigDecimal(long seconds, int nanos) {
        // BigDecimal.valueOf(long unscaledVal, int scale) creates unscaledVal * 10^-scale.
        // Using scale 9 converts nanoseconds to the fractional part of a second.
        return BigDecimal.valueOf(seconds).add(BigDecimal.valueOf(nanos, 9));
    }

    /**
     * Supplies a stream of valid test cases derived from the JSON specification.
     */
    Stream<Arguments> validDurationsProvider() {
        // A mock Converter to verify that a non‑null converter does not affect the outcome.
        Converter mockConverter = Mockito.mock(Converter.class);
        return Stream.of(// Zero duration
        Arguments.of(Duration.ZERO, null, expectedBigDecimal(0L, 0), "Zero duration should be converted to BigDecimal 0"), // Whole seconds only
        Arguments.of(Duration.ofSeconds(123), null, expectedBigDecimal(123L, 0), "Duration with only whole seconds should produce a whole‑number BigDecimal"), // Seconds with positive nanos (fractional part)
        Arguments.of(Duration.ofSeconds(5, 250_000_000), null, expectedBigDecimal(5L, 250_000_000), "Duration with seconds and positive nanos should be converted to a decimal with fractional part"), // Negative whole‑second duration
        Arguments.of(Duration.ofSeconds(-10), null, expectedBigDecimal(-10L, 0), "Negative whole‑second duration should yield a negative BigDecimal"), // Negative seconds with positive nanos (normalises to negative fractional value)
        Arguments.of(Duration.ofSeconds(-3, 500_000_000), null, expectedBigDecimal(-3L, 500_000_000), "Duration with negative seconds and positive nanos normalises to a negative fractional value"), // Maximum long seconds plus the largest nanos
        Arguments.of(Duration.ofSeconds(Long.MAX_VALUE, 999_999_999), null, expectedBigDecimal(Long.MAX_VALUE, 999_999_999), "Maximum long seconds plus the largest nanos should be represented accurately"), // Minimum long seconds (no nanos)
        Arguments.of(Duration.ofSeconds(Long.MIN_VALUE, 0), null, expectedBigDecimal(Long.MIN_VALUE, 0), "Minimum long seconds (no nanos) should be converted without overflow"), // Valid conversion with a non‑null (mock) Converter
        Arguments.of(Duration.ofSeconds(1), mockConverter, expectedBigDecimal(1L, 0), "Even when a non‑null Converter is supplied (though unused), conversion should succeed"));
    }

    /**
     * Supplies a stream of invalid test cases derived from the JSON specification.
     */
    Stream<Arguments> invalidInputsProvider() {
        return Stream.of(// Null source object – leads to NullPointerException when the method attempts to call getSeconds()
        Arguments.of(null, null, NullPointerException.class, "Passing null as the source object should result in NPE"), // Non‑Duration object – causes a ClassCastException during the cast
        Arguments.of("PT1S", null, ClassCastException.class, "A non‑Duration object (String) should cause a ClassCastException"));
    }

    @Test
    @DisplayName("toBigDecimal returns 0 for a zero Duration")
    void testZeroDuration() {
        Duration zero = Duration.ZERO;
        BigDecimal result = DurationConversions.toBigDecimal(zero, converter);
        assertEquals(expectedBigDecimal(0L, 0), result, "Zero duration should convert to BigDecimal 0");
    }

    @Test
    @DisplayName("toBigDecimal correctly converts positive seconds and nanos")
    void testPositiveDuration() {
        // 123.456789123 seconds
        Duration dur = Duration.ofSeconds(123, 456_789_123);
        BigDecimal result = DurationConversions.toBigDecimal(dur, converter);
        assertEquals(expectedBigDecimal(123L, 456_789_123), result, "Positive duration conversion mismatch");
    }

    @Test
    @DisplayName("toBigDecimal correctly converts negative seconds and nanos")
    void testNegativeDuration() {
        // Duration.ofSeconds handles negative values; nanos are always positive,
        // the sign is carried by the seconds component.
        // -10.250 seconds (represented with a negative nanoAdjustment)
        Duration dur = Duration.ofSeconds(-10, -250_000_000);
        // The Duration constructor normalises the representation internally.
        // We can directly use the resulting seconds and nanos.
        BigDecimal result = DurationConversions.toBigDecimal(dur, converter);
        assertEquals(expectedBigDecimal(dur.getSeconds(), dur.getNano()), result, "Negative duration conversion mismatch");
    }

    @Test
    @DisplayName("toBigDecimal correctly converts a duration that contains only nanos")
    void testNanosOnlyDuration() {
        // 0.987654321 seconds
        Duration dur = Duration.ofNanos(987_654_321);
        BigDecimal result = DurationConversions.toBigDecimal(dur, converter);
        assertEquals(expectedBigDecimal(0L, 987_654_321), result, "Nanos‑only duration conversion mismatch");
    }

    @Test
    @DisplayName("toBigDecimal throws ClassCastException when source is not a Duration")
    void testInvalidSource() {
        Object notADuration = "PT1S";
        assertThrows(ClassCastException.class, () -> DurationConversions.toBigDecimal(notADuration, converter), "Expected ClassCastException for non‑Duration source");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("validDurationsProvider")
    @DisplayName("toBigDecimal correctly converts valid Duration values")
    void testToBigDecimal_ValidDurations(Duration from, Converter conv, BigDecimal expected, String description) {
        // Act
        BigDecimal result = DurationConversions.toBigDecimal(from, conv);
        // Assert
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("invalidInputsProvider")
    @DisplayName("toBigDecimal throws expected exceptions for invalid inputs")
    void testToBigDecimal_InvalidInputs(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        // Act & Assert
        assertThrows(expectedException, () -> DurationConversions.toBigDecimal(from, conv), description);
    }
}
