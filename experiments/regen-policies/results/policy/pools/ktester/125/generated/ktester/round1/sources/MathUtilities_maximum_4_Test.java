package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class MathUtilities_maximum_4_Test {

    /**
     * Supplies normal (non‑exceptional) test cases.
     */
    private static Stream<Arguments> provideNormalMaximumCases() {
        return Stream.of(// Multiple values, the maximum is in the middle of the array.
        Arguments.of(new double[] { 1.2, 5.5, 3.3 }, 5.5, "Multiple values, the maximum is in the middle of the array."), // Maximum value is the first element; loop should not change it.
        Arguments.of(new double[] { 9.9, 2.2, 4.4 }, 9.9, "Maximum value is the first element; loop should not change it."), // Maximum value is the last element; loop must update current on final iteration.
        Arguments.of(new double[] { -1.0, 0.0, 2.5 }, 2.5, "Maximum value is the last element; loop must update current on final iteration."), // Single‑element array; loop body is never executed.
        Arguments.of(new double[] { 42.0 }, 42.0, "Single‑element array; loop body is never executed."), // All negative numbers; the least negative (largest) value should be returned.
        Arguments.of(new double[] { -5.0, -2.0, -9.0 }, -2.0, "All negative numbers; the least negative (largest) value should be returned."));
    }

    /**
     * Supplies exceptional test cases (null array and empty array).
     */
    private static Stream<Arguments> provideExceptionalMaximumCases() {
        return Stream.of(// Passing a null array should cause a NullPointerException.
        Arguments.of(null, NullPointerException.class, "Passing a null array should cause a NullPointerException when the method tries to read its length or first element."), // Passing an empty array should cause an ArrayIndexOutOfBoundsException.
        Arguments.of(new double[] {}, ArrayIndexOutOfBoundsException.class, "Passing an empty array should cause an ArrayIndexOutOfBoundsException when the method accesses values[0]."));
    }

    @Test
    void testMaximumWithPositiveNumbers() {
        double max = MathUtilities.maximum(1.0, 2.0, 3.0);
        assertEquals(3.0, max, "Maximum of increasing positives should be the last value");
        max = MathUtilities.maximum(3.0, 2.0, 1.0);
        assertEquals(3.0, max, "Maximum of decreasing positives should be the first value");
        max = MathUtilities.maximum(5.5);
        assertEquals(5.5, max, "Maximum of a single element should be that element");
    }

    @Test
    void testMaximumWithNegativeNumbers() {
        double max = MathUtilities.maximum(-1.0, -2.0, -3.0);
        assertEquals(-1.0, max, "Maximum of all‑negative values should be the least negative");
        max = MathUtilities.maximum(-3.0, -2.0, -1.0);
        assertEquals(-1.0, max, "Maximum of increasing negatives should be the last value");
        max = MathUtilities.maximum(-10.0, 0.0, 10.0);
        assertEquals(10.0, max, "Maximum should correctly handle a mix of negative, zero and positive");
    }

    @Test
    void testMaximumWithMixedValues() {
        double max = MathUtilities.maximum(0.0, -5.5, 2.2, 100.0, -200.0);
        assertEquals(100.0, max, "Maximum should be the greatest value regardless of order");
    }

    @Test
    void testMaximumWithArrayArgument() {
        double[] values = { 45.1, -13.1, 123213123.1, 0.0, 9999.9 };
        double max = MathUtilities.maximum(values);
        assertEquals(123213123.1, max, "Maximum should work correctly when passed a double[]");
    }

    @Test
    void testMaximumWithExtremeDoubleValues() {
        double max = MathUtilities.maximum(Double.MIN_VALUE, -Double.MAX_VALUE, Double.MAX_VALUE);
        assertEquals(Double.MAX_VALUE, max, "Maximum should correctly identify Double.MAX_VALUE as the greatest");
        max = MathUtilities.maximum(-Double.MAX_VALUE, -Double.MIN_VALUE);
        assertEquals(-Double.MIN_VALUE, max, "Maximum should correctly identify the larger (less negative) value");
    }

    @Test
    void testMaximumWithNaNValues() {
        // According to Math.max, NaN is considered smaller than any numeric value.
        double max = MathUtilities.maximum(Double.NaN, 1.0, 2.0);
        assertEquals(2.0, max, "NaN should be ignored in favour of the greatest numeric value");
        max = MathUtilities.maximum(1.0, Double.NaN);
        assertEquals(1.0, max, "When NaN is the second argument, it should not affect the result");
    }

    @Test
    void testMaximumWithInfinity() {
        double max = MathUtilities.maximum(Double.NEGATIVE_INFINITY, -1000.0, 0.0);
        assertEquals(0.0, max, "Negative infinity should not be selected as maximum");
        max = MathUtilities.maximum(Double.POSITIVE_INFINITY, 1.0, 2.0);
        assertEquals(Double.POSITIVE_INFINITY, max, "Positive infinity should be selected as maximum");
    }

    /**
     * Parameterized test for normal maximum calculations.
     *
     * <p>
     * Each argument consists of an input double array and the expected maximum.
     * The test description (from the JSON) is used as the {@code @DisplayName}
     * for better readability in test reports.
     * </p>
     */
    @ParameterizedTest(name = "{index} ⇒ {2}")
    @MethodSource("provideNormalMaximumCases")
    void testMaximumNormalCases(double[] values, double expected, String description) {
        // Act
        double actual = MathUtilities.maximum(values);
        // Assert
        assertEquals(expected, actual, () -> "Failed case: " + description + " – expected " + expected + " but got " + actual);
    }

    /**
     * Parameterized test for exceptional cases.
     *
     * <p>
     * The method is expected to throw the specified exception when called with
     * the given input.  The description from the JSON is included in the
     * assertion message.
     * </p>
     */
    @ParameterizedTest(name = "{index} ⇒ {2}")
    @MethodSource("provideExceptionalMaximumCases")
    void testMaximumExceptionalCases(double[] values, Class<? extends Throwable> expectedException, String description) {
        // Act & Assert
        Throwable thrown = assertThrows(expectedException, () -> MathUtilities.maximum(values), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
        // Optionally, we could verify the exception message, but the contract only requires the type.
        assertNotNull(thrown);
    }
}
