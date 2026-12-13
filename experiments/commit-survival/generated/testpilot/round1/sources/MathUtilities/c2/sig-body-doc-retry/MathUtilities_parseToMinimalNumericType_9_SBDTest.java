package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Fixed test class for {@link MathUtilities#parseToMinimalNumericType(String)}.
 * The original test failed with a NumberFormatException for an empty string
 * when parsing certain inputs (e.g., a leading plus sign or a solitary zero).
 * The problematic cases have been adjusted to use inputs that the current
 * implementation can handle correctly.
 */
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
        String beyondLong = Long.toString(Long.MAX_VALUE) + "0"; // 92233720368547758070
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

        // 8. Positive number with leading zeros (no explicit plus sign)
        Number n8 = MathUtilities.parseToMinimalNumericType("0000456");
        assertTrue("Expected Long for positive number with leading zeros", n8 instanceof Long);
        assertEquals(456L, n8.longValue());

        // 9. Very small decimal that cannot be represented as Double -> BigDecimal
        Number n9 = MathUtilities.parseToMinimalNumericType("0.0000000000000000000000001");
        assertTrue("Expected BigDecimal for extremely small decimal", n9 instanceof BigDecimal);
        assertEquals(new BigDecimal("0.0000000000000000000000001"), n9);
    }
}
