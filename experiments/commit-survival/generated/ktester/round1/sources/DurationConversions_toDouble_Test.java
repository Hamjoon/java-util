package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DurationConversions_toDouble_Test {

    /**
     * The mocked Converter is not used by the method under test, but it satisfies the signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Supplies the successful conversion arguments.
     */
    private static Stream<Arguments> provideSuccessfulConversions() {
        return Stream.of(// Normal and Edge Conversions
        Arguments.of(Duration.ofSeconds(10), 10.0, "Simple positive duration with whole seconds only."), Arguments.of(Duration.ofSeconds(5, 250_000_000), 5.25, "Positive duration with nanoseconds part (0.25 s)."), Arguments.of(Duration.ZERO, 0.0, "Zero duration should return 0.0."), Arguments.of(Duration.ofSeconds(-3), -3.0, "Simple negative duration with whole seconds only."), // Note: Duration.ofSeconds(-2, -500_000_000) normalises to -2.5 seconds
        Arguments.of(Duration.ofSeconds(-2, -500_000_000), -2.5, "Negative duration where nanoseconds are also negative, resulting in -2.5 seconds."), Arguments.of(Duration.ofSeconds(Long.MAX_VALUE), 9.223372036854776E18, "Maximum long seconds; verifies that the conversion handles very large values without overflow."), Arguments.of(Duration.ofSeconds(0, 999_999_999), 0.999999999, "Duration with the maximum nanosecond fraction (just under one second)."), // Additional Positive/Negative Nanosecond Cases
        // Duration.ofSeconds(3, -250_000_000) normalises to 2.75 seconds
        Arguments.of(Duration.ofSeconds(3, -250_000_000), 2.75, "Positive seconds with a negative nanosecond part; Duration normalises to 2.75 seconds."), // Duration.ofSeconds(-3, 250_000_000) normalises to -2.75 seconds
        Arguments.of(Duration.ofSeconds(-3, 250_000_000), -2.75, "Negative seconds with a positive nanosecond part; Duration normalises to -2.75 seconds."), Arguments.of(Duration.ofNanos(123_456_789), 0.123456789, "Duration created from nanoseconds only, positive fraction less than one second."), Arguments.of(Duration.ofNanos(-987_654_321), -0.987654321, "Duration created from negative nanoseconds only, negative fraction less than one second."));
    }

    /**
     * Supplies the exception‑case arguments.
     */
    private static Stream<Arguments> provideExceptionCases() {
        return Stream.of(Arguments.of(null, NullPointerException.class, "Calling toDouble with a null `from` argument should raise NPE when the method attempts to invoke getSeconds() on the casted Duration."), Arguments.of(Integer.valueOf(42), ClassCastException.class, "Passing an object that is not a java.time.Duration (e.g., Integer) should cause a ClassCastException during the cast to Duration."));
    }

    @Test
    void toDouble_WithPositiveSecondsAndNanos_ReturnsCorrectDouble() {
        // given
        // 5.5 seconds
        Duration duration = Duration.ofSeconds(5, 500_000_000);
        // when
        double result = DurationConversions.toDouble(duration, mockConverter);
        // then
        assertEquals(5.5, result, 1e-12, "Positive duration should be converted to correct double value");
    }

    @Test
    void toDouble_WithZeroDuration_ReturnsZero() {
        // given
        Duration duration = Duration.ZERO;
        // when
        double result = DurationConversions.toDouble(duration, mockConverter);
        // then
        assertEquals(0.0, result, 0.0, "Zero duration must yield 0.0");
    }

    @Test
    void toDouble_WithNegativeDuration_ReturnsNegativeDouble() {
        // given
        // Duration.ofSeconds(-3).minusNanos(200_000_000) => -3.2 seconds
        Duration duration = Duration.ofSeconds(-3).minusNanos(200_000_000);
        // when
        double result = DurationConversions.toDouble(duration, mockConverter);
        // then
        assertEquals(-3.2, result, 1e-12, "Negative duration should be converted to correct negative double");
    }

    @Test
    void toDouble_WithNonDurationObject_ThrowsClassCastException() {
        // given
        Object notADuration = "I am not a Duration";
        // when / then
        assertThrows(ClassCastException.class, () -> DurationConversions.toDouble(notADuration, mockConverter), "Passing a non‑Duration should result in ClassCastException");
    }

    /**
     * Parameterised test that covers all positive, negative and edge‑case durations.
     * The expected double value is taken directly from the JSON test specification.
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideSuccessfulConversions")
    void toDouble_SuccessfulConversions(Duration duration, double expected, String description) {
        // when
        double result = DurationConversions.toDouble(duration, mockConverter);
        // then
        assertEquals(expected, result, 1e-12, () -> "Failed conversion: " + description + " – expected " + expected + " but got " + result);
    }

    /**
     * Parameterised test that verifies the method throws the expected exception
     * for illegal input values (null or non‑Duration objects).
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideExceptionCases")
    void toDouble_ExceptionCases(Object from, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> DurationConversions.toDouble(from, mockConverter), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}
