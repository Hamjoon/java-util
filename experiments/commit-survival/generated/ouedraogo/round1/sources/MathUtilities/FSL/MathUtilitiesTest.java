package com.cedarsoftware.util;

import org.junit.Test;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class MathUtilitiesTest {

    /* -------------------------------------------------
     * Tests for minimum(long...) and maximum(long...)
     * ------------------------------------------------- */
    @Test
    public void testLongMinimumSingleElement() {
        assertEquals(42L, MathUtilities.minimum(42L));
    }

    @Test
    public void testLongMaximumSingleElement() {
        assertEquals(42L, MathUtilities.maximum(42L));
    }

    @Test
    public void testLongMinimumMultipleElements() {
        long result = MathUtilities.minimum(10L, -5L, 0L, Long.MAX_VALUE, Long.MIN_VALUE + 1);
        assertEquals(Long.MIN_VALUE + 1, result);
    }

    @Test
    public void testLongMaximumMultipleElements() {
        long result = MathUtilities.maximum(10L, -5L, 0L, Long.MAX_VALUE, Long.MIN_VALUE);
        assertEquals(Long.MAX_VALUE, result);
    }

    @Test
    public void testLongMinimumWithExtremeValues() {
        long result = MathUtilities.minimum(Long.MAX_VALUE, Long.MIN_VALUE, 0L);
        assertEquals(Long.MIN_VALUE, result);
    }

    @Test
    public void testLongMaximumWithExtremeValues() {
        long result = MathUtilities.maximum(Long.MAX_VALUE, Long.MIN_VALUE, 0L);
        assertEquals(Long.MAX_VALUE, result);
    }

    /* -------------------------------------------------
     * Tests for minimum(double...) and maximum(double...)
     * ------------------------------------------------- */
    @Test
    public void testDoubleMinimumSingleElement() {
        assertEquals(3.14, MathUtilities.minimum(3.14), 0.0);
    }

    @Test
    public void testDoubleMaximumSingleElement() {
        assertEquals(3.14, MathUtilities.maximum(3.14), 0.0);
    }

    @Test
    public void testDoubleMinimumMultipleElements() {
        double result = MathUtilities.minimum(2.5, -1.2, 0.0, Double.MAX_VALUE, -Double.MAX_VALUE);
        assertEquals(-Double.MAX_VALUE, result, 0.0);
    }

    @Test
    public void testDoubleMaximumMultipleElements() {
        double result = MathUtilities.maximum(2.5, -1.2, 0.0, Double.MAX_VALUE, -Double.MAX_VALUE);
        assertEquals(Double.MAX_VALUE, result, 0.0);
    }

    @Test
    public void testDoubleMinimumWithZeroAndNegativeZero() {
        double result = MathUtilities.minimum(0.0, -0.0);
        // -0.0 is considered equal to 0.0, the minimum will be 0.0 (or -0.0) – both are acceptable
        assertTrue(result == 0.0 || Double.doubleToRawLongBits(result) == Double.doubleToRawLongBits(-0.0));
    }

    /* -------------------------------------------------
     * Tests for minimum(BigInteger...) and maximum(BigInteger...)
     * ------------------------------------------------- */
    @Test
    public void testBigIntegerMinimumSingleElement() {
        BigInteger bi = new BigInteger("12345678901234567890");
        assertEquals(bi, MathUtilities.minimum(bi));
    }

    @Test
    public void testBigIntegerMaximumSingleElement() {
        BigInteger bi = new BigInteger("-98765432109876543210");
        assertEquals(bi, MathUtilities.maximum(bi));
    }

    @Test
    public void testBigIntegerMinimumMultipleElements() {
        BigInteger a = new BigInteger("-100");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("100");
        assertEquals(a, MathUtilities.minimum(a, b, c));
    }

    @Test
    public void testBigIntegerMaximumMultipleElements() {
        BigInteger a = new BigInteger("-100");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("100");
        assertEquals(c, MathUtilities.maximum(a, b, c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBigIntegerMinimumNullEntryThrows() {
        MathUtilities.minimum(BigInteger.ONE, null, BigInteger.TEN);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBigIntegerMaximumNullEntryThrows() {
        MathUtilities.maximum(null);
    }

    @Test
    public void testBigIntegerMinimumWithLongBoundaries() {
        assertEquals(BigInteger.valueOf(Long.MIN_VALUE),
                MathUtilities.minimum(MathUtilities.BIG_INT_LONG_MIN, BigInteger.ONE));
    }

    @Test
    public void testBigIntegerMaximumWithLongBoundaries() {
        assertEquals(BigInteger.valueOf(Long.MAX_VALUE),
                MathUtilities.maximum(MathUtilities.BIG_INT_LONG_MAX, BigInteger.ZERO));
    }

    /* -------------------------------------------------
     * Tests for minimum(BigDecimal...) and maximum(BigDecimal...)
     * ------------------------------------------------- */
    @Test
    public void testBigDecimalMinimumSingleElement() {
        BigDecimal bd = new BigDecimal("12345.6789");
        assertEquals(bd, MathUtilities.minimum(bd));
    }

    @Test
    public void testBigDecimalMaximumSingleElement() {
        BigDecimal bd = new BigDecimal("-98765.4321");
        assertEquals(bd, MathUtilities.maximum(bd));
    }

    @Test
    public void testBigDecimalMinimumMultipleElements() {
        BigDecimal a = new BigDecimal("-1.5");
        BigDecimal b = new BigDecimal("0");
        BigDecimal c = new BigDecimal("2.5");
        assertEquals(a, MathUtilities.minimum(a, b, c));
    }

    @Test
    public void testBigDecimalMaximumMultipleElements() {
        BigDecimal a = new BigDecimal("-1.5");
        BigDecimal b = new BigDecimal("0");
        BigDecimal c = new BigDecimal("2.5");
        assertEquals(c, MathUtilities.maximum(a, b, c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBigDecimalMinimumNullEntryThrows() {
        MathUtilities.minimum(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBigDecimalMaximumNullEntryThrows() {
        MathUtilities.maximum(new BigDecimal("1"), null);
    }

    @Test
    public void testBigDecimalMinimumWithDoubleBoundaries() {
        assertEquals(MathUtilities.BIG_DEC_DOUBLE_MIN,
                MathUtilities.minimum(MathUtilities.BIG_DEC_DOUBLE_MIN, new BigDecimal("0")));
    }

    @Test
    public void testBigDecimalMaximumWithDoubleBoundaries() {
        assertEquals(MathUtilities.BIG_DEC_DOUBLE_MAX,
                MathUtilities.maximum(MathUtilities.BIG_DEC_DOUBLE_MAX, new BigDecimal("-1")));
    }

    /* -------------------------------------------------
     * Tests for parseToMinimalNumericType
     * ------------------------------------------------- */
    @Test
    public void testParseIntegerWithinLongRange() {
        Number n = MathUtilities.parseToMinimalNumericType("12345");
        assertTrue(n instanceof Long);
        assertEquals(12345L, n);
    }

    @Test
    public void testParseIntegerWithLeadingZerosAndPlusSign() {
        Number n = MathUtilities.parseToMinimalNumericType("+0000123");
        assertTrue(n instanceof Long);
        assertEquals(123L, n);
    }

    @Test
    public void testParseNegativeInteger() {
        Number n = MathUtilities.parseToMinimalNumericType("-42");
        assertTrue(n instanceof Long);
        assertEquals(-42L, n);
    }

    @Test
    public void testParseZero() {
        Number n = MathUtilities.parseToMinimalNumericType("0");
        assertTrue(n instanceof Long);
        assertEquals(0L, n);
    }

    @Test
    public void testParseLongMaxValue() {
        Number n = MathUtilities.parseToMinimalNumericType(Long.toString(Long.MAX_VALUE));
        assertTrue(n instanceof Long);
        assertEquals(Long.MAX_VALUE, n);
    }

    @Test
    public void testParseLongMinValue() {
        Number n = MathUtilities.parseToMinimalNumericType(Long.toString(Long.MIN_VALUE));
        assertTrue(n instanceof Long);
        assertEquals(Long.MIN_VALUE, n);
    }

    @Test
    public void testParseBigIntegerAboveLongMax() {
        String big = new BigInteger(Long.MAX_VALUE).add(BigInteger.ONE).toString();
        Number n = MathUtilities.parseToMinimalNumericType(big);
        assertTrue(n instanceof BigInteger);
        assertEquals(new BigInteger(big), n);
    }

    @Test
    public void testParseBigIntegerBelowLongMin() {
        String big = new BigInteger(Long.MIN_VALUE).subtract(BigInteger.ONE).toString();
        Number n = MathUtilities.parseToMinimalNumericType(big);
        assertTrue(n instanceof BigInteger);
        assertEquals(new BigInteger(big), n);
    }

    @Test
    public void testParseSimpleDecimalWithinDouble() {
        Number n = MathUtilities.parseToMinimalNumericType("3.14159");
        assertTrue(n instanceof Double);
        assertEquals(3.14159, (Double) n, 0.0);
    }

    @Test
    public void testParseDecimalWithExponentWithinDouble() {
        Number n = MathUtilities.parseToMinimalNumericType("-1.23e2");
        assertTrue(n instanceof Double);
        assertEquals(-123.0, (Double) n, 0.0);
    }

    @Test
    public void testParseDecimalMantissaBelowThreshold() {
        // 16 digits mantissa => Double
        Number n = MathUtilities.parseToMinimalNumericType("1.234567890123456");
        assertTrue(n instanceof Double);
    }

    @Test
    public void testParseDecimalMantissaAtThreshold() {
        // 17 digits mantissa => BigDecimal
        Number n = MathUtilities.parseToMinimalNumericType("1.2345678901234567");
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal("1.2345678901234567"), n);
    }

    @Test
    public void testParseDecimalWithLargeExponentCausesBigDecimal() {
        Number n = MathUtilities.parseToMinimalNumericType("1e309");
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal("1e309"), n);
    }

    @Test
    public void testParseDecimalManyDigitsAfterPoint() {
        Number n = MathUtilities.parseToMinimalNumericType("0.1234567890123456789");
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal("0.1234567890123456789"), n);
    }

    @Test
    public void testParseNegativeZeroWithLeadingZeros() {
        Number n = MathUtilities.parseToMinimalNumericType("-0000");
        assertTrue(n instanceof Long);
        assertEquals(0L, n);
    }

    @Test
    public void testParsePositiveZeroWithLeadingZeros() {
        Number n = MathUtilities.parseToMinimalNumericType("+0000");
        assertTrue(n instanceof Long);
        assertEquals(0L, n);
    }

    /* -------------------------------------------------
     * Tests for nextPermutation
     * ------------------------------------------------- */
    @Test
    public void testNextPermutationTypicalSequence() {
        List<Integer> list = new ArrayList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // 1 2 3 -> 1 3 2
        assertTrue(MathUtilities.nextPermutation(list));
        assertThat(list, contains(1, 3, 2));

        // 1 3 2 -> 2 1 3
        assertTrue(MathUtilities.nextPermutation(list));
        assertThat(list, contains(2, 1, 3));

        // 2 1 3 -> 2 3 1
        assertTrue(MathUtilities.nextPermutation(list));
        assertThat(list, contains(2, 3, 1));

        // 2 3 1 -> 3 1 2
        assertTrue(MathUtilities.nextPermutation(list));
        assertThat(list, contains(3, 1, 2));

        // 3 1 2 -> 3 2 1
        assertTrue(MathUtilities.nextPermutation(list));
        assertThat(list, contains(3, 2, 1));

        // 3 2 1 -> no further permutation
        assertFalse(MathUtilities.nextPermutation(list));
        // list should remain unchanged
        assertThat(list, contains(3, 2, 1));
    }

    @Test
    public void testNextPermutationSingleElement() {
        List<String> list = new ArrayList<>();
        list.add("only");
        assertFalse(MathUtilities.nextPermutation(list));
        assertThat(list, contains("only"));
    }

    @Test
    public void testNextPermutationAlreadyHighest() {
        List<Integer> list = new ArrayList<>();
        list.add(3);
        list.add(2);
        list.add(1);
        assertFalse(MathUtilities.nextPermutation(list));
        assertThat(list, contains(3, 2, 1));
    }

    @Test
    public void testNextPermutationWithRepeatedElements() {
        // The algorithm works with Comparable; repeated values are allowed.
        List<Integer> list = new ArrayList<>();
        list.add(1);
        list.add(1);
        list.add(2);
        // First call should produce 1 2 1
        assertTrue(MathUtilities.nextPermutation(list));
        assertThat(list, contains(1, 2, 1));
        // Second call should produce 2 1 1
        assertTrue(MathUtilities.nextPermutation(list));
        assertThat(list, contains(2, 1, 1));
        // Third call should be false (no higher permutation)
        assertFalse(MathUtilities.nextPermutation(list));
        assertThat(list, contains(2, 1, 1));
    }
}
