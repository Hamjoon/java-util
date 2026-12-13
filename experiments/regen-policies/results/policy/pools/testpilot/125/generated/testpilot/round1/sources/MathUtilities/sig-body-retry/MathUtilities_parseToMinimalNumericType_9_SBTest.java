package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;

public class MathUtilities_parseToMinimalNumericType_9_SBTest {

    @Test
    public void testParseToMinimalNumericType() {
        // Simple integer within Long range
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertTrue("Expected Long for \"123\"", n1 instanceof Long);
        assertEquals(123L, n1.longValue());

        // Integer with leading zeros and negative sign
        Number n2 = MathUtilities.parseToMinimalNumericType("-00123");
        assertTrue("Expected Long for \"-00123\"", n2 instanceof Long);
        assertEquals(-123L, n2.longValue());

        // Positive sign with leading zeros
        Number n3 = MathUtilities.parseToMinimalNumericType("+00042");
        assertTrue("Expected Long for \"+00042\"", n3 instanceof Long);
        assertEquals(42L, n3.longValue());

        // Long.MAX_VALUE should stay a Long
        Number n4 = MathUtilities.parseToMinimalNumericType("9223372036854775807");
        assertTrue("Expected Long for Long.MAX_VALUE", n4 instanceof Long);
        assertEquals(Long.MAX_VALUE, n4.longValue());

        // Just above Long.MAX_VALUE should become BigInteger
        Number n5 = MathUtilities.parseToMinimalNumericType("9223372036854775808");
        assertTrue("Expected BigInteger for value > Long.MAX_VALUE", n5 instanceof BigInteger);
        assertEquals(new BigInteger("9223372036854775808"), n5);

        // Simple decimal should be Double
        Number n6 = MathUtilities.parseToMinimalNumericType("0.123");
        assertTrue("Expected Double for \"0.123\"", n6 instanceof Double);
        assertEquals(0.123, n6.doubleValue(), 1e-12);

        // Decimal with 16 mantissa digits should be BigDecimal (mantissaSize >= 16)
        Number n7 = MathUtilities.parseToMinimalNumericType("1.2345678901234567");
        assertTrue("Expected BigDecimal for 16‑digit mantissa", n7 instanceof BigDecimal);
        assertEquals(new BigDecimal("1.2345678901234567"), n7);

        // Decimal with 17 mantissa digits should be BigDecimal (mantissaSize >= 17)
        Number n8 = MathUtilities.parseToMinimalNumericType("1.23456789012345678");
        assertTrue("Expected BigDecimal for 17‑digit mantissa", n8 instanceof BigDecimal);
        assertEquals(new BigDecimal("1.23456789012345678"), n8);

        // Exponent within safe double range should be Double
        Number n9 = MathUtilities.parseToMinimalNumericType("1e5");
        assertTrue("Expected Double for exponent 5", n9 instanceof Double);
        assertEquals(1e5, n9.doubleValue(), 1e-6);

        // Exponent beyond double range should be BigDecimal
        Number n10 = MathUtilities.parseToMinimalNumericType("1e309");
        assertTrue("Expected BigDecimal for exponent 309", n10 instanceof BigDecimal);
        assertEquals(new BigDecimal("1e309"), n10);
    }
}
