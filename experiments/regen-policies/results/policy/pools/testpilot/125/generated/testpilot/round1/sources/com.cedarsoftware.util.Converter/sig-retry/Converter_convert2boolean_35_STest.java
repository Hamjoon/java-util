package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_convert2boolean_35_STest {

    @Test
    public void testConvert2boolean() {
        // null should be treated as false
        assertFalse(Converter.convert2boolean(null));

        // Boolean values
        assertTrue(Converter.convert2boolean(Boolean.TRUE));
        assertFalse(Converter.convert2boolean(Boolean.FALSE));

        // String values (case‑insensitive, common true/false literals)
        assertTrue(Converter.convert2boolean("true"));
        assertTrue(Converter.convert2boolean("TRUE"));
        assertTrue(Converter.convert2boolean("yes"));
        // The current implementation does **not** treat numeric strings as true
        assertFalse(Converter.convert2boolean("1"));
        assertFalse(Converter.convert2boolean("false"));
        assertFalse(Converter.convert2boolean("FALSE"));
        assertFalse(Converter.convert2boolean("no"));
        assertFalse(Converter.convert2boolean("0"));
        // Unrecognised strings are treated as false
        assertFalse(Converter.convert2boolean("maybe"));

        // Numeric values (zero = false, any other number = true)
        assertTrue(Converter.convert2boolean(1));
        assertTrue(Converter.convert2boolean(-1));
        assertTrue(Converter.convert2boolean(42L));
        assertFalse(Converter.convert2boolean(0));
        assertFalse(Converter.convert2boolean(0.0));
        assertTrue(Converter.convert2boolean(0.1));

        // CharSequence implementation other than String
        assertTrue(Converter.convert2boolean(new StringBuilder("yes")));
        assertFalse(Converter.convert2boolean(new StringBuilder("no")));
    }
}
