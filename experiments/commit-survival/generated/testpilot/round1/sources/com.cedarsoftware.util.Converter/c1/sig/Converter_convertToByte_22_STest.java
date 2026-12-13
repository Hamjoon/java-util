package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converter#convertToByte(Object)}.
 */
public class Converter_convertToByte_22_STest {

    @Test
    public void testConvertToByte() {
        // null input should return null
        assertNull("null should convert to null", Converter.convertToByte(null));

        // Byte input should be returned unchanged
        Byte originalByte = 10;
        assertEquals("Byte instance should be returned unchanged", originalByte, Converter.convertToByte(originalByte));

        // Integer input should be converted to a Byte (truncating if necessary)
        Integer intValue = 123;
        assertEquals("Integer should be converted to Byte", Byte.valueOf((byte) 123), Converter.convertToByte(intValue));

        // String containing a valid number should be parsed to Byte
        assertEquals("String \"7\" should be parsed to Byte 7", Byte.valueOf((byte) 7), Converter.convertToByte("7"));

        // String that cannot be parsed should result in a RuntimeException (NumberFormatException wrapped)
        try {
            Converter.convertToByte("not-a-number");
            fail("Expected an exception when converting a non‑numeric String");
        } catch (Exception e) {
            // The exact exception type may vary (NumberFormatException, IllegalArgumentException, etc.)
            // We only assert that it is a RuntimeException.
            assertThat("Exception should be a RuntimeException", e, Matchers.instanceOf(RuntimeException.class));
        }
    }
}
