package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link MathUtilities}.
 *
 * The tests are organised in three logical groups that mirror the
 * “three‑expert” workflow described in the task:
 *
 * 1. **Public API extraction & basic functionality** – one test per
 *    public method that verifies the normal happy‑path behaviour.
 * 2. **Edge‑case & exception identification** – tests that provoke
 *    the documented error conditions (null arguments, empty arrays,
 *    numeric‑range boundaries, etc.).
 * 3. **Integration of all tests into a single file** – the final
 *    complete test class.
 *
 * All tests use only the classes, constructors and methods that are
 * present in the supplied source code.
 */
public class MathUtilitiesTest {

    /* ------------------------------------------------------------
     * 1.  BASIC FUNCTIONALITY TESTS
     * ------------------------------------------------------------ */

    @Test
    public void testMinimumLong() {
        assertEquals( -5L, MathUtilities.minimum(-5L, 0L, 10L, 3L));
        assertEquals( Long.MIN_VALUE, MathUtilities.minimum(Long.MAX_VALUE, Long.MIN_VALUE));
    }

    @Test
    public void testMaximumLong() {
        assertEquals( 10L, MathUtilities.maximum(-5L, 0L, 10L, 3L));
        assertEquals( Long.MAX_VALUE, MathUtilities.maximum(Long.MAX_VALUE, Long.MIN_VALUE));
    }

    @Test
    public void testMinimumDouble() {
        assertEquals( -5.5, MathUtilities.minimum(-5.5, 0.0, 10.2, 3.3), 0.0);
        assertEquals( Double.NEGATIVE_INFINITY,
                MathUtilities.minimum(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY), 0.0);
    }

    @Test
    public void testMaximumDouble() {
        assertEquals( 10.2, MathUtilities.maximum(-5.5, 0.0, 10.2, 3.3), 0.0);
        assertEquals( Double.POSITIVE_INFINITY,
                MathUtilities.maximum(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY), 0.0);
    }

    @Test
    public void testMinimumBigInteger() {
        BigInteger a = new BigInteger("-12345678901234567890");
        BigInteger b = new BigInteger("12345678901234567890");
        BigInteger c = new BigInteger("-9999999999999999999");
        assertEquals(c, MathUtilities.minimum(a, b, c));
    }

    @Test
    public void testMaximumBigInteger() {
        BigInteger a = new BigInteger("-12345678901234567890");
        BigInteger b = new BigInteger("12345678901234567890");
        BigInteger c = new BigInteger("-9999999999999999999");
        assertEquals(b, MathUtilities.maximum(a, b, c));
    }

    @Test
    public void testMinimumBigDecimal() {
        BigDecimal a = new BigDecimal("-5.5");
        BigDecimal b = new BigDecimal("0.0");
        BigDecimal c = new BigDecimal("10.2");
        assertEquals(a, MathUtilities.minimum(a, b, c));
    }

    @Test
    public void testMaximumBigDecimal() {
        BigDecimal a = new BigDecimal("-5.5");
        BigDecimal b = new BigDecimal("0.0");
        BigDecimal c = new BigDecimal("10.2");
        assertEquals(c, MathUtilities.maximum(a, b, c));
    }

    @Test
    public void testParseToMinimalNumericType_LongWithinRange() {
        Number n = MathUtilities.parseToMinimalNumericType("12345");
        assertThat(n, instanceOf(Long.class));
        assertEquals(12345L, n.longValue());
    }

    @Test
    public void testParseToMinimalNumericType_LongBoundary() {
        Number n = MathUtilities.parseToMinimalNumericType(Long.toString(Long.MAX_VALUE));
        assertThat(n, instanceOf(Long.class));
        assertEquals(Long.MAX_VALUE, n.longValue());

        Number n2 = MathUtilities.parseToMinimalNumericType(Long.toString(Long.MIN_VALUE));
        assertThat(n2, instanceOf(Long.class));
        assertEquals(Long.MIN_VALUE, n2.longValue());
    }

    @Test
    public void testParseToMinimalNumericType_BigIntegerOutsideLong() {
        // One more than Long.MAX_VALUE
        String big = new BigInteger(Long.MAX_VALUE).add(BigInteger.ONE).toString();
        Number n = MathUtilities.parseToMinimalNumericType(big);
        assertThat(n, instanceOf(BigInteger.class));
        assertEquals(new BigInteger(big), n);
    }

