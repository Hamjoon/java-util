package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToByte_22_STest {

    @Test
    public void testConvertToByte() {
        // null input should return null
        assertNull(Converter.convertToByte(null));

        // Number conversions
        assertEquals(Byte.valueOf((byte) 5), Converter.convertToByte(5));               // Integer
        assertEquals(Byte.valueOf((byte) 44), Converter.convertToByte(300L));          // Long with overflow (300 % 256 = 44)
        assertEquals(Byte.valueOf((byte) -12), Converter.convertToByte(-12.7));        // Double (truncates toward zero)

        // String conversions
        assertEquals(Byte.valueOf((byte) 123), Converter.convertToByte("123"));
        assertEquals(Byte.valueOf((byte) -7), Converter.convertToByte("-7"));

        // Boolean conversions
        assertEquals(Byte.valueOf((byte) 1), Converter.convertToByte(true));
        assertEquals(Byte.valueOf((byte) 0), Converter.convertToByte(false));

        // Character conversion
        assertEquals(Byte.valueOf((byte) 65), Converter.convertToByte('A'));

        // Invalid String should throw IllegalArgumentException
        try {
            Converter.convertToByte("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException ignored) {
            // expected exception
        }
    }
}
