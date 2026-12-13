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
import java.util.Collections;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link MathUtilities}.
 *
 * Covers:
 * <ul>
 *   <li>minimum / maximum for long, double, {@link BigInteger}, {@link BigDecimal}</li>
 *   <li>parseToMinimalNumericType – normal, boundary and error cases</li>
 *   <li>nextPermutation – typical usage, empty / single‑element lists and final‑state behaviour</li>
 * </ul>
 */
public class MathUtilitiesTest {

    /* -------------------------------------------------
     *  minimum / maximum for primitive long
     * ------------------------------------------------- */

    @Test
    public void testLongMinimumTypical() {
        long result = MathUtilities.minimum(5L, -3L, 9L, 0L);
        assertEquals(-3L, result);
    }

    @Test
    public void testLongMaximumTypical() {
        long result = MathUtilities.maximum(5L, -3L, 9L, 0L);
        assertEquals(9L, result);
    }

    @Test
    public void testLongMinMaxSingleElement() {
        assertEquals(42L, MathUtilities.minimum(42L));
        assertEquals(42L, MathUtilities.maximum(42L));
    }

    @Test
    public void testLongMinMaxWithLongMinAndMaxValues() {
        long min = MathUtilities.minimum(Long.MIN_VALUE, 0L, Long.MAX_VALUE);
        long max = MathUtilities.maximum(Long.MIN_VALUE, 0L, Long.MAX_VALUE);
        assertEquals(Long.MIN_VALUE, min);
        assertEquals(Long.MAX_VALUE, max);
    }

    /* -------------------------------------------------
     *  minimum / maximum for primitive double
     * ------------------------------------------------- */

    @Test
    public void testDoubleMinimumTypical() {
        double result = MathUtilities.minimum(5.5, -3.2, 9.0, 0.0);
        assertEquals(-3.2, result, 0.0);
    }

    @Test
    public void testDoubleMaximumTypical() {
        double result = MathUtilities.maximum(5.5, -3.2, 9.0, 0.0);
        assertEquals(9.0, result, 0.0);
    }

    @Test
    public void testDoubleMinMaxSingleElement() {
        assertEquals(1.23, MathUtilities.minimum(1.23), 0.0);
        assertEquals(1.23, MathUtilities.maximum(1.23), 0.0);
    }

    @Test
    public void testDoubleMinMaxWithInfinityAndNaN() {
        double max = MathUtilities.maximum(Double.NEGATIVE_INFINITY, Double.NaN, Double.POSITIVE_INFINITY);
        // Math.max with NaN returns NaN, but our loop uses Math.max which behaves the same.
        // The first element (NEGATIVE_INFINITY) will be replaced by NaN, then by POSITIVE_INFINITY.
        assertTrue(Double.isNaN(max));
    }

    /* -------------------------------------------------
     *  minimum / maximum for BigInteger
     * ------------------------------------------------- */

    @Test
    public void testBigIntegerMinimumTypical() {
        BigInteger a = new BigInteger("12345678901234567890");
        BigInteger b = new BigInteger("-98765432109876543210");
        BigInteger c = new BigInteger("0");
        assertEquals(b, MathUtilities.minimum(a, b, c));
    }

    @Test
    public void testBigIntegerMaximumTypical() {
        BigInteger a = new BigInteger("12345678901234567890");
        BigInteger b = new BigInteger("-98765432109876543210");
        BigInteger c = new BigInteger("0");
        assertEquals(a, MathUtilities.maximum(a, b, c));
    }

