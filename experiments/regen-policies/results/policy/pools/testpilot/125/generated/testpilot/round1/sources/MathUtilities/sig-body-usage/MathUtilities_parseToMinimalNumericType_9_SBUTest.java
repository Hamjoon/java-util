package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.math.BigDecimal;

public class MathUtilities_parseToMinimalNumericType_9_SBUTest {

    @Test
    public void testParseToMinimalNumericType() {
        // Simple integer within Long range
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertTrue("Expected Long for small integer", n1 instanceof Long);
        assertEquals(123L, n1.longValue());

        // Decimal that fits in Double precision
        Number n2 = MathUtilities.parseToMinimalNumericType("123.45");
        assertTrue("Expected Double for simple decimal", n2 instanceof Double);
        assertEquals(123.45, n2.doubleValue(), 0.000001);

        // Large integer beyond Long.MAX_VALUE -> BigInteger
        Number n3 = MathUtilities.parseToMinimalNumericType("999999999999999999999");
        assertTrue("Expected BigInteger for very large integer", n3 instanceof BigInteger);
        assertEquals(new BigInteger("999999999999999999999"), n3);

        // High‑precision decimal beyond Double -> BigDecimal
        Number n4 = MathUtilities.parseToMinimalNumericType("1.23456789012345678901");
        assertTrue("Expected BigDecimal for high‑precision decimal", n4 instanceof BigDecimal);
        assertEquals(new BigDecimal("1.23456789012345678901"), n4);

        // Negative number with leading zeros – should still be a Long
        Number n5 = MathUtilities.parseToMinimalNumericType("-0000123");
        assertTrue("Expected Long for negative number with leading zeros", n5 instanceof Long);
        assertEquals(-123L, n5.longValue());

        // Exponential notation that fits in Double
        Number n6 = MathUtilities.parseToMinimalNumericType("1e3");
        assertTrue("Expected Double for exponent within Double range", n6 instanceof Double);
        assertEquals(1000.0, n6.doubleValue(), 0.000001);

        // Exponential notation that exceeds Double range – should become BigDecimal
        Number n7 = MathUtilities.parseToMinimalNumericType("1e309");
        assertTrue("Expected BigDecimal for exponent exceeding Double range", n7 instanceof BigDecimal);
        // Verify the value is what we expect (10^309)
        assertEquals(new BigDecimal("1e309"), n7);
    }
}
