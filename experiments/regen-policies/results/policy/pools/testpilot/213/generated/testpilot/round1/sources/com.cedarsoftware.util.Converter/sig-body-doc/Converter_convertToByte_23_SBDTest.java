package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToByte_23_SBDTest {

    @Test
    public void testConvertToByte() {
        // null input should return null
        assertNull(Converter.convertToByte(null));

        // Byte input should be returned unchanged
        Byte originalByte = Byte.valueOf((byte) 10);
        assertEquals(originalByte, Converter.convertToByte(originalByte));

        // Integer within byte range should be converted correctly
        Integer intValue = Integer.valueOf(5);
        assertEquals(Byte.valueOf((byte) 5), Converter.convertToByte(intValue));

        // Numeric String should be parsed to Byte
        String numericString = "12";
        assertEquals(Byte.valueOf((byte) 12), Converter.convertToByte(numericString));

        // Non‑numeric String should cause a conversion exception
        try {
            Converter.convertToByte("abc");
            fail("Expected an exception when converting a non‑numeric String to Byte");
        } catch (Exception ignored) {
            // Expected path – any exception indicates conversion failed as intended
        }
    }
}
