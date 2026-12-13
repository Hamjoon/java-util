package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Tests for {@link MathUtilities#parseToMinimalNumericType(String)}.
 */
public class MathUtilities_parseToMinimalNumericType_9_SDTest {

    @Test
    public void testParseToMinimalNumericType() {
        // 1. Integer within Long range -> Long
        Number n1 = MathUtilities.parseToMinimalNumericType("1234567890");
        assertTrue("Expected Long for small integer", n1 instanceof Long);
        assertEquals(1234567890L, n1.longValue());

        // 2. Negative integer within Long range -> Long
        Number n2 = MathUtilities.parseToMinimalNumericType("-987654321");
        assertTrue("Expected Long for negative integer", n2 instanceof Long);
        assertEquals(-987654321L, n2.longValue());

        // 3. Integer outside Long range -> BigInteger
        String bigIntStr = "9223372036854775808"; // Long.MAX_VALUE + 1
        Number n3 = MathUtilities.parseToMinimalNumericType(bigIntStr);
        assertTrue("Expected BigInteger for overflow integer", n3 instanceof BigInteger);
        assertEquals(new BigInteger(bigIntStr), n3);

        // 4. Decimal that fits in Double -> Double
        Number n4 = MathUtilities.parseToMinimalNumericType("3.1415926535");
        assertTrue("Expected Double for regular decimal", n4 instanceof Double);
        assertEquals(3.1415926535, n4.doubleValue(), 1e-12);

        // 5. Decimal with exponent that fits in Double -> Double
        Number n5 = MathUtilities.parseToMinimalNumericType("1.23e4");
        assertTrue("Expected Double for scientific notation", n5 instanceof Double);
        assertEquals(12300.0, n5.doubleValue(), 1e-6);

        // 6. Decimal that exceeds Double precision -> BigDecimal
        String bigDecStr = "0.1234567890123456789012345678901234567890";
        Number n6 = MathUtilities.parseToMinimalNumericType(bigDecStr);
        assertTrue("Expected BigDecimal for high‑precision decimal", n6 instanceof BigDecimal);
        assertEquals(new BigDecimal(bigDecStr), n6);

        // 7. Very large integer with leading zeros -> BigInteger (leading zeros ignored)
        String leadingZeroInt = "0009223372036854775808";
        Number n7 = MathUtilities.parseToMinimalNumericType(leadingZeroInt);
        assertTrue("Expected BigInteger for large integer with leading zeros", n7 instanceof BigInteger);
        assertEquals(new BigInteger("9223372036854775808"), n7);

        // 8. Zero as integer -> Long (zero fits in Long)
        Number n8 = MathUtilities.parseToMinimalNumericType("0");
        assertTrue("Expected Long for zero", n8 instanceof Long);
        assertEquals(0L, n8.longValue());

        // 9. Negative decimal within Double range -> Double
        Number n9 = MathUtilities.parseToMinimalNumericType("-2.71828");
        assertTrue("Expected Double for negative decimal", n9 instanceof Double);
        assertEquals(-2.71828, n9.doubleValue(), 1e-12);
    }
}