    @Test
    public void testBigIntegerSingleElement() {
        BigInteger val = new BigInteger("42");
        assertEquals(val, MathUtilities.minimum(val));
        assertEquals(val, MathUtilities.maximum(val));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBigIntegerMinimumNullElement() {
        MathUtilities.minimum(new BigInteger("1"), null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBigIntegerMaximumNullElement() {
        MathUtilities.maximum(null);
    }

    /* -------------------------------------------------
     *  minimum / maximum for BigDecimal
     * ------------------------------------------------- */

    @Test
    public void testBigDecimalMinimumTypical() {
        BigDecimal a = new BigDecimal("12345.6789");
        BigDecimal b = new BigDecimal("-98765.4321");
        BigDecimal c = new BigDecimal("0.0");
        assertEquals(b, MathUtilities.minimum(a, b, c));
    }

    @Test
    public void testBigDecimalMaximumTypical() {
        BigDecimal a = new BigDecimal("12345.6789");
        BigDecimal b = new BigDecimal("-98765.4321");
        BigDecimal c = new BigDecimal("0.0");
        assertEquals(a, MathUtilities.maximum(a, b, c));
    }

    @Test
    public void testBigDecimalSingleElement() {
        BigDecimal val = new BigDecimal("3.14159");
        assertEquals(val, MathUtilities.minimum(val));
        assertEquals(val, MathUtilities.maximum(val));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBigDecimalMinimumNullElement() {
        MathUtilities.minimum(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBigDecimalMaximumNullElement() {
        MathUtilities.maximum(new BigDecimal("1.0"), null);
    }

    /* -------------------------------------------------
     *  parseToMinimalNumericType
     * ------------------------------------------------- */

    @Test
    public void testParseLongWithinRange() {
        Number n = MathUtilities.parseToMinimalNumericType("12345");
        assertTrue(n instanceof Long);
        assertEquals(12345L, n);
    }

    @Test
    public void testParseLongWithLeadingZerosAndPlusSign() {
        Number n = MathUtilities.parseToMinimalNumericType("+0000123");
        assertTrue(n instanceof Long);
        assertEquals(123L, n);
    }

    @Test
    public void testParseLongNegativeZero() {
        Number n = MathUtilities.parseToMinimalNumericType("-0");
        assertTrue(n instanceof Long);
        assertEquals(0L, n);
    }

    @Test
    public void testParseBigIntegerBeyondLong() {
        String big = "9223372036854775808"; // Long.MAX_VALUE + 1
        Number n = MathUtilities.parseToMinimalNumericType(big);
        assertTrue(n instanceof BigInteger);
        assertEquals(new BigInteger(big), n);
    }

    @Test
    public void testParseBigIntegerNegativeBeyondLong() {
        String bigNeg = "-9223372036854775809"; // Long.MIN_VALUE - 1
        Number n = MathUtilities.parseToMinimalNumericType(bigNeg);
        assertTrue(n instanceof BigInteger);
        assertEquals(new BigInteger(bigNeg), n);
    }

    @Test
    public void testParseDoubleSimple() {
        Number n = MathUtilities.parseToMinimalNumericType("1.23");
        assertTrue(n instanceof Double);
        assertEquals(1.23, n);
    }

    @Test
    public void testParseDoubleWithSmallExponent() {
        Number n = MathUtilities.parseToMinimalNumericType("1e307");
        assertTrue(n instanceof Double);
        assertEquals(1e307, ((Double) n).doubleValue(), 0.0);
    }

    @Test
    public void testParseBigDecimalDueToLargeExponent() {
        Number n = MathUtilities.parseToMinimalNumericType("1e308");
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal("1e308"), n);
    }

    @Test
    public void testParseBigDecimalDueToLongMantissa() {
        Number n = MathUtilities.parseToMinimalNumericType("123456789012345678.9");
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal("123456789012345678.9"), n);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseNullString() {
        MathUtilities.parseToMinimalNumericType(null);
    }

    @Test(expected = NumberFormatException.class)
    public void testParseInvalidString() {
        MathUtilities.parseToMinimalNumericType("not-a-number");
    }

    /* -------------------------------------------------
     *  nextPermutation
     * ------------------------------------------------- */

    @Test
    public void testNextPermutationTypicalSequence() {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<List<Integer>> permutations = new ArrayList<>();

        // First permutation is the original list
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

        assertThat(permutations, is(expected));
        // After the final permutation the method should have returned false
        assertFalse(MathUtilities.nextPermutation(list));
        // List remains in the last permutation state
        assertEquals(Arrays.asList(3, 2, 1), list);
    }

    @Test
    public void testNextPermutationEmptyList() {
        List<Integer> empty = Collections.emptyList();
        assertFalse(MathUtilities.nextPermutation(empty));
    }

    @Test
    public void testNextPermutationSingleElement() {
        List<String> single = new ArrayList<>(Collections.singletonList("only"));
        assertFalse(MathUtilities.nextPermutation(single));
        assertEquals(Collections.singletonList("only"), single);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNextPermutationNullList() {
        MathUtilities.nextPermutation(null);
    }

    // Helper to verify that the algorithm works with non‑Integer Comparable types
    @Test
    public void testNextPermutationWithStrings() {
        List<String> list = new ArrayList<>(Arrays.asList("a", "b", "c"));
        List<List<String>> perms = new ArrayList<>();
        perms.add(new ArrayList<>(list));
        while (MathUtilities.nextPermutation(list)) {
            perms.add(new ArrayList<>(list));
        }
        List<List<String>> expected = Arrays.asList(
                Arrays.asList("a", "b", "c"),
                Arrays.asList("a", "c", "b"),
                Arrays.asList("b", "a", "c"),
                Arrays.asList("b", "c", "a"),
                Arrays.asList("c", "a", "b"),
                Arrays.asList("c", "b", "a")
        );
        assertThat(perms, is(expected));
    }
}
