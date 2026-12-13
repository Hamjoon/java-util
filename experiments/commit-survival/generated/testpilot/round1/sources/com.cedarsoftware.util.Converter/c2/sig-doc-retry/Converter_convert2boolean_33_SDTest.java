package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2boolean_33_SDTest {

    @Test
    public void testConvert2boolean() {
        // Null should be false
        assertFalse(Converter.convert2boolean(null));

        // Boolean instances
        assertTrue(Converter.convert2boolean(Boolean.TRUE));
        assertFalse(Converter.convert2boolean(Boolean.FALSE));

        // String values – case‑insensitive handling of "true"/"false"
        assertTrue(Converter.convert2boolean("true"));
        assertTrue(Converter.convert2boolean("TRUE"));
        assertFalse(Converter.convert2boolean("false"));
        assertFalse(Converter.convert2boolean("FALSE"));

        // Numeric values – zero is false, any non‑zero is true
        assertTrue(Converter.convert2boolean(1));
        assertFalse(Converter.convert2boolean(0));
        assertTrue(Converter.convert2boolean(1L));
        assertFalse(Converter.convert2boolean(0L));
        assertTrue(Converter.convert2boolean(1.0));
        assertFalse(Converter.convert2boolean(0.0));

        // Unrecognised object types should throw IllegalArgumentException
        try {
            Converter.convert2boolean(new Object());
            fail("Expected IllegalArgumentException for unsupported source type");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
