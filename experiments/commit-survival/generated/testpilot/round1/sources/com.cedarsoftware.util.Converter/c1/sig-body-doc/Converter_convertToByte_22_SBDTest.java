package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.ConvertException;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToByte_22_SBDTest {

    @Test
    public void testConvertToByte() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToByte(null));

        // Byte input should be returned unchanged
        Byte originalByte = Byte.valueOf((byte) 7);
        assertEquals("Byte input should be returned unchanged", originalByte, Converter.convertToByte(originalByte));

        // Integer input should be converted to Byte (truncating if necessary)
        Integer intVal = Integer.valueOf(123);
        assertEquals("Integer 123 should become (byte)123", Byte.valueOf((byte) 123), Converter.convertToByte(intVal));

        // Long input that overflows the byte range should wrap according to Java casting rules
        Long longVal = Long.valueOf(256L); // 256 == 0 when cast to byte
        assertEquals("Long 256 should become (byte)0", Byte.valueOf((byte) 0), Converter.convertToByte(longVal));

        // Double input should be truncated toward zero
        Double doubleVal = Double.valueOf(12.99);
        assertEquals("Double 12.99 should become (byte)12", Byte.valueOf((byte) 12), Converter.convertToByte(doubleVal));

        // String containing a valid number should be parsed
        String numericString = "42";
        assertEquals("String \"42\" should become (byte)42", Byte.valueOf((byte) 42), Converter.convertToByte(numericString));

        // String containing an invalid number should throw ConvertException
        String invalidString = "not-a-number";
        try {
            Converter.convertToByte(invalidString);
            fail("Converting an invalid numeric string should throw ConvertException");
        } catch (ConvertException expected) {
            // expected path
        }
    }
}
