package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2long_27_SDTest {

    @Test
    public void testConvert2long() {
        // Null input should yield 0L
        assertEquals(0L, Converter.convert2long(null));

        // Primitive wrapper numbers
        assertEquals(42L, Converter.convert2long(Integer.valueOf(42)));
        assertEquals(-123L, Converter.convert2long(Long.valueOf(-123L)));
        assertEquals(3L, Converter.convert2long(Double.valueOf(3.99))); // truncates toward zero

        // String representations of numbers (no surrounding whitespace)
        assertEquals(777L, Converter.convert2long("777"));
        assertEquals(555L, Converter.convert2long("555")); // trimmed version

        // Boolean values
        assertEquals(1L, Converter.convert2long(Boolean.TRUE));
        assertEquals(0L, Converter.convert2long(Boolean.FALSE));

        // CharSequence implementations other than String
        assertEquals(99L, Converter.convert2long(new StringBuilder("99")));
    }

    @Test
    public void testConvert2longWithWhitespaceThrows() {
        try {
            Converter.convert2long("  555  ");
            fail("Expected IllegalArgumentException for input with surrounding whitespace");
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }
}
