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
 *
 * The tests are organised in three logical groups:
 *
 * 1. **Basic functionality** – verifies the normal behaviour of each public method.
 * 2. **Edge‑case / error handling** – exercises empty inputs, null values,
 *    extreme numeric limits and special floating‑point values.
 * 3. **Special algorithmic behaviour** – focuses on {@code parseToMinimalNumericType}
 *    selection logic and the {@code nextPermutation} algorithm.
 *
 * All tests use only the classes, constructors and methods that are present in the
 * supplied source code (or in the standard JDK) – no external mocking frameworks
 * are required.
 */
public class MathUtilitiesTest {

    /* -------------------------------------------------------------
     * 1.  BASIC FUNCTIONALITY TESTS
     * ------------------------------------------------------------- */

    // ----- long minimum / maximum -------------------------------------------------
    @Test
    public void testLongMinimumBasic() {
        assertEquals(1L, MathUtilities.minimum(5L, 3L, 1L, 9L));
    }

    @Test
    public void testLongMaximumBasic() {
        assertEquals(9L, MathUtilities.maximum(5L, 3L, 1L, 9L));
    }

    // ----- double minimum / maximum ------------------------------------------------
    @Test
    public void testDoubleMinimumBasic() {
        assertEquals(1.5, MathUtilities.minimum(5.2, 3.3, 1.5, 9.9), 0.0);
    }

    @Test
    public void testDoubleMaximumBasic() {
        assertEquals(9.9, MathUtilities.maximum(5.2, 3.3, 1.5, 9.9), 0.0);
    }

    // ----- BigInteger minimum / maximum --------------------------------------------
    @Test
    public void testBigIntegerMinimumBasic() {
        BigInteger a = new BigInteger("12345678901234567890");
        BigInteger b = new BigInteger("-12345678901234567890");
        BigInteger c = new BigInteger("0");
        assertEquals(b, MathUtilities.minimum(a, b, c));
    }

    @Test
    public void testBigIntegerMaximumBasic() {
        BigInteger a = new BigInteger("12345678901234567890");
        BigInteger b = new BigInteger("-12345678901234567890");
        BigInteger c = new BigInteger("0");
        assertEquals(a, MathUtilities.maximum(a, b, c));
    }

    // ----- BigDecimal minimum / maximum --------------------------------------------
    @Test
    public void testBigDecimalMinimumBasic() {
        BigDecimal a = new BigDecimal("3.1415");
        BigDecimal b = new BigDecimal("-2.718");
        BigDecimal c = new BigDecimal("0");
        assertEquals(b, MathUtilities.minimum(a, b, c));
    }

    @Test
    public void testBigDecimalMaximumBasic() {
        BigDecimal a = new BigDecimal("3.1415");
        BigDecimal b = new BigDecimal("-2.718");
        BigDecimal c = new BigDecimal("0");
        assertEquals(a, MathUtilities.maximum(a, b, c));
    }

    // ----- parseToMinimalNumericType ------------------------------------------------
    @Test
    public void testParseLongWithinRange() {
        Number n = MathUtilities.parseToMinimalNumericType("12345");
        assertTrue(n instanceof Long);
        assertEquals(12345L, n);
    }

    @Test
    public void testParseBigIntegerBeyondLong() {
        String big = "9223372036854775808"; // Long.MAX_VALUE + 1
        Number n = MathUtilities.parseToMinimalNumericType(big);
        assertTrue(n instanceof BigInteger);
        assertEquals(new BigInteger(big), n);
    }

    @Test
    public void testParseDoubleWithinPrecision() {
        Number n = MathUtilities.parseToMinimalNumericType("1.23");
        assertTrue(n instanceof Double);
        assertEquals(1.23, n.doubleValue(), 0.0);
    }

