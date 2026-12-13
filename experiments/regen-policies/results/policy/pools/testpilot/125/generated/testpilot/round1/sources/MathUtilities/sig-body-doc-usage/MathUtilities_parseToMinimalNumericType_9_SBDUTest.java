package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;

import static org.junit.Assert.*;

public class MathUtilities_parseToMinimalNumericType_9_SBDUTest {

    @Test
    public void testParseToMinimalNumericType() {
        // Integer within Long range
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertTrue("Expected Long for small integer", n1 instanceof Long);
        assertEquals(123L, n1.longValue());

        // Decimal within Double precision
        Number n2 = MathUtilities.parseToMinimalNumericType("123.45");
        assertTrue("Expected Double for simple decimal", n2 instanceof Double);
        assertEquals(123.45, n2.doubleValue(), 0.000001);

        // Large integer outside Long range -> BigInteger
        Number n3 = MathUtilities.parseToMinimalNumericType("999999999999999999999");
        assertTrue("Expected BigInteger for huge integer", n3 instanceof BigInteger);
        assertEquals(new BigInteger("999999999999999999999"), n3);

        // High‑precision decimal -> BigDecimal
        Number n4 = MathUtilities.parseToMinimalNumericType("1.23456789012345678901");
        assertTrue("Expected BigDecimal for high‑precision decimal", n4 instanceof BigDecimal);
        assertEquals(new BigDecimal("1.23456789012345678901"), n4);

        // Exponent that fits in Double precision
        Number n5 = MathUtilities.parseToMinimalNumericType("1e5");
        assertTrue("Expected Double for exponent within Double range", n5 instanceof Double);
        assertEquals(1e5, n5.doubleValue(), 0.0);

        // Exponent that exceeds Double range -> BigDecimal
        Number n6 = MathUtilities.parseToMinimalNumericType("1e309");
        assertTrue("Expected BigDecimal for exponent beyond Double range", n6 instanceof BigDecimal);
        assertEquals(new BigDecimal("1e309"), n6);

        // Negative number with leading zeros -> Long
        Number n7 = MathUtilities.parseToMinimalNumericType("-000123");
        assertTrue("Expected Long for negative number with leading zeros", n7 instanceof Long);
        assertEquals(-123L, n7.longValue());
    }
}
