package com.cedarsoftware.util;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class MathUtilities_minimum_2_Test {

    private static Stream<Arguments> provideMultipleValues() {
        return Stream.of(// all positive values
        arguments(new String[] { "5.0", "3.2", "9.8", "4.4" }, "3.2"), // includes negative numbers
        arguments(new String[] { "-2.5", "0", "7.1", "3.3" }, "-2.5"), // all equal
        arguments(new String[] { "10", "10", "10" }, "10"), // smallest value is last element (loop update test)
        arguments(new String[] { "8.8", "6.6", "4.4", "2.2" }, "2.2"), // smallest value is first element (initial current kept)
        arguments(new String[] { "1.1", "9.9", "5.5", "3.3" }, "1.1"));
    }

    private static Stream<Arguments> provideEqualScaleValues() {
        // Cast the array to Object to silence the “non‑varargs call of varargs method” warning
        return Stream.of(arguments((Object) new String[] { "1.0", "1.00", "1.000" }), arguments((Object) new String[] { "-2.5", "-2.50", "-2.5000" }), arguments((Object) new String[] { "0", "0.0", "0.00", "0.000" }));
    }

    @Test
    void shouldReturnTheOnlyValueWhenArrayHasLengthOne() {
        // given
        BigDecimal only = new BigDecimal("12345.6789");
        // when
        BigDecimal result = MathUtilities.minimum(only);
        // then
        assertEquals(only, result, "Minimum of a single-element array must be that element");
    }

    @Test
    void shouldReturnCorrectMinimumForMultipleValues() {
        // given
        BigDecimal v1 = new BigDecimal("10.5");
        BigDecimal v2 = new BigDecimal("-20.75");
        BigDecimal v3 = new BigDecimal("0");
        BigDecimal v4 = new BigDecimal("-5.25");
        // when
        BigDecimal result = MathUtilities.minimum(v1, v2, v3, v4);
        // then
        assertEquals(v2, result, "Minimum should be the smallest numeric value");
    }

    @Test
    void shouldHandleNegativeAndPositiveBigDecimalsCorrectly() {
        // given
        BigDecimal[] values = { new BigDecimal("-9999999999999999999999999999"), new BigDecimal("0"), new BigDecimal("9999999999999999999999999999"), new BigDecimal("-1") };
        // when
        BigDecimal result = MathUtilities.minimum(values);
        // then
        assertEquals(values[0], result, "The most negative BigDecimal should be returned as the minimum");
    }

    @Test
    void shouldThrowWhenSingleArgumentIsNull() {
        // given
        BigDecimal nullValue = null;
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum(nullValue), "A null argument must cause IllegalArgumentException");
        assertTrue(ex.getMessage().contains("null BigDecimal"), "Exception message should mention null BigDecimal");
    }

    @Test
    void shouldThrowWhenAnyArgumentIsNullInMultiElementArray() {
        // given
        BigDecimal a = new BigDecimal("1");
        BigDecimal b = null;
        BigDecimal c = new BigDecimal("2");
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum(a, b, c), "Presence of a null element must cause IllegalArgumentException");
        assertTrue(ex.getMessage().contains("null BigDecimal"), "Exception message should mention null BigDecimal");
    }

    @Test
    void shouldReturnMinimumWhenValuesContainZero() {
        // given
        BigDecimal zero = BigDecimal.ZERO;
        BigDecimal positive = new BigDecimal("123.456");
        BigDecimal negative = new BigDecimal("-123.456");
        // when
        BigDecimal result = MathUtilities.minimum(zero, positive, negative);
        // then
        assertEquals(negative, result, "Negative value should be identified as the minimum");
    }

    @Test
    void shouldThrowWhenNullIsSecondElement() {
        // given
        BigDecimal[] values = { new BigDecimal("4.4"), null, new BigDecimal("2.2") };
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum(values), "A null entry after the first element must cause IllegalArgumentException");
        assertTrue(ex.getMessage().contains("null BigDecimal"));
    }

    @Test
    void shouldThrowWhenNullIsFirstElementInMultiElementArray() {
        // given
        BigDecimal[] values = { null, new BigDecimal("5.5"), new BigDecimal("1.1") };
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum(values), "A null entry as the first element (len > 1) must cause IllegalArgumentException");
        assertTrue(ex.getMessage().contains("null BigDecimal"));
    }

    @Test
    void shouldThrowArrayIndexOutOfBoundsWhenNoArgumentsProvided() {
        // when / then
        // Explicitly pass an empty BigDecimal array to avoid the overload ambiguity with BigInteger...
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.minimum(new BigDecimal[0]), "Calling minimum() with no arguments should throw ArrayIndexOutOfBoundsException");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenVarArgsArrayIsNull() {
        // when / then
        assertThrows(NullPointerException.class, () -> MathUtilities.minimum((BigDecimal[]) null), "Passing a null array reference should trigger NullPointerException");
    }

    @ParameterizedTest(name = "{index}: equal values with different scales {0} → expect last")
    @MethodSource("provideEqualScaleValues")
    void shouldReturnLastElementWhenAllValuesAreNumericallyEqualButDifferentScales(String[] inputs) {
        // given
        BigDecimal[] values = Stream.of(inputs).map(BigDecimal::new).toArray(BigDecimal[]::new);
        // last element as per BigDecimal.min contract
        BigDecimal expected = values[values.length - 1];
        // when
        BigDecimal result = MathUtilities.minimum(values);
        // then
        assertEquals(expected, result, () -> "When all values are equal numerically, the method should return the last element");
    }
}
