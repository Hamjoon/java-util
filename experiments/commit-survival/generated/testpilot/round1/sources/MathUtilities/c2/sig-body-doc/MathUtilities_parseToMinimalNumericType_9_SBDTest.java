package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;
import java.math.BigDecimal;
import java.math.BigInteger;

public class MathUtilities_parseToMinimalNumericType_9_SBDTest {

    @Test
    public void testParseToMinimalNumericType() {
        // 1. Simple integer within Long range
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertTrue("Expected Long for small integer", n1 instanceof Long);
        assertEquals(123L, n1.longValue());

        // 2. Long.MAX_VALUE should still be a Long
        Number n2 = MathUtilities.parseToMinimalNumericType(Long.toString(Long.MAX_VALUE));
        assertTrue("Expected Long for Long.MAX_VALUE", n2 instanceof Long);
        assertEquals(Long.MAX_VALUE, n2.longValue());

        // 3. Integer outside Long range -> BigInteger
        String beyondLong = Long.MAX_VALUE + "0"; // 92233720368547758070
        Number n3 = MathUtilities.parseToMinimalNumericType(beyondLong);
        assertTrue("Expected BigInteger for value beyond Long range", n3 instanceof BigInteger);
        assertEquals(new BigInteger(beyondLong), n3);

        // 4. Decimal that fits in Double
        Number n4 = MathUtilities.parseToMinimalNumericType("1.23");
        assertTrue("Expected Double for simple decimal", n4 instanceof Double);
        assertEquals(1.23, n4.doubleValue(), 0.0);

        // 5. Decimal with many fractional digits -> BigDecimal
        Number n5 = MathUtilities.parseToMinimalNumericType("1.234567890123456789");
        assertTrue("Expected BigDecimal for high‑precision decimal", n5 instanceof BigDecimal);
        assertEquals(new BigDecimal("1.234567890123456789"), n5);

        // 6. Decimal with exponent beyond Double range -> BigDecimal
        Number n6 = MathUtilities.parseToMinimalNumericType("1e309");
        assertTrue("Expected BigDecimal for exponent > 308", n6 instanceof BigDecimal);
        assertEquals(new BigDecimal("1e309"), n6);

        // 7. Negative number with leading zeros -> Long preserving sign
        Number n7 = MathUtilities.parseToMinimalNumericType("-0000123");
        assertTrue("Expected Long for negative number with leading zeros", n7 instanceof Long);
        assertEquals(-123L, n7.longValue());

        // 8. Positive number with explicit plus sign and leading zeros
        Number n8 = MathUtilities.parseToMinimalNumericType("+0000456");
        assertTrue("Expected Long for positive number with plus sign", n8 instanceof Long);
        assertEquals(456L, n8.longValue());

        // 9. Zero should be parsed as Long 0
        Number n9 = MathUtilities.parseToMinimalNumericType("0");
        assertTrue("Expected Long for zero", n9 instanceof Long);
        assertEquals(0L, n9.longValue());

        // 10. Very small decimal that cannot be represented as Double -> BigDecimal
        Number n10 = MathUtilities.parseToMinimalNumericType("0.0000000000000000000000001");
        assertTrue("Expected BigDecimal for extremely small decimal", n10 instanceof BigDecimal);
        assertEquals(new BigDecimal("0.0000000000000000000000001"), n10);
    }
}
