package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;

public class MathUtilities_parseToMinimalNumericType_9_SBTest {

    @Test
    public void testParseToMinimalNumericType() {
        // Integer with leading zeros -> Long
        Number n1 = MathUtilities.parseToMinimalNumericType("00123");
        assertTrue("Expected Long for '00123'", n1 instanceof Long);
        assertEquals(123L, n1.longValue());

        // Negative integer with leading zeros -> Long
        Number n2 = MathUtilities.parseToMinimalNumericType("-000456");
        assertTrue("Expected Long for '-000456'", n2 instanceof Long);
        assertEquals(-456L, n2.longValue());

        // Integer just beyond Long.MAX_VALUE -> BigInteger
        Number n3 = MathUtilities.parseToMinimalNumericType("9223372036854775808");
        assertTrue("Expected BigInteger for value > Long.MAX_VALUE", n3 instanceof BigInteger);
        assertEquals(new BigInteger("9223372036854775808"), n3);

        // Simple decimal -> Double
        Number n4 = MathUtilities.parseToMinimalNumericType("1.23");
        assertTrue("Expected Double for '1.23'", n4 instanceof Double);
        assertEquals(1.23, n4.doubleValue(), 0.0);

        // Decimal with 16 mantissa digits -> Double
        Number n5 = MathUtilities.parseToMinimalNumericType("1.234567890123456");
        assertTrue("Expected Double for 16‑digit mantissa", n5 instanceof Double);
        assertEquals(1.234567890123456, n5.doubleValue(), 0.0);

        // Decimal with 17 mantissa digits -> BigDecimal
        Number n6 = MathUtilities.parseToMinimalNumericType("1.2345678901234567");
        assertTrue("Expected BigDecimal for 17‑digit mantissa", n6 instanceof BigDecimal);
        assertEquals(new BigDecimal("1.2345678901234567"), n6);

        // Exponent within Double range -> Double
        Number n7 = MathUtilities.parseToMinimalNumericType("1e10");
        assertTrue("Expected Double for exponent 10", n7 instanceof Double);
        assertEquals(1e10, n7.doubleValue(), 0.0);

        // Exponent beyond Double range -> BigDecimal
        Number n8 = MathUtilities.parseToMinimalNumericType("1e309");
        assertTrue("Expected BigDecimal for exponent 309", n8 instanceof BigDecimal);
        assertEquals(new BigDecimal("1e309"), n8);

        // Positive sign with leading zeros and decimal -> Double
        Number n9 = MathUtilities.parseToMinimalNumericType("+0000.001");
        assertTrue("Expected Double for '+0000.001'", n9 instanceof Double);
        assertEquals(0.001, n9.doubleValue(), 0.0);
    }
}
