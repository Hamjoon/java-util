package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToByte_22_SBTest {

    @Test
    public void testConvertToByte() {
        // null input should return null
        assertNull(Converter.convertToByte(null));

        // Byte instance should be returned unchanged
        Byte original = Byte.valueOf((byte) 7);
        assertEquals(original, Converter.convertToByte(original));

        // Integer should be converted to Byte (truncating higher bits)
        Integer intVal = Integer.valueOf(123);
        assertEquals(Byte.valueOf((byte) 123), Converter.convertToByte(intVal));

        // Short should be converted to Byte
        Short shortVal = Short.valueOf((short) -12);
        assertEquals(Byte.valueOf((byte) -12), Converter.convertToByte(shortVal));

        // String containing a valid number should be parsed
        assertEquals(Byte.valueOf((byte) 42), Converter.convertToByte("42"));

        // String that cannot be parsed should throw IllegalArgumentException
        try {
            Converter.convertToByte("not-a-number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException e) {
            // Expected exception – test passes
        }
    }
}
