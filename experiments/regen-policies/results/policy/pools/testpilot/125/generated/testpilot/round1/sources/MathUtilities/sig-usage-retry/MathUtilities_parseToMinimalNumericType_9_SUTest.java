package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.math.BigDecimal;

public class MathUtilities_parseToMinimalNumericType_9_SUTest {

    @Test
    public void testParseToMinimalNumericType() {
        // Integer that fits in a Long
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertTrue("Expected Long for small integer", n1 instanceof Long);
        assertEquals(Long.valueOf(123L), n1);

        // Decimal that fits in a Double
        Number n2 = MathUtilities.parseToMinimalNumericType("123.45");
        assertTrue("Expected Double for simple decimal", n2 instanceof Double);
        // Use the double overload of assertEquals with a delta
        assertEquals(123.45, n2.doubleValue(), 0.000001);

        // Very large integer that exceeds Long range -> BigInteger
        Number n3 = MathUtilities.parseToMinimalNumericType("999999999999999999999");
        assertTrue("Expected BigInteger for large integer", n3 instanceof BigInteger);
        assertEquals(new BigInteger("999999999999999999999"), n3);

        // High‑precision decimal that exceeds Double precision -> BigDecimal
        Number n4 = MathUtilities.parseToMinimalNumericType("1.23456789012345678901");
        assertTrue("Expected BigDecimal for high‑precision decimal", n4 instanceof BigDecimal);
        assertEquals(new BigDecimal("1.23456789012345678901"), n4);
    }
}
