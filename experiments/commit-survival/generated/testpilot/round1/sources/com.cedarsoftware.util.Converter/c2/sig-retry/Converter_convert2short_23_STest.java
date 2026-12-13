package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2short_23_STest {

    @Test
    public void testConvert2short() {
        // direct short
        assertEquals((short) 5, Converter.convert2short((short) 5));

        // numeric types
        assertEquals((short) 123, Converter.convert2short(123));          // Integer
        assertEquals((short) -12, Converter.convert2short(-12L));       // Long
        assertEquals((short) 7, Converter.convert2short(7.9));          // Double (truncates)

        // null should yield the default primitive value (0)
        assertEquals((short) 0, Converter.convert2short(null));

        // booleans
        assertEquals((short) 1, Converter.convert2short(Boolean.TRUE));
        assertEquals((short) 0, Converter.convert2short(Boolean.FALSE));

        // numeric string
        assertEquals((short) 42, Converter.convert2short("42"));

        // non‑numeric string should throw IllegalArgumentException (as per Converter implementation)
        try {
            Converter.convert2short("abc");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
