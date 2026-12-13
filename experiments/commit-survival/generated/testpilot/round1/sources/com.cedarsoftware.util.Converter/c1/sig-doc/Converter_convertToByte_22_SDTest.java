package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToByte_22_SDTest {

    @Test
    public void testConvertToByte() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToByte(null));

        // Byte input should be returned unchanged
        Byte originalByte = 7;
        assertEquals("Byte input should be returned unchanged", originalByte, Converter.convertToByte(originalByte));

        // Integer input should be converted to Byte (truncating higher bits)
        Integer intValue = 120;
        assertEquals("Integer should be converted to Byte", Byte.valueOf(intValue.byteValue()), Converter.convertToByte(intValue));

        // String containing a numeric value should be parsed to Byte
        String numericString = "-12";
        assertEquals("Numeric String should be parsed to Byte", Byte.valueOf((byte) -12), Converter.convertToByte(numericString));

        // Non‑numeric String should cause a conversion exception
        try {
            Converter.convertToByte("not-a-number");
            fail("Expected an exception when converting a non‑numeric String to Byte");
        } catch (Exception e) {
            // The exact exception type may vary (IllegalArgumentException, NumberFormatException, etc.)
            assertTrue("Exception should be a kind of IllegalArgumentException or NumberFormatException",
                    e instanceof IllegalArgumentException || e instanceof NumberFormatException);
        }
    }
}
