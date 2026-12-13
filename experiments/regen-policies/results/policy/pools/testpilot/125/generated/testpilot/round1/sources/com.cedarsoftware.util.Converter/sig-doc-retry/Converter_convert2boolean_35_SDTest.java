package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2boolean_35_SDTest {

    @Test
    public void testConvert2boolean() {
        // null should be false
        assertFalse(Converter.convert2boolean(null));

        // Boolean values
        assertTrue(Converter.convert2boolean(Boolean.TRUE));
        assertFalse(Converter.convert2boolean(Boolean.FALSE));

        // String values (case‑insensitive) – only the standard true/false literals are guaranteed
        assertTrue(Converter.convert2boolean("true"));
        assertTrue(Converter.convert2boolean("TRUE"));
        assertFalse(Converter.convert2boolean("false"));
        assertFalse(Converter.convert2boolean("FALSE"));

        // Numeric values – zero is false, any non‑zero is true
        assertTrue(Converter.convert2boolean(1));          // int
        assertFalse(Converter.convert2boolean(0));         // int
        assertTrue(Converter.convert2boolean(2L));         // long
        assertFalse(Converter.convert2boolean(0L));        // long
        assertTrue(Converter.convert2boolean(0.1));        // double
        assertFalse(Converter.convert2boolean(0.0));       // double
    }
}
