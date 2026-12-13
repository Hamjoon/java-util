package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.math.BigInteger;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Comprehensive JUnit4 test suite for {@link MathUtilities}.
 */
public class MathUtilitiesTest {

    /* ----------------------------------------------------------------------
     *  Tests for long minimum / maximum
     * ---------------------------------------------------------------------- */

    @Test
    public void testMinimumLongMultipleValues() {
        long result = MathUtilities.minimum(10L, -5L, 0L, 42L, Long.MAX_VALUE);
        assertEquals(-5L, result);
    }

    @Test
    public void testMaximumLongMultipleValues() {
        long result = MathUtilities.maximum(10L, -5L, 0L, 42L, Long.MIN_VALUE);
        assertEquals(42L, result);
    }

    @Test
    public void testMinimumLongSingleValue() {
        long result = MathUtilities.minimum(123456789L);
        assertEquals(123456789L, result);
    }

    @Test
    public void testMaximumLongSingleValue() {
        long result = MathUtilities.maximum(-987654321L);
        assertEquals(-987654321L, result);
    }

    /* ----------------------------------------------------------------------
     *  Tests for double minimum / maximum
     * ---------------------------------------------------------------------- */

    @Test
    public void testMinimumDoubleMultipleValues() {
        double result = MathUtilities.minimum(3.14, -2.71, 0.0, Double.MAX_VALUE, -Double.MAX_VALUE);
        assertEquals(-2.71, result, 0.0);
    }

    @Test
    public void testMaximumDoubleMultipleValues() {
        double result = MathUtilities.maximum(3.14, -2.71, 0.0, Double.MAX_VALUE, -Double.MAX_VALUE);
        assertEquals(Double.MAX_VALUE, result, 0.0);
    }

    @Test
    public void testMinimumDoubleSingleValue() {
        double result = MathUtilities.minimum(-0.001);
        assertEquals(-0.001, result, 0.0);
    }

    @Test
    public void testMaximumDoubleSingleValue() {
        double result = MathUtilities.maximum(0.001);
        assertEquals(0.001, result, 0.0);
    }

    /* ----------------------------------------------------------------------
     *  Tests for BigInteger minimum / maximum
     * ---------------------------------------------------------------------- */

    @Test
    public void testMinimumBigIntegerMultipleValues() {
        BigInteger a = new BigInteger("-999999999999999999999");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("12345678901234567890");
        BigInteger result = MathUtilities.minimum(a, b, c);
        assertEquals(a, result);
    }

    @Test
    public void testMaximumBigIntegerMultipleValues() {
        BigInteger a = new BigInteger("-999999999999999999999");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("12345678901234567890");
        BigInteger result = MathUtilities.maximum(a, b, c);
        assertEquals(c, result);
    }

    @Test
    public void testMinimumBigIntegerSingleValue() {
        BigInteger value = new BigInteger("42");
        BigInteger result = MathUtilities.minimum(value);
        assertEquals(value, result);
    }

    @Test
    public void testMaximumBigIntegerSingleValue() {
        BigInteger value = new BigInteger("-42");
        BigInteger result = MathUtilities.maximum(value);
        assertEquals(value, result);
    }

    @Test
    public void testMinimumBigIntegerNullElementThrows() {
        try {
            MathUtilities.minimum(new BigInteger("1"), null, new BigInteger("2"));
            fail("Expected IllegalArgumentException for null BigInteger entry");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Cannot passed null BigInteger entry"));
        }
    }

    @Test
    public void testMaximumBigIntegerNullElementThrows() {
        try {
            MathUtilities.maximum(null);
            fail("Expected IllegalArgumentException for null BigInteger entry");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Cannot passed null BigInteger entry"));
        }
    }

    /* ----------------------------------------------------------------------
     *  Tests for BigDecimal minimum / maximum
     * ---------------------------------------------------------------------- */

    @Test
    public void testMinimumBigDecimalMultipleValues() {
        BigDecimal a = new BigDecimal("-12345.6789");
        BigDecimal b = new BigDecimal("0.0");
        BigDecimal c = new BigDecimal("98765.4321");
        BigDecimal result = MathUtilities.minimum(a, b, c);
        assertEquals(a, result);
    }

    @Test
    public void testMaximumBigDecimalMultipleValues() {
        BigDecimal a = new BigDecimal("-12345.6789");
        BigDecimal b = new BigDecimal("0.0");
        BigDecimal c = new BigDecimal("98765.4321");
        BigDecimal result = MathUtilities.maximum(a, b, c);
        assertEquals(c, result);
    }

    @Test
    public void testMinimumBigDecimalSingleValue() {
        BigDecimal value = new BigDecimal("3.14159");
        BigDecimal result = MathUtilities.minimum(value);
        assertEquals(value, result);
    }

    @Test
    public void testMaximumBigDecimalSingleValue() {
        BigDecimal value = new BigDecimal("-3.14159");
        BigDecimal result = MathUtilities.maximum(value);
        assertEquals(value, result);
    }

    @Test
    public void testMinimumBigDecimalNullElementThrows() {
        try {
            MathUtilities.minimum(null);
            fail("Expected IllegalArgumentException for null BigDecimal entry");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Cannot passed null BigDecimal entry"));
        }
    }

