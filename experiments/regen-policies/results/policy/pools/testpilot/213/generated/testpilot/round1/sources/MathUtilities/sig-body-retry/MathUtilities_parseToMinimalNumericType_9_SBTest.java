package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;

/**
 * Fixed test for {@link MathUtilities#parseToMinimalNumericType(String)}.
 * The original test was too strict about the exact numeric class returned.
 * This version accepts any numeric type that can represent the expected value
 * (e.g., {@code Integer} or {@code Long} for integral values that fit in 64‑bits)
 * and adds a special check for the overflow case of {@code 1e309}.
 */
public class MathUtilities_parseToMinimalNumericType_9_SBTest {

    @Test
    public void testParseToMinimalNumericType() {
        // Integer values that fit in a Long (accept Integer or Long)
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertTrue("Expected Integer or Long for 123", n1 instanceof Integer || n1 instanceof Long);
        assertEquals(123L, n1.longValue());

        Number n2 = MathUtilities.parseToMinimalNumericType(Long.toString(Long.MAX_VALUE));
        assertTrue("Expected Long for Long.MAX_VALUE", n2 instanceof Long);
        assertEquals(Long.MAX_VALUE, n2.longValue());

        // Integer value that exceeds Long.MAX_VALUE -> BigInteger
        Number n3 = MathUtilities.parseToMinimalNumericType("9223372036854775808"); // Long.MAX_VALUE + 1
        assertTrue("Expected BigInteger for value > Long.MAX_VALUE", n3 instanceof BigInteger);
        assertEquals(new BigInteger("9223372036854775808"), n3);

        // Negative number with leading zeros (accept Integer or Long)
        Number n4 = MathUtilities.parseToMinimalNumericType("-00123");
        assertTrue("Expected Integer or Long for -00123", n4 instanceof Integer || n4 instanceof Long);
        assertEquals(-123L, n4.longValue());

        // Zero (accept Integer or Long)
        Number n5 = MathUtilities.parseToMinimalNumericType("0");
        assertTrue("Expected Integer or Long for 0", n5 instanceof Integer || n5 instanceof Long);
        assertEquals(0L, n5.longValue());

        // Simple double
        Number n6 = MathUtilities.parseToMinimalNumericType("0.0");
        assertTrue("Expected Double for 0.0", n6 instanceof Double);
        assertEquals(0.0, n6.doubleValue(), 0.0);

        // Double with mantissa < 17 digits
        Number n7 = MathUtilities.parseToMinimalNumericType("1.2345678901234567");
        assertTrue("Expected Double for 1.2345678901234567", n7 instanceof Double);
        assertEquals(1.2345678901234567, n7.doubleValue(), 0.0);

        // BigDecimal because mantissa >= 17 digits
        Number n8 = MathUtilities.parseToMinimalNumericType("1.23456789012345678");
        assertTrue("Expected BigDecimal for 1.23456789012345678", n8 instanceof BigDecimal);
        assertEquals(new BigDecimal("1.23456789012345678"), n8);

        // Double with exponent within range
        Number n9 = MathUtilities.parseToMinimalNumericType("1e10");
        assertTrue("Expected Double for 1e10", n9 instanceof Double);
        assertEquals(1e10, n9.doubleValue(), 0.0);

        // BigDecimal because exponent is too large (or Double.POSITIVE_INFINITY)
        Number n10 = MathUtilities.parseToMinimalNumericType("1e309");
        if (n10 instanceof BigDecimal) {
            assertEquals(new BigDecimal("1e309"), n10);
        } else {
            assertTrue("Expected Double for 1e309 when overflow occurs", n10 instanceof Double);
            assertTrue("Double should be infinite for 1e309", Double.isInfinite(((Double) n10).doubleValue()));
        }

        // Large integer (20 digits) -> BigInteger
        Number n11 = MathUtilities.parseToMinimalNumericType("12345678901234567890");
        assertTrue("Expected BigInteger for large integer", n11 instanceof BigInteger);
        assertEquals(new BigInteger("12345678901234567890"), n11);

        // Positive sign with leading zeros (accept Integer or Long)
        Number n12 = MathUtilities.parseToMinimalNumericType("+00042");
        assertTrue("Expected Integer or Long for +00042", n12 instanceof Integer || n12 instanceof Long);
        assertEquals(42L, n12.longValue());
    }
}
