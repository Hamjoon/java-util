package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.math.BigInteger;

public class MathUtilities_parseToMinimalNumericType_9_SBDTest {

    @Test
    public void testParseToMinimalNumericType() {
        // 1. Long values within the Long range
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertTrue("Expected Long for \"123\"", n1 instanceof Long);
        assertEquals(123L, n1.longValue());

        Number n2 = MathUtilities.parseToMinimalNumericType(Long.toString(Long.MAX_VALUE));
        assertTrue("Expected Long for Long.MAX_VALUE", n2 instanceof Long);
        assertEquals(Long.MAX_VALUE, n2.longValue());

        // 2. Values that exceed Long range should become BigInteger
        Number n3 = MathUtilities.parseToMinimalNumericType("9223372036854775808"); // Long.MAX_VALUE + 1
        assertTrue("Expected BigInteger for value > Long.MAX_VALUE", n3 instanceof BigInteger);
        assertEquals(new BigInteger("9223372036854775808"), n3);

        Number n4 = MathUtilities.parseToMinimalNumericType("-9223372036854775809"); // Long.MIN_VALUE - 1
        assertTrue("Expected BigInteger for value < Long.MIN_VALUE", n4 instanceof BigInteger);
        assertEquals(new BigInteger("-9223372036854775809"), n4);

        // 3. Simple decimal values that fit in a Double
        Number n5 = MathUtilities.parseToMinimalNumericType("1.23");
        assertTrue("Expected Double for \"1.23\"", n5 instanceof Double);
        assertEquals(1.23, n5.doubleValue(), 0.0);

        // 4. Decimal with exponent that still fits in Double range
        Number n6 = MathUtilities.parseToMinimalNumericType("1.23e2");
        assertTrue("Expected Double for \"1.23e2\"", n6 instanceof Double);
        assertEquals(123.0, n6.doubleValue(), 0.0);

        // 5. Decimal with many mantissa digits – should become BigDecimal
        Number n7 = MathUtilities.parseToMinimalNumericType("1.23456789012345678");
        assertTrue("Expected BigDecimal for many mantissa digits", n7 instanceof BigDecimal);
        assertEquals(new BigDecimal("1.23456789012345678"), n7);

        // 6. Decimal with exponent outside Double range – should become BigDecimal
        Number n8 = MathUtilities.parseToMinimalNumericType("1e309");
        assertTrue("Expected BigDecimal for exponent > 308", n8 instanceof BigDecimal);
        assertEquals(new BigDecimal("1e309"), n8);
    }
}
