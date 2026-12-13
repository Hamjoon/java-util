package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToByte_22_SBTest {

    @Test
    public void testConvertToByte() {
        // null input should return null
        assertNull("null should convert to null", Converter.convertToByte(null));

        // Byte input should return the same value
        Byte originalByte = Byte.valueOf((byte) 10);
        assertEquals("Byte instance should be returned unchanged", originalByte,
                Converter.convertToByte(originalByte));

        // Integer input should be converted to its byte representation
        Integer intValue = Integer.valueOf(20);
        assertEquals("Integer should be converted to Byte", Byte.valueOf(intValue.byteValue()),
                Converter.convertToByte(intValue));

        // String numeric input should be parsed to Byte
        String numericString = "30";
        assertEquals("String numeric should be parsed to Byte", Byte.valueOf((byte) 30),
                Converter.convertToByte(numericString));

        // A non‑numeric String should cause a conversion exception (runtime)
        try {
            Converter.convertToByte("not-a-number");
            fail("Expected an exception when converting a non‑numeric String to Byte");
        } catch (Exception e) {
            // Expected path – any exception indicates the conversion failed as intended
            assertTrue("Exception should be a runtime conversion exception",
                    e instanceof RuntimeException);
        }
    }
}
