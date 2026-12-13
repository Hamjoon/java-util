package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class MathUtilitiesTest {

    /* -------------------------------------------------
     *  Tests for primitive long minimum / maximum
     * ------------------------------------------------- */

    @Test
    public void testMinimumLongMultipleValues() {
        long result = MathUtilities.minimum(10L, -5L, 0L, 7L);
        assertEquals(-5L, result);
    }

    @Test
    public void testMaximumLongMultipleValues() {
        long result = MathUtilities.maximum(10L, -5L, 0L, 7L);
        assertEquals(10L, result);
    }

    @Test
    public void testMinimumLongSingleValue() {
        long result = MathUtilities.minimum(Long.MAX_VALUE);
        assertEquals(Long.MAX_VALUE, result);
    }

    @Test
    public void testMaximumLongSingleValue() {
        long result = MathUtilities.maximum(Long.MIN_VALUE);
        assertEquals(Long.MIN_VALUE, result);
    }

    /* -------------------------------------------------
     *  Tests for primitive double minimum / maximum
     * ------------------------------------------------- */

    @Test
    public void testMinimumDoubleMultipleValues() {
        double result = MathUtilities.minimum(3.14, -2.71, 0.0, 1.618);
        assertEquals(-2.71, result, 0.000001);
    }

    @Test
    public void testMaximumDoubleMultipleValues() {
        double result = MathUtilities.maximum(3.14, -2.71, 0.0, 1.618);
        assertEquals(3.14, result, 0.000001);
    }

    @Test
    public void testMinimumDoubleSingleValue() {
        double result = MathUtilities.minimum(Double.NEGATIVE_INFINITY);
        assertEquals(Double.NEGATIVE_INFINITY, result, 0);
    }

    @Test
    public void testMaximumDoubleSingleValue() {
        double result = MathUtilities.maximum(Double.POSITIVE_INFINITY);
        assertEquals(Double.POSITIVE_INFINITY, result, 0);
    }

    /* -------------------------------------------------
     *  Tests for BigInteger minimum / maximum
     * ------------------------------------------------- */

    @Test
    public void testMinimumBigIntegerMultipleValues() {
        BigInteger a = new BigInteger("-12345678901234567890");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("12345678901234567890");
        BigInteger result = MathUtilities.minimum(a, b, c);
        assertEquals(a, result);
    }

    @Test
    public void testMaximumBigIntegerMultipleValues() {
        BigInteger a = new BigInteger("-12345678901234567890");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("12345678901234567890");
        BigInteger result = MathUtilities.maximum(a, b, c);
        assertEquals(c, result);
    }

    @Test
    public void testMinimumBigIntegerSingleValue() {
        BigInteger val = new BigInteger("42");
        assertEquals(val, MathUtilities.minimum(val));
    }

    @Test
    public void testMaximumBigIntegerSingleValue() {
        BigInteger val = new BigInteger("-42");
        assertEquals(val, MathUtilities.maximum(val));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumBigIntegerNullEntryThrows() {
        MathUtilities.minimum(new BigInteger("1"), null, new BigInteger("2"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumBigIntegerNullEntryThrows() {
        MathUtilities.maximum(null);
    }

    /* -------------------------------------------------
     *  Tests for BigDecimal minimum / maximum
     * ------------------------------------------------- */

    @Test
    public void testMinimumBigDecimalMultipleValues() {
        BigDecimal a = new BigDecimal("-1.5");
        BigDecimal b = new BigDecimal("0.0");
        BigDecimal c = new BigDecimal("2.5");
        BigDecimal result = MathUtilities.minimum(a, b, c);
        assertEquals(a, result);
    }

    @Test
    public void testMaximumBigDecimalMultipleValues() {
        BigDecimal a = new BigDecimal("-1.5");
        BigDecimal b = new BigDecimal("0.0");
        BigDecimal c = new BigDecimal("2.5");
        BigDecimal result = MathUtilities.maximum(a, b, c);
        assertEquals(c, result);
    }

    @Test
    public void testMinimumBigDecimalSingleValue() {
        BigDecimal val = new BigDecimal("123.456");
        assertEquals(val, MathUtilities.minimum(val));
    }

    @Test
    public void testMaximumBigDecimalSingleValue() {
        BigDecimal val = new BigDecimal("-123.456");
        assertEquals(val, MathUtilities.maximum(val));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumBigDecimalNullEntryThrows() {
        MathUtilities.minimum((BigDecimal) null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumBigDecimalNullEntryThrows() {
        MathUtilities.maximum(new BigDecimal("1.0"), null);
    }

    /* -------------------------------------------------
     *  Tests for parseToMinimalNumericType
     * ------------------------------------------------- */

    @Test
    public void testParseToMinimalNumericTypeLong() {
        Number n = MathUtilities.parseToMinimalNumericType("12345");
        assertThat(n, instanceOf(Long.class));
        assertEquals(12345L, n.longValue());
    }

    @Test
    public void testParseToMinimalNumericTypeLongWithLeadingZerosAndSign() {
        Number n = MathUtilities.parseToMinimalNumericType("-00000123");
        assertThat(n, instanceOf(Long.class));
        assertEquals(-123L, n.longValue());
    }

    @Test
    public void testParseToMinimalNumericTypeBigIntegerWhenOutOfLongRange() {
        String big = "9999999999999999999999999999"; // well beyond Long.MAX_VALUE
        Number n = MathUtilities.parseToMinimalNumericType(big);
        assertThat(n, instanceOf(BigInteger.class));
        assertEquals(new BigInteger(big), n);
    }

    @Test
    public void testParseToMinimalNumericTypeDoubleSimpleDecimal() {
        Number n = MathUtilities.parseToMinimalNumericType("3.14159");
        assertThat(n, instanceOf(Double.class));
        assertEquals(3.14159, n.doubleValue(), 0.000001);
    }

    @Test
    public void testParseToMinimalNumericTypeDoubleWithExponentWithinRange() {
        Number n = MathUtilities.parseToMinimalNumericType("1.23e5");
        assertThat(n, instanceOf(Double.class));
        assertEquals(123000.0, n.doubleValue(), 0.1);
    }

    @Test
    public void testParseToMinimalNumericTypeBigDecimalWhenMantissaTooLarge() {
        // 18 digits mantissa forces BigDecimal according to the implementation
        Number n = MathUtilities.parseToMinimalNumericType("123456789012345678.0");
        assertThat(n, instanceOf(BigDecimal.class));
        assertEquals(new BigDecimal("123456789012345678.0"), n);
    }

    @Test
    public void testParseToMinimalNumericTypeBigDecimalWhenExponentTooLarge() {
        Number n = MathUtilities.parseToMinimalNumericType("1e309");
        assertThat(n, instanceOf(BigDecimal.class));
        assertEquals(new BigDecimal("1e309"), n);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseToMinimalNumericTypeNullThrows() {
        MathUtilities.parseToMinimalNumericType(null);
    }

    @Test(expected = NumberFormatException.class)
    public void testParseToMinimalNumericTypeInvalidStringThrows() {
        MathUtilities.parseToMinimalNumericType("not-a-number");
    }

    /* -------------------------------------------------
     *  Tests for nextPermutation
     * ------------------------------------------------- */

    @Test
    public void testNextPermutationTypicalSequence() {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );

        List<List<Integer>> actual = new ArrayList<>();
        // first permutation is the initial state
        actual.add(new ArrayList<>(list));
        while (MathUtilities.nextPermutation(list)) {
            actual.add(new ArrayList<>(list));
        }

        assertEquals(expected, actual);
    }

    @Test
    public void testNextPermutationReturnsFalseWhenNoMorePermutations() {
        List<Integer> list = new ArrayList<>(Arrays.asList(3, 2, 1)); // last permutation
        boolean hasNext = MathUtilities.nextPermutation(list);
        assertFalse(hasNext);
        // list should remain unchanged
        assertEquals(Arrays.asList(3, 2, 1), list);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testNextPermutationNullListThrows() {
        MathUtilities.nextPermutation(null);
    }

    @Test
    public void testNextPermutationSingleElementList() {
        List<String> list = new ArrayList<>(Collections.singletonList("only"));
        // No next permutation should exist
        assertFalse(MathUtilities.nextPermutation(list));
        assertEquals(Collections.singletonList("only"), list);
    }

    @Test
    public void testNextPermutationEmptyList() {
        List<Integer> list = new ArrayList<>();
        // By definition there is no next permutation
        assertFalse(MathUtilities.nextPermutation(list));
        assertTrue(list.isEmpty());
    }
}
