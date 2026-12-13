package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToByte_23_SBTest {

    @Test
    public void testConvertToByte() {
        // null input should return null
        assertNull("convertToByte(null) should return null", Converter.convertToByte(null));

        // Byte input should be returned unchanged
        Byte originalByte = 42;
        assertEquals("convertToByte(Byte) should return the same Byte", originalByte,
                Converter.convertToByte(originalByte));

        // Integer input should be converted to its byte value (truncation)
        Integer intValue = 300; // 300 = 0x12C -> low 8 bits = 44
        Byte expectedFromInt = Byte.valueOf(intValue.byteValue());
        assertEquals("convertToByte(Integer) should return the low‑order byte", expectedFromInt,
                Converter.convertToByte(intValue));

        // String containing a valid number should be parsed to a Byte
        String numericString = "127";
        Byte expectedFromString = Byte.valueOf((byte)127);
        assertEquals("convertToByte(String) should parse numeric string", expectedFromString,
                Converter.convertToByte(numericString));

        // String containing a number outside the byte range should be clipped to the low‑order byte
        String outOfRangeString = "258"; // 258 = 0x102 -> low 8 bits = 2
        Byte expectedClipped = Byte.valueOf((byte)258);
        assertEquals("convertToByte(String) should clip out‑of‑range values to low‑order byte",
                expectedClipped, Converter.convertToByte(outOfRangeString));
    }
}
