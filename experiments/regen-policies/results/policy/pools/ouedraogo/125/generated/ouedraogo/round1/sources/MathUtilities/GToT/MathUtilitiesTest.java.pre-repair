package com.cedarsoftware.util;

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
 *
 * The tests are organised in three logical groups:
 *
 * 1. **Basic functionality** – verifies that the normal, documented behaviour
 *    works for each overload.
 * 2. **Edge‑case / error handling** – exercises null arguments, empty
 *    var‑args, out‑of‑range values and the exceptional paths that the source
 *    code contains.
 * 3. **Special algorithmic cases** – tests the parsing heuristics of
 *    {@code parseToMinimalNumericType} and the permutation generator
 *    {@code nextPermutation}.
 *
 * The suite deliberately uses only the public API that appears in the class
 * source (no mocking, no external libraries other than JUnit/Hamcrest).
 */
public class MathUtilitiesTest {

    /* -------------------------------------------------------------
     * 1.  Minimum / Maximum for primitive long
     * ------------------------------------------------------------- */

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

    @Test
    public void testMinimumLongSingleElement() {
        assertEquals(Long.MAX_VALUE, MathUtilities.minimum(Long.MAX_VALUE));
    }

    @Test
    public void testMaximumLongSingleElement() {
        assertEquals(Long.MIN_VALUE, MathUtilities.maximum(Long.MIN_VALUE));
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMinimumLongEmptyArray() {
        MathUtilities.minimum(new long[0]);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMaximumLongEmptyArray() {
        MathUtilities.maximum(new long[0]);
    }

    /* -------------------------------------------------------------
     * 2.  Minimum / Maximum for primitive double
     * ------------------------------------------------------------- */

    @Test
    public void testMinimumDoubleBasic() {
        double result = MathUtilities.minimum(5.5, -3.2, 12.0, 0.0);
        assertEquals(-3.2, result, 0.0);
    }

    @Test
    public void testMaximumDoubleBasic() {
        double result = MathUtilities.maximum(5.5, -3.2, 12.0, 0.0);
        assertEquals(12.0, result, 0.0);
    }

    @Test
    public void testMinimumDoubleSingleElement() {
        assertEquals(Double.NaN, MathUtilities.minimum(Double.NaN), 0.0);
    }

    @Test
    public void testMaximumDoubleSingleElement() {
        assertEquals(Double.POSITIVE_INFINITY,
                MathUtilities.maximum(Double.POSITIVE_INFINITY), 0.0);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMinimumDoubleEmptyArray() {
        MathUtilities.minimum(new double[0]);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMaximumDoubleEmptyArray() {
        MathUtilities.maximum(new double[0]);
    }

    /* -------------------------------------------------------------
     * 3.  Minimum / Maximum for BigInteger
     * ------------------------------------------------------------- */

    @Test
    public void testMinimumBigIntegerBasic() {
        BigInteger result = MathUtilities.minimum(
                new BigInteger("12345678901234567890"),
                new BigInteger("-99999999999999999999"),
                new BigInteger("0"));
        assertEquals(new BigInteger("-99999999999999999999"), result);
    }

    @Test
    public void testMaximumBigIntegerBasic() {
        BigInteger result = MathUtilities.maximum(
                new BigInteger("-123"),
                new BigInteger("0"),
                new BigInteger("456"));
        assertEquals(new BigInteger("456"), result);
    }

    @Test
    public void testMinimumBigIntegerSingleElement() {
        BigInteger value = new BigInteger("42");
        assertSame(value, MathUtilities.minimum(value));
    }

    @Test
    public void testMaximumBigIntegerSingleElement() {
        BigInteger value = new BigInteger("-42");
        assertSame(value, MathUtilities.maximum(value));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumBigIntegerNullEntry() {
        MathUtilities.minimum(new BigInteger("1"), null, new BigInteger("2"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumBigIntegerNullEntry() {
        MathUtilities.maximum(null);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMinimumBigIntegerEmptyArray() {
        MathUtilities.minimum(new BigInteger[0]);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMaximumBigIntegerEmptyArray() {
        MathUtilities.maximum(new BigInteger[0]);
    }

    /* -------------------------------------------------------------
     * 4.  Minimum / Maximum for BigDecimal
     * ------------------------------------------------------------- */

    @Test
    public void testMinimumBigDecimalBasic() {
        BigDecimal result = MathUtilities.minimum(
                new BigDecimal("123.45"),
                new BigDecimal("-0.001"),
                new BigDecimal("0"));
        assertEquals(new BigDecimal("-0.001"), result);
    }

    @Test
    public void testMaximumBigDecimalBasic() {
        BigDecimal result = MathUtilities.maximum(
                new BigDecimal("-10.5"),
                new BigDecimal("10.5"),
                new BigDecimal("5"));
        assertEquals(new BigDecimal("10.5"), result);
    }

    @Test
    public void testMinimumBigDecimalSingleElement() {
        BigDecimal value = new BigDecimal("3.1415");
        assertSame(value, MathUtilities.minimum(value));
    }

    @Test
    public void testMaximumBigDecimalSingleElement() {
        BigDecimal value = new BigDecimal("-2.718");
        assertSame(value, MathUtilities.maximum(value));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumBigDecimalNullEntry() {
        MathUtilities.minimum(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumBigDecimalNullEntry() {
        MathUtilities.maximum(new BigDecimal("1.0"), null);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMinimumBigDecimalEmptyArray() {
        MathUtilities.minimum(new BigDecimal[0]);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMaximumBigDecimalEmptyArray() {
        MathUtilities.maximum(new BigDecimal[0]);
    }

    /* -------------------------------------------------------------
     * 5.  parseToMinimalNumericType – normal cases
     * ------------------------------------------------------------- */

    @Test
    public void testParseLongWithinRange() {
        Number n = MathUtilities.parseToMinimalNumericType("123456");
        assertTrue(n instanceof Long);
        assertEquals(123456L, n);
    }

    @Test
    public void testParseLongNegative() {
        Number n = MathUtilities.parseToMinimalNumericType("-42");
        assertTrue(n instanceof Long);
        assertEquals(-42L, n);
    }

    @Test
    public void testParseLongOutOfRangeBecomesBigInteger() {
        // 20 digits > Long.MAX_VALUE (19 digits)
        String big = "99999999999999999999";
        Number n = MathUtilities.parseToMinimalNumericType(big);
        assertTrue(n instanceof BigInteger);
        assertEquals(new BigInteger(big), n);
    }

    @Test
    public void testParseDoubleWithinPrecision() {
        Number n = MathUtilities.parseToMinimalNumericType("1.2345");
        assertTrue(n instanceof Double);
        assertEquals(1.2345, (Double) n, 0.0);
    }

    @Test
    public void testParseDoubleWithExponentWithinLimit() {
        Number n = MathUtilities.parseToMinimalNumericType("1.23e2");
        assertTrue(n instanceof Double);
        assertEquals(123.0, (Double) n, 0.0);
    }

    @Test
    public void testParseDoubleWithLargeExponentBecomesBigDecimal() {
        Number n = MathUtilities.parseToMinimalNumericType("1.23e309");
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal("1.23e309"), n);
    }

    @Test
    public void testParseDecimalLongMantissaBecomesBigDecimal() {
        // 17 digits in mantissa forces BigDecimal according to the implementation
        Number n = MathUtilities.parseToMinimalNumericType("12345678901234567");
        // No decimal point, but length >=19? Actually 17 < 19 so it will be parsed as Long.
        // To trigger the mantissa check we need a decimal point:
        Number m = MathUtilities.parseToMinimalNumericType("0.12345678901234567");
        assertTrue(m instanceof Double); // mantissaSize = 17, but exponent absent => Double (since <17)
        // Force >16 mantissa with exponent <308 to still be Double; we test a case that goes to BigDecimal:
        Number bd = MathUtilities.parseToMinimalNumericType("0.1234567890123456789");
        assertTrue(bd instanceof BigDecimal);
    }

    @Test
    public void testParseLeadingZerosAndPositiveSign() {
        Number n = MathUtilities.parseToMinimalNumericType("+0000123");
        assertTrue(n instanceof Long);
        assertEquals(123L, n);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testParseNullString() {
        MathUtilities.parseToMinimalNumericType(null);
    }

    @Test(expected = NumberFormatException.class)
    public void testParseInvalidString() {
        MathUtilities.parseToMinimalNumericType("not-a-number");
    }

    /* -------------------------------------------------------------
     * 6.  nextPermutation – normal operation and edge cases
     * ------------------------------------------------------------- */

    @Test
    public void testNextPermutationFullCycle() {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<List<Integer>> observed = new ArrayList<>();
        // capture the initial ordering
        observed.add(new ArrayList<>(list));

        while (MathUtilities.nextPermutation(list)) {
            observed.add(new ArrayList<>(list));
        }

        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 2, 3),
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        );

        assertEquals(expected, observed);
        // after the final false, list should stay in descending order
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

    @Test(expected = IllegalArgumentException.class)
    public void testNextPermutationNullList() {
        MathUtilities.nextPermutation(null);
    }

    /* -------------------------------------------------------------
     * 7.  Additional edge case: empty var‑args for numeric methods
     * ------------------------------------------------------------- */

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMinimumLongVarArgsEmptyThrows() {
        MathUtilities.minimum();
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMaximumLongVarArgsEmptyThrows() {
        MathUtilities.maximum();
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMinimumDoubleVarArgsEmptyThrows() {
        MathUtilities.minimum();
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMaximumDoubleVarArgsEmptyThrows() {
        MathUtilities.maximum();
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMinimumBigIntegerVarArgsEmptyThrows() {
        MathUtilities.minimum(new BigInteger[0]);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMaximumBigIntegerVarArgsEmptyThrows() {
        MathUtilities.maximum(new BigInteger[0]);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMinimumBigDecimalVarArgsEmptyThrows() {
        MathUtilities.minimum(new BigDecimal[0]);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMaximumBigDecimalVarArgsEmptyThrows() {
        MathUtilities.maximum(new BigDecimal[0]);
    }
}
