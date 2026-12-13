package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2long_28_STest {

    @Test
    public void testConvert2long() {
        // null should be converted to 0
        assertEquals(0L, Converter.convert2long(null));

        // Direct numeric types
        assertEquals(42L, Converter.convert2long(Long.valueOf(42)));
        assertEquals(7L, Converter.convert2long(Integer.valueOf(7)));
        assertEquals(3L, Converter.convert2long(Double.valueOf(3.9))); // truncates toward zero

        // String containing a valid number
        assertEquals(12345L, Converter.convert2long("12345"));

        // Boolean values
        assertEquals(1L, Converter.convert2long(Boolean.TRUE));
        assertEquals(0L, Converter.convert2long(Boolean.FALSE));

        // Invalid numeric string should throw IllegalArgumentException (as per current Converter implementation)
        try {
            Converter.convert2long("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
