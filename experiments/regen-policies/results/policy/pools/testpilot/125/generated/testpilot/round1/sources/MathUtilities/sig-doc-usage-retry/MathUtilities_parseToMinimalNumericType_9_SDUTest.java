package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.math.BigDecimal;

public class MathUtilities_parseToMinimalNumericType_9_SDUTest {

    @Test
    public void testParseToMinimalNumericType() {
        // Integer within Long range → Long
        Number n1 = MathUtilities.parseToMinimalNumericType("123");
        assertTrue("Expected Long for small integer", n1 instanceof Long);
        assertEquals(123L, n1.longValue());

        // Decimal within Double precision → Double
        Number n2 = MathUtilities.parseToMinimalNumericType("123.45");
        assertTrue("Expected Double for simple decimal", n2 instanceof Double);
        assertEquals(123.45, n2.doubleValue(), 0.000001);

        // Large integer beyond Long → BigInteger
        Number n3 = MathUtilities.parseToMinimalNumericType("999999999999999999999");
        assertTrue("Expected BigInteger for huge integer", n3 instanceof BigInteger);
        assertEquals(new BigInteger("999999999999999999999"), n3);

        // High‑precision decimal → BigDecimal
        Number n4 = MathUtilities.parseToMinimalNumericType("1.23456789012345678901");
        assertTrue("Expected BigDecimal for high‑precision decimal", n4 instanceof BigDecimal);
        assertEquals(new BigDecimal("1.23456789012345678901"), n4);

        // Null argument → NullPointerException (as current implementation throws NPE)
        try {
            MathUtilities.parseToMinimalNumericType(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected
        }

        // Non‑numeric string → NumberFormatException
        try {
            MathUtilities.parseToMinimalNumericType("notANumber");
            fail("Expected NumberFormatException for non‑numeric input");
        } catch (NumberFormatException expected) {
            // expected
        }
    }
}
