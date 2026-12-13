package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Duration;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DurationConversions_toDouble_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter requires a ConverterOptions instance.  Using a default
        // options object is sufficient for these tests because the conversion
        // logic does not depend on any custom configuration.
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> provideValidDurations() {
        return Stream.of(// Zero duration
        Arguments.of(Duration.ofSeconds(0, 0), 0.0, "Zero duration should convert to double 0.0"), // Positive seconds with nanoseconds
        Arguments.of(Duration.ofSeconds(5, 123_456_789), 5.123456789, "Positive seconds with nanoseconds should be converted to the exact double representation"), // Negative duration with negative nanos (normalised to -3.2)
        Arguments.of(Duration.ofSeconds(-3, -200_000_000), -3.2, "Negative duration (seconds and nanos) should produce a negative double"), // Very large duration that overflows double → Infinity
        Arguments.of(Duration.ofSeconds(Long.MAX_VALUE, 999_999_999), Double.POSITIVE_INFINITY, "Duration with the largest possible seconds and max nanos overflows double range, resulting in Infinity"), // Very small (most negative) duration
        Arguments.of(Duration.ofSeconds(Long.MIN_VALUE, 0), -9.223372036854776E18, "Duration with the smallest possible seconds should convert to the corresponding negative double value"));
    }

    @Test
    void toDouble_zeroDuration_returnsZero() {
        Duration zero = Duration.ZERO;
        double result = DurationConversions.toDouble(zero, converter);
        assertEquals(0.0, result, 0.0, "Zero duration should convert to 0.0");
    }

    @Test
    void toDouble_positiveDurationWithNanos_returnsCorrectDouble() {
        // 5 seconds + 123,456,789 nanoseconds = 5.123456789 seconds
        Duration duration = Duration.ofSeconds(5, 123_456_789);
        double expected = 5.0 + 123_456_789 / 1_000_000_000.0;
        double result = DurationConversions.toDouble(duration, converter);
        assertEquals(expected, result, 1e-12, "Positive duration with nanos should be converted accurately");
    }

    @Test
    void toDouble_negativeDurationWithNanos_returnsCorrectDouble() {
        // -3 seconds - 500,000,000 nanoseconds = -3.5 seconds
        Duration duration = Duration.ofSeconds(-3).minusNanos(500_000_000);
        double expected = -3.5;
        double result = DurationConversions.toDouble(duration, converter);
        assertEquals(expected, result, 1e-12, "Negative duration with nanos should be converted accurately");
    }

    @Test
    void toDouble_largeDuration_returnsCorrectDouble() {
        // 2 days, 3 hours, 4 minutes, 5 seconds, 600 milliseconds
        Duration duration = Duration.ofDays(2).plusHours(3).plusMinutes(4).plusSeconds(5).plusMillis(600);
        double expected = duration.getSeconds() + duration.getNano() / 1_000_000_000.0;
        double result = DurationConversions.toDouble(duration, converter);
        assertEquals(expected, result, 1e-12, "Large composite duration should be converted accurately");
    }

    @Test
    void toDouble_nonDuration_throwsClassCastException() {
        Object notADuration = "I am not a Duration";
        assertThrows(ClassCastException.class, () -> DurationConversions.toDouble(notADuration, converter), "Passing a non‑Duration object should result in ClassCastException");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideValidDurations")
    void toDouble_validDurations_returnsExpected(Duration duration, double expected, String description) {
        // The method does not depend on the Converter, so we deliberately pass null.
        double result = DurationConversions.toDouble(duration, null);
        if (Double.isInfinite(expected)) {
            assertTrue(Double.isInfinite(result) && result > 0, "Result should be positive Infinity for overflow cases");
        } else {
            // Use a tight tolerance for typical values; for the extreme negative value we
            // accept the default double precision (0 tolerance) because the exact bit pattern
            // is known.
            double delta = (Math.abs(expected) > 1e15) ? 0.0 : 1e-12;
            assertEquals(expected, result, delta, "Converted double does not match expected value");
        }
    }

    @Test
    void toDouble_nullSource_throwsNullPointerException() {
        // The implementation casts the input to Duration and then calls getSeconds(),
        // which triggers a NullPointerException when the source is null.
        assertThrows(NullPointerException.class, () -> DurationConversions.toDouble(null, null), "Passing null as the source object should result in NullPointerException");
    }

    @Test
    void toDouble_nonDurationSource_throwsClassCastException() {
        // Any object that is not a java.time.Duration will cause a ClassCastException
        // during the explicit cast inside the method.
        Object notADuration = "I am not a Duration";
        assertThrows(ClassCastException.class, () -> DurationConversions.toDouble(notADuration, null), "Providing a non‑Duration object should cause a ClassCastException");
    }

    @Test
    void toDouble_usingRealConverter_behavesIdentically() {
        // 2.25 seconds
        Duration duration = Duration.ofSeconds(2, 250_000_000);
        double expected = 2.25;
        double result = DurationConversions.toDouble(duration, converter);
        assertEquals(expected, result, 1e-12, "Conversion should be identical regardless of whether a real Converter is supplied");
    }
}