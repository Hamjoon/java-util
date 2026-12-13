package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;

public class MathUtilities_parseToMinimalNumericType_9_SBTest {

    @Test
    public void testParseToMinimalNumericType() {
        // Simple integer, leading zeros removed, fits in Long
        Number n1 = MathUtilities.parseToMinimalNumericType("00123");
        assertTrue("Expected Long for '00123'", n1 instanceof Long);
        assertEquals(123L, n1.longValue());

        // Negative integer with leading zeros, fits in Long
        Number n2 = MathUtilities.parseToMinimalNumericType("-00045");
        assertTrue("Expected Long for '-00045'", n2 instanceof Long);
        assertEquals(-45L, n2.longValue());

        // Exact Long.MAX_VALUE
        Number n3 = MathUtilities.parseToMinimalNumericType("9223372036854775807");
        assertTrue("Expected Long for Long.MAX_VALUE", n3 instanceof Long);
        assertEquals(Long.MAX_VALUE, n3.longValue());

        // Just above Long.MAX_VALUE -> should be BigInteger
        Number n4 = MathUtilities.parseToMinimalNumericType("9223372036854775808");
        assertTrue("Expected BigInteger for value > Long.MAX_VALUE", n4 instanceof BigInteger);
        assertEquals(new BigInteger("9223372036854775808"), n4);

        // Simple decimal with few mantissa digits -> Double
        Number n5 = MathUtilities.parseToMinimalNumericType("123.456");
        assertTrue("Expected Double for '123.456'", n5 instanceof Double);
        assertEquals(123.456, n5.doubleValue(), 0.0);

        // Decimal with 16 mantissa digits -> still Double
        Number n6 = MathUtilities.parseToMinimalNumericType("0.1234567890123456");
        assertTrue("Expected Double for 16‑digit mantissa", n6 instanceof Double);
        assertEquals(0.1234567890123456, n6.doubleValue(), 0.0);

        // Decimal with 17 mantissa digits -> should be BigDecimal
        Number n7 = MathUtilities.parseToMinimalNumericType("1.23456789012345678");
        assertTrue("Expected BigDecimal for 17‑digit mantissa", n7 instanceof BigDecimal);
        assertEquals(new BigDecimal("1.23456789012345678"), n7);

        // Exponential notation with small exponent -> Double
        Number n8 = MathUtilities.parseToMinimalNumericType("1e10");
        assertTrue("Expected Double for '1e10'", n8 instanceof Double);
        assertEquals(1e10, n8.doubleValue(), 0.0);

        // Exponential notation with huge exponent -> BigDecimal
        Number n9 = MathUtilities.parseToMinimalNumericType("1e309");
        assertTrue("Expected BigDecimal for exponent > 308", n9 instanceof BigDecimal);
        assertEquals(new BigDecimal("1e309"), n9);
    }
}
