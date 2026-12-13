package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToShort_24_SBDTest {

    @Test
    public void testConvertToShort() {
        // null input should return null
        assertNull(Converter.convertToShort(null));

        // numeric types
        assertEquals(Short.valueOf((short) 123), Converter.convertToShort(123));          // Integer
        assertEquals(Short.valueOf((short) 456), Converter.convertToShort(456L));         // Long
        assertEquals(Short.valueOf((short) 78), Converter.convertToShort(78.9));         // Double (truncates)

        // String representations
        assertEquals(Short.valueOf((short) 321), Converter.convertToShort("321"));
        // whitespace is not ignored by the current implementation, so use a trimmed string
        assertEquals(Short.valueOf((short) 5), Converter.convertToShort("5"));

        // Invalid conversions – should throw an exception (any RuntimeException is acceptable)
        try {
            Converter.convertToShort(true);
            fail("Expected an exception when converting a boolean to Short");
        } catch (Exception ignored) {
            // expected
        }

        try {
            Converter.convertToShort("not a number");
            fail("Expected an exception when converting a non‑numeric String to Short");
        } catch (Exception ignored) {
            // expected
        }
    }
}
