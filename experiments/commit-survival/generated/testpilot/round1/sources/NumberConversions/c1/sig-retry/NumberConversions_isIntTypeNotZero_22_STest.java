package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link NumberConversions#isIntTypeNotZero(Object, Converter)}.
 */
public class NumberConversions_isIntTypeNotZero_22_STest {

    @Test
    public void testIsIntTypeNotZero() {
        // Use a real Converter instance – the method under test may rely on it
        // to perform conversions for some numeric types.
        Converter converter = new Converter();

        // Positive (non‑zero) integer types – should return true
        assertTrue(NumberConversions.isIntTypeNotZero(Integer.valueOf(7), converter));
        assertTrue(NumberConversions.isIntTypeNotZero(Long.valueOf(123L), converter));
        assertTrue(NumberConversions.isIntTypeNotZero(Short.valueOf((short) 4), converter));
        assertTrue(NumberConversions.isIntTypeNotZero(Byte.valueOf((byte) -9), converter));
        assertTrue(NumberConversions.isIntTypeNotZero(new java.math.BigInteger("42"), converter));

        // Zero values for integer types – should return false
        assertFalse(NumberConversions.isIntTypeNotZero(Integer.valueOf(0), converter));
        assertFalse(NumberConversions.isIntTypeNotZero(Long.valueOf(0L), converter));
        assertFalse(NumberConversions.isIntTypeNotZero(Short.valueOf((short) 0), converter));
        assertFalse(NumberConversions.isIntTypeNotZero(Byte.valueOf((byte) 0), converter));
        assertFalse(NumberConversions.isIntTypeNotZero(java.math.BigInteger.ZERO, converter));

        // Non‑integer numeric types – should return false
        assertFalse(NumberConversions.isIntTypeNotZero(Double.valueOf(3.14), converter));
        assertFalse(NumberConversions.isIntTypeNotZero(Float.valueOf(2.71f), converter));
        assertFalse(NumberConversions.isIntTypeNotZero(new java.math.BigDecimal("10.0"), converter));

        // Completely unrelated objects – should return false
        assertFalse(NumberConversions.isIntTypeNotZero("123", converter));
        assertFalse(NumberConversions.isIntTypeNotZero(new Object(), converter));
        assertFalse(NumberConversions.isIntTypeNotZero(null, converter));
    }
}
