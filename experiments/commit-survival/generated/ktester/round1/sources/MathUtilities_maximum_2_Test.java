package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class MathUtilities_maximum_2_Test {

    private static Stream<Arguments> provideMultipleElementsNormalMax() {
        return Stream.of(Arguments.of(new BigDecimal[] { new BigDecimal("10.5"), new BigDecimal("-3.2"), new BigDecimal("7.8"), new BigDecimal("10.5"), new BigDecimal("0") }, new BigDecimal("10.5")), Arguments.of(new BigDecimal[] { new BigDecimal("-100.0"), new BigDecimal("-200.0"), new BigDecimal("-50.0") }, new BigDecimal("-50.0")));
    }

    @Test
    void maximumSingleNonNullReturnsSame() {
        BigDecimal value = new BigDecimal("123.456");
        BigDecimal result = MathUtilities.maximum(value);
        assertEquals(value, result, "Maximum of a single non‑null value should return that value");
    }

    @Test
    void maximumMultipleValuesReturnsGreatest() {
        BigDecimal a = new BigDecimal("10");
        BigDecimal b = new BigDecimal("20.5");
        BigDecimal c = new BigDecimal("15");
        BigDecimal result = MathUtilities.maximum(a, b, c);
        assertEquals(b, result, "Maximum should return the greatest BigDecimal");
    }

    @Test
    void maximumWithNullThrowsException() {
        BigDecimal a = new BigDecimal("1");
        BigDecimal b = null;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.maximum(a, b));
        assertTrue(ex.getMessage().contains("Cannot pass null"), "Exception message should indicate a null entry is not allowed");
    }

    @Test
    void maximumSingleNullThrowsException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.maximum((BigDecimal) null));
        assertTrue(ex.getMessage().contains("Cannot pass null"), "Exception message should indicate a null entry is not allowed");
    }

    @Test
    void maximumEmptyArrayThrowsArrayIndexOutOfBoundsException() {
        // The implementation accesses values[0] without checking length,
        // so an empty array results in an ArrayIndexOutOfBoundsException.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> MathUtilities.maximum(new BigDecimal[0]), "Calling maximum with no arguments should throw ArrayIndexOutOfBoundsException");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => values={0}, expected={1}")
    @MethodSource("provideMultipleElementsNormalMax")
    void maximumMultipleElementsNormalMax(BigDecimal[] values, BigDecimal expected) {
        BigDecimal result = MathUtilities.maximum(values);
        assertEquals(expected, result, "Maximum should return the greatest BigDecimal among the supplied values");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void maximumMultipleElementsNullAfterFirstThrowsException() {
        BigDecimal[] values = { new BigDecimal("5.0"), null, new BigDecimal("9.0") };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.maximum(values));
        assertTrue(ex.getMessage().contains("Cannot pass null"), "Exception message should indicate a null entry is not allowed");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void maximumMultipleElementsFirstNullThrowsNPE() {
        BigDecimal[] values = { null, new BigDecimal("1.0"), new BigDecimal("2.0") };
        assertThrows(NullPointerException.class, () -> MathUtilities.maximum(values), "A null first element with length > 1 leads to NullPointerException during max comparison");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void maximumTwoElementsMaxIsSecond() {
        BigDecimal[] values = { new BigDecimal("3.14"), new BigDecimal("9.99") };
        BigDecimal result = MathUtilities.maximum(values);
        assertEquals(new BigDecimal("9.99"), result, "When the larger value appears second, it should be returned");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void maximumTwoElementsMaxIsFirst() {
        BigDecimal[] values = { new BigDecimal("100.0"), new BigDecimal("-100.0") };
        BigDecimal result = MathUtilities.maximum(values);
        assertEquals(new BigDecimal("100.0"), result, "When the larger value appears first, it should be returned");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void maximumExtremeDoubleBounds() {
        BigDecimal[] values = { new BigDecimal("1.7976931348623157E308"), new BigDecimal("-1.7976931348623157E308"), BigDecimal.ZERO };
        BigDecimal result = MathUtilities.maximum(values);
        assertEquals(new BigDecimal("1.7976931348623157E308"), result, "The method must correctly identify Double.MAX_VALUE as the maximum");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void maximumDifferentScalesEqualValues() {
        BigDecimal[] values = { new BigDecimal("1.0"), new BigDecimal("1.00"), new BigDecimal("0.999") };
        // 1.0 and 1.00 are equal; BigDecimal.max returns the later argument when equal,
        // therefore the result should be "1.00".
        BigDecimal result = MathUtilities.maximum(values);
        assertEquals(new BigDecimal("1.00"), result, "When equal values with different scales are compared, the later argument should win");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void maximumAllZerosVaryingScale() {
        BigDecimal[] values = { new BigDecimal("0"), new BigDecimal("0.0"), new BigDecimal("0.00") };
        // All are equal; the last one should be returned.
        BigDecimal result = MathUtilities.maximum(values);
        assertEquals(new BigDecimal("0.00"), result, "When all values are zero, the last zero (with highest scale) should be returned");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void maximumMultipleNullEntriesAfterFirstThrowsException() {
        BigDecimal[] values = { new BigDecimal("5.0"), null, null, new BigDecimal("6.0") };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MathUtilities.maximum(values));
        assertTrue(ex.getMessage().contains("Cannot pass null"), "Any null entry after the first must cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void maximumScientificNotationHandling() {
        BigDecimal[] values = { new BigDecimal("1e3"), new BigDecimal("2.5e2"), new BigDecimal("9.99e2") };
        BigDecimal result = MathUtilities.maximum(values);
        assertEquals(new BigDecimal("1e3"), result, "The largest scientific‑notation value (1e3) should be returned");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void maximumVerySmallNumbers() {
        BigDecimal[] values = { new BigDecimal("0.0000000001"), new BigDecimal("0.0000000002"), new BigDecimal("0.00000000005") };
        BigDecimal result = MathUtilities.maximum(values);
        assertEquals(new BigDecimal("0.0000000002"), result, "The method should correctly identify the greatest among very small numbers");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void maximumLargeIntegerBeyondLongRange() {
        BigDecimal[] values = { new BigDecimal("-9999999999999999999999999999"), new BigDecimal("9999999999999999999999999999"), BigDecimal.ZERO };
        BigDecimal result = MathUtilities.maximum(values);
        assertEquals(new BigDecimal("9999999999999999999999999999"), result, "Values exceeding long range must still be compared correctly");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void maximumNullVarargsArrayThrowsNPE() {
        assertThrows(NullPointerException.class, () -> MathUtilities.maximum((BigDecimal[]) null), "Passing a null varargs array should cause NullPointerException");
    }
}
