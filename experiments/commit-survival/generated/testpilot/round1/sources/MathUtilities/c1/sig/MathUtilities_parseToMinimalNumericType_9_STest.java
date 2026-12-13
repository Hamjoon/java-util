package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Tests for {@link MathUtilities#parseToMinimalNumericType(String)}.
 * The test verifies that the method returns the smallest appropriate {@link Number}
 * implementation for a variety of numeric string representations, and that it
 * gracefully handles null or empty input.
 */
public class MathUtilities_parseToMinimalNumericType_9_STest {

    @Test
    public void testParseToMinimalNumericType() {
        // Integer range
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertThat(n1, instanceOf(Integer.class));
        assertEquals(123, n1.intValue());

        Number n2 = MathUtilities.parseToMinimalNumericType(String.valueOf(Integer.MIN_VALUE));
        assertThat(n2, instanceOf(Integer.class));
        assertEquals(Integer.MIN_VALUE, n2.intValue());

        Number n3 = MathUtilities.parseToMinimalNumericType(String.valueOf(Integer.MAX_VALUE));
        assertThat(n3, instanceOf(Integer.class));
        assertEquals(Integer.MAX_VALUE, n3.intValue());

        // Just beyond Integer range -> Long
        Number n4 = MathUtilities.parseToMinimalNumericType("2147483648"); // Integer.MAX_VALUE + 1
        assertThat(n4, instanceOf(Long.class));
        assertEquals(2147483648L, n4.longValue());

        // Long range
        Number n5 = MathUtilities.parseToMinimalNumericType(String.valueOf(Long.MIN_VALUE));
        assertThat(n5, instanceOf(Long.class));
        assertEquals(Long.MIN_VALUE, n5.longValue());

        Number n6 = MathUtilities.parseToMinimalNumericType(String.valueOf(Long.MAX_VALUE));
        assertThat(n6, instanceOf(Long.class));
        assertEquals(Long.MAX_VALUE, n6.longValue());

        // Beyond Long range -> BigInteger
        Number n7 = MathUtilities.parseToMinimalNumericType("9223372036854775808"); // Long.MAX_VALUE + 1
        assertThat(n7, instanceOf(BigInteger.class));
        assertEquals(new BigInteger("9223372036854775808"), n7);

        // Simple decimal -> Double
        Number n8 = MathUtilities.parseToMinimalNumericType("123.45");
        assertThat(n8, instanceOf(Double.class));
        assertEquals(123.45, n8.doubleValue(), 0.000001);

        // Scientific notation -> Double
        Number n9 = MathUtilities.parseToMinimalNumericType("1.0E10");
        assertThat(n9, instanceOf(Double.class));
        assertEquals(1.0e10, n9.doubleValue(), 0.0);

        // Small fractional value -> Double
        Number n10 = MathUtilities.parseToMinimalNumericType("0.0000000001");
        assertThat(n10, instanceOf(Double.class));
        assertEquals(1e-10, n10.doubleValue(), 0.0);

        // High‑precision decimal -> BigDecimal
        Number n11 = MathUtilities.parseToMinimalNumericType("12345678901234567890.123456789");
        assertThat(n11, instanceOf(BigDecimal.class));
        assertEquals(new BigDecimal("12345678901234567890.123456789"), n11);

        // Null and empty strings should yield null
        assertNull(MathUtilities.parseToMinimalNumericType(null));
        assertNull(MathUtilities.parseToMinimalNumericType(""));
    }
}
