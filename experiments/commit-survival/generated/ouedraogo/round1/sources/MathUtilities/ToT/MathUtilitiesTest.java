package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link MathUtilities}.
 *
 * The tests are grouped by the method they exercise and cover:
 * <ul>
 *   <li>normal use (multiple values, mixed signs, extreme values)</li>
 *   <li>edge cases (single‑element arrays, zero, leading zeros, sign handling)</li>
 *   <li>error scenarios (null entries for {@code BigInteger}/{@code BigDecimal})</li>
 *   <li>behaviour of {@code parseToMinimalNumericType}</li>
 *   <li>correctness of {@code nextPermutation}</li>
 * </ul>
 */
public class MathUtilitiesTest
{
    /* -------------------------------------------------
     *  minimum / maximum for primitive long
     * ------------------------------------------------- */
    @Test
    public void testLongMinimumAndMaximumMultipleValues()
    {
        long[] values = { 10L, -5L, 0L, Long.MAX_VALUE, Long.MIN_VALUE, 42L };
        assertEquals(Long.MIN_VALUE, MathUtilities.minimum(values));
        assertEquals(Long.MAX_VALUE, MathUtilities.maximum(values));
    }

    @Test
    public void testLongMinimumAndMaximumSingleElement()
    {
        long[] single = { 123456789L };
        assertEquals(123456789L, MathUtilities.minimum(single));
        assertEquals(123456789L, MathUtilities.maximum(single));
    }

    /* -------------------------------------------------
     *  minimum / maximum for primitive double
     * ------------------------------------------------- */
    @Test
    public void testDoubleMinimumAndMaximumMultipleValues()
    {
        double[] values = { 3.14, -2.71, 0.0, Double.MAX_VALUE, -Double.MAX_VALUE, 1.0 };
        assertEquals(-Double.MAX_VALUE, MathUtilities.minimum(values), 0.0);
        assertEquals(Double.MAX_VALUE, MathUtilities.maximum(values), 0.0);
    }

    @Test
    public void testDoubleMinimumAndMaximumSingleElement()
    {
        double[] single = { -0.000001 };
        assertEquals(-0.000001, MathUtilities.minimum(single), 0.0);
        assertEquals(-0.000001, MathUtilities.maximum(single), 0.0);
    }

