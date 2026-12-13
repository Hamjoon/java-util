package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import java.math.BigInteger;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToBigInteger_11_SBTest {

    @Test
    public void testConvertToBigInteger() {
        // null input should return null
        assertNull(Converter.convertToBigInteger(null));

        // Already a BigInteger – should return an equal value
        BigInteger original = new BigInteger("12345678901234567890");
        assertEquals(original, Converter.convertToBigInteger(original));

        // Numeric primitive wrappers
        assertEquals(BigInteger.valueOf(42L), Converter.convertToBigInteger(Long.valueOf(42L)));
        assertEquals(BigInteger.valueOf(-7), Converter.convertToBigInteger(Integer.valueOf(-7)));
        assertEquals(BigInteger.valueOf(3), Converter.convertToBigInteger(Double.valueOf(3.0)));

        // String containing a valid integer representation
        assertEquals(new BigInteger("9876543210"), Converter.convertToBigInteger("9876543210"));

        // Invalid String – should throw IllegalArgumentException (or a subclass)
        try {
            Converter.convertToBigInteger("not a number");
            fail("Expected an IllegalArgumentException for non‑numeric string");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException);
        }
    }
}
