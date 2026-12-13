package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToByte_22_SBDTest {

    @Test
    public void testConvertToByte() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToByte(null));

        // Byte input should be returned unchanged
        Byte originalByte = 10;
        assertEquals("Byte input should be unchanged", originalByte, Converter.convertToByte(originalByte));

        // Integer input should be converted using Number.byteValue()
        Integer intValue = 123;
        assertEquals("Integer 123 should convert to (byte)123", Byte.valueOf((byte) 123), Converter.convertToByte(intValue));

        // Long input that overflows the byte range should wrap according to byteValue()
        Long longValue = 200L; // 200 - 256 = -56
        assertEquals("Long 200 should convert to (byte)-56", Byte.valueOf((byte) 200), Converter.convertToByte(longValue));

        // Double input should be truncated to the byte value
        Double doubleValue = 12.9;
        assertEquals("Double 12.9 should convert to (byte)12", Byte.valueOf((byte) 12), Converter.convertToByte(doubleValue));

        // String numeric input should be parsed as a byte
        String numericString = "45";
        assertEquals("String \"45\" should convert to (byte)45", Byte.valueOf((byte) 45), Converter.convertToByte(numericString));
    }
}
