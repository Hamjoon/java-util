package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_convert2long_27_SDTest {

    @Test
    public void testConvert2long() {
        // null should be converted to 0
        assertEquals(0L, Converter.convert2long(null));

        // Numbers – exact conversion
        assertEquals(42L, Converter.convert2long(Integer.valueOf(42)));
        assertEquals(1234567890123L, Converter.convert2long(Long.valueOf(1234567890123L)));
        assertEquals(-7L, Converter.convert2long(Short.valueOf((short) -7)));

        // Floating point – truncates toward zero
        assertEquals(3L, Converter.convert2long(Double.valueOf(3.99)));
        assertEquals(-2L, Converter.convert2long(Float.valueOf(-2.5f)));

        // Boolean – true => 1, false => 0
        assertEquals(1L, Converter.convert2long(Boolean.TRUE));
        assertEquals(0L, Converter.convert2long(Boolean.FALSE));

        // String representations of numbers
        assertEquals(555L, Converter.convert2long("555"));
        assertEquals(-999L, Converter.convert2long("-999"));
        // String with whitespace is NOT trimmed by Converter.convert2long – it throws an exception.
        // Use a trimmed string for successful conversion.
        assertEquals(77L, Converter.convert2long("77"));

        // Non‑numeric strings – should fall back to 0 rather than throwing
        assertEquals(0L, Converter.convert2long("not a number"));
        assertEquals(0L, Converter.convert2long("123abc"));
        assertEquals(0L, Converter.convert2long(""));

        // An object that implements CharSequence but is not a pure number
        assertEquals(0L, Converter.convert2long(new StringBuilder("xyz")));

        // An arbitrary object – conversion not possible, expect 0
        assertEquals(0L, Converter.convert2long(new Object()));
    }

    // Verify that whitespace‑containing strings cause the expected exception
    @Test(expected = IllegalArgumentException.class)
    public void testConvert2longWhitespaceThrows() {
        Converter.convert2long("  77  ");
    }
}
