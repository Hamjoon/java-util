package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link MathUtilities}.
 */
public class MathUtilitiesTest {

    /* -------------------------------------------------
     *  minimum / maximum for primitive long
     * ------------------------------------------------- */

    @Test
    public void testMinimumLongMultipleValues() {
        long result = MathUtilities.minimum(10L, -5L, 0L, Long.MAX_VALUE, Long.MIN_VALUE + 1);
        assertEquals(Long.MIN_VALUE + 1, result);
    }

    @Test
    public void testMaximumLongMultipleValues() {
        long result = MathUtilities.maximum(10L, -5L, 0L, Long.MAX_VALUE, Long.MIN_VALUE);
        assertEquals(Long.MAX_VALUE, result);
    }

    @Test
    public void testMinimumLongSingleElement() {
        assertEquals(42L, MathUtilities.minimum(42L));
    }

    @Test
    public void testMaximumLongSingleElement() {
        assertEquals(-7L, MathUtilities.maximum(-7L));
    }

    /* -------------------------------------------------
     *  minimum / maximum for primitive double
     * ------------------------------------------------- */

    @Test
    public void testMinimumDoubleMultipleValues() {
        double result = MathUtilities.minimum(3.5, -2.2, 0.0, Double.MAX_VALUE, -Double.MAX_VALUE);
        assertEquals(-Double.MAX_VALUE, result, 0.0);
    }

    @Test
    public void testMaximumDoubleMultipleValues() {
        double result = MathUtilities.maximum(3.5, -2.2, 0.0, Double.MAX_VALUE, -Double.MAX_VALUE);
        assertEquals(Double.MAX_VALUE, result, 0.0);
    }

    @Test
    public void testMinimumDoubleSingleElement() {
        assertEquals(1.2345, MathUtilities.minimum(1.2345), 0.0);
    }

    @Test
    public void testMaximumDoubleSingleElement() {
        assertEquals(-9.876, MathUtilities.maximum(-9.876), 0.0);
    }

    /* -------------------------------------------------
     *  minimum / maximum for BigInteger
     * ------------------------------------------------- */

    @Test
    public void testMinimumBigInteger() {
        BigInteger a = new BigInteger("-12345678901234567890");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("98765432109876543210");
        BigInteger result = MathUtilities.minimum(a, b, c);
        assertEquals(a, result);
    }