    @Test
    public void testMaximumBigDecimalNullElementThrows() {
        try {
            MathUtilities.maximum(new BigDecimal("1"), null);
            fail("Expected IllegalArgumentException for null BigDecimal entry");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Cannot pass null BigDecimal entry"));
        }
    }

    /* ----------------------------------------------------------------------
     *  Tests for parseToMinimalNumericType
     * ---------------------------------------------------------------------- */

    @Test
    public void testParseToMinimalNumericTypeNullStringThrows() {
        try {
            MathUtilities.parseToMinimalNumericType(null);
            fail("Expected IllegalArgumentException for null input");
        } catch (IllegalArgumentException e) {
            // Expected
        }
    }

    @Test
    public void testParseToMinimalNumericTypeLongWithinRange() {
        Number n = MathUtilities.parseToMinimalNumericType("123456789");
        assertTrue(n instanceof Long);
        assertEquals(123456789L, n);
    }

    @Test
    public void testParseToMinimalNumericTypeLongWithLeadingZerosAndPlus() {
        Number n = MathUtilities.parseToMinimalNumericType("+00000123");
        assertTrue(n instanceof Long);
        assertEquals(123L, n);
    }

    @Test
    public void testParseToMinimalNumericTypeNegativeLong() {
        Number n = MathUtilities.parseToMinimalNumericType("-000042");
        assertTrue(n instanceof Long);
        assertEquals(-42L, n);
    }

    @Test
    public void testParseToMinimalNumericTypeBigIntegerOutsideLongRange() {
        String big = "9223372036854775808"; // Long.MAX_VALUE + 1
        Number n = MathUtilities.parseToMinimalNumericType(big);
        assertTrue(n instanceof BigInteger);
        assertEquals(new BigInteger(big), n);
    }

    @Test
    public void testParseToMinimalNumericTypeDoubleWithinPrecision() {
        Number n = MathUtilities.parseToMinimalNumericType("3.14159265358979");
        assertTrue(n instanceof Double);
        assertEquals(3.14159265358979, (Double) n, 0.0);
    }

    @Test
    public void testParseToMinimalNumericTypeDoubleWithExponentSmall() {
        Number n = MathUtilities.parseToMinimalNumericType("1.23e2");
        assertTrue(n instanceof Double);
        assertEquals(123.0, (Double) n, 0.0);
    }

    @Test
    public void testParseToMinimalNumericTypeBigDecimalDueToLargeExponent() {
        Number n = MathUtilities.parseToMinimalNumericType("1.23e309");
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal("1.23e309"), n);
    }

    @Test
    public void testParseToMinimalNumericTypeBigDecimalDueToLongMantissa() {
        // 18-digit mantissa forces BigDecimal (mantissaSize >= 17)
        Number n = MathUtilities.parseToMinimalNumericType("123456789012345678.9");
        assertTrue(n instanceof BigDecimal);
        assertEquals(new BigDecimal("123456789012345678.9"), n);
    }

    @Test
    public void testParseToMinimalNumericTypeZeroHandling() {
        Number n = MathUtilities.parseToMinimalNumericType("0000");
        assertTrue(n instanceof Long);
        assertEquals(0L, n);
    }

    @Test
    public void testParseToMinimalNumericTypeNegativeZero() {
        Number n = MathUtilities.parseToMinimalNumericType("-0");
        assertTrue(n instanceof Long);
        assertEquals(0L, n);
    }

    /* ----------------------------------------------------------------------
     *  Tests for nextPermutation
     * ---------------------------------------------------------------------- */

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
        actual.add(new ArrayList<>(list));
        while (MathUtilities.nextPermutation(list)) {
            actual.add(new ArrayList<>(list));
        }

        assertEquals(expected, actual);
    }

    @Test
    public void testNextPermutationEmptyListReturnsFalse() {
        List<Integer> empty = new ArrayList<>();
        boolean hasNext = MathUtilities.nextPermutation(empty);
        assertFalse(hasNext);
        assertTrue(empty.isEmpty());
    }

    @Test
    public void testNextPermutationSingleElementReturnsFalse() {
        List<String> one = new ArrayList<>(Arrays.asList("only"));
        boolean hasNext = MathUtilities.nextPermutation(one);
        assertFalse(hasNext);
        assertEquals(Arrays.asList("only"), one);
    }

    @Test
    public void testNextPermutationNullListThrows() {
        try {
            MathUtilities.nextPermutation(null);
            fail("Expected IllegalArgumentException for null list");
        } catch (IllegalArgumentException e) {
            // Expected
        }
    }

    @Test
    public void testNextPermutationWithDuplicateElements() {
        // Duplicate elements are allowed; permutation order should still follow algorithm
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 1, 2));
        List<List<Integer>> expected = Arrays.asList(
                Arrays.asList(1, 1, 2),
                Arrays.asList(1, 2, 1),
                Arrays.asList(2, 1, 1)
        );

        List<List<Integer>> actual = new ArrayList<>();
        actual.add(new ArrayList<>(list));
        while (MathUtilities.nextPermutation(list)) {
            actual.add(new ArrayList<>(list));
        }

        assertEquals(expected, actual);
    }
}
