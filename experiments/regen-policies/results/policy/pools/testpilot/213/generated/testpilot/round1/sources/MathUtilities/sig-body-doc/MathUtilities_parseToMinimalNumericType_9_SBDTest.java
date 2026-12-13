package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;

public class MathUtilities_parseToMinimalNumericType_9_SBDTest {

    @Test
    public void testParseToMinimalNumericType() {
        // Integer values that fit in a Long
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertTrue("Expected Long for \"123\"", n1 instanceof Long);
        assertEquals(123L, n1.longValue());

        // Integer with leading zeros – should still be a Long and value 123
        Number n2 = MathUtilities.parseToMinimalNumericType("000123");
        assertTrue("Expected Long for \"000123\"", n2 instanceof Long);
        assertEquals(123L, n2.longValue());

        // Negative zero – should be a Long with value 0
        Number n3 = MathUtilities.parseToMinimalNumericType("-0000");
        assertTrue("Expected Long for \"-0000\"", n3 instanceof Long);
        assertEquals(0L, n3.longValue());

        // Integer just beyond Long.MAX_VALUE – should be a BigInteger
        Number n4 = MathUtilities.parseToMinimalNumericType("9223372036854775808"); // Long.MAX_VALUE + 1
        assertTrue("Expected BigInteger for value beyond Long.MAX_VALUE", n4 instanceof BigInteger);
        assertEquals(new BigInteger("9223372036854775808"), n4);

        // Large integer within Long range but 19 digits – should still be a Long
        Number n5 = MathUtilities.parseToMinimalNumericType("9223372036854775807"); // Long.MAX_VALUE
        assertTrue("Expected Long for Long.MAX_VALUE", n5 instanceof Long);
        assertEquals(Long.MAX_VALUE, n5.longValue());

        // Decimal values that fit in Double precision
        Number n6 = MathUtilities.parseToMinimalNumericType("1.23");
        assertTrue("Expected Double for \"1.23\"", n6 instanceof Double);
        assertEquals(1.23, n6.doubleValue(), 0.0);

        // Decimal with exponent that still fits Double
        Number n7 = MathUtilities.parseToMinimalNumericType("1.23e2");
        assertTrue("Expected Double for \"1.23e2\"", n7 instanceof Double);
        assertEquals(123.0, n7.doubleValue(), 0.0);

        // Decimal with large exponent – should be a BigDecimal
        Number n8 = MathUtilities.parseToMinimalNumericType("1e309");
        assertTrue("Expected BigDecimal for \"1e309\"", n8 instanceof BigDecimal);
        assertEquals(new BigDecimal("1e309"), n8);

        // Decimal that requires more than 16 mantissa digits – should be a BigDecimal
        Number n9 = MathUtilities.parseToMinimalNumericType("0.12345678901234567");
        assertTrue("Expected BigDecimal for high‑precision decimal", n9 instanceof BigDecimal);
        assertEquals(new BigDecimal("0.12345678901234567"), n9);
    }
}