    @Test
    public void testMaximumBigInteger() {
        BigInteger a = new BigInteger("-12345678901234567890");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("98765432109876543210");
        BigInteger result = MathUtilities.maximum(a, b, c);
        assertEquals(c, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumBigIntegerNullEntryThrows() {
        MathUtilities.minimum(BigInteger.ONE, null, BigInteger.TEN);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumBigIntegerSingleNullThrows() {
        MathUtilities.maximum((BigInteger) null);
    }

    /* -------------------------------------------------
     *  minimum / maximum for BigDecimal
     * ------------------------------------------------- */

    @Test
    public void testMinimumBigDecimal() {
        BigDecimal a = new BigDecimal("-1.0000000000000000001");
        BigDecimal b = new BigDecimal("0.0");
        BigDecimal c = new BigDecimal("123456789.123456789");
        BigDecimal result = MathUtilities.minimum(a, b, c);
        assertEquals(a, result);
    }

    @Test
    public void testMaximumBigDecimal() {
        BigDecimal a = new BigDecimal("-1.0000000000000000001");
        BigDecimal b = new BigDecimal("0.0");
        BigDecimal c = new BigDecimal("123456789.123456789");
        BigDecimal result = MathUtilities.maximum(a, b, c);
        assertEquals(c, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumBigDecimalNullEntryThrows() {
        MathUtilities.maximum(new BigDecimal("1.0"), null);
    }

    /* -------------------------------------------------
     *  parseToMinimalNumericType
     * ------------------------------------------------- */

    @Test
    public void testParseToMinimalNumericType_LongWithinRange() {
        Number n = MathUtilities.parseToMinimalNumericType("12345");
        assertTrue(n instanceof Long);
        assertEquals(12345L, n);
    }

    @Test
    public void testParseToMinimalNumericType_LongNegativeWithLeadingZeros() {
        Number n = MathUtilities.parseToMinimalNumericType("-0000123");
        assertTrue(n instanceof Long);
        assertEquals(-123L, n);
    }

    @Test
    public void testParseToMinimalNumericType_BigIntegerBeyondLong() {
        // Long.MAX_VALUE = 9_223_372_036_854_775_807
        String big = "9223372036854775808"; // one more than Long.MAX_VALUE
        Number n = MathUtilities.parseToMinimalNumericType(big);
        assertTrue(n instanceof BigInteger);
        assertEquals(new BigInteger(big), n);
    }

    @Test
    public void testParseToMinimalNumericType_DoubleWithinPrecision() {
        Number n = MathUtilities.parseToMinimalNumericType("1.23");
        assertTrue(n instanceof Double);
        assertEquals(1.23, (Double) n, 0.0);
    }

    @Test
    public void testParseToMinimalNumericType_DoubleScientificWithinRange() {
        Number n = MathUtilities.parseToMinimalNumericType("1e5");
        assertTrue(n instanceof Double);
        assertEquals(1e5, (Double) n, 0.0);
    }

    @Test
    public void testParseToMinimalNumericType_BigDecimalDueToMantissaLength() {
        // 17 digits after decimal point forces BigDecimal
        Number n = MathUtilities.parseToMinimalNumericType("0.12345678901234567");
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal("0.12345678901234567"), n);
    }

    @Test
    public void testParseToMinimalNumericType_BigDecimalDueToLargeExponent() {
        Number n = MathUtilities.parseToMinimalNumericType("1e309");
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal("1e309"), n);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseToMinimalNumericType_NullInputThrows() {
        MathUtilities.parseToMinimalNumericType(null);
    }

    @Test(expected = NumberFormatException.class)
    public void testParseToMinimalNumericType_InvalidNumberThrows() {
        MathUtilities.parseToMinimalNumericType("not-a-number");
    }

    @Test
    public void testParseToMinimalNumericType_ZeroAndLeadingZeros() {
        Number n = MathUtilities.parseToMinimalNumericType("0000");
        assertTrue(n instanceof Long);
        assertEquals(0L, n);
    }

    @Test
    public void testParseToMinimalNumericType_PositiveSignPreserved() {
        Number n = MathUtilities.parseToMinimalNumericType("+42");
        assertTrue(n instanceof Long);
        assertEquals(42L, n);
    }

    /* -------------------------------------------------
     *  nextPermutation
     * ------------------------------------------------- */

    @Test
    public void testNextPermutationAllPermutations() {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<List<Integer>> seen = new ArrayList<>();
        // capture the initial state
        seen.add(new ArrayList<>(list));
        while (MathUtilities.nextPermutation(list)) {
            seen.add(new ArrayList<>(list));
        }

        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );

        assertEquals(expected, seen);
    }

    @Test
    public void testNextPermutationReturnsFalseWhenExhausted() {
        List<Integer> list = new ArrayList<>(Arrays.asList(3, 2, 1)); // last permutation
        boolean hasNext = MathUtilities.nextPermutation(list);
        assertFalse(hasNext);
        // list should stay unchanged
        assertEquals(Arrays.asList(3, 2, 1), list);
    }

    @Test
    public void testNextPermutationSingleElementList() {
        List<String> list = new ArrayList<>(Arrays.asList("only"));
        assertFalse(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList("only"), list);
    }

    @Test
    public void testNextPermutationEmptyList() {
        List<Integer> list = new ArrayList<>();
        assertFalse(MathUtilities.nextPermutation(list));
        assertTrue(list.isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNextPermutationNullListThrows() {
        MathUtilities.nextPermutation(null);
    }
}
