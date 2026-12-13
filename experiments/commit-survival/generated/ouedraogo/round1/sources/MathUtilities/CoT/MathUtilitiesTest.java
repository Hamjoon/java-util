package com.cedarsoftware.util;

import org.junit.Test;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class MathUtilitiesTest {

    /** --------------------------------------------------------------------
     *  List of public methods extracted from MathUtilities
     *  --------------------------------------------------------------------
     *  public static long   minimum(long... values)
     *  public static long   maximum(long... values)
     *  public static double minimum(double... values)
     *  public static double maximum(double... values)
     *  public static java.math.BigInteger minimum(java.math.BigInteger... values)
     *  public static java.math.BigInteger maximum(java.math.BigInteger... values)
     *  public static java.math.BigDecimal minimum(java.math.BigDecimal... values)
     *  public static java.math.BigDecimal maximum(java.math.BigDecimal... values)
     *  public static java.lang.Number        parseToMinimalNumericType(java.lang.String numStr)
     *  static <T extends Comparable<? super T>> boolean nextPermutation(java.util.List<T> list)
     *  --------------------------------------------------------------------
     */

    /* --------------------------------------------------------------
     *  Basic tests for the primitive long overloads
     * -------------------------------------------------------------- */
    @Test
    public void testMinimumLongBasic() {
        long result = MathUtilities.minimum(5L, -3L, 12L, 0L);
        assertEquals(-3L, result);
    }

    @Test
    public void testMaximumLongBasic() {
        long result = MathUtilities.maximum(5L, -3L, 12L, 0L);
        assertEquals(12L, result);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMinimumLongEmptyArray() {
        MathUtilities.minimum();   // should throw because values[0] is accessed
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMaximumLongEmptyArray() {
        MathUtilities.maximum();   // same reason
    }

    @Test
    public void testMinimumLongSingleElement() {
        assertEquals(42L, MathUtilities.minimum(42L));
    }

    @Test
    public void testMaximumLongSingleElement() {
        assertEquals(42L, MathUtilities.maximum(42L));
    }

    /* --------------------------------------------------------------
     *  Basic tests for the primitive double overloads
     * -------------------------------------------------------------- */
    @Test
    public void testMinimumDoubleBasic() {
        double result = MathUtilities.minimum(5.5, -3.2, 12.0, 0.0);
        assertEquals(-3.2, result, 0.000001);
    }

    @Test
    public void testMaximumDoubleBasic() {
        double result = MathUtilities.maximum(5.5, -3.2, 12.0, 0.0);
        assertEquals(12.0, result, 0.000001);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMinimumDoubleEmptyArray() {
        MathUtilities.minimum();
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMaximumDoubleEmptyArray() {
        MathUtilities.maximum();
    }

    @Test
    public void testMinimumDoubleSingleElement() {
        assertEquals(3.1415, MathUtilities.minimum(3.1415), 0.0);
    }

    @Test
    public void testMaximumDoubleSingleElement() {
        assertEquals(3.1415, MathUtilities.maximum(3.1415), 0.0);
    }

    /* --------------------------------------------------------------
     *  Tests for BigInteger overloads, including null‑handling
     * -------------------------------------------------------------- */
    @Test
    public void testMinimumBigIntegerBasic() {
        BigInteger a = new BigInteger("-100");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("999999999999999999");
        assertEquals(a, MathUtilities.minimum(a, b, c));
    }

    @Test
    public void testMaximumBigIntegerBasic() {
        BigInteger a = new BigInteger("-100");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("999999999999999999");
        assertEquals(c, MathUtilities.maximum(a, b, c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumBigIntegerNullEntry() {
        MathUtilities.minimum(BigInteger.ONE, null, BigInteger.TEN);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumBigIntegerNullEntry() {
        MathUtilities.maximum(BigInteger.ONE, null, BigInteger.TEN);
    }

    @Test
    public void testMinimumBigIntegerSingleElement() {
        BigInteger val = new BigInteger("123456789");
        assertEquals(val, MathUtilities.minimum(val));
    }

    @Test
    public void testMaximumBigIntegerSingleElement() {
        BigInteger val = new BigInteger("123456789");
        assertEquals(val, MathUtilities.maximum(val));
    }

    /* --------------------------------------------------------------
     *  Tests for BigDecimal overloads, including null‑handling
     * -------------------------------------------------------------- */
    @Test
    public void testMinimumBigDecimalBasic() {
        BigDecimal a = new BigDecimal("-0.001");
        BigDecimal b = new BigDecimal("0");
        BigDecimal c = new BigDecimal("12345.6789");
        assertEquals(a, MathUtilities.minimum(a, b, c));
    }

    @Test
    public void testMaximumBigDecimalBasic() {
        BigDecimal a = new BigDecimal("-0.001");
        BigDecimal b = new BigDecimal("0");
        BigDecimal c = new BigDecimal("12345.6789");
        assertEquals(c, MathUtilities.maximum(a, b, c));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumBigDecimalNullEntry() {
        MathUtilities.minimum(BigDecimal.ONE, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumBigDecimalNullEntry() {
        MathUtilities.maximum(BigDecimal.ONE, null);
    }

    @Test
    public void testMinimumBigDecimalSingleElement() {
        BigDecimal val = new BigDecimal("3.14");
        assertEquals(val, MathUtilities.minimum(val));
    }

    @Test
    public void testMaximumBigDecimalSingleElement() {
        BigDecimal val = new BigDecimal("3.14");
        assertEquals(val, MathUtilities.maximum(val));
    }

    /* --------------------------------------------------------------
     *  Tests for parseToMinimalNumericType – normal, edge and exception cases
     * -------------------------------------------------------------- */
    @Test
    public void testParseToMinimalLongWithinRange() {
        Number n = MathUtilities.parseToMinimalNumericType("123456");
        assertTrue(n instanceof Long);
        assertEquals(123456L, n);
    }

    @Test
    public void testParseToMinimalLongNegative() {
        Number n = MathUtilities.parseToMinimalNumericType("-42");
        assertTrue(n instanceof Long);
        assertEquals(-42L, n);
    }

    @Test
    public void testParseToMinimalLongMaxValue() {
        Number n = MathUtilities.parseToMinimalNumericType(Long.toString(Long.MAX_VALUE));
        assertTrue(n instanceof Long);
        assertEquals(Long.MAX_VALUE, n);
    }

    @Test
    public void testParseToMinimalBigIntegerAboveLongRange() {
        String above = new BigInteger(Long.MAX_VALUE).add(BigInteger.ONE).toString();
        Number n = MathUtilities.parseToMinimalNumericType(above);
        assertTrue(n instanceof BigInteger);
        assertEquals(new BigInteger(above), n);
    }

    @Test
    public void testParseToMinimalDoubleWithinRange() {
        Number n = MathUtilities.parseToMinimalNumericType("3.1415926535");
        assertTrue(n instanceof Double);
        assertEquals(3.1415926535, n.doubleValue(), 0.0000000001);
    }

    @Test
    public void testParseToMinimalDoubleWithExponent() {
        Number n = MathUtilities.parseToMinimalNumericType("1.23e5");
        assertTrue(n instanceof Double);
        assertEquals(123000.0, n.doubleValue(), 0.0);
    }

    @Test
    public void testParseToMinimalBigDecimalWhenPrecisionExceedsDouble() {
        // 20 significant digits – beyond double's safe mantissa
        String bigDec = "0.12345678901234567890";
        Number n = MathUtilities.parseToMinimalNumericType(bigDec);
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal(bigDec), n);
    }

    @Test
    public void testParseToMinimalBigDecimalWhenExponentTooLargeForDouble() {
        String bigExp = "1e309"; // Double.MAX_VALUE exponent is 308
        Number n = MathUtilities.parseToMinimalNumericType(bigExp);
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal(bigExp), n);
    }

    @Test
    public void testParseToMinimalHandlesLeadingZerosAndPlusSign() {
        Number n1 = MathUtilities.parseToMinimalNumericType("000123");
        Number n2 = MathUtilities.parseToMinimalNumericType("+00123");
        Number n3 = MathUtilities.parseToMinimalNumericType("-000123");
        assertTrue(n1 instanceof Long);
        assertTrue(n2 instanceof Long);
        assertTrue(n3 instanceof Long);
        assertEquals(123L, n1);
        assertEquals(123L, n2);
        assertEquals(-123L, n3);
    }

    @Test(expected = NumberFormatException.class)
    public void testParseToMinimalInvalidString() {
        MathUtilities.parseToMinimalNumericType("not-a-number");
    }

    /* --------------------------------------------------------------
     *  Tests for nextPermutation – normal flow and termination case
     * -------------------------------------------------------------- */
    @Test
    public void testNextPermutationTypical() {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        boolean hasNext = MathUtilities.nextPermutation(list);
        assertTrue(hasNext);
        assertThat(list, contains(1, 3, 2));

        // second call
        hasNext = MathUtilities.nextPermutation(list);
        assertTrue(hasNext);
        assertThat(list, contains(2, 1, 3));

        // third call
        hasNext = MathUtilities.nextPermutation(list);
        assertTrue(hasNext);
        assertThat(list, contains(2, 3, 1));

        // fourth call
        hasNext = MathUtilities.nextPermutation(list);
        assertTrue(hasNext);
        assertThat(list, contains(3, 1, 2));

        // fifth call – last permutation
        hasNext = MathUtilities.nextPermutation(list);
        assertTrue(hasNext);
        assertThat(list, contains(3, 2, 1));

        // sixth call – should return false and leave list unchanged
        hasNext = MathUtilities.nextPermutation(list);
        assertFalse(hasNext);
        assertThat(list, contains(3, 2, 1));
    }

    @Test
    public void testNextPermutationAlreadyHighest() {
        List<Integer> list = new ArrayList<>(Arrays.asList(3, 2, 1));
        boolean hasNext = MathUtilities.nextPermutation(list);
        assertFalse(hasNext);
        // list must stay the same
        assertThat(list, contains(3, 2, 1));
    }

    @Test
    public void testNextPermutationSingleElement() {
        List<String> list = new ArrayList<>(Arrays.asList("only"));
        boolean hasNext = MathUtilities.nextPermutation(list);
        // With size 1 the algorithm will set k = -1 immediately and return false
        assertFalse(hasNext);
        assertThat(list, contains("only"));
    }

    @Test
    public void testNextPermutationTwoElements() {
        List<Character> list = new ArrayList<>(Arrays.asList('a', 'b'));
        assertTrue(MathUtilities.nextPermutation(list));
        assertThat(list, contains('b', 'a'));
        assertFalse(MathUtilities.nextPermutation(list));
        assertThat(list, contains('b', 'a'));
    }
}
