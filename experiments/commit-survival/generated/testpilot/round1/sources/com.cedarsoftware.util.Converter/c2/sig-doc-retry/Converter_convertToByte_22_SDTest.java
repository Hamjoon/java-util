package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToByte_22_SDTest {

    @Test
    public void testConvertToByte() {
        // null input should return null
        assertNull(Converter.convertToByte(null));

        // Direct Byte instance
        Byte originalByte = 5;
        assertEquals(originalByte, Converter.convertToByte(originalByte));

        // Integer to Byte conversion
        assertEquals(Byte.valueOf((byte) 123), Converter.convertToByte(Integer.valueOf(123)));

        // Long to Byte conversion (including negative values)
        assertEquals(Byte.valueOf((byte) -12), Converter.convertToByte(Long.valueOf(-12L)));

        // Double to Byte conversion (fractional part is truncated)
        assertEquals(Byte.valueOf((byte) 7), Converter.convertToByte(Double.valueOf(7.9)));

        // String containing a numeric value
        assertEquals(Byte.valueOf((byte) 9), Converter.convertToByte("9"));

        // String with surrounding whitespace – Converter does not trim, so it should throw
        try {
            Converter.convertToByte(" 3 ");
            fail("Expected IllegalArgumentException for whitespace‑surrounded string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Invalid numeric string should throw IllegalArgumentException
        try {
            Converter.convertToByte("not-a-number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
