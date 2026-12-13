package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2boolean_35_SBDTest {

    @Test
    public void testConvert2boolean() {
        // null should be converted to false
        assertFalse(Converter.convert2boolean(null));

        // Boolean values should be returned unchanged
        assertTrue(Converter.convert2boolean(Boolean.TRUE));
        assertFalse(Converter.convert2boolean(Boolean.FALSE));

        // String representations (case‑insensitive) of yes/no (the
        // Converter implementation treats these as the canonical true/false strings)
        assertTrue(Converter.convert2boolean("yes"));
        assertTrue(Converter.convert2boolean("YES"));
        assertFalse(Converter.convert2boolean("no"));
        assertFalse(Converter.convert2boolean("NO"));

        // Numeric values: zero is false, any non‑zero is true
        assertFalse(Converter.convert2boolean(0));
        assertTrue(Converter.convert2boolean(1));
        assertTrue(Converter.convert2boolean(-42));

        // Numeric strings: "0" → false, any other number → true
        assertFalse(Converter.convert2boolean("0"));
        assertTrue(Converter.convert2boolean("123"));
        assertTrue(Converter.convert2boolean("-7"));
    }
}
