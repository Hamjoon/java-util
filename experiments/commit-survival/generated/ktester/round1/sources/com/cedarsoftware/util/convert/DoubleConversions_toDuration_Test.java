package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toDuration_Test {

    /**
     * Mocked Converter – not used by the method under test but required by the signature.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> validDurationProvider() {
        return Stream.of(// input, expected ISO‑8601 duration string
        Arguments.of(0.0, "PT0S"), Arguments.of(1.0, "PT1S"), Arguments.of(1.5, "PT1.5S"), Arguments.of(-1.5, "-PT1.5S"), Arguments.of(9.0, "PT9S"), Arguments.of(-0.0, "PT0S"), Arguments.of(0.999999999, "PT0.999999999S"), Arguments.of(1.000000001, "PT1.000000001S"), // sub‑nanosecond, truncated to zero
        Arguments.of(0.0000000005, "PT0S"), // smallest positive double → zero
        Arguments.of(Double.MIN_VALUE, "PT0S"), // smallest negative double → zero
        Arguments.of(-Double.MIN_VALUE, "PT0S"), // non‑null converter is ignored
        Arguments.of(5.5, "PT5.5S"));
    }

    private static Stream<Arguments> exceptionalProvider() {
        return Stream.of(// input, expected exception type
        // null input
        Arguments.of(null, NullPointerException.class), // non‑Double object
        Arguments.of(Integer.valueOf(42), ClassCastException.class), // overflow on seconds
        Arguments.of(Double.MAX_VALUE, ArithmeticException.class), Arguments.of(Double.POSITIVE_INFINITY, ArithmeticException.class), Arguments.of(Double.NEGATIVE_INFINITY, ArithmeticException.class), // exceeds Long.MIN_VALUE
        Arguments.of(-9.3e18, ArithmeticException.class), // exceeds Long.MAX_VALUE
        Arguments.of(9.3e18, ArithmeticException.class));
    }

    /**
     * Verifies that various double values are correctly transformed into {@link Duration}
     * instances. The expected seconds and nanoseconds are calculated manually and compared
     * with the result of {@code DoubleConversions.toDuration}.
     *
     * @param input            the double value to convert (wrapped as {@link Double})
     * @param expectedSeconds the whole‑second component expected in the resulting Duration
     * @param expectedNanos   the nanosecond component expected in the resulting Duration
     */
    @ParameterizedTest(name = "toDuration({0}) => {1}s {2}ns")
    @CsvSource({ // input, expected seconds, expected nanoseconds
    "0.0,   0,          0", "1.0,   1,          0", "1.5,   1,  500000000", "-1.5, -1, -500000000", "123.456, 123, 456000000", "-123.456, -123, -456000000", "0.000000001, 0, 1", "-0.000000001, 0, -1" })
    void testToDuration(double input, long expectedSeconds, long expectedNanos) {
        // Arrange
        Double from = Double.valueOf(input);
        Duration expected = Duration.ofSeconds(expectedSeconds, expectedNanos);
        // Act
        Duration actual = DoubleConversions.toDuration(from, mockConverter);
        // Assert
        assertEquals(expected, actual, () -> String.format("Duration mismatch for input %s: expected %s but got %s", input, expected, actual));
    }

    @ParameterizedTest(name = "toDuration({0}) => {1}")
    @MethodSource("validDurationProvider")
    void testToDurationValid(Object input, String expectedIso) {
        // Arrange
        Duration expected = Duration.parse(expectedIso);
        // Act
        Duration actual = DoubleConversions.toDuration(input, mockConverter);
        // Assert
        assertEquals(expected, actual, () -> String.format("Expected %s but got %s for input %s", expected, actual, input));
    }

    @ParameterizedTest(name = "toDuration({0}) throws {1}")
    @MethodSource("exceptionalProvider")
    void testToDurationExceptions(Object input, Class<? extends Throwable> expectedException) {
        // Act & Assert
        assertThrows(expectedException, () -> DoubleConversions.toDuration(input, mockConverter), () -> String.format("Expected %s for input %s", expectedException.getSimpleName(), input));
    }

    @ParameterizedTest(name = "toDuration({0}) => {1}s {2}ns")
    @CsvSource({ // input, expected seconds, expected nanoseconds
    "0.0,   0,          0", "1.0,   1,          0", "1.5,   1,  500000000", "-1.5, -1, -500000000", "123.456, 123, 456000000", "-123.456, -123, -456000000", "0.000000001, 0, 1", "-0.000000001, 0, -1" })
    void testToDurationExplicit(double input, long expectedSeconds, long expectedNanos) {
        // Arrange
        Double from = Double.valueOf(input);
        Duration expected = Duration.ofSeconds(expectedSeconds, expectedNanos);
        // Act
        Duration actual = DoubleConversions.toDuration(from, mockConverter);
        // Assert
        assertEquals(expected, actual, () -> String.format("Duration mismatch for input %s: expected %s but got %s", input, expected, actual));
    }
}
