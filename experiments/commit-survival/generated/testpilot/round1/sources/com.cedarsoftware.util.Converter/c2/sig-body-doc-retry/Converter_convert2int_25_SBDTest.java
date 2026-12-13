package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2int_25_SBDTest {

    @Test
    public void testConvert2int() {
        // null should be converted to 0
        assertEquals(0, Converter.convert2int(null));

        // direct numeric types
        assertEquals(5, Converter.convert2int(Integer.valueOf(5)));
        assertEquals(9, Converter.convert2int(Long.valueOf(9L)));
        // double is truncated toward zero
        assertEquals(12, Converter.convert2int(Double.valueOf(12.9)));

        // numeric string
        assertEquals(7, Converter.convert2int("7"));

        // string with surrounding whitespace is NOT considered a valid int representation
        try {
            Converter.convert2int("  42  ");
            fail("Expected IllegalArgumentException for whitespace‑surrounded numeric string");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // boolean conversion (true → 1, false → 0)
        assertEquals(1, Converter.convert2int(Boolean.TRUE));
        assertEquals(0, Converter.convert2int(Boolean.FALSE));

        // non‑convertible object should raise an IllegalArgumentException
        try {
            Converter.convert2int(new Object());
            fail("Expected IllegalArgumentException for non‑convertible object");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
