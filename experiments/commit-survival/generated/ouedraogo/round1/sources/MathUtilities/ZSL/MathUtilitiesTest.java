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
 */
public class MathUtilitiesTest {

    /*-----------------------------------------------------------------------
     *  Tests for long minimum / maximum
     *-----------------------------------------------------------------------*/

    @Test
    public void testLongMinimumMultipleValues() {
        long result = MathUtilities.minimum(5L, -3L, 12L, -8L, 0L);
        assertEquals(-8L, result);
    }

    @Test
    public void testLongMaximumMultipleValues() {
        long result = MathUtilities.maximum(5L, -3L, 12L, -8L, 0L);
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

    @Test
    public void testLongMinimumWithExtremes() {
        long result = MathUtilities.minimum(Long.MAX_VALUE, Long.MIN_VALUE, 0L);
        assertEquals(Long.MIN_VALUE, result);
    }

    @Test
    public void testLongMaximumWithExtremes() {
        long result = MathUtilities.maximum(Long.MAX_VALUE, Long.MIN_VALUE, 0L);
        assertEquals(Long.MAX_VALUE, result);
    }

    /*-----------------------------------------------------------------------
     *  Tests for double minimum / maximum
     *-----------------------------------------------------------------------*/

    @Test
    public void testDoubleMinimumMultipleValues() {
        double result = MathUtilities.minimum(5.5, -3.2, 12.0, -8.8, 0.0);
        assertEquals(-8.8, result, 0.000001);
    }

    @Test
    public void testDoubleMaximumMultipleValues() {
        double result = MathUtilities.maximum(5.5, -3.2, 12.0, -8.8, 0.0);
        assertEquals(12.0, result, 0.000001);
    }

    @Test
    public void testDoubleMinimumSingleElement() {
        double result = MathUtilities.minimum(Double.NEGATIVE_INFINITY);
        assertEquals(Double.NEGATIVE_INFINITY, result, 0.0);
    }

    @Test
    public void testDoubleMaximumSingleElement() {
        double result = MathUtilities.maximum(Double.POSITIVE_INFINITY);
        assertEquals(Double.POSITIVE_INFINITY, result, 0.0);
    }

    @Test
    public void testDoubleMinimumWithNaN() {
        // NaN is treated as the larger of any comparison, so it should be ignored by min()
        double result = MathUtilities.minimum(Double.NaN, 1.0, -2.0);
        // Math.min with NaN returns NaN, but the algorithm starts with first element,
        // so we expect the first element to be NaN. Verify that behavior.
        assertTrue(Double.isNaN(result));
    }

    /*-----------------------------------------------------------------------
     *  Tests for BigInteger minimum / maximum
     *-----------------------------------------------------------------------*/

    @Test
    public void testBigIntegerMinimumMultipleValues() {
        BigInteger a = new BigInteger("-12345678901234567890");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("98765432109876543210");
        BigInteger result = MathUtilities.minimum(a, b, c);
        assertEquals(a, result);
    }

    @Test
    public void testBigIntegerMaximumMultipleValues() {
        BigInteger a = new BigInteger("-12345678901234567890");
        BigInteger b = new BigInteger("0");
        BigInteger c = new BigInteger("98765432109876543210");
        BigInteger result = MathUtilities.maximum(a, b, c);
        assertEquals(c, result);
    }

    @Test
    public void testBigIntegerMinimumSingleElement() {
        BigInteger val = BigInteger.valueOf(Long.MAX_VALUE).add(BigInteger.ONE);
        assertEquals(val, MathUtilities.minimum(val));
    }

    @Test
    public void testBigIntegerMaximumSingleElement() {
        BigInteger val = BigInteger.valueOf(Long.MIN_VALUE).subtract(BigInteger.ONE);
        assertEquals(val, MathUtilities.maximum(val));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBigIntegerMinimumNullEntryThrows() {
        MathUtilities.minimum(BigInteger.ONE, null, BigInteger.TEN);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBigIntegerMaximumNullEntryThrows() {
        MathUtilities.maximum(null);
    }

    /*-----------------------------------------------------------------------
     *  Tests for BigDecimal minimum / maximum
     *-----------------------------------------------------------------------*/

    @Test
    public void testBigDecimalMinimumMultipleValues() {
        BigDecimal a = new BigDecimal("-12345.6789");
        BigDecimal b = new BigDecimal("0.0001");
        BigDecimal c = new BigDecimal("12345.6789");
        BigDecimal result = MathUtilities.minimum(a, b, c);
        assertEquals(a, result);
    }

    @Test
    public void testBigDecimalMaximumMultipleValues() {
        BigDecimal a = new BigDecimal("-12345.6789");
        BigDecimal b = new BigDecimal("0.0001");
        BigDecimal c = new BigDecimal("12345.6789");
        BigDecimal result = MathUtilities.maximum(a, b, c);
        assertEquals(c, result);
    }

    @Test
    public void testBigDecimalMinimumSingleElement() {
        BigDecimal val = new BigDecimal("123456789.123456789");
        assertEquals(val, MathUtilities.minimum(val));
    }

    @Test
    public void testBigDecimalMaximumSingleElement() {
        BigDecimal val = new BigDecimal("-0.000000001");
        assertEquals(val, MathUtilities.maximum(val));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBigDecimalMinimumNullEntryThrows() {
        MathUtilities.minimum(null, BigDecimal.ONE);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testBigDecimalMaximumNullEntryThrows() {
        MathUtilities.maximum(BigDecimal.ONE, null);
    }

    /*-----------------------------------------------------------------------
     *  Tests for parseToMinimalNumericType
     *-----------------------------------------------------------------------*/

    @Test
    public void testParseIntegerWithinLongRange() {
        Number n = MathUtilities.parseToMinimalNumericType("123456789");
        assertThat(n, instanceOf(Long.class));
        assertEquals(123456789L, n.longValue());
    }

    @Test
    public void testParseIntegerWithLeadingZeros() {
        Number n = MathUtilities.parseToMinimalNumericType("00000123");
        assertThat(n, instanceOf(Long.class));
        assertEquals(123L, n.longValue());
    }

    @Test
    public void testParsePositiveSign() {
        Number n = MathUtilities.parseToMinimalNumericType("+42");
        assertThat(n, instanceOf(Long.class));
        assertEquals(42L, n.longValue());
    }

    @Test
    public void testParseNegativeIntegerWithinLongRange() {
        Number n = MathUtilities.parseToMinimalNumericType("-9876543210");
        assertThat(n, instanceOf(Long.class));
        assertEquals(-9876543210L, n.longValue());
    }

    @Test
    public void testParseIntegerBeyondLongRangeReturnsBigInteger() {
        // 20 digits > Long.MAX_VALUE (19 digits)
        String big = "123456789012345678901";
        Number n = MathUtilities.parseToMinimalNumericType(big);
        assertThat(n, instanceOf(BigInteger.class));
        assertEquals(new BigInteger(big), n);
    }

    @Test
    public void testParseNegativeBigIntegerBeyondLongRange() {
        String bigNeg = "-1234567890123456789012345";
        Number n = MathUtilities.parseToMinimalNumericType(bigNeg);
        assertThat(n, instanceOf(BigInteger.class));
        assertEquals(new BigInteger(bigNeg), n);
    }

    @Test
    public void testParseSimpleDecimalReturnsDouble() {
        Number n = MathUtilities.parseToMinimalNumericType("3.14159");
        assertThat(n, instanceOf(Double.class));
        assertEquals(3.14159, n.doubleValue(), 0.000001);
    }

    @Test
    public void testParseDecimalWithSmallExponentReturnsDouble() {
        Number n = MathUtilities.parseToMinimalNumericType("1.23e2"); // 123.0
        assertThat(n, instanceOf(Double.class));
        assertEquals(123.0, n.doubleValue(), 0.000001);
    }

    @Test
    public void testParseDecimalWithLargeExponentReturnsBigDecimal() {
        Number n = MathUtilities.parseToMinimalNumericType("1.23e309"); // exceeds double exponent range
        assertThat(n, instanceOf(BigDecimal.class));
        assertEquals(new BigDecimal("1.23e309"), n);
    }

    @Test
    public void testParseDecimalWithManyDigitsReturnsBigDecimal() {
        String manyDigits = "0." + "12345678901234567890"; // 20 mantissa digits
        Number n = MathUtilities.parseToMinimalNumericType(manyDigits);
        assertThat(n, instanceOf(BigDecimal.class));
        assertEquals(new BigDecimal(manyDigits), n);
    }

    @Test
    public void testParseZeroString() {
        Number n = MathUtilities.parseToMinimalNumericType("0");
        assertThat(n, instanceOf(Long.class));
        assertEquals(0L, n.longValue());
    }

    @Test
    public void testParseNegativeZeroString() {
        Number n = MathUtilities.parseToMinimalNumericType("-0");
        assertThat(n, instanceOf(Long.class));
        assertEquals(0L, n.longValue());
    }

    /*-----------------------------------------------------------------------
     *  Tests for nextPermutation
     *-----------------------------------------------------------------------*/

    @Test
    public void testNextPermutationSequence() {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        List<List<Integer>> permutations = new ArrayList<>();

        // Capture the initial permutation
        permutations.add(new ArrayList<>(list));

        while (MathUtilities.nextPermutation(list)) {
            permutations.add(new ArrayList<>(list));
        }

        // Expected 6 permutations for 3 elements
        assertEquals(6, permutations.size());

        // Verify the known order of permutations (lexicographic)
        assertThat(permutations, contains(
                Arrays.asList(1, 2, 3),
                Arrays.asList(1, 3, 2),
                Arrays.asList(2, 1, 3),
                Arrays.asList(2, 3, 1),
                Arrays.asList(3, 1, 2),
                Arrays.asList(3, 2, 1)
        ));

        // After the last permutation, the method should return false
        assertFalse(MathUtilities.nextPermutation(list));
    }

    @Test
    public void testNextPermutationWithAlreadyHighestPermutation() {
        List<Integer> highest = new ArrayList<>(Arrays.asList(3, 2, 1));
        boolean result = MathUtilities.nextPermutation(highest);
        assertFalse(result);
        // List should remain unchanged
        assertEquals(Arrays.asList(3, 2, 1), highest);
    }

    @Test
    public void testNextPermutationWithDuplicateValues() {
        // Duplicates are allowed; algorithm should still generate next lexicographic order.
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 1, 2));
        List<List<Integer>> perms = new ArrayList<>();

        perms.add(new ArrayList<>(list));
        while (MathUtilities.nextPermutation(list)) {
            perms.add(new ArrayList<>(list));
        }

        // Expected distinct permutations: 3! / 2! = 3
        assertEquals(3, perms.size());
        assertThat(perms, contains(
                Arrays.asList(1, 1, 2),
                Arrays.asList(1, 2, 1),
                Arrays.asList(2, 1, 1)
        ));
    }

    @Test
    public void testNextPermutationDoesNotCreateNewListInstances() {
        List<String> list = new ArrayList<>(Arrays.asList("a", "b", "c"));
        List<String> originalReference = list;
        MathUtilities.nextPermutation(list);
        // The reference should be the same object (mutated in place)
        assertSame(originalReference, list);
    }
}
