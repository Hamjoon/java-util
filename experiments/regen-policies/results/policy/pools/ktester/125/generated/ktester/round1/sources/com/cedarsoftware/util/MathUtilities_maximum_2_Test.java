package com.cedarsoftware.util;

import java.math.BigDecimal;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MathUtilities_maximum_2_Test {

    static Stream<Arguments> singleElementProvider() {
        return Stream.of(arguments("When a single non‑null BigDecimal is supplied, the method should return that exact value.", new BigDecimal[] { new BigDecimal("123.456") }, "123.456"), arguments("When a single element is null, the method must throw IllegalArgumentException.", new BigDecimal[] { null }, IllegalArgumentException.class));
    }

    static Stream<Arguments> multipleTypicalProvider() {
        return Stream.of(arguments("Maximum is in the middle of the array.", new BigDecimal[] { new BigDecimal("1.23"), new BigDecimal("4.56"), new BigDecimal("3.21") }, "4.56"), arguments("All numbers are negative; the least‑negative (closest to zero) should be returned.", new BigDecimal[] { new BigDecimal("-5.0"), new BigDecimal("-2.5"), new BigDecimal("-10.0") }, "-2.5"), arguments("All values compare equal; because `BigDecimal.max` returns the argument when equal, the last equal element (\"0.0\") is expected.", new BigDecimal[] { new BigDecimal("0"), new BigDecimal("0.0"), new BigDecimal("-0.0") }, "0.0"), arguments("Very large magnitude with high precision; the larger scale value should be returned.", new BigDecimal[] { new BigDecimal("12345678901234567890.123456789"), new BigDecimal("12345678901234567890.123456788") }, "12345678901234567890.123456789"), arguments("All values are numerically equal but have different scales; the last occurrence should be returned.", new BigDecimal[] { new BigDecimal("1.00"), new BigDecimal("1.0"), new BigDecimal("1") }, "1"));
    }

    static Stream<Arguments> boundaryProvider() {
        return Stream.of(arguments("Maximum is the first element.", new BigDecimal[] { new BigDecimal("9.9"), new BigDecimal("3.3"), new BigDecimal("5.5") }, "9.9"), arguments("Maximum is the last element.", new BigDecimal[] { new BigDecimal("1.1"), new BigDecimal("2.2"), new BigDecimal("8.8") }, "8.8"));
    }

    static Stream<Arguments> nullElementProvider() {
        return Stream.of(arguments("A null entry anywhere in the var‑args should trigger IllegalArgumentException.", new BigDecimal[] { new BigDecimal("1.23"), null, new BigDecimal("4.56") }, IllegalArgumentException.class));
    }

    static Stream<Arguments> extremeMagnitudeProvider() {
        return Stream.of(arguments("Uses the Double.MAX_VALUE magnitude as a BigDecimal; it should be identified as the maximum.", new BigDecimal[] { new BigDecimal("1.7976931348623157E308"), new BigDecimal("1.0") }, "1.7976931348623157E308"), arguments("Both values are negative; the less negative (greater) value should be returned.", new BigDecimal[] { new BigDecimal("-1.7976931348623157E308"), new BigDecimal("-1.0") }, "-1.0"));
    }

    @Test
    void maximum_singleNonNullValue_returnsSameValue() {
        BigDecimal value = new BigDecimal("123.456");
        BigDecimal result = MathUtilities.maximum(value);
        assertEquals(value, result, "Maximum of a single element should be the element itself");
    }

    @Test
    void maximum_multipleValues_returnsGreatest() {
        BigDecimal a = new BigDecimal("-10.5");
        BigDecimal b = new BigDecimal("0");
        BigDecimal c = new BigDecimal("42.42");
        BigDecimal d = new BigDecimal("7.89");
        BigDecimal result = MathUtilities.maximum(a, b, c, d);
        assertEquals(c, result, "Maximum should be the greatest BigDecimal among the arguments");
    }

    @Test
    void maximum_allNegativeValues_returnsLeastNegative() {
        BigDecimal a = new BigDecimal("-100");
        BigDecimal b = new BigDecimal("-50");
        BigDecimal c = new BigDecimal("-75");
        BigDecimal result = MathUtilities.maximum(a, b, c);
        assertEquals(b, result, "Maximum of all negative numbers should be the one closest to zero");
    }

    @Test
    void maximum_containsNull_throwsIllegalArgumentException() {
        BigDecimal a = new BigDecimal("1");
        BigDecimal b = null;
        BigDecimal c = new BigDecimal("2");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.maximum(a, b, c));
        assertTrue(ex.getMessage().contains("null BigDecimal entry"), "Exception message should indicate a null entry");
    }

    @Test
    void maximum_emptyArray_throwsArrayIndexOutOfBoundsException() {
        // The implementation accesses values[0] without checking length,
        // therefore an empty var‑args call results in AIOOBE.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.maximum(new BigDecimal[0]));
    }

    @Test
    void maximum_usingBigDecimalMaxMethod_isConsistent() {
        // Verify that the method relies on BigDecimal.max correctly.
        BigDecimal a = new BigDecimal("5.000");
        // numerically equal but different scale
        BigDecimal b = new BigDecimal("5.0");
        BigDecimal c = new BigDecimal("4.9999");
        // a.max(b) returns a (the one with larger scale when equal)
        BigDecimal result = MathUtilities.maximum(a, b, c);
        assertEquals(a, result, "When values are numerically equal, the one with larger scale should be returned");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] single element: {0}")
    @MethodSource("singleElementProvider")
    void maximum_singleElement_cases(String description, BigDecimal[] input, Object expected) {
        if (expected instanceof Class) {
            // Expected an exception
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            Throwable ex = assertThrows(exClass, () -> MathUtilities.maximum(input));
            // For IllegalArgumentException we also verify the message contains the expected hint
            if (exClass == IllegalArgumentException.class) {
                assertTrue(ex.getMessage().contains("null BigDecimal entry"));
            }
        } else {
            // Expected a normal result
            BigDecimal expectedValue = new BigDecimal((String) expected);
            BigDecimal result = MathUtilities.maximum(input);
            assertEquals(expectedValue, result, description);
        }
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] typical multiple: {0}")
    @MethodSource("multipleTypicalProvider")
    void maximum_multipleTypical_cases(String description, BigDecimal[] input, String expected) {
        BigDecimal result = MathUtilities.maximum(input);
        assertEquals(new BigDecimal(expected), result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] boundary maximum: {0}")
    @MethodSource("boundaryProvider")
    void maximum_boundary_cases(String description, BigDecimal[] input, String expected) {
        BigDecimal result = MathUtilities.maximum(input);
        assertEquals(new BigDecimal(expected), result, description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] null element handling: {0}")
    @MethodSource("nullElementProvider")
    void maximum_nullElement_handling(String description, BigDecimal[] input, Class<? extends Throwable> expectedException) {
        Throwable ex = assertThrows(expectedException, () -> MathUtilities.maximum(input));
        assertTrue(ex.getMessage().contains("null BigDecimal entry"), "Exception message should indicate a null entry");
    }

    // -----------------------------------------------------------------
    @Test
    void maximum_emptyArray_edgeCase() {
        // Direct call without arguments results in an empty array.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.maximum(new BigDecimal[0]), "Calling maximum() with no arguments should throw ArrayIndexOutOfBoundsException");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] extreme magnitude: {0}")
    @MethodSource("extremeMagnitudeProvider")
    void maximum_extremeMagnitude_cases(String description, BigDecimal[] input, String expected) {
        BigDecimal result = MathUtilities.maximum(input);
        assertEquals(new BigDecimal(expected), result, description);
    }

    // -----------------------------------------------------------------
    @Test
    void maximum_nullArrayArgument_throwsNullPointerException() {
        // Explicitly pass a null reference as the var‑args array.
        assertThrows(NullPointerException.class, () -> MathUtilities.maximum((BigDecimal[]) null), "Passing a null array should result in NullPointerException");
    }
}
