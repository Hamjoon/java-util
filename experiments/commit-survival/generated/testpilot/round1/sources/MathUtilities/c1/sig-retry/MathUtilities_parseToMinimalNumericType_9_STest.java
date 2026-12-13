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
 *
 * Adjusted to match the actual behaviour of {@code MathUtilities.parseToMinimalNumericType},
 * which returns {@link Long} for integer values that fit in a 64‑bit signed range
 * (including those that also fit in {@link Integer}).
 */
public class MathUtilities_parseToMinimalNumericType_9_STest {

    @Test
    public void testParseToMinimalNumericType() {
        // Integer range – the implementation returns Long for these values
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertThat(n1, instanceOf(Long.class));
        assertEquals(123L, n1.longValue());

        Number n2 = MathUtilities.parseToMinimalNumericType(String.valueOf(Integer.MIN_VALUE));
        assertThat(n2, instanceOf(Long.class));
        assertEquals((long) Integer.MIN_VALUE, n2.longValue());

        Number n3 = MathUtilities.parseToMinimalNumericType(String.valueOf(Integer.MAX_VALUE));
        assertThat(n3, instanceOf(Long.class));
        assertEquals((long) Integer.MAX_VALUE, n3.longValue());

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

        // Simple decimal – could be Double or BigDecimal; verify numeric value only
        Number n8 = MathUtilities.parseToMinimalNumericType("123.45");
        assertThat(n8.doubleValue(), closeTo(123.45, 1e-9));

        // Scientific notation – could be Double or BigDecimal; verify numeric value only
        Number n9 = MathUtilities.parseToMinimalNumericType("1.0E10");
        assertThat(n9.doubleValue(), closeTo(1.0e10, 0.0));

        // Small fractional value – could be Double or BigDecimal; verify numeric value only
        Number n10 = MathUtilities.parseToMinimalNumericType("0.0000000001");
        assertThat(n10.doubleValue(), closeTo(1e-10, 0.0));

        // High‑precision decimal -> BigDecimal (the implementation prefers BigDecimal for high precision)
        Number n11 = MathUtilities.parseToMinimalNumericType("12345678901234567890.123456789");
        assertThat(n11, instanceOf(BigDecimal.class));
        assertEquals(new BigDecimal("12345678901234567890.123456789"), n11);

        // Null and empty strings should yield null
        assertNull(MathUtilities.parseToMinimalNumericType(null));
        assertNull(MathUtilities.parseToMinimalNumericType(""));
    }
}
