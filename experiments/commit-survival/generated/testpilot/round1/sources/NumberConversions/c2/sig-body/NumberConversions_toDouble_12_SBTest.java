package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.math.BigInteger;

public class NumberConversions_toDouble_12_SBTest {

    @Test
    public void testToDouble() {
        // Integer
        assertEquals(42.0, NumberConversions.toDouble(Integer.valueOf(42), null), 0.0);
        // Long
        assertEquals(1234567890123L, NumberConversions.toDouble(Long.valueOf(1234567890123L), null), 0.0);
        // Float
        assertEquals(3.14f, NumberConversions.toDouble(Float.valueOf(3.14f), null), 0.0);
        // Double
        assertEquals(2.71828, NumberConversions.toDouble(Double.valueOf(2.71828), null), 0.0);
        // BigDecimal
        assertEquals(1.23, NumberConversions.toDouble(new BigDecimal("1.23"), null), 0.0);
        // BigInteger
        assertEquals(9876543210.0, NumberConversions.toDouble(new BigInteger("9876543210"), null), 0.0);

        // Non‑Number should cause ClassCastException
        try {
            NumberConversions.toDouble("not a number", null);
            fail("Expected ClassCastException for non‑Number input");
        } catch (ClassCastException expected) {
            // expected
        }

        // Null should cause NullPointerException
        try {
            NumberConversions.toDouble(null, null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