    /* -------------------------------------------------
     *  minimum / maximum for BigInteger
     * ------------------------------------------------- */
    @Test
    public void testBigIntegerMinimumAndMaximumMultipleValues()
    {
        BigInteger b1 = new BigInteger("-999999999999999999999999");
        BigInteger b2 = BigInteger.ZERO;
        BigInteger b3 = new BigInteger("123456789012345678901234567890");
        BigInteger b4 = BigInteger.valueOf(Long.MAX_VALUE);
        BigInteger[] values = { b1, b2, b3, b4 };
        assertEquals(b1, MathUtilities.minimum(values));
        assertEquals(b3, MathUtilities.maximum(values));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBigIntegerMinimumNullEntryThrows()
    {
        BigInteger[] values = { BigInteger.ONE, null, BigInteger.TEN };
        MathUtilities.minimum(values);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBigIntegerMaximumNullEntryThrows()
    {
        BigInteger[] values = { null };
        MathUtilities.maximum(values);
    }

    /* -------------------------------------------------
     *  minimum / maximum for BigDecimal
     * ------------------------------------------------- */
    @Test
    public void testBigDecimalMinimumAndMaximumMultipleValues()
    {
        BigDecimal d1 = new BigDecimal("-1.00000000000000000001");
        BigDecimal d2 = new BigDecimal("0");
        BigDecimal d3 = new BigDecimal("12345678901234567890.123456789");
        BigDecimal d4 = new BigDecimal("1E-30");
        BigDecimal[] values = { d1, d2, d3, d4 };
        assertEquals(d1, MathUtilities.minimum(values));
        assertEquals(d3, MathUtilities.maximum(values));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBigDecimalMinimumSingleNullThrows()
    {
        MathUtilities.minimum(new BigDecimal[]{ null });
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBigDecimalMaximumSingleNullThrows()
    {
        MathUtilities.maximum(new BigDecimal[]{ null });
    }

    /* -------------------------------------------------
     *  parseToMinimalNumericType
     * ------------------------------------------------- */
    @Test
    public void testParseToMinimalNumericTypeLong()
    {
        assertThat(MathUtilities.parseToMinimalNumericType("0"), is(instanceOf(Long.class)));
        assertEquals(0L, MathUtilities.parseToMinimalNumericType("0"));
        assertEquals(42L, MathUtilities.parseToMinimalNumericType("42"));
        assertEquals(-42L, MathUtilities.parseToMinimalNumericType("-42"));
        // leading zeros are stripped
        assertEquals(123L, MathUtilities.parseToMinimalNumericType("000123"));
    }

    @Test
    public void testParseToMinimalNumericTypeBigInteger()
    {
        // Just above Long.MAX_VALUE
        String justAbove = "9223372036854775808"; // Long.MAX_VALUE + 1
        Number n = MathUtilities.parseToMinimalNumericType(justAbove);
        assertTrue(n instanceof BigInteger);
        assertEquals(new BigInteger(justAbove), n);
        // Negative value below Long.MIN_VALUE
        String below = "-9223372036854775809";
        n = MathUtilities.parseToMinimalNumericType(below);
        assertTrue(n instanceof BigInteger);
        assertEquals(new BigInteger(below), n);
    }

    @Test
    public void testParseToMinimalNumericTypeDouble()
    {
        // mantissa < 17 and exponent within double range → Double
        Number n = MathUtilities.parseToMinimalNumericType("1.23e10");
        assertTrue(n instanceof Double);
        assertEquals(1.23e10, n);
        // Small decimal without exponent
        n = MathUtilities.parseToMinimalNumericType("0.000001");
        assertTrue(n instanceof Double);
        assertEquals(0.000001, n);
    }

    @Test
    public void testParseToMinimalNumericTypeBigDecimal()
    {
        // mantissa >= 17 → BigDecimal
        String bigMantissa = "1234567890123456789.0";
        Number n = MathUtilities.parseToMinimalNumericType(bigMantissa);
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal(bigMantissa), n);
        // Exponent too large for double
        String hugeExp = "1e309";
        n = MathUtilities.parseToMinimalNumericType(hugeExp);
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal(hugeExp), n);
    }

    @Test
    public void testParseToMinimalNumericTypeSignAndLeadingZeros()
    {
        Number n = MathUtilities.parseToMinimalNumericType("-0000123");
        assertTrue(n instanceof Long);
        assertEquals(-123L, n);
        n = MathUtilities.parseToMinimalNumericType("+0000");
        assertTrue(n instanceof Long);
        assertEquals(0L, n);
    }

    /* -------------------------------------------------
     *  nextPermutation
     * ------------------------------------------------- */
    @Test
    public void testNextPermutationBasicSequence()
    {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        // 1st call → 1 3 2
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(1, 3, 2), list);
        // 2nd call → 2 1 3
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(2, 1, 3), list);
        // 3rd call → 2 3 1
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(2, 3, 1), list);
        // 4th call → 3 1 2
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(3, 1, 2), list);
        // 5th call → 3 2 1
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(3, 2, 1), list);
        // 6th call → no more permutations
        assertFalse(MathUtilities.nextPermutation(list));
        // List stays in descending order after final false
        assertEquals(Arrays.asList(3, 2, 1), list);
    }

    @Test
    public void testNextPermutationSingleElement()
    {
        List<String> single = new ArrayList<>(Arrays.asList("only"));
        // With one element there is no next permutation
        assertFalse(MathUtilities.nextPermutation(single));
        assertEquals(Arrays.asList("only"), single);
    }

    @Test
    public void testNextPermutationWithDuplicates()
    {
        // The algorithm works with Comparable objects; duplicates are allowed.
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 1, 2));
        // First permutation should be 1 2 1
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(1, 2, 1), list);
        // Next permutation should be 2 1 1
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(2, 1, 1), list);
        // No further permutations
        assertFalse(MathUtilities.nextPermutation(list));
    }
}
