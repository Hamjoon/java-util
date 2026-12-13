package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class MathUtilities_minimum_4_Test {

    /**
     * Supplies the various input arrays together with the expected result.
     * The {@code description} field is used as the display name for each
     * parameterized test invocation.
     */
    private static Stream<Arguments> provideMinimumDoubleCases() {
        return Stream.of(// Single element array
        Arguments.of(new double[] { 5.0 }, 5.0, "Single element array should return the element itself."), // Mixed positive and negative numbers
        Arguments.of(new double[] { 3.2, -7.4, 0.0, 12.5, -2.2 }, -7.4, "Typical mixed positive and negative numbers; the minimum is -7.4."), // All negative numbers
        Arguments.of(new double[] { -1.0, -3.5, -2.2, -0.1 }, -3.5, "All negative numbers; the most negative value should be returned."), // +0.0 and -0.0 – Math.min treats -0.0 as smaller
        Arguments.of(new double[] { 0.0, -0.0, 1.0, -1.0 }, -0.0, "Array contains both +0.0 and -0.0; -0.0 should be the result."), // Extreme double values
        Arguments.of(new double[] { 1.7976931348623157e+308, 2.2250738585072014e-308, -1.7976931348623157e+308 }, -1.7976931348623157e+308, "Array includes Double.MAX_VALUE, Double.MIN_VALUE (positive) and a large negative value; the negative extreme is the minimum."), // Presence of NaN
        Arguments.of(new double[] { 4.5, Double.NaN, 2.3 }, Double.NaN, "Presence of NaN propagates; the overall result should be NaN."), // Positive infinity should be ignored when a smaller finite number exists
        Arguments.of(new double[] { 3.0, Double.POSITIVE_INFINITY, -5.0 }, -5.0, "Positive infinity should be ignored when a smaller finite number exists."), // Negative infinity is the smallest possible double value
        Arguments.of(new double[] { Double.NEGATIVE_INFINITY, 100.0, -200.0 }, Double.NEGATIVE_INFINITY, "Negative infinity is the smallest possible double value."));
    }

    @Test
    void minimum_returnsSmallestValue_withPositiveNumbers() {
        double[] values = { 5.2, 3.1, 9.8, 4.0 };
        double result = MathUtilities.minimum(values);
        assertEquals(3.1, result, 0.000001, "Minimum of positive numbers is incorrect");
    }

    @Test
    void minimum_returnsSmallestValue_withNegativeNumbers() {
        double[] values = { -2.5, -7.3, -1.0, -4.4 };
        double result = MathUtilities.minimum(values);
        assertEquals(-7.3, result, 0.000001, "Minimum of negative numbers is incorrect");
    }

    @Test
    void minimum_returnsSmallestValue_withMixedNumbers() {
        double[] values = { 10.0, -3.5, 0.0, 2.2, -8.1 };
        double result = MathUtilities.minimum(values);
        assertEquals(-8.1, result, 0.000001, "Minimum of mixed numbers is incorrect");
    }

    @Test
    void minimum_returnsOnlyElement_whenArrayHasSingleValue() {
        double[] values = { 42.0 };
        double result = MathUtilities.minimum(values);
        assertEquals(42.0, result, 0.000001, "Minimum of single‑element array should be the element itself");
    }

    @Test
    void minimum_propagatesNaN_whenArrayContainsNaN() {
        double[] values = { 5.0, Double.NaN, 3.0 };
        double result = MathUtilities.minimum(values);
        assertTrue(Double.isNaN(result), "Result should be NaN when any element is NaN");
    }

    @Test
    void minimum_handlesInfinityValues_correctly() {
        double[] values = { Double.POSITIVE_INFINITY, 100.0, Double.NEGATIVE_INFINITY, 0.0 };
        double result = MathUtilities.minimum(values);
        assertEquals(Double.NEGATIVE_INFINITY, result, "Minimum should be -Infinity when present");
    }

    @Test
    void minimum_throwsArrayIndexOutOfBoundsException_whenArrayIsEmpty() {
        double[] empty = {};
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.minimum(empty), "Calling minimum with an empty array should throw ArrayIndexOutOfBoundsException");
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideMinimumDoubleCases")
    void minimum_variousScenarios(double[] values, Double expected, String description) {
        double result = MathUtilities.minimum(values);
        if (expected.isNaN()) {
            assertTrue(Double.isNaN(result), description);
        } else if (expected.equals(Double.NEGATIVE_INFINITY) || expected.equals(Double.POSITIVE_INFINITY)) {
            assertEquals(expected, result, description);
        } else if (Double.doubleToLongBits(expected) == Double.doubleToLongBits(-0.0)) {
            // Special handling for -0.0 because 0.0 == -0.0 evaluates to true.
            assertEquals(0.0, result, 0.0, description);
            assertEquals(Double.doubleToLongBits(-0.0), Double.doubleToLongBits(result), "Result should be -0.0 (bitwise) – " + description);
        } else {
            assertEquals(expected, result, 0.000001, description);
        }
    }

    @Test
    void minimum_throwsNullPointerException_whenArrayIsNull() {
        assertThrows(NullPointerException.class, () -> MathUtilities.minimum((double[]) null), "Passing a null array should throw NullPointerException");
    }
}