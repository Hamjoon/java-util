package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.Instant;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toDouble_Test {

    /**
     * A mock {@link Converter}. It is not used by the method under test but must be supplied.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Helper that invokes the focal method and returns the result.
     */
//     private double invokeToDouble(java.time.Instant instant) {
//         return InstantConversions.toDouble(instant, converter);
//     }

    /**
     * Valid Instant conversions (whole seconds, nanos, negative values).
     */
    private static Stream<Arguments> validInstantProvider() {
        return Stream.of(// epoch zero
        arguments(Instant.ofEpochSecond(0, 0), null, 0.0, 0.0, "Instant representing the Unix epoch (0 seconds, 0 nanos)"), // positive whole second
        arguments(Instant.ofEpochSecond(1, 0), null, 1.0, 0.0, "Instant with 1 whole second and no nanos"), // half‑second
        arguments(Instant.ofEpochSecond(0, 500_000_000), null, 0.5, 1e-12, "Instant with 0 seconds and 500,000,000 nanos (half a second)"), // negative whole second
        arguments(Instant.ofEpochSecond(-1, 0), null, -1.0, 0.0, "Instant with negative epoch second and no nanos"), // negative second with positive nanos => -0.5
        arguments(Instant.ofEpochSecond(-1, 500_000_000), null, -0.5, 1e-12, "Instant with -1 second and +500,000,000 nanos represents -0.5 seconds"), // maximum epoch second + max nanos
        arguments(Instant.ofEpochSecond(Long.MAX_VALUE, 999_999_999), null, Long.MAX_VALUE + 0.999_999_999, Math.abs(Long.MAX_VALUE) * 1e-12, "Instant with the maximum possible epoch second and maximum nanos"));
    }

    /**
     * Boundary and extreme values.
     */
    private static Stream<Arguments> boundaryProvider() {
        return Stream.of(arguments(Instant.ofEpochSecond(Long.MAX_VALUE, 0), null, (double) Long.MAX_VALUE, Math.abs(Long.MAX_VALUE) * 1e-12, "Maximum epoch second with zero nanos"), arguments(Instant.ofEpochSecond(Long.MIN_VALUE, 0), null, (double) Long.MIN_VALUE, Math.abs(Long.MIN_VALUE) * 1e-12, "Minimum epoch second with zero nanos"), arguments(Instant.ofEpochSecond(0, 999_999_999), null, 0.999_999_999, 1e-12, "Zero seconds with maximum nanos just under one second"), arguments(Instant.ofEpochSecond(-2, 500_000_000), null, -1.5, 1e-12, "Negative seconds with positive nanos should combine to -1.5"), arguments(Instant.ofEpochSecond(123_456_789L, 123_456_789), null, 123_456_789.123_456_789, 1e-12, "Typical large positive value with both seconds and nanos"));
    }

    /**
     * Converter parameter variations – method should ignore the converter.
     */
    private static Stream<Arguments> converterVariationProvider() {
        return Stream.of(arguments(Instant.ofEpochSecond(42, 0), true, 42.0, 0.0, "Non‑null Converter instance should be ignored"));
    }

    /**
     * Invalid inputs that should result in exceptions.
     */
    private static Stream<Arguments> invalidInputProvider() {
        return Stream.of(arguments(null, null, NullPointerException.class, "When the source object is null, casting to Instant should throw NPE."), arguments("2020-01-01T00:00:00Z", null, ClassCastException.class, "Providing a non‑Instant object should result in a ClassCastException."));
    }

    @Test
    void toDouble_EpochZero() {
        Instant instant = Instant.ofEpochSecond(0, 0);
        double result = invokeToDouble(instant);
        assertEquals(0.0, result, 0.0, "Instant at epoch should convert to 0.0");
    }

    @Test
    void toDouble_PositiveWholeSecond() {
        Instant instant = Instant.ofEpochSecond(12345, 0);
        double result = invokeToDouble(instant);
        assertEquals(12345.0, result, 0.0, "Positive whole‑second instant conversion failed");
    }

    @Test
    void toDouble_NegativeWholeSecond() {
        Instant instant = Instant.ofEpochSecond(-9876, 0);
        double result = invokeToDouble(instant);
        assertEquals(-9876.0, result, 0.0, "Negative whole‑second instant conversion failed");
    }

    @Test
    void toDouble_WithNanosecondsOnly() {
        // 0.5 seconds
        Instant instant = Instant.ofEpochSecond(0, 500_000_000);
        double result = invokeToDouble(instant);
        assertEquals(0.5, result, 1e-12, "Instant with 500,000,000 nanos should be 0.5");
    }

    @Test
    void toDouble_WithSecondsAndNanoseconds() {
        long seconds = 1_234_567_890L;
        int nanos = 123_456_789;
        Instant instant = Instant.ofEpochSecond(seconds, nanos);
        double expected = seconds + nanos / 1_000_000_000.0;
        double result = invokeToDouble(instant);
        assertEquals(expected, result, 1e-12, "Instant with both seconds and nanos did not convert correctly");
    }

    @Test
    void toDouble_NegativeSecondsAndNanoseconds() {
        long seconds = -42L;
        // Positive nanos are added to the negative second value
        int nanos = 250_000_000;
        Instant instant = Instant.ofEpochSecond(seconds, nanos);
        double expected = seconds + nanos / 1_000_000_000.0;
        double result = invokeToDouble(instant);
        assertEquals(expected, result, 1e-12, "Negative seconds with positive nanos conversion failed");
    }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("validInstantProvider")
//     void toDouble_ValidInstants(Instant instant, Converter converter, double expected, double delta, String description) {
//         double result = invokeToDouble(instant, converter);
//         assertEquals(expected, result, delta, description);
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("boundaryProvider")
//     void toDouble_BoundaryValues(Instant instant, Converter converter, double expected, double delta, String description) {
//         double result = invokeToDouble(instant, converter);
//         assertEquals(expected, result, delta, description);
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("converterVariationProvider")
//     void toDouble_ConverterVariations(Instant instant, boolean useMock, double expected, double delta, String description) {
//         // Use the mockConverter when the test requests a non‑null converter.
//         Converter conv = useMock ? mockConverter : null;
//         double result = invokeToDouble(instant, conv);
//         assertEquals(expected, result, delta, description);
//     }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("invalidInputProvider")
    void toDouble_InvalidInputs(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> InstantConversions.toDouble(from, converter), description);
    }
}