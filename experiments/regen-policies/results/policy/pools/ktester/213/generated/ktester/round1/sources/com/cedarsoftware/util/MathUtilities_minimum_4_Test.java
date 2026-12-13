package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MathUtilities_minimum_4_Test {

    private static Stream<Arguments> provideTypicalArrays() {
        return Stream.of(// Array with multiple positive numbers; the minimum should be the smallest element (1.0).
        Arguments.of("Positive numbers", new double[] { 3.5, 2.1, 4.8, 1.0, 5.6 }, 1.0), // Array with multiple negative numbers; the minimum should be the most negative value (-9.0).
        Arguments.of("Negative numbers", new double[] { -2.5, -7.3, -1.4, -9.0, -3.2 }, -9.0), // Single-element array; the method should return that element unchanged.
        Arguments.of("Single element", new double[] { 42.0 }, 42.0));
    }

    @Test
    void testMinimumDoubleTypicalValues() {
        double min = MathUtilities.minimum(0.1, 1.1, 2.1);
        assertEquals(0.1, min, 0.0);
        min = MathUtilities.minimum(-0.01, 1.0);
        assertEquals(-0.01, min, 0.0);
        min = MathUtilities.minimum(-10.0, -9, -8, -7, -6, -5, -4, -3, -2, -1, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        assertEquals(-10.0, min, 0.0);
    }

    @Test
    void testMinimumDoubleSingleElement() {
        double min = MathUtilities.minimum(42.42);
        assertEquals(42.42, min, 0.0);
    }

    @Test
    void testMinimumDoubleAllPositive() {
        double min = MathUtilities.minimum(5.5, 3.3, 9.9, 7.7);
        assertEquals(3.3, min, 0.0);
    }

    @Test
    void testMinimumDoubleAllNegative() {
        double min = MathUtilities.minimum(-2.2, -5.5, -1.1, -9.9);
        assertEquals(-9.9, min, 0.0);
    }

    @Test
    void testMinimumDoubleWithInfinity() {
        double min = MathUtilities.minimum(Double.POSITIVE_INFINITY, 100.0, 200.0);
        assertEquals(100.0, min, 0.0);
        min = MathUtilities.minimum(Double.NEGATIVE_INFINITY, 100.0, 200.0);
        assertEquals(Double.NEGATIVE_INFINITY, min, 0.0);
    }

    @Test
    void testMinimumDoubleWithNaN() {
        double result = MathUtilities.minimum(Double.NaN, 1.0, -1.0);
        assertTrue(Double.isNaN(result), "Result should be NaN when any argument is NaN");
    }

    @Test
    void testMinimumDoubleNegativeZero() {
        double min = MathUtilities.minimum(0.0, -0.0);
        // Math.min returns -0.0 when one of the arguments is -0.0
        assertEquals(-0.0, min, 0.0);
        // Verify the sign bit is indeed negative
        assertEquals(Long.MIN_VALUE, Double.doubleToLongBits(min) & Long.MIN_VALUE);
    }

    @Test
    void testMinimumDoubleArrayArgument() {
        double[] values = { 45.1, -13.1, 123213123.1 };
        double min = MathUtilities.minimum(values);
        assertEquals(-13.1, min, 0.0);
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for normal operation (typical arrays)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideTypicalArrays")
    void testMinimumDouble_TypicalArrays(String description, double[] values, double expected) {
        double actual = MathUtilities.minimum(values);
        assertEquals(expected, actual, 0.0, description);
    }

    /* -------------------------------------------------------------
     *  Exception handling tests
     * ------------------------------------------------------------- */
    @Test
    void testMinimumDouble_EmptyArray_ThrowsArrayIndexOutOfBoundsException() {
        // The implementation accesses values[0] without length check,
        // therefore an empty array leads to ArrayIndexOutOfBoundsException.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.minimum(new double[] {}));
    }

    @Test
    void testMinimumDouble_NullArray_ThrowsNullPointerException() {
        // Passing null leads to a NullPointerException when trying to read length.
        assertThrows(NullPointerException.class, () -> MathUtilities.minimum((double[]) null));
    }
}
