package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class MathUtilities_minimum_4_Test {

    /**
     * Checks whether the supplied double is a negative zero.
     */
    private static boolean isNegativeZero(double d) {
        return Double.doubleToRawLongBits(d) == Double.doubleToRawLongBits(-0.0d);
    }

    /**
     * Centralised assertion that respects NaN, signed‑zero and infinities.
     */
    private static void assertMinimumResult(double actual, double expected) {
        if (Double.isNaN(expected)) {
            assertTrue(Double.isNaN(actual), "Expected NaN but got " + actual);
        } else if (isNegativeZero(expected)) {
            assertTrue(isNegativeZero(actual), "Expected -0.0 but got " + actual);
        } else {
            assertEquals(expected, actual, 0.0, () -> "Expected " + expected + " but got " + actual);
        }
    }

    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// Single element
        Arguments.of("Single element array should return that element.", new double[] { 5.0 }, 5.0), // Multiple positive numbers
        Arguments.of("Multiple positive numbers – the smallest value (2.1) is returned.", new double[] { 3.2, 7.5, 2.1, 9.0 }, 2.1), // Mixed positive and negative numbers
        Arguments.of("Mixed positive and negative numbers – the most negative value (-4.0) is returned.", new double[] { -4.0, 2.0, -1.5, 0.0 }, -4.0), // Array contains positive infinity – the finite smallest number is returned
        Arguments.of("Array contains positive infinity – the finite smallest number (100.0) is returned.", new double[] { Double.POSITIVE_INFINITY, 100.0, 200.0 }, 100.0), // Array contains negative infinity – it is the minimum value
        Arguments.of("Array contains negative infinity – it is the minimum value.", new double[] { Double.NEGATIVE_INFINITY, -100.0, 0.0 }, Double.NEGATIVE_INFINITY), // Signed zero handling
        Arguments.of("Array contains -0.0 and 0.0 – -0.0 is considered smaller, so it is returned.", new double[] { -0.0, 0.0 }, -0.0), // Increasing positive numbers
        Arguments.of("Array of increasing positive numbers – the smallest (1.0) is returned.", new double[] { 1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0, 10.0 }, 1.0), // Mixed signs and signed zeros
        Arguments.of("Mixed positive, negative, and signed zeros – the most negative finite value (-2.0) is the minimum.", new double[] { 1.0, -1.0, 0.0, -0.0, 2.0, -2.0 }, -2.0), // Smallest positive subnormal (Double.MIN_VALUE)
        Arguments.of("Array contains Double.MIN_VALUE (smallest positive subnormal) – it should be identified as the minimum.", new double[] { 2.2250738585072014e-308, 1.0, 5.0 }, 2.2250738585072014e-308), // Negative subnormal together with larger negatives
        Arguments.of("Array contains negative subnormal and larger negative numbers – the most negative (-5.0) is returned.", new double[] { -2.2250738585072014e-308, -1.0, -5.0 }, -5.0), // Largest finite double together with smaller numbers
        Arguments.of("Array includes Double.MAX_VALUE (largest finite) together with smaller numbers – the smallest finite (2.0) is returned.", new double[] { Double.MAX_VALUE, 2.0, 3.0 }, 2.0), // Most negative finite double
        Arguments.of("Array includes the most negative finite double (‑Double.MAX_VALUE) – it is the minimum.", new double[] { -Double.MAX_VALUE, -2.0, -3.0 }, -Double.MAX_VALUE), // Large array performance hint
        Arguments.of("A larger array (24 elements) with the minimum at the end – verifies correct traversal.", new double[] { 10.0, 9.0, 8.0, 7.0, 6.0, 5.0, 4.0, 3.0, 2.0, 1.0, 0.5, 0.1, -0.2, -0.5, -1.0, -2.0, -3.0, -4.0, -5.0, -6.0, -7.0, -8.0, -9.0, -10.0 }, -10.0));
    }

    private static Stream<Arguments> allEqualValuesProvider() {
        return Stream.of(Arguments.of("Two identical elements – the method should return that common value.", new double[] { 5.0, 5.0 }, 5.0), Arguments.of("Multiple identical elements – the result must be the repeated value.", new double[] { 3.14, 3.14, 3.14, 3.14 }, 3.14));
    }

    private static Stream<Arguments> nanOrderingProvider() {
        return Stream.of(Arguments.of("NaN appears after other numbers – Math.min propagates NaN, so the result is NaN.", new double[] { 5.0, Double.NaN, 3.0 }, Double.NaN), Arguments.of("NaN appears at the end of the array – the final result must still be NaN.", new double[] { 5.0, 3.0, Double.NaN }, Double.NaN), Arguments.of("Array consists solely of NaN values – the method should return NaN.", new double[] { Double.NaN, Double.NaN }, Double.NaN));
    }

    private static Stream<Arguments> infinityCombinationsProvider() {
        return Stream.of(Arguments.of("All positive infinities except one finite number – the finite number is the minimum.", new double[] { Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY, 1000.0 }, 1000.0), Arguments.of("Multiple negative infinities – the result remains -Infinity.", new double[] { Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY, -500.0 }, Double.NEGATIVE_INFINITY), Arguments.of("Array contains both infinities – -Infinity is the smallest.", new double[] { Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 0.0 }, Double.NEGATIVE_INFINITY), Arguments.of("Infinity and NaN together – NaN dominates the result.", new double[] { Double.POSITIVE_INFINITY, Double.NaN, -100.0 }, Double.NaN));
    }

    private static Stream<Arguments> zeroHandlingProvider() {
        return Stream.of(Arguments.of("Array with +0.0 and -0.0 – -0.0 is considered smaller and should be returned.", new double[] { 0.0, -0.0 }, -0.0), Arguments.of("Signed zero among positive numbers – -0.0 should be identified as the minimum.", new double[] { 1.0, -0.0, 2.0 }, -0.0));
    }

    @Test
    void minimumWithSingleElement() {
        double[] values = { 42.0 };
        assertEquals(42.0, MathUtilities.minimum(values), 0.0);
    }

    @Test
    void minimumWithTwoElements() {
        assertEquals(-5.5, MathUtilities.minimum(-5.5, 10.2), 0.0);
        assertEquals(-5.5, MathUtilities.minimum(10.2, -5.5), 0.0);
    }

    @Test
    void minimumWithMultiplePositiveAndNegativeValues() {
        double min = MathUtilities.minimum(3.1, 2.2, 5.5, -1.0, 0.0, 4.4);
        assertEquals(-1.0, min, 0.0);
    }

    @Test
    void minimumAllPositiveValues() {
        double min = MathUtilities.minimum(9.9, 8.8, 7.7, 6.6, 5.5);
        assertEquals(5.5, min, 0.0);
    }

    @Test
    void minimumAllNegativeValues() {
        double min = MathUtilities.minimum(-1.1, -2.2, -3.3, -0.5);
        assertEquals(-3.3, min, 0.0);
    }

    @Test
    void minimumWithZeroAndExtremes() {
        double min = MathUtilities.minimum(0.0, Double.MAX_VALUE, -Double.MAX_VALUE);
        assertEquals(-Double.MAX_VALUE, min, 0.0);
    }

    @Test
    void minimumWithInfinityAndNaN() {
        // NaN is considered greater than any number when using Math.min,
        // therefore it should be ignored in the reduction.
        double min = MathUtilities.minimum(Double.NaN, 5.0, Double.POSITIVE_INFINITY);
        assertEquals(5.0, min, 0.0);
        // Positive infinity should never be the result when a finite value exists.
        min = MathUtilities.minimum(Double.POSITIVE_INFINITY, 10.0, -10.0);
        assertEquals(-10.0, min, 0.0);
    }

    @Test
    void minimumWithArrayArgument() {
        double[] values = { 45.1, -13.1, 123213123.1 };
        assertEquals(-13.1, MathUtilities.minimum(values), 0.0);
    }

    @Test
    void minimumThrowsWhenArrayIsEmpty() {
        double[] empty = new double[0];
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.minimum(empty), "Empty array should trigger ArrayIndexOutOfBoundsException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalCasesProvider")
    void minimumNormalCases(String description, double[] values, double expected) {
        double actual = MathUtilities.minimum(values);
        assertMinimumResult(actual, expected);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("allEqualValuesProvider")
    void minimumAllEqualValues(String description, double[] values, double expected) {
        double actual = MathUtilities.minimum(values);
        assertMinimumResult(actual, expected);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nanOrderingProvider")
    void minimumNaNOrdering(String description, double[] values, double expected) {
        double actual = MathUtilities.minimum(values);
        assertMinimumResult(actual, expected);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("infinityCombinationsProvider")
    void minimumInfinityCombinations(String description, double[] values, double expected) {
        double actual = MathUtilities.minimum(values);
        assertMinimumResult(actual, expected);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("zeroHandlingProvider")
    void minimumZeroHandling(String description, double[] values, double expected) {
        double actual = MathUtilities.minimum(values);
        assertMinimumResult(actual, expected);
    }

    @Test
    void minimumThrowsWhenArrayIsNull() {
        assertThrows(NullPointerException.class, () -> MathUtilities.minimum((double[]) null), "Null var‑args should trigger NullPointerException");
    }
}
