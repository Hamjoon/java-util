package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.math.BigDecimal;

public class MathUtilities_parseToMinimalNumericType_9_SBDTest {

    @Test
    public void testParseToMinimalNumericType() {
        // 1. Simple integer fits in Long
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertTrue("Expected Long for \"123\"", n1 instanceof Long);
        assertEquals(123L, n1.longValue());

        // 2. Negative integer with leading zeros – still Long
        Number n2 = MathUtilities.parseToMinimalNumericType("-00123");
        assertTrue("Expected Long for \"-00123\"", n2 instanceof Long);
        assertEquals(-123L, n2.longValue());

        // 3. Integer outside Long range – should be BigInteger
        String bigIntStr = "999999999999999999999"; // 21 digits, > Long.MAX_VALUE
        Number n3 = MathUtilities.parseToMinimalNumericType(bigIntStr);
        assertTrue("Expected BigInteger for a value larger than Long", n3 instanceof BigInteger);
        assertEquals(new BigInteger(bigIntStr), n3);

        // 4. Decimal that fits in Double precision
        Number n4 = MathUtilities.parseToMinimalNumericType("1.23");
        assertTrue("Expected Double for \"1.23\"", n4 instanceof Double);
        assertEquals(1.23, n4.doubleValue(), 0.0);

        // 5. Decimal with a huge exponent – should be BigDecimal
        Number n5 = MathUtilities.parseToMinimalNumericType("1e309");
        assertTrue("Expected BigDecimal for exponent > 308", n5 instanceof BigDecimal);
        assertEquals(new BigDecimal("1e309"), n5);

        // 6. Decimal with many mantissa digits – should be BigDecimal
        Number n6 = MathUtilities.parseToMinimalNumericType("0.12345678901234567");
        assertTrue("Expected BigDecimal for many mantissa digits", n6 instanceof BigDecimal);
        assertEquals(new BigDecimal("0.12345678901234567"), n6);
    }
}
