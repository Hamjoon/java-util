package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class MathUtilities_maximum_4_Test {

    /**
     * Converts a JSON‑style literal (Number, String or null) into a {@code double}
     * suitable for the test. Recognised special strings are:
     * <ul>
     *   <li>"NaN" → {@link Double#NaN}</li>
     *   <li>"Infinity" or "inf" → {@link Double#POSITIVE_INFINITY}</li>
     *   <li>"-Infinity" → {@link Double#NEGATIVE_INFINITY}</li>
     * </ul>
     *
     * @param obj the JSON value
     * @return the corresponding {@code double}
     */
    private static double toDouble(Object obj) {
        if (obj == null) {
            throw new IllegalArgumentException("null cannot be converted to double here");
        }
        if (obj instanceof Number) {
            return ((Number) obj).doubleValue();
        }
        String s = obj.toString();
        return switch(s) {
            case "NaN" ->
                Double.NaN;
            case "Infinity", "inf", "INF" ->
                Double.POSITIVE_INFINITY;
            case "-Infinity", "-inf", "-INF" ->
                Double.NEGATIVE_INFINITY;
            default ->
                Double.parseDouble(s);
        };
    }

    /* -------------------------------------------------------------
     *  Standard Cases
     * ------------------------------------------------------------- */
    private static Stream<Arguments> standardCasesProvider() {
        return Stream.of(// increasing positive numbers
        Arguments.of(new double[] { 1.0, 2.5, 3.7, 4.0 }, 4.0), // decreasing positive numbers
        Arguments.of(new double[] { 9.9, 7.2, 5.5, 3.1 }, 9.9), // all negative numbers
        Arguments.of(new double[] { -10.0, -3.5, -7.2, -1.0 }, -1.0), // all equal elements
        Arguments.of(new double[] { 5.0, 5.0, 5.0 }, 5.0), // single‑element array
        Arguments.of(new double[] { 42.0 }, 42.0));
    }

    /* -------------------------------------------------------------
     *  Special Values
     * ------------------------------------------------------------- */
    private static Stream<Arguments> specialValuesProvider() {
        return Stream.of(// NaN present among normal numbers – Math.max propagates NaN
        Arguments.of(new Object[] { 1.0, 2.0, "NaN", 3.0 }, Double.NaN), // NaN as first element – result is NaN
        Arguments.of(new Object[] { "NaN", -5.0, -10.0 }, Double.NaN), // Positive infinity present
        Arguments.of(new Object[] { 5.0, "Infinity", 3.0 }, Double.POSITIVE_INFINITY), // Negative infinity only (greater than any finite negative)
        Arguments.of(new Object[] { "-Infinity", -100.0, -1.0 }, Double.NEGATIVE_INFINITY), // Both Infinity and NaN – NaN wins
        Arguments.of(new Object[] { 1.0, "Infinity", "NaN" }, Double.NaN));
    }

    /* -------------------------------------------------------------
     *  Boundary Cases
     * ------------------------------------------------------------- */
    private static Stream<Arguments> boundaryCasesProvider() {
        return Stream.of(// value larger than Double.MAX_VALUE overflows to Infinity
        Arguments.of(new Object[] { 1.0, 2.0, 1.7e+308, "inf" }, Double.POSITIVE_INFINITY), // exactly Double.MAX_VALUE
        Arguments.of(new Object[] { 1.0, 2.0, 1.7976931348623157e+308 }, 1.7976931348623157e+308), // mixture with zero and negative zero
        Arguments.of(new double[] { 5.0, 0.0, -0.0 }, 5.0), // only +0.0 and -0.0
        Arguments.of(new double[] { 0.0, -0.0 }, 0.0), // subnormal numbers and Double.MIN_NORMAL
        Arguments.of(new double[] { 2.2250738585072014e-308, 5e-324, 1e-310 }, 2.2250738585072014e-308));
    }

    @Test
    @DisplayName("Maximum of a typical mixed array")
    void maximum_MixedValues_ReturnsLargest() {
        // given
        double[] values = { -3.5, 0.0, 2.2, 7.1, 5.5 };
        // when
        double result = MathUtilities.maximum(values);
        // then
        assertEquals(7.1, result, 0.0, "Maximum should be the largest element");
    }

    @Test
    @DisplayName("Maximum with a single element returns that element")
    void maximum_SingleElement_ReturnsItself() {
        // given
        double[] values = { 42.0 };
        // when
        double result = MathUtilities.maximum(values);
        // then
        assertEquals(42.0, result, 0.0);
    }

    @Test
    @DisplayName("Maximum with all negative numbers")
    void maximum_AllNegative_ReturnsLeastNegative() {
        // given
        double[] values = { -10.0, -3.4, -7.8, -1.2 };
        // when
        double result = MathUtilities.maximum(values);
        // then
        assertEquals(-1.2, result, 0.0);
    }

    @Test
    @DisplayName("Maximum with extreme double values")
    void maximum_ExtremeValues_ReturnsDoubleMax() {
        // given
        double[] values = { Double.MIN_VALUE, -Double.MAX_VALUE, Double.MAX_VALUE, 0.0 };
        // when
        double result = MathUtilities.maximum(values);
        // then
        assertEquals(Double.MAX_VALUE, result, 0.0);
    }

    @Test
    @DisplayName("Maximum with NaN values – NaN is ignored by Math.max")
    void maximum_WithNaN_IgnoresNaN() {
        // given
        double[] values = { Double.NaN, 5.0, 3.0 };
        // when
        double result = MathUtilities.maximum(values);
        // then
        // Math.max treats NaN as the second argument, so the first non‑NaN value wins.
        // The implementation starts with values[0] (NaN) and then compares each subsequent
        // element, effectively returning the maximum of the remaining numbers.
        assertEquals(5.0, result, 0.0);
    }

    @Test
    @DisplayName("Maximum with duplicate maximum values")
    void maximum_DuplicateMaximum_ReturnsMaximum() {
        // given
        double[] values = { 4.4, 9.9, 9.9, 2.2 };
        // when
        double result = MathUtilities.maximum(values);
        // then
        assertEquals(9.9, result, 0.0);
    }

    @Test
    @DisplayName("Maximum throws ArrayIndexOutOfBoundsException for empty array")
    void maximum_EmptyArray_ThrowsException() {
        // given
        double[] empty = {};
        // when / then
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.maximum(empty), "Calling maximum with an empty array should throw an exception because the method accesses values[0]");
    }

    @ParameterizedTest(name = "[Standard] maximum({0}) = {1}")
    @MethodSource("standardCasesProvider")
    void maximum_StandardCases(double[] values, double expected) {
        double result = MathUtilities.maximum(values);
        assertEquals(expected, result, 0.0, () -> "Expected maximum of " + expected + " but got " + result);
    }

    @ParameterizedTest(name = "[Special] maximum({0}) = {1}")
    @MethodSource("specialValuesProvider")
    void maximum_SpecialValues(Object[] rawValues, double expected) {
        double[] values = new double[rawValues.length];
        for (int i = 0; i < rawValues.length; i++) {
            values[i] = toDouble(rawValues[i]);
        }
        double result = MathUtilities.maximum(values);
        if (Double.isNaN(expected)) {
            assertTrue(Double.isNaN(result), () -> "Expected NaN but got " + result);
        } else {
            assertEquals(expected, result, 0.0, () -> "Expected " + expected + " but got " + result);
        }
    }

    @ParameterizedTest(name = "[Boundary] maximum({0}) = {1}")
    @MethodSource("boundaryCasesProvider")
    void maximum_BoundaryCases(Object rawValues, double expected) {
        double[] values;
        if (rawValues instanceof double[]) {
            values = (double[]) rawValues;
        } else {
            Object[] arr = (Object[]) rawValues;
            values = new double[arr.length];
            for (int i = 0; i < arr.length; i++) {
                values[i] = toDouble(arr[i]);
            }
        }
        double result = MathUtilities.maximum(values);
        assertEquals(expected, result, 0.0, () -> "Expected " + expected + " but got " + result);
    }

    /* -------------------------------------------------------------
     *  Null Input Cases
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Null array reference should throw NullPointerException")
    void maximum_NullArray_ThrowsException() {
        double[] nullArray = null;
        assertThrows(NullPointerException.class, () -> MathUtilities.maximum(nullArray), "Passing a null array must result in NullPointerException");
    }
}
