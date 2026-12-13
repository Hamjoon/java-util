package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class MathUtilities_maximum_4_Test {

    @Test
    @DisplayName("Maximum of a typical mixed double array")
    void testMaximumTypicalValues() {
        double result = MathUtilities.maximum(1.5, 3.2, -7.8, 4.4, 0.0);
        assertEquals(4.4, result, 0.000001);
    }

    @Test
    @DisplayName("Maximum when the largest value is the first element")
    void testMaximumFirstElementIsLargest() {
        double result = MathUtilities.maximum(9.9, 2.2, 3.3, 4.4);
        assertEquals(9.9, result, 0.000001);
    }

    @Test
    @DisplayName("Maximum when the largest value is the last element")
    void testMaximumLastElementIsLargest() {
        double result = MathUtilities.maximum(-5.0, -1.0, 0.0, 7.777);
        assertEquals(7.777, result, 0.000001);
    }

    @Test
    @DisplayName("Maximum with a single element array")
    void testMaximumSingleElement() {
        double result = MathUtilities.maximum(42.42);
        assertEquals(42.42, result, 0.000001);
    }

    @Test
    @DisplayName("Maximum of all negative values")
    void testMaximumAllNegative() {
        double result = MathUtilities.maximum(-10.0, -3.5, -7.2, -1.1);
        assertEquals(-1.1, result, 0.000001);
    }

    @Test
    @DisplayName("Maximum with Double.NaN propagates NaN")
    void testMaximumWithNaN() {
        double result = MathUtilities.maximum(1.0, Double.NaN, 2.0);
        assertTrue(Double.isNaN(result), "Result should be NaN when any argument is NaN");
    }

    @Test
    @DisplayName("Maximum with positive and negative infinity")
    void testMaximumWithInfinity() {
        double result = MathUtilities.maximum(1.0, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
        assertEquals(Double.POSITIVE_INFINITY, result);
    }

    @Test
    @DisplayName("Maximum on an empty var‑args array throws ArrayIndexOutOfBoundsException")
    void testMaximumEmptyArrayThrows() {
        // Explicitly pass an empty double array to avoid ambiguity with BigInteger/BigDecimal overloads
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.maximum(new double[0]));
    }

    @Test
    @DisplayName("Maximum using a pre‑constructed double array")
    void testMaximumUsingArrayVariable() {
        double[] values = { 45.1, -13.3, 123213123.9, 0.0, 99.99 };
        double result = MathUtilities.maximum(values);
        assertEquals(123213123.9, result, 0.000001);
    }
}
