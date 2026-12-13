package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2short_24_SDTest {

    @Test
    public void testConvert2short() {
        // null should be converted to 0
        assertEquals((short) 0, Converter.convert2short(null));

        // numeric wrapper types
        assertEquals((short) 123, Converter.convert2short(Integer.valueOf(123)));
        assertEquals((short) -200, Converter.convert2short(Long.valueOf(-200L)));
        assertEquals((short) 32767, Converter.convert2short(Short.MAX_VALUE));
        assertEquals((short) -32768, Converter.convert2short(Short.MIN_VALUE));

        // numeric strings (no surrounding whitespace – Converter does not trim)
        assertEquals((short) 45, Converter.convert2short("45"));
        assertEquals((short) 7, Converter.convert2short("7"));

        // boolean values (true → 1, false → 0) – behavior defined by Converter
        assertEquals((short) 1, Converter.convert2short(Boolean.TRUE));
        assertEquals((short) 0, Converter.convert2short(Boolean.FALSE));

        // non‑convertible object should cause an IllegalArgumentException
        try {
            Converter.convert2short(new Object());
            fail("Expected IllegalArgumentException for non‑convertible input");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
