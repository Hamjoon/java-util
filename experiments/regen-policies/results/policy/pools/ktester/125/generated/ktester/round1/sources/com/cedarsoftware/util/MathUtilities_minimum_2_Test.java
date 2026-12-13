package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MathUtilities_minimum_2_Test {

    /**
     * Provides a stream of arguments for the single‑element cases.
     * Each argument consists of the input string representation and the expected BigDecimal.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> singleElementProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of("123.45", new BigDecimal("123.45")), org.junit.jupiter.params.provider.Arguments.of("-9876543210.123456789", new BigDecimal("-9876543210.123456789")), org.junit.jupiter.params.provider.Arguments.of("0", BigDecimal.ZERO));
    }

    @Test
    void minimum_singleElement_returnsSameInstance() {
        BigDecimal value = new BigDecimal("12345.6789");
        BigDecimal result = MathUtilities.minimum(value);
        // The method returns the exact same reference when only one element is supplied.
        assertSame(value, result, "When a single non‑null BigDecimal is supplied the same instance must be returned");
    }

    @Test
    void minimum_multipleElements_returnsSmallest() {
        // A mixture of positive, negative and zero values.
        BigDecimal a = new BigDecimal("10.5");
        BigDecimal b = new BigDecimal("-2.3");
        BigDecimal c = new BigDecimal("0");
        // slightly smaller than b
        BigDecimal d = new BigDecimal("-2.3000000001");
        assertEquals(d, MathUtilities.minimum(a, b, c, d), "The smallest value among the arguments should be returned");
        assertEquals(d, MathUtilities.minimum(d, a, b, c), "Order of arguments must not affect the result");
    }

    @Test
    void minimum_allPositive_returnsSmallest() {
        BigDecimal result = MathUtilities.minimum(new BigDecimal("100"), new BigDecimal("50"), new BigDecimal("75.25"), new BigDecimal("0.001"));
        assertEquals(new BigDecimal("0.001"), result);
    }

    @Test
    void minimum_allNegative_returnsLargestNegative() {
        BigDecimal result = MathUtilities.minimum(new BigDecimal("-5"), new BigDecimal("-10"), new BigDecimal("-3.14"), new BigDecimal("-9.99"));
        assertEquals(new BigDecimal("-10"), result);
    }

    @Test
    void minimum_containsZero_returnsZeroIfItIsSmallest() {
        BigDecimal result = MathUtilities.minimum(new BigDecimal("5"), new BigDecimal("0"), new BigDecimal("3"));
        assertEquals(BigDecimal.ZERO, result);
    }

    @Test
    void minimum_nullElement_throwsIllegalArgumentException() {
        BigDecimal valid = new BigDecimal("1.23");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum(valid, null, new BigDecimal("4.56")), "A null entry must cause IllegalArgumentException");
        assertTrue(ex.getMessage().contains("null BigDecimal"), "Exception message should mention null entry");
    }

    @Test
    void minimum_firstElementNull_throwsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum(null, new BigDecimal("2")), "A leading null entry must cause IllegalArgumentException");
        assertTrue(ex.getMessage().contains("null BigDecimal"));
    }

    @Test
    void minimum_largeValuesBeyondDoubleRange_areHandledCorrectly() {
        // Values that exceed Double.MAX_VALUE must still be compared correctly as BigDecimal.
        // larger than Double.MAX_VALUE
        BigDecimal hugePositive = new BigDecimal("1e309");
        BigDecimal hugeNegative = new BigDecimal("-1e309");
        BigDecimal normal = new BigDecimal("12345");
        assertEquals(hugeNegative, MathUtilities.minimum(hugePositive, hugeNegative, normal));
    }

    @Test
    void minimum_usingPredefinedConstants_behavesAsExpected() {
        // The class defines a few public constants; they can be used directly.
        BigDecimal result = MathUtilities.minimum(MathUtilities.BIG_DEC_DOUBLE_MAX, MathUtilities.BIG_DEC_DOUBLE_MIN, new BigDecimal("0"));
        assertEquals(MathUtilities.BIG_DEC_DOUBLE_MIN, result);
    }

    @ParameterizedTest(name = "[{index}] single element ''{0}'' should be returned unchanged")
    @MethodSource("singleElementProvider")
    void minimum_singleElement_variousInputs(String inputStr, BigDecimal expected) {
        BigDecimal input = new BigDecimal(inputStr);
        BigDecimal result = MathUtilities.minimum(input);
        // When only one element is supplied the method must return the *same* instance.
        assertSame(input, result, "Returned instance must be the same as the supplied argument");
        // Additionally, the value must equal the expected one.
        assertEquals(expected, result);
    }

    @Test
    void minimum_emptyArray_throwsArrayIndexOutOfBoundsException() {
        // No arguments – the implementation accesses values[0] directly.
        // To avoid ambiguity with the BigInteger overload we pass an explicit empty BigDecimal array.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.minimum(new BigDecimal[0]), "Calling minimum() with no arguments should throw ArrayIndexOutOfBoundsException");
    }

    @Test
    void minimum_nullArrayReference_throwsNullPointerException() {
        // Explicitly passing a null array reference to the var‑args parameter.
        assertThrows(NullPointerException.class, () -> MathUtilities.minimum((BigDecimal[]) null), "Passing a null array reference should result in NullPointerException");
    }

    @Test
    void minimum_nullSingleElement_throwsIllegalArgumentException() {
        // Single null entry – the length‑check branch throws IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum((BigDecimal) null), "A single null BigDecimal entry must trigger IllegalArgumentException");
    }

    @Test
    void minimum_nullFirstElementMultiple_throwsNullPointerException() {
        // First element null with more than one argument leads to NPE when min() is invoked.
        assertThrows(NullPointerException.class, () -> MathUtilities.minimum(null, new BigDecimal("1.23")), "When the first element is null and there are more elements, a NullPointerException is expected");
    }

    @Test
    void minimum_nullLaterElement_throwsIllegalArgumentException() {
        // Null entry after the first element triggers the explicit IllegalArgumentException in the loop.
        assertThrows(IllegalArgumentException.class, () -> MathUtilities.minimum(new BigDecimal("1.23"), null, new BigDecimal("4.56")), "A null entry after the first element must cause IllegalArgumentException");
    }
}
