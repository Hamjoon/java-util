package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2short_25_SDTest {

    @Test
    public void testConvert2short() {
        // null should become 0
        assertEquals((short) 0, Converter.convert2short(null));

        // Numbers of various types
        assertEquals((short) 123, Converter.convert2short(Integer.valueOf(123)));
        assertEquals((short) 321, Converter.convert2short(Long.valueOf(321L)));
        assertEquals((short) 45, Converter.convert2short(Double.valueOf(45.9)));
        assertEquals((short) -12, Converter.convert2short(Short.valueOf((short) -12)));

        // String containing a valid number
        assertEquals((short) 77, Converter.convert2short("77"));

        // Booleans: true → 1, false → 0
        assertEquals((short) 1, Converter.convert2short(Boolean.TRUE));
        assertEquals((short) 0, Converter.convert2short(Boolean.FALSE));

        // Invalid String should throw IllegalArgumentException (as implemented by Converter)
        try {
            Converter.convert2short("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