    @Test
    public void testParseBigDecimalBecauseOfPrecision() {
        // 18 mantissa digits forces BigDecimal (mantissaSize >= 17)
        Number n = MathUtilities.parseToMinimalNumericType("123456789012345678");
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal("123456789012345678"), n);
    }

    @Test
    public void testParseDoubleBecauseOfSmallExponent() {
        Number n = MathUtilities.parseToMinimalNumericType("1e5");
        assertTrue(n instanceof Double);
        assertEquals(1e5, n.doubleValue(), 0.0);
    }

    @Test
    public void testParseBigDecimalBecauseOfLargeExponent() {
        Number n = MathUtilities.parseToMinimalNumericType("1e309");
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal("1e309"), n);
    }

    // ----- nextPermutation ---------------------------------------------------------
    @Test
    public void testNextPermutationSimple() {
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
        actual.add(new ArrayList<>(list));
        while (MathUtilities.nextPermutation(list)) {
            actual.add(new ArrayList<>(list));
        }
        assertEquals(expected, actual);
    }

    @Test
    public void testNextPermutationSingleElement() {
        List<String> list = new ArrayList<>(Arrays.asList("only"));
        assertFalse(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList("only"), list);
    }

    /* -------------------------------------------------------------
     * 2.  EDGE‑CASE / ERROR HANDLING TESTS
     * ------------------------------------------------------------- */

    // ----- Empty var‑args ---------------------------------------------------------
    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testLongMinimumEmptyArray() {
        MathUtilities.minimum(new long[0]);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testDoubleMaximumEmptyArray() {
        MathUtilities.maximum(new double[0]);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testBigIntegerMinimumEmptyArray() {
        MathUtilities.minimum(new BigInteger[0]);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testBigDecimalMaximumEmptyArray() {
        MathUtilities.maximum(new BigDecimal[0]);
    }

    // ----- Null handling for object overloads ------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testBigIntegerMinimumNullEntry() {
        MathUtilities.minimum(new BigInteger("1"), null, new BigInteger("2"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBigIntegerMaximumNullEntry() {
        MathUtilities.maximum(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBigDecimalMinimumNullEntry() {
        MathUtilities.minimum(null, new BigDecimal("1.0"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBigDecimalMaximumNullEntry() {
        MathUtilities.maximum(new BigDecimal("2.0"), null);
    }

    // ----- Double special values -------------------------------------------------
    @Test
    public void testDoubleMinimumWithNaN() {
        double result = MathUtilities.minimum(Double.NaN, 5.0);
        assertTrue(Double.isNaN(result));
    }

    @Test
    public void testDoubleMaximumWithNaN() {
        double result = MathUtilities.maximum(5.0, Double.NaN);
        assertTrue(Double.isNaN(result));
    }

    @Test
    public void testDoubleMinimumWithInfinity() {
        double result = MathUtilities.minimum(Double.NEGATIVE_INFINITY, 100.0);
        assertEquals(Double.NEGATIVE_INFINITY, result, 0.0);
    }

    @Test
    public void testDoubleMaximumWithInfinity() {
        double result = MathUtilities.maximum(Double.POSITIVE_INFINITY, -100.0);
        assertEquals(Double.POSITIVE_INFINITY, result, 0.0);
    }

    // ----- parseToMinimalNumericType null / empty strings ------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testParseNullString() {
        MathUtilities.parseToMinimalNumericType(null);
    }

    @Test
    public void testParseStringWithOnlyZeros() {
        Number n = MathUtilities.parseToMinimalNumericType("0000");
        assertTrue(n instanceof Long);
        assertEquals(0L, n);
    }

    @Test
    public void testParseStringWithPlusSignAndLeadingZeros() {
        Number n = MathUtilities.parseToMinimalNumericType("+000123");
        assertTrue(n instanceof Long);
        assertEquals(123L, n);
    }

    @Test
    public void testParseNegativeZero() {
        Number n = MathUtilities.parseToMinimalNumericType("-0");
        assertTrue(n instanceof Long);
        assertEquals(0L, n);
    }

    // ----- parseToMinimalNumericType mantissa & exponent edge cases ---------------
    @Test
    public void testParseVerySmallExponentStillDouble() {
        Number n = MathUtilities.parseToMinimalNumericType("1e-300");
        assertTrue(n instanceof Double);
        assertEquals(1e-300, n.doubleValue(), 0.0);
    }

    @Test
    public void testParseLargeExponentCausesBigDecimal() {
        Number n = MathUtilities.parseToMinimalNumericType("1e500");
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal("1e500"), n);
    }

    // ----- nextPermutation null argument -----------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testNextPermutationNullList() {
        MathUtilities.nextPermutation(null);
    }

    // ----- nextPermutation when already at last permutation ----------------------
    @Test
    public void testNextPermutationAtLastPermutation() {
        List<Integer> list = new ArrayList<>(Arrays.asList(3, 2, 1));
        boolean hasNext = MathUtilities.nextPermutation(list);
        assertFalse(hasNext);
        // list must stay unchanged (still highest permutation)
        assertEquals(Arrays.asList(3, 2, 1), list);
    }

    /* -------------------------------------------------------------
     * 3.  COMBINED / STRESS TESTS
     * ------------------------------------------------------------- */

    @Test
    public void testMixedNumericArrays() {
        // Long array with extreme values
        long min = MathUtilities.minimum(Long.MIN_VALUE, -1L, 0L, 1L, Long.MAX_VALUE);
        long max = MathUtilities.maximum(Long.MIN_VALUE, -1L, 0L, 1L, Long.MAX_VALUE);
        assertEquals(Long.MIN_VALUE, min);
        assertEquals(Long.MAX_VALUE, max);
    }

    @Test
    public void testPermutationExhaustiveSmallSet() {
        List<Character> list = new ArrayList<>(Arrays.asList('a', 'b', 'c'));
        List<List<Character>> generated = new ArrayList<>();
        generated.add(new ArrayList<>(list));
        while (MathUtilities.nextPermutation(list)) {
            generated.add(new ArrayList<>(list));
        }
        // 3! = 6 permutations
        assertEquals(6, generated.size());
        // Verify that each permutation is unique
        assertThat(generated, containsInAnyOrder(
                Arrays.asList('a','b','c'),
                Arrays.asList('a','c','b'),
                Arrays.asList('b','a','c'),
                Arrays.asList('b','c','a'),
                Arrays.asList('c','a','b'),
                Arrays.asList('c','b','a')
        ));
    }
}
