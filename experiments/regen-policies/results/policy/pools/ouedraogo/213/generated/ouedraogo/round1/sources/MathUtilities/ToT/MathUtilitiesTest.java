package com.cedarsoftware.util;

import org.junit.Test;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MathUtilitiesTest {

    /* --------------------------------------------------------------------- */
    /*  Minimum / Maximum for primitive long                                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMinimumLong() {
        long result = MathUtilities.minimum(5L, -3L, 9L, Long.MAX_VALUE, Long.MIN_VALUE);
        assertEquals(Long.MIN_VALUE, result);
    }

    @Test
    public void testMaximumLong() {
        long result = MathUtilities.maximum(5L, -3L, 9L, Long.MAX_VALUE, Long.MIN_VALUE);
        assertEquals(Long.MAX_VALUE, result);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMinimumLongEmptyArray() {
        MathUtilities.minimum(new long[0]);
    }

    @Test
    public void testMaximumLongSingleElement() {
        long result = MathUtilities.maximum(42L);
        assertEquals(42L, result);
    }

    /* --------------------------------------------------------------------- */
    /*  Minimum / Maximum for primitive double                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMinimumDouble() {
        double result = MathUtilities.minimum(5.5, -3.2, 9.9, Double.MAX_VALUE, -Double.MAX_VALUE);
        assertEquals(-Double.MAX_VALUE, result, 0.0);
    }

    @Test
    public void testMaximumDouble() {
        double result = MathUtilities.maximum(5.5, -3.2, 9.9, Double.MAX_VALUE, -Double.MAX_VALUE);
        assertEquals(Double.MAX_VALUE, result, 0.0);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMaximumDoubleEmptyArray() {
        MathUtilities.maximum(new double[0]);
    }

    /* --------------------------------------------------------------------- */
    /*  Minimum / Maximum for BigInteger                                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMinimumBigInteger() {
        BigInteger a = new BigInteger("-12345678901234567890");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("12345678901234567890");
        BigInteger result = MathUtilities.minimum(a, b, c);
        assertEquals(a, result);
    }

    @Test
    public void testMaximumBigInteger() {
        BigInteger a = new BigInteger("-12345678901234567890");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("12345678901234567890");
        BigInteger result = MathUtilities.maximum(a, b, c);
        assertEquals(c, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumBigIntegerNullEntry() {
        MathUtilities.minimum(new BigInteger("1"), null, new BigInteger("2"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumBigIntegerNullEntry() {
        MathUtilities.maximum(null);
    }

    @Test
    public void testMinimumBigIntegerSingleElement() {
        BigInteger value = new BigInteger("42");
        BigInteger result = MathUtilities.minimum(value);
        assertEquals(value, result);
    }

    /* --------------------------------------------------------------------- */
    /*  Minimum / Maximum for BigDecimal                                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testMinimumBigDecimal() {
        BigDecimal a = new BigDecimal("-12345.6789");
        BigDecimal b = new BigDecimal("0.0");
        BigDecimal c = new BigDecimal("12345.6789");
        BigDecimal result = MathUtilities.minimum(a, b, c);
        assertEquals(a, result);
    }

    @Test
    public void testMaximumBigDecimal() {
        BigDecimal a = new BigDecimal("-12345.6789");
        BigDecimal b = new BigDecimal("0.0");
        BigDecimal c = new BigDecimal("12345.6789");
        BigDecimal result = MathUtilities.maximum(a, b, c);
        assertEquals(c, result);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumBigDecimalNullEntry() {
        MathUtilities.maximum(new BigDecimal("1.0"), null);
    }

    @Test
    public void testMinimumBigDecimalSingleElement() {
        BigDecimal value = new BigDecimal("3.1415");
        BigDecimal result = MathUtilities.minimum(value);
        assertEquals(value, result);
    }

    /* --------------------------------------------------------------------- */
    /*  parseToMinimalNumericType                                            */
    /* --------------------------------------------------------------------- */
    @Test
    public void testParseToMinimalNumericType_LongWithinRange() {
        Number n = MathUtilities.parseToMinimalNumericType("123456789");
        assertTrue(n instanceof Long);
        assertEquals(123456789L, n.longValue());
    }

    @Test
    public void testParseToMinimalNumericType_LongOutOfRange() {
        // Value exceeds Long.MAX_VALUE (19 digits with leading 9)
        String big = "9223372036854775808"; // Long.MAX_VALUE + 1
        Number n = MathUtilities.parseToMinimalNumericType(big);
        assertTrue(n instanceof BigInteger);
        assertEquals(new BigInteger(big), n);
    }

    @Test
    public void testParseToMinimalNumericType_BigInteger() {
        String big = "99999999999999999999999999999999999999";
        Number n = MathUtilities.parseToMinimalNumericType(big);
        assertTrue(n instanceof BigInteger);
        assertEquals(new BigInteger(big), n);
    }

    @Test
    public void testParseToMinimalNumericType_Double() {
        Number n = MathUtilities.parseToMinimalNumericType("1.23");
        assertTrue(n instanceof Double);
        assertEquals(1.23, n.doubleValue(), 0.0);
    }

    @Test
    public void testParseToMinimalNumericType_BigDecimal() {
        // More than 16 mantissa digits and exponent > 308 triggers BigDecimal
        String val = "1.234567890123456789e309";
        Number n = MathUtilities.parseToMinimalNumericType(val);
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal(val), n);
    }

    @Test
    public void testParseToMinimalNumericType_LeadingZerosAndSign() {
        Number n = MathUtilities.parseToMinimalNumericType("-0000123");
        assertTrue(n instanceof Long);
        assertEquals(-123L, n.longValue());
    }

    @Test
    public void testParseToMinimalNumericType_Zero() {
        Number n = MathUtilities.parseToMinimalNumericType("0000");
        assertTrue(n instanceof Long);
        assertEquals(0L, n.longValue());
    }

    @Test
    public void testParseToMinimalNumericType_ExponentWithinDoubleRange() {
        Number n = MathUtilities.parseToMinimalNumericType("1e5");
        assertTrue(n instanceof Double);
        assertEquals(1e5, n.doubleValue(), 0.0);
    }

    @Test(expected = NumberFormatException.class)
    public void testParseToMinimalNumericType_InvalidNumber() {
        MathUtilities.parseToMinimalNumericType("not-a-number");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseToMinimalNumericType_NullString() {
        MathUtilities.parseToMinimalNumericType(null);
    }

    /* --------------------------------------------------------------------- */
    /*  nextPermutation                                                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testNextPermutationTypical() {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<List<Integer>> permutations = new ArrayList<>();

        // Capture the first permutation (the initial order)
        permutations.add(new ArrayList<>(list));

        while (MathUtilities.nextPermutation(list)) {
            permutations.add(new ArrayList<>(list));
        }

        // Verify we have 6 permutations (3! = 6) and they are in the expected order
        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );

        assertEquals(expected, permutations);
        // After the last permutation, nextPermutation should return false
        assertFalse(MathUtilities.nextPermutation(list));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNextPermutationNullList() {
        MathUtilities.nextPermutation(null);
    }

    @Test
    public void testNextPermutationSingleElement() {
        List<String> list = new ArrayList<>(Arrays.asList("only"));
        // There is no next permutation for a single-element list
        assertFalse(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList("only"), list);
    }

    @Test
    public void testNextPermutationWithDuplicates() {
        // Although the algorithm works with duplicates, the number of unique permutations is less.
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 1, 2));
        List<List<Integer>> permutations = new ArrayList<>();
        permutations.add(new ArrayList<>(list));

        while (MathUtilities.nextPermutation(list)) {
            permutations.add(new ArrayList<>(list));
        }

        // Expected lexicographic order for [1,1,2]
        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 1, 2),
                Arrays.asList(1, 2, 1),
                Arrays.asList(2, 1, 1)
        );

        assertEquals(expected, permutations);
    }
}
