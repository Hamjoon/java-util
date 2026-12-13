package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;

public class MathUtilities_parseToMinimalNumericType_9_SBTest {

    @Test
    public void testParseToMinimalNumericType() {
        // Integer values that fit in a Long
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertTrue(n1 instanceof Long);
        assertEquals(123L, n1.longValue());

        Number n2 = MathUtilities.parseToMinimalNumericType(Long.toString(Long.MAX_VALUE));
        assertTrue(n2 instanceof Long);
        assertEquals(Long.MAX_VALUE, n2.longValue());

        // Integer value that exceeds Long.MAX_VALUE -> BigInteger
        Number n3 = MathUtilities.parseToMinimalNumericType("9223372036854775808"); // Long.MAX_VALUE + 1
        assertTrue(n3 instanceof BigInteger);
        assertEquals(new BigInteger("9223372036854775808"), n3);

        // Negative number with leading zeros
        Number n4 = MathUtilities.parseToMinimalNumericType("-00123");
        assertTrue(n4 instanceof Long);
        assertEquals(-123L, n4.longValue());

        // Zero
        Number n5 = MathUtilities.parseToMinimalNumericType("0");
        assertTrue(n5 instanceof Long);
        assertEquals(0L, n5.longValue());

        // Simple double
        Number n6 = MathUtilities.parseToMinimalNumericType("0.0");
        assertTrue(n6 instanceof Double);
        assertEquals(0.0, n6.doubleValue(), 0.0);

        // Double with mantissa < 17 digits
        Number n7 = MathUtilities.parseToMinimalNumericType("1.2345678901234567");
        assertTrue(n7 instanceof Double);
        assertEquals(1.2345678901234567, n7.doubleValue(), 0.0);

        // BigDecimal because mantissa >= 17 digits
        Number n8 = MathUtilities.parseToMinimalNumericType("1.23456789012345678");
        assertTrue(n8 instanceof BigDecimal);
        assertEquals(new BigDecimal("1.23456789012345678"), n8);

        // Double with exponent within range
        Number n9 = MathUtilities.parseToMinimalNumericType("1e10");
        assertTrue(n9 instanceof Double);
        assertEquals(1e10, n9.doubleValue(), 0.0);

        // BigDecimal because exponent is too large
        Number n10 = MathUtilities.parseToMinimalNumericType("1e309");
        assertTrue(n10 instanceof BigDecimal);
        assertEquals(new BigDecimal("1e309"), n10);

        // Large integer (20 digits) -> BigInteger
        Number n11 = MathUtilities.parseToMinimalNumericType("12345678901234567890");
        assertTrue(n11 instanceof BigInteger);
        assertEquals(new BigInteger("12345678901234567890"), n11);

        // Positive sign with leading zeros
        Number n12 = MathUtilities.parseToMinimalNumericType("+00042");
        assertTrue(n12 instanceof Long);
        assertEquals(42L, n12.longValue());
    }
}
