package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#isIntTypeNotZero(Object, Converter)}.
 */
public class NumberConversions_isIntTypeNotZero_22_STest {

    @Test
    public void testIsIntTypeNotZero() {
        // A mock Converter – the method under test does not invoke it for the
        // primitive wrapper / BigInteger cases we are exercising, but we provide
        // it to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Positive (non‑zero) integer types – should return true
        assertTrue(NumberConversions.isIntTypeNotZero(Integer.valueOf(7), mockConverter));
        assertTrue(NumberConversions.isIntTypeNotZero(Long.valueOf(123L), mockConverter));
        assertTrue(NumberConversions.isIntTypeNotZero(Short.valueOf((short) 4), mockConverter));
        assertTrue(NumberConversions.isIntTypeNotZero(Byte.valueOf((byte) -9), mockConverter));
        assertTrue(NumberConversions.isIntTypeNotZero(new java.math.BigInteger("42"), mockConverter));

        // Zero values for integer types – should return false
        assertFalse(NumberConversions.isIntTypeNotZero(Integer.valueOf(0), mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero(Long.valueOf(0L), mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero(Short.valueOf((short) 0), mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero(Byte.valueOf((byte) 0), mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero(java.math.BigInteger.ZERO, mockConverter));

        // Non‑integer numeric types – should return false
        assertFalse(NumberConversions.isIntTypeNotZero(Double.valueOf(3.14), mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero(Float.valueOf(2.71f), mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero(new java.math.BigDecimal("10.0"), mockConverter));

        // Completely unrelated objects – should return false
        assertFalse(NumberConversions.isIntTypeNotZero("123", mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero(new Object(), mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero(null, mockConverter));
    }
}
