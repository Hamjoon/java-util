package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToByte_24_SBTest {

    @Test
    public void testConvertToByte() {
        // null input should return null
        assertNull(Converter.convertToByte(null));

        // Byte input should be returned unchanged
        Byte originalByte = 5;
        assertEquals(originalByte, Converter.convertToByte(originalByte));

        // Integer input should be converted to its byte value (truncation)
        Integer intValue = 123;
        assertEquals(Byte.valueOf(intValue.byteValue()), Converter.convertToByte(intValue));

        // Double input should be converted to its byte value (truncation)
        Double doubleValue = 9.9;
        assertEquals(Byte.valueOf(doubleValue.byteValue()), Converter.convertToByte(doubleValue));

        // String containing a numeric value should be parsed to a Byte
        assertEquals(Byte.valueOf((byte) 7), Converter.convertToByte("7"));

        // String that cannot be parsed as a number should cause an exception
        try {
            Converter.convertToByte("not-a-number");
            fail("Expected an exception when converting a non‑numeric String to Byte");
        } catch (Exception ignored) {
            // Expected path – any exception type is acceptable for this test
        }
    }
}
