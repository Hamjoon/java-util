package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Test suite for {@link MathUtilities}.
 */
public class MathUtilitiesTest {

    /* --------------------------------------------------------------
     *  Tests for minimum(long...) and maximum(long...)
     * -------------------------------------------------------------- */
    @Test
    public void testMinimumLongBasic() {
        assertEquals(1L, MathUtilities.minimum(5L, 3L, 1L, 9L));
    }

    @Test
    public void testMaximumLongBasic() {
        assertEquals(9L, MathUtilities.maximum(5L, 3L, 1L, 9L));
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMinimumLongEmptyArray() {
        MathUtilities.minimum();
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMaximumLongEmptyArray() {
        MathUtilities.maximum();
    }

    @Test(expected = NullPointerException.class)
    public void testMinimumLongNullArray() {
        MathUtilities.minimum((long[]) null);
    }

    @Test(expected = NullPointerException.class)
    public void testMaximumLongNullArray() {
        MathUtilities.maximum((long[]) null);
    }

    /* --------------------------------------------------------------
     *  Tests for minimum(double...) and maximum(double...)
     * -------------------------------------------------------------- */
    @Test
    public void testMinimumDoubleBasic() {
        assertEquals(-2.5, MathUtilities.minimum(3.1, -2.5, 0.0), 0.0);
    }

    @Test
    public void testMaximumDoubleBasic() {
        assertEquals(5.5, MathUtilities.maximum(3.1, 5.5, -2.5), 0.0);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMinimumDoubleEmptyArray() {
        MathUtilities.minimum();
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMaximumDoubleEmptyArray() {
        MathUtilities.maximum();
    }

    @Test(expected = NullPointerException.class)
    public void testMinimumDoubleNullArray() {
        MathUtilities.minimum((double[]) null);
    }

    @Test(expected = NullPointerException.class)
    public void testMaximumDoubleNullArray() {
        MathUtilities.maximum((double[]) null);
    }

    /* --------------------------------------------------------------
     *  Tests for minimum(BigInteger...) and maximum(BigInteger...)
     * -------------------------------------------------------------- */
    @Test
    public void testMinimumBigIntegerBasic() {
        BigInteger a = new BigInteger("12345678901234567890");
        BigInteger b = new BigInteger("-98765432109876543210");
        BigInteger c = new BigInteger("0");
        assertEquals(b, MathUtilities.minimum(a, b, c));
    }

    @Test
    public void testMaximumBigIntegerBasic() {
        BigInteger a = new BigInteger("12345678901234567890");
        BigInteger b = new BigInteger("-98765432109876543210");
        BigInteger c = new BigInteger("0");
        assertEquals(a, MathUtilities.maximum(a, b, c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumBigIntegerSingleNull() {
        MathUtilities.minimum((BigInteger) null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumBigIntegerSingleNull() {
        MathUtilities.maximum((BigInteger) null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumBigIntegerNullEntryInArray() {
        MathUtilities.minimum(BigInteger.ONE, null, BigInteger.TEN);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumBigIntegerNullEntryInArray() {
        MathUtilities.maximum(BigInteger.ONE, null, BigInteger.TEN);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMinimumBigIntegerEmptyArray() {
        MathUtilities.minimum();
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMaximumBigIntegerEmptyArray() {
        MathUtilities.maximum();
    }

    /* --------------------------------------------------------------
     *  Tests for minimum(BigDecimal…) and maximum(BigDecimal...)
     * -------------------------------------------------------------- */
    @Test
    public void testMinimumBigDecimalBasic() {
        BigDecimal a = new BigDecimal("1.2345");
        BigDecimal b = new BigDecimal("-9.8765");
        BigDecimal c = new BigDecimal("0");
        assertEquals(b, MathUtilities.minimum(a, b, c));
    }

    @Test
    public void testMaximumBigDecimalBasic() {
        BigDecimal a = new BigDecimal("1.2345");
        BigDecimal b = new BigDecimal("-9.8765");
        BigDecimal c = new BigDecimal("0");
        assertEquals(a, MathUtilities.maximum(a, b, c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumBigDecimalSingleNull() {
        MathUtilities.minimum((BigDecimal) null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumBigDecimalSingleNull() {
        MathUtilities.maximum((BigDecimal) null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumBigDecimalNullEntryInArray() {
        MathUtilities.minimum(BigDecimal.ONE, null, BigDecimal.TEN);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumBigDecimalNullEntryInArray() {
        MathUtilities.maximum(BigDecimal.ONE, null, BigDecimal.TEN);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMinimumBigDecimalEmptyArray() {
        MathUtilities.minimum();
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMaximumBigDecimalEmptyArray() {
        MathUtilities.maximum();
    }

    /* --------------------------------------------------------------
     *  Tests for parseToMinimalNumericType(String)
     * -------------------------------------------------------------- */
    @Test
    public void testParseLongInsideRange() {
        Number n = MathUtilities.parseToMinimalNumericType("1234567890");
        assertTrue(n instanceof Long);
        assertEquals(1234567890L, n);
    }

    @Test
    public void testParseLongBoundaryMax() {
        Number n = MathUtilities.parseToMinimalNumericType(Long.toString(Long.MAX_VALUE));
        assertTrue(n instanceof Long);
        assertEquals(Long.MAX_VALUE, n);
    }

    @Test
    public void testParseLongBoundaryMin() {
        Number n = MathUtilities.parseToMinimalNumericType(Long.toString(Long.MIN_VALUE));
        assertTrue(n instanceof Long);
        assertEquals(Long.MIN_VALUE, n);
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
    public void testParseDoubleWithExponentSmall() {
        Number n = MathUtilities.parseToMinimalNumericType("1.23e2");
        assertTrue(n instanceof Double);
        assertEquals(123.0, (Double) n, 0.0);
    }

    @Test
    public void testParseBigDecimalLargeExponent() {
        Number n = MathUtilities.parseToMinimalNumericType("1e309"); // exceeds double range
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal("1e309"), n);
    }

    @Test
    public void testParseBigDecimalManyDigits() {
        String many = "0." + "1234567890123456789"; // 19 digits after decimal
        Number n = MathUtilities.parseToMinimalNumericType(many);
        assertTrue(n instanceof BigDecimal);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseNullString() {
        MathUtilities.parseToMinimalNumericType(null);
    }

    @Test(expected = NumberFormatException.class)
    public void testParseInvalidString() {
        MathUtilities.parseToMinimalNumericType("not_a_number");
    }

    @Test
    public void testParseLeadingZerosAndSign() {
        Number n = MathUtilities.parseToMinimalNumericType("-0000123");
        assertTrue(n instanceof Long);
        assertEquals(-123L, n);
    }

    /* --------------------------------------------------------------
     *  Tests for nextPermutation(List<T>)
     * -------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testNextPermutationNullList() {
        MathUtilities.nextPermutation(null);
    }

    @Test
    public void testNextPermutationEmptyList() {
        List<Integer> list = new ArrayList<>();
        assertFalse(MathUtilities.nextPermutation(list));
        assertTrue(list.isEmpty());
    }

    @Test
    public void testNextPermutationSingleElement() {
        List<String> list = new ArrayList<>(Collections.singletonList("only"));
        assertFalse(MathUtilities.nextPermutation(list));
        assertEquals(Collections.singletonList("only"), list);
    }

    @Test
    public void testNextPermutationTypical() {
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
        actual.add(new ArrayList<>(list)); // first permutation (original)
        while (MathUtilities.nextPermutation(list)) {
            actual.add(new ArrayList<>(list));
        }

        assertEquals(expected, actual);
    }

    @Test
    public void testNextPermutationAlreadyLast() {
        List<Integer> list = new ArrayList<>(Arrays.asList(3, 2, 1));
        assertFalse(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(3, 2, 1), list);
    }
}
