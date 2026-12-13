package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class MathUtilitiesTest {

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    /* -------------------------------------------------
     *  Tests for long minimum / maximum
     * ------------------------------------------------- */
    @Test
    public void testLongMinimumSimple() {
        long result = MathUtilities.minimum(5L, -3L, 12L, 0L);
        assertEquals(-3L, result);
    }

    @Test
    public void testLongMaximumSimple() {
        long result = MathUtilities.maximum(5L, -3L, 12L, 0L);
        assertEquals(12L, result);
    }

    @Test
    public void testLongMinimumSingleElement() {
        long result = MathUtilities.minimum(Long.MAX_VALUE);
        assertEquals(Long.MAX_VALUE, result);
    }

    @Test
    public void testLongMaximumSingleElement() {
        long result = MathUtilities.maximum(Long.MIN_VALUE);
        assertEquals(Long.MIN_VALUE, result);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testLongMinimumEmptyArray() {
        MathUtilities.minimum(new long[0]);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testLongMaximumEmptyArray() {
        MathUtilities.maximum(new long[0]);
    }

    /* -------------------------------------------------
     *  Tests for double minimum / maximum
     * ------------------------------------------------- */
    @Test
    public void testDoubleMinimumSimple() {
        double result = MathUtilities.minimum(2.5, -4.1, 3.14);
        assertEquals(-4.1, result, 0.0);
    }

    @Test
    public void testDoubleMaximumSimple() {
        double result = MathUtilities.maximum(2.5, -4.1, 3.14);
        assertEquals(3.14, result, 0.0);
    }

    @Test
    public void testDoubleMinimumWithNaN() {
        double result = MathUtilities.minimum(Double.NaN, 1.0);
        // Math.min(NaN, x) returns NaN, so the algorithm will propagate NaN
        assertTrue(Double.isNaN(result));
    }

    @Test
    public void testDoubleMaximumWithInfinity() {
        double result = MathUtilities.maximum(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
        assertEquals(Double.POSITIVE_INFINITY, result, 0.0);
    }

    /* -------------------------------------------------
     *  Tests for BigInteger minimum / maximum
     * ------------------------------------------------- */
    @Test
    public void testBigIntegerMinimumSimple() {
        BigInteger a = new BigInteger("-100");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("50");
        BigInteger result = MathUtilities.minimum(a, b, c);
        assertEquals(a, result);
    }

    @Test
    public void testBigIntegerMaximumSimple() {
        BigInteger a = new BigInteger("-100");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("50");
        BigInteger result = MathUtilities.maximum(a, b, c);
        assertEquals(c, result);
    }

    @Test
    public void testBigIntegerMinimumSingleElement() {
        BigInteger val = new BigInteger("12345678901234567890");
        BigInteger result = MathUtilities.minimum(val);
        assertEquals(val, result);
    }

    @Test
    public void testBigIntegerMaximumSingleElement() {
        BigInteger val = new BigInteger("-12345678901234567890");
        BigInteger result = MathUtilities.maximum(val);
        assertEquals(val, result);
    }

    @Test
    public void testBigIntegerMinimumNullEntryThrows() {
        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage("Cannot passed null BigInteger entry to minimum()");
        MathUtilities.minimum(new BigInteger("1"), null, new BigInteger("2"));
    }

    @Test
    public void testBigIntegerMaximumNullEntryThrows() {
        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage("Cannot passed null BigInteger entry to maximum()");
        MathUtilities.maximum(null);
    }

    /* -------------------------------------------------
     *  Tests for BigDecimal minimum / maximum
     * ------------------------------------------------- */
    @Test
    public void testBigDecimalMinimumSimple() {
        BigDecimal a = new BigDecimal("-1.5");
        BigDecimal b = new BigDecimal("0.0");
        BigDecimal c = new BigDecimal("2.3");
        BigDecimal result = MathUtilities.minimum(a, b, c);
        assertEquals(a, result);
    }

    @Test
    public void testBigDecimalMaximumSimple() {
        BigDecimal a = new BigDecimal("-1.5");
        BigDecimal b = new BigDecimal("0.0");
        BigDecimal c = new BigDecimal("2.3");
        BigDecimal result = MathUtilities.maximum(a, b, c);
        assertEquals(c, result);
    }

    @Test
    public void testBigDecimalMinimumSingleElement() {
        BigDecimal val = new BigDecimal("1234567890.123456789");
        BigDecimal result = MathUtilities.minimum(val);
        assertEquals(val, result);
    }

    @Test
    public void testBigDecimalMaximumSingleElement() {
        BigDecimal val = new BigDecimal("-1234567890.123456789");
        BigDecimal result = MathUtilities.maximum(val);
        assertEquals(val, result);
    }

    @Test
    public void testBigDecimalMinimumNullEntryThrows() {
        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage("Cannot passed null BigDecimal entry to minimum()");
        MathUtilities.minimum(null);
    }

    @Test
    public void testBigDecimalMaximumNullEntryThrows() {
        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage("Cannot pass null BigDecimal entry to maximum()");
        MathUtilities.maximum(new BigDecimal("1.0"), null);
    }

    /* -------------------------------------------------
     *  Tests for parseToMinimalNumericType
     * ------------------------------------------------- */
    @Test
    public void testParseLongWithinRange() {
        Number n = MathUtilities.parseToMinimalNumericType("12345");
        assertTrue(n instanceof Long);
        assertEquals(12345L, n);
    }

    @Test
    public void testParseLongWithLeadingZeros() {
        Number n = MathUtilities.parseToMinimalNumericType("0000123");
        assertTrue(n instanceof Long);
        assertEquals(123L, n);
    }

    @Test
    public void testParseNegativeLong() {
        Number n = MathUtilities.parseToMinimalNumericType("-9876");
        assertTrue(n instanceof Long);
        assertEquals(-9876L, n);
    }

    @Test
    public void testParseBigIntegerBeyondLong() {
        String big = "9223372036854775808"; // Long.MAX_VALUE + 1
        Number n = MathUtilities.parseToMinimalNumericType(big);
        assertTrue(n instanceof BigInteger);
        assertEquals(new BigInteger(big), n);
    }

    @Test
    public void testParseDoubleSimple() {
        Number n = MathUtilities.parseToMinimalNumericType("3.14159");
        assertTrue(n instanceof Double);
        assertEquals(3.14159, (Double) n, 0.0);
    }

    @Test
    public void testParseDoubleWithExponentWithinDoubleRange() {
        Number n = MathUtilities.parseToMinimalNumericType("1.23e2");
        assertTrue(n instanceof Double);
        assertEquals(123.0, (Double) n, 0.0);
    }

    @Test
    public void testParseBigDecimalWhenPrecisionExceedsDouble() {
        // 20 decimal places -> mantissaSize = 20 > 16, forces BigDecimal
        Number n = MathUtilities.parseToMinimalNumericType("0.12345678901234567890");
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal("0.12345678901234567890"), n);
    }

    @Test
    public void testParseBigDecimalWhenExponentTooLarge() {
        // exponent 400 > 307 -> should be BigDecimal
        Number n = MathUtilities.parseToMinimalNumericType("1e400");
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal("1e400"), n);
    }

    @Test
    public void testParseZeroAndNegativeZero() {
        Number n1 = MathUtilities.parseToMinimalNumericType("0");
        Number n2 = MathUtilities.parseToMinimalNumericType("-0");
        assertTrue(n1 instanceof Long);
        assertTrue(n2 instanceof Long);
        assertEquals(0L, n1);
        assertEquals(0L, n2);
    }

    @Test(expected = NumberFormatException.class)
    public void testParseInvalidNumberThrows() {
        MathUtilities.parseToMinimalNumericType("not-a-number");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseNullStringThrows() {
        MathUtilities.parseToMinimalNumericType(null);
    }

    /* -------------------------------------------------
     *  Tests for nextPermutation
     * ------------------------------------------------- */
    @Test
    public void testNextPermutationStandardSequence() {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<List<Integer>> permutations = new ArrayList<>();

        // Capture the initial permutation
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
    }

    @Test
    public void testNextPermutationSingleElement() {
        List<String> list = new ArrayList<>(Arrays.asList("only"));
        boolean hasNext = MathUtilities.nextPermutation(list);
        assertFalse(hasNext);
        assertEquals(Arrays.asList("only"), list);
    }

    @Test
    public void testNextPermutationAlreadyHighestReturnsFalse() {
        List<Integer> list = new ArrayList<>(Arrays.asList(3, 2, 1));
        boolean result = MathUtilities.nextPermutation(list);
        assertFalse(result);
        // List should remain unchanged
        assertEquals(Arrays.asList(3, 2, 1), list);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNextPermutationNullListThrows() {
        MathUtilities.nextPermutation(null);
    }

    @Test
    public void testNextPermutationWithDuplicates() {
        // Duplicates are allowed; algorithm works on the list order
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 1, 2));
        List<List<Integer>> perms = new ArrayList<>();
        perms.add(new ArrayList<>(list));
        while (MathUtilities.nextPermutation(list)) {
            perms.add(new ArrayList<>(list));
        }

        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 1, 2),
                Arrays.asList(1, 2, 1),
                Arrays.asList(2, 1, 1)
        );

        assertEquals(expected, perms);
    }
}
