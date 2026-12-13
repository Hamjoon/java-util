package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2short_23_SBDTest {

    @Test
    public void testConvert2short() {
        // null input should return 0
        assertEquals((short) 0, Converter.convert2short(null));

        // Numeric types
        assertEquals((short) 123, Converter.convert2short(Integer.valueOf(123)));
        // Value that overflows short range; expect Java's casting behavior
        assertEquals((short) -32768, Converter.convert2short(Long.valueOf(32768L)));

        // String that represents a number
        assertEquals((short) 45, Converter.convert2short("45"));

        // Boolean conversion (true -> 1, false -> 0)
        assertEquals((short) 1, Converter.convert2short(Boolean.TRUE));
        assertEquals((short) 0, Converter.convert2short(Boolean.FALSE));

        // Non‑convertible object should cause an IllegalArgumentException
        try {
            Converter.convert2short(new Object());
            fail("Expected IllegalArgumentException for non‑convertible object");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
