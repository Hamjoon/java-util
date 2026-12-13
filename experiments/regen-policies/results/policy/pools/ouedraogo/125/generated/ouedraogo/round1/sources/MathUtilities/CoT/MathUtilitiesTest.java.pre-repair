package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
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

    /* ----------------------------------------------------------------------
     *  Public method signatures extracted from MathUtilities
     * ----------------------------------------------------------------------
     *
     * public static long   minimum(long... values)
     * public static long   maximum(long... values)
     * public static double minimum(double... values)
     * public static double maximum(double... values)
     * public static BigInteger minimum(BigInteger... values)
     * public static BigInteger maximum(BigInteger... values)
     * public static BigDecimal minimum(BigDecimal... values)
     * public static BigDecimal maximum(BigDecimal... values)
     * public static Number parseToMinimalNumericType(String numStr)
     * public static <T extends Comparable<? super T>> boolean nextPermutation(List<T> list)
     *
     */

    /* ----------------------------------------------------------------------
     *  Basic functional tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testMinimumLong() {
        long result = MathUtilities.minimum(5L, 2L, 9L, -1L, 3L);
        assertEquals(-1L, result);
    }

    @Test
    public void testMaximumLong() {
        long result = MathUtilities.maximum(5L, 2L, 9L, -1L, 3L);
        assertEquals(9L, result);
    }

    @Test
    public void testMinimumLongSingleElement() {
        long result = MathUtilities.minimum(42L);
        assertEquals(42L, result);
    }

    @Test
    public void testMaximumLongSingleElement() {
        long result = MathUtilities.maximum(42L);
        assertEquals(42L, result);
    }

    @Test
    public void testMinimumDouble() {
        double result = MathUtilities.minimum(5.5, -2.2, 3.3);
        assertEquals(-2.2, result, 0.000001);
    }

    @Test
    public void testMaximumDouble() {
        double result = MathUtilities.maximum(5.5, -2.2, 3.3);
        assertEquals(5.5, result, 0.000001);
    }

    @Test
    public void testMinimumDoubleSingleElement() {
        double result = MathUtilities.minimum(7.7);
        assertEquals(7.7, result, 0.0);
    }

    @Test
    public void testMaximumDoubleSingleElement() {
        double result = MathUtilities.maximum(7.7);
        assertEquals(7.7, result, 0.0);
    }

    @Test
    public void testMinimumBigInteger() {
        BigInteger a = new BigInteger("-12345678901234567890");
        BigInteger b = new BigInteger("12345678901234567890");
        BigInteger c = new BigInteger("-9999999999999999999");
        BigInteger result = MathUtilities.minimum(a, b, c);
        assertEquals(a, result);
    }

    @Test
    public void testMaximumBigInteger() {
        BigInteger a = new BigInteger("-12345678901234567890");
        BigInteger b = new BigInteger("12345678901234567890");
        BigInteger c = new BigInteger("-9999999999999999999");
        BigInteger result = MathUtilities.maximum(a, b, c);
        assertEquals(b, result);
    }

    @Test
    public void testMinimumBigDecimal() {
        BigDecimal a = new BigDecimal("-0.0001");
        BigDecimal b = new BigDecimal("0.0002");
        BigDecimal c = new BigDecimal("-0.00005");
        BigDecimal result = MathUtilities.minimum(a, b, c);
        assertEquals(a, result);
    }

    @Test
    public void testMaximumBigDecimal() {
        BigDecimal a = new BigDecimal("-0.0001");
        BigDecimal b = new BigDecimal("0.0002");
        BigDecimal c = new BigDecimal("-0.00005");
        BigDecimal result = MathUtilities.maximum(a, b, c);
        assertEquals(b, result);
    }

    @Test
    public void testParseToMinimalNumericType_Long() {
        Number n = MathUtilities.parseToMinimalNumericType("123");
        assertTrue(n instanceof Long);
        assertEquals(123L, n);
    }

    @Test
    public void testParseToMinimalNumericType_LongNegative() {
        Number n = MathUtilities.parseToMinimalNumericType("-456");
        assertTrue(n instanceof Long);
        assertEquals(-456L, n);
    }

    @Test
    public void testParseToMinimalNumericType_BigInteger() {
        // Value larger than Long.MAX_VALUE
        String big = "9223372036854775808"; // Long.MAX_VALUE + 1
        Number n = MathUtilities.parseToMinimalNumericType(big);
        assertTrue(n instanceof BigInteger);
        assertEquals(new BigInteger(big), n);
    }

    @Test
    public void testParseToMinimalNumericType_Double() {
        Number n = MathUtilities.parseToMinimalNumericType("1.23");
        assertTrue(n instanceof Double);
        assertEquals(1.23, (Double) n, 0.000001);
    }

    @Test
    public void testParseToMinimalNumericType_BigDecimalDueToPrecision() {
        // 18 significant digits forces BigDecimal (mantissaSize >= 17)
        String val = "123456789012345678.9";
        Number n = MathUtilities.parseToMinimalNumericType(val);
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal(val), n);
    }

    @Test
    public void testParseToMinimalNumericType_BigDecimalDueToLargeExponent() {
        // Exponent larger than 308 forces BigDecimal
        Number n = MathUtilities.parseToMinimalNumericType("1e309");
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal("1e309"), n);
    }

    @Test
    public void testParseToMinimalNumericType_LeadingZeros() {
        Number n = MathUtilities.parseToMinimalNumericType("00000123");
        assertTrue(n instanceof Long);
        assertEquals(123L, n);
    }

    @Test
    public void testParseToMinimalNumericType_NullArgument() {
        try {
            MathUtilities.parseToMinimalNumericType(null);
            fail("Expected IllegalArgumentException for null argument");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testParseToMinimalNumericType_InvalidNumber() {
        try {
            MathUtilities.parseToMinimalNumericType("not-a-number");
            fail("Expected NumberFormatException for invalid number");
        } catch (NumberFormatException e) {
            // expected
        }
    }

    @Test
    public void testNextPermutationTypical() {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<List<Integer>> permutations = new ArrayList<>();
        // capture the initial permutation
        permutations.add(new ArrayList<>(list));

        while (MathUtilities.nextPermutation(list)) {
            permutations.add(new ArrayList<>(list));
        }

        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );

        assertEquals(expected, permutations);
        // after the last call, list should be the final permutation
        assertEquals(Arrays.asList(3, 2, 1), list);
    }

    @Test
    public void testNextPermutationSingleElement() {
        List<String> list = new ArrayList<>(Arrays.asList("only"));
        boolean hasNext = MathUtilities.nextPermutation(list);
        assertFalse(hasNext);
        assertEquals(Arrays.asList("only"), list);
    }

    @Test
    public void testNextPermutationEmptyList() {
        List<Integer> list = new ArrayList<>();
        boolean hasNext = MathUtilities.nextPermutation(list);
        assertFalse(hasNext);
        assertTrue(list.isEmpty());
    }

    @Test
    public void testNextPermutationNullList() {
        try {
            MathUtilities.nextPermutation(null);
            fail("Expected IllegalArgumentException for null list");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    /* ----------------------------------------------------------------------
     *  Edge case / exception tests for array‑based methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testMinimumLongEmptyArray() {
        try {
            MathUtilities.minimum(new long[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testMaximumLongEmptyArray() {
        try {
            MathUtilities.maximum(new long[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testMinimumDoubleEmptyArray() {
        try {
            MathUtilities.minimum(new double[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testMaximumDoubleEmptyArray() {
        try {
            MathUtilities.maximum(new double[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testMinimumBigIntegerNullEntry() {
        try {
            MathUtilities.minimum(new BigInteger[]{new BigInteger("10"), null, new BigInteger("5")});
            fail("Expected IllegalArgumentException for null BigInteger entry");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testMaximumBigIntegerNullEntry() {
        try {
            MathUtilities.maximum(new BigInteger[]{new BigInteger("10"), null, new BigInteger("5")});
            fail("Expected IllegalArgumentException for null BigInteger entry");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testMinimumBigDecimalNullEntry() {
        try {
            MathUtilities.minimum(new BigDecimal[]{new BigDecimal("1.0"), null});
            fail("Expected IllegalArgumentException for null BigDecimal entry");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testMaximumBigDecimalNullEntry() {
        try {
            MathUtilities.maximum(new BigDecimal[]{new BigDecimal("1.0"), null});
            fail("Expected IllegalArgumentException for null BigDecimal entry");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
