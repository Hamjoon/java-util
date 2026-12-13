package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.math.BigInteger;

public class MathUtilities_parseToMinimalNumericType_9_SBDUTest {

    @Test
    public void testParseToMinimalNumericType() {
        // Integer within Long range
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertTrue("Expected Long for small integer", n1 instanceof Long);
        assertEquals(123L, n1.longValue());

        // Integer with leading zeros and explicit plus sign
        Number n1b = MathUtilities.parseToMinimalNumericType("+000123");
        assertTrue("Expected Long for '+000123'", n1b instanceof Long);
        assertEquals(123L, n1b.longValue());

        // Negative zero (should be Long 0)
        Number nZero = MathUtilities.parseToMinimalNumericType("-0");
        assertTrue("Expected Long for '-0'", nZero instanceof Long);
        assertEquals(0L, nZero.longValue());

        // Large integer outside Long range -> BigInteger
        String bigIntStr = "999999999999999999999";
        Number n3 = MathUtilities.parseToMinimalNumericType(bigIntStr);
        assertTrue("Expected BigInteger for large integer", n3 instanceof BigInteger);
        assertEquals(new BigInteger(bigIntStr), n3);

        // Edge of Long range (Long.MAX_VALUE) -> Long
        Number nLongMax = MathUtilities.parseToMinimalNumericType(Long.toString(Long.MAX_VALUE));
        assertTrue("Expected Long for Long.MAX_VALUE", nLongMax instanceof Long);
        assertEquals(Long.MAX_VALUE, nLongMax.longValue());

        // Just beyond Long range -> BigInteger
        Number nBeyondLong = MathUtilities.parseToMinimalNumericType(Long.toString(Long.MAX_VALUE) + "0");
        assertTrue("Expected BigInteger for value beyond Long.MAX_VALUE", nBeyondLong instanceof BigInteger);
        assertEquals(new BigInteger(Long.toString(Long.MAX_VALUE) + "0"), nBeyondLong);

        // Decimal within Double precision
        Number n2 = MathUtilities.parseToMinimalNumericType("123.45");
        assertTrue("Expected Double for simple decimal", n2 instanceof Double);
        assertEquals(123.45, n2.doubleValue(), 0.0);

        // Decimal with exponent that fits Double precision
        Number nExpDouble = MathUtilities.parseToMinimalNumericType("1e307");
        assertTrue("Expected Double for exponent 1e307", nExpDouble instanceof Double);
        assertEquals(1e307, nExpDouble.doubleValue(), 0.0);

        // Decimal with exponent that exceeds Double precision -> BigDecimal
        Number nExpBig = MathUtilities.parseToMinimalNumericType("1e308");
        assertTrue("Expected BigDecimal for exponent 1e308", nExpBig instanceof BigDecimal);
        assertEquals(new BigDecimal("1e308"), nExpBig);

        // High‑precision decimal -> BigDecimal
        String highPrec = "1.23456789012345678901";
        Number n4 = MathUtilities.parseToMinimalNumericType(highPrec);
        assertTrue("Expected BigDecimal for high‑precision decimal", n4 instanceof BigDecimal);
        assertEquals(new BigDecimal(highPrec), n4);
    }
}