    @Test
    public void testParseToMinimalNumericType_DoubleSimple() {
        Number n = MathUtilities.parseToMinimalNumericType("3.14159");
        assertThat(n, instanceOf(Double.class));
        assertEquals(3.14159, n.doubleValue(), 0.0);
    }

    @Test
    public void testParseToMinimalNumericType_DoubleWithExponent() {
        Number n = MathUtilities.parseToMinimalNumericType("1e3");
        assertThat(n, instanceOf(Double.class));
        assertEquals(1000.0, n.doubleValue(), 0.0);
    }

    @Test
    public void testParseToMinimalNumericType_BigDecimalWhenTooPrecise() {
        // 20 mantissa digits – forces BigDecimal
        Number n = MathUtilities.parseToMinimalNumericType("0.12345678901234567890");
        assertThat(n, instanceOf(BigDecimal.class));
        assertEquals(new BigDecimal("0.12345678901234567890"), n);
    }

    @Test
    public void testParseToMinimalNumericType_BigDecimalWhenExponentTooLarge() {
        // exponent > 308 forces BigDecimal
        Number n = MathUtilities.parseToMinimalNumericType("1e309");
        assertThat(n, instanceOf(BigDecimal.class));
        assertEquals(new BigDecimal("1e309"), n);
    }

    @Test
    public void testParseToMinimalNumericType_LeadingZerosAndSign() {
        Number n = MathUtilities.parseToMinimalNumericType("00000123");
        assertThat(n, instanceOf(Long.class));
        assertEquals(123L, n.longValue());

        Number nNeg = MathUtilities.parseToMinimalNumericType("-00000123");
        assertThat(nNeg, instanceOf(Long.class));
        assertEquals(-123L, nNeg.longValue());

        Number nPos = MathUtilities.parseToMinimalNumericType("+00000123");
        assertThat(nPos, instanceOf(Long.class));
        assertEquals(123L, nPos.longValue());
    }

    @Test
    public void testNextPermutation_Basic() {
        List<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(1, 3, 2), list);

        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(2, 1, 3), list);

        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(2, 3, 1), list);

        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(3, 1, 2), list);

        assertTrue(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(3, 2, 1), list);

        // Last permutation – should return false and leave list unchanged
        assertFalse(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList(3, 2, 1), list);
    }

    /* ------------------------------------------------------------
     * 2.  EDGE‑CASE & EXCEPTION TESTS
     * ------------------------------------------------------------ */

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMinimumLong_EmptyArray() {
        MathUtilities.minimum(new long[0]);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMaximumLong_EmptyArray() {
        MathUtilities.maximum(new long[0]);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMinimumDouble_EmptyArray() {
        MathUtilities.minimum(new double[0]);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testMaximumDouble_EmptyArray() {
        MathUtilities.maximum(new double[0]);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumBigInteger_NullElement() {
        MathUtilities.minimum(new BigInteger[]{BigInteger.ONE, null, BigInteger.TEN});
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumBigInteger_NullElement() {
        MathUtilities.maximum(new BigInteger[]{null});
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMinimumBigDecimal_NullElement() {
        MathUtilities.minimum(new BigDecimal[]{new BigDecimal("1.0"), null});
    }

    @Test(expected = IllegalArgumentException.class)
    public void testMaximumBigDecimal_NullElement() {
        MathUtilities.maximum(new BigDecimal[]{null});
    }

    @Test
    public void testParseToMinimalNumericType_EmptyString() {
        try {
            MathUtilities.parseToMinimalNumericType("");
            fail("Expected NumberFormatException for empty string");
        } catch (NumberFormatException e) {
            // expected
        }
    }

    @Test
    public void testParseToMinimalNumericType_NonNumeric() {
        try {
            MathUtilities.parseToMinimalNumericType("abc");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException e) {
            // expected
        }
    }

    @Test
    public void testNextPermutation_SingleElement() {
        List<String> list = new ArrayList<>(Arrays.asList("only"));
        // With a single element there is no next permutation
        assertFalse(MathUtilities.nextPermutation(list));
        assertEquals(Arrays.asList("only"), list);
    }

    @Test
    public void testNextPermutation_AlreadyDescending() {
        List<Integer> list = new ArrayList<>(Arrays.asList(5, 4, 3, 2, 1));
        assertFalse(MathUtilities.nextPermutation(list));
        // List must remain unchanged
        assertEquals(Arrays.asList(5, 4, 3, 2, 1), list);
    }

    /* ------------------------------------------------------------
     * 3.  COMPLETE TEST CLASS (already assembled above)
     * ------------------------------------------------------------ */
}
