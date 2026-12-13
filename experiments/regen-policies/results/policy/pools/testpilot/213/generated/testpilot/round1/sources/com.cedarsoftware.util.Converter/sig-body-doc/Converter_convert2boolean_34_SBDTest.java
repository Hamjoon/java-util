package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2boolean_34_SBDTest {

    @Test
    public void testConvert2boolean() {
        // null should be false
        assertFalse(Converter.convert2boolean(null));

        // Boolean values
        assertTrue(Converter.convert2boolean(Boolean.TRUE));
        assertFalse(Converter.convert2boolean(Boolean.FALSE));

        // String values (case‑insensitive)
        assertTrue(Converter.convert2boolean("true"));
        assertTrue(Converter.convert2boolean("TRUE"));
        assertFalse(Converter.convert2boolean("false"));
        assertFalse(Converter.convert2boolean("FALSE"));

        // Numeric values – zero is false, any non‑zero is true
        assertFalse(Converter.convert2boolean(0));
        assertTrue(Converter.convert2boolean(1));
        assertTrue(Converter.convert2boolean(-42));
        assertTrue(Converter.convert2boolean(3.14));

        // CharSequence that is not a boolean string should be false (Converter treats it as false)
        assertFalse(Converter.convert2boolean("yes"));
        assertFalse(Converter.convert2boolean("no"));

        // Objects that cannot be converted should throw an IllegalArgumentException
        try {
            Converter.convert2boolean(new Object());
            fail("Expected IllegalArgumentException for non‑convertible object");
        } catch (IllegalArgumentException | com.cedarsoftware.util.convert.ConversionException ignored) {
            // expected
        }
    }
}
