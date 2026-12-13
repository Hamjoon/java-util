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

    @Mock
    Converter // Converter is not used by the method, but we provide a mock for completeness
    mockConverter;

    private static Stream<Arguments> validConversionsProvider() {
        return Stream.of(// Zero
        Arguments.of(Duration.ZERO, 0.0, "Convert a zero Duration; both seconds and nanos are 0"), // Whole seconds only
        Arguments.of(Duration.ofSeconds(123), 123.0, "Convert a Duration with only seconds (123)"), // Seconds + positive nanos
        Arguments.of(Duration.ofSeconds(5, 250_000_000), 5.25, "Convert a Duration with seconds=5 and nanos=250,000,000 (0.25 sec)"), // Negative seconds + negative nanos (normalises)
        Arguments.of(Duration.ofSeconds(-10, -500_000_000), -10.5, "Convert a negative Duration where nanos are negative; normalises to -10.5"), // Near‑max long seconds + max nanos (no overflow)
        Arguments.of(Duration.ofSeconds(Long.MAX_VALUE, 999_999_999), Double.parseDouble("9.223372036854776E18"), "Convert a Duration close to the maximum long seconds plus maximal nanos"), // Minimum long seconds
        Arguments.of(Duration.ofSeconds(Long.MIN_VALUE, 0), Double.parseDouble("-9.223372036854776E18"), "Convert a Duration at the minimum long seconds value"), // Milliseconds → seconds
        Arguments.of(Duration.ofMillis(1_234), 1.234, "Convert a Duration created from milliseconds (1234 ms = 1.234 s)"), // Minutes → seconds
        Arguments.of(Duration.ofMinutes(2), 120.0, "Convert a Duration of 2 minutes (120 seconds)"), // Hours → seconds
        Arguments.of(Duration.ofHours(1), 3600.0, "Convert a Duration of 1 hour (3600 seconds)"), // Days → seconds
        Arguments.of(Duration.ofDays(1), 86_400.0, "Convert a Duration of 1 day (86,400 seconds)"), // One nanosecond
        Arguments.of(Duration.ofNanos(1), 1.0e-9, "Convert the smallest positive Duration (1 nanosecond = 1e‑9 seconds)"), // Just under one second
        Arguments.of(Duration.ofNanos(999_999_999), 0.999999999, "Convert a Duration of just under one second (999,999,999 nanoseconds)"), // Negative nanos normalisation
        Arguments.of(Duration.ofSeconds(0, -500_000_000), -0.5, "Convert a Duration with negative nanos that normalises to -0.5 seconds"), // Negative seconds + positive nanos
        Arguments.of(Duration.ofSeconds(-1, 250_000_000), -0.75, "Convert a negative Duration where seconds are -1 and nanos are positive"));
    }

    private static Stream<Arguments> invalidInputsProvider() {
        return Stream.of(Arguments.of(null, NullPointerException.class, "Passing a null `from` argument should cause a NullPointerException"), Arguments.of("not a duration", ClassCastException.class, "Passing a String instead of a Duration should trigger ClassCastException"), Arguments.of(new java.util.Date(), ClassCastException.class, "Passing a java.util.Date should also result in ClassCastException"));
    }

    private static Stream<Arguments> edgeNanosProvider() {
        return Stream.of(Arguments.of(Duration.ofSeconds(0, -1), -1.0e-9, "Duration with -1 nanosecond normalises to -0.000000001 seconds"), Arguments.of(Duration.ofSeconds(Long.MAX_VALUE, -1), Double.parseDouble("9.223372036854776E18"), "Maximum long seconds with a negative nanosecond; value should stay just under 9.223372036854776E18"), Arguments.of(Duration.ofSeconds(Long.MIN_VALUE, 1), Double.parseDouble("-9.223372036854776E18"), "Minimum long seconds with a positive nanosecond; value stays at the minimum bound"));
    }

    @Test
    void toDouble_positiveDuration_returnsCorrectDouble() {
        // given
        // 123.456 seconds
        Duration duration = Duration.ofSeconds(123, 456_000_000);
        // when
        double result = DurationConversions.toDouble(duration, mockConverter);
        // then
        assertEquals(123.456, result, 1e-12, "Positive duration should be converted to its exact double value");
    }

    @Test
    void toDouble_zeroDuration_returnsZero() {
        // given
        Duration duration = Duration.ZERO;
        // when
        double result = DurationConversions.toDouble(duration, mockConverter);
        // then
        assertEquals(0.0, result, 0.0, "Zero duration must be converted to 0.0");
    }

    @Test
    void toDouble_negativeDuration_returnsCorrectDouble() {
        // given
        // Duration.ofSeconds(-5, -500_000_000) normalises to -5.5 seconds
        Duration duration = Duration.ofSeconds(-5, -500_000_000);
        // when
        double result = DurationConversions.toDouble(duration, mockConverter);
        // then
        assertEquals(-5.5, result, 1e-12, "Negative duration should be converted to the correct negative double");
    }

    @Test
    void toDouble_nonDuration_throwsClassCastException() {
        // given
        Object notADuration = "I am not a Duration";
        // when / then
        assertThrows(ClassCastException.class, () -> DurationConversions.toDouble(notADuration, mockConverter), "Passing a non‑Duration object must result in ClassCastException");
    }

    @Test
    void toDouble_nullSource_throwsNullPointerException() {
        // given
        Object nullObj = null;
        // when / then
        assertThrows(NullPointerException.class, () -> DurationConversions.toDouble(nullObj, mockConverter), "Passing null as the source should throw NullPointerException");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validConversionsProvider")
    void toDouble_validConversions(Duration input, double expected, String description) {
        double actual = DurationConversions.toDouble(input, null);
        assertEquals(expected, actual, 1e-12, description);
    }

    // --------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidInputsProvider")
    void toDouble_invalidInputs(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> DurationConversions.toDouble(from, null), description);
    }

    // --------------------------------------------------------------
    @Test
    void toDouble_withNonNullConverter_ignoresConverter() {
        // Use the mockConverter supplied by Mockito; the implementation under test should ignore it.
        Duration duration = Duration.ofSeconds(7);
        double result = DurationConversions.toDouble(duration, mockConverter);
        assertEquals(7.0, result, 1e-12, "Method should ignore a non‑null Converter and still return the correct double");
    }

    // --------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("edgeNanosProvider")
    void toDouble_edgeNanosNormalisation(Duration input, double expected, String description) {
        double actual = DurationConversions.toDouble(input, null);
        assertEquals(expected, actual, 1e-12, description);
    }
}
