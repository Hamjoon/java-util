package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2boolean_35_SBTest {

    @Test
    public void testConvert2boolean() {
        // null should be converted to false
        assertFalse(Converter.convert2boolean(null));

        // Boolean values
        assertTrue(Converter.convert2boolean(Boolean.TRUE));
        assertFalse(Converter.convert2boolean(Boolean.FALSE));

        // String values (case‑insensitive)
        assertTrue(Converter.convert2boolean("true"));
        assertTrue(Converter.convert2boolean("TRUE"));
        assertFalse(Converter.convert2boolean("false"));
        assertFalse(Converter.convert2boolean("FALSE"));

        // Numeric values – non‑zero is true, zero is false
        assertTrue(Converter.convert2boolean(1));
        assertTrue(Converter.convert2boolean(-42));
        assertFalse(Converter.convert2boolean(0));

        // An object that has no obvious boolean conversion should yield false.
        // Converter may throw IllegalArgumentException for unsupported types,
        // so we treat that as a false result.
        boolean result;
        try {
            result = Converter.convert2boolean(new Object());
        } catch (IllegalArgumentException e) {
            result = false;
        }
        assertFalse(result);
    }
}
