package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToByte_24_STest {

    @Test
    public void testConvertToByte() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToByte(null));

        // Byte input should be returned unchanged
        Byte fromByte = Converter.convertToByte((byte) 5);
        assertEquals("Byte input should be unchanged", Byte.valueOf((byte) 5), fromByte);

        // Integer input should be converted via narrowing primitive conversion
        Byte fromInt = Converter.convertToByte(Integer.valueOf(123));
        assertEquals("Integer 123 should become (byte)123", Byte.valueOf((byte) 123), fromInt);

        // Long input that overflows a byte should wrap around as per Java casting rules
        Byte fromLong = Converter.convertToByte(Long.valueOf(256L));
        assertEquals("Long 256 should become (byte)0", Byte.valueOf((byte) 0), fromLong);

        // String that represents a valid number should be parsed
        Byte fromString = Converter.convertToByte("42");
        assertEquals("String \"42\" should become (byte)42", Byte.valueOf((byte) 42), fromString);

        // Invalid numeric string should throw IllegalArgumentException (as per Converter implementation)
        try {
            Converter.convertToByte("not-a-number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
