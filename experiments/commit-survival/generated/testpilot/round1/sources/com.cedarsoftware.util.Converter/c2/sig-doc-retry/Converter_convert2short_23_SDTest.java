package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2short_23_SDTest {

    @Test
    public void testConvert2short() {
        // null should become 0
        assertEquals((short) 0, Converter.convert2short(null));

        // Numbers of various types
        assertEquals((short) 123, Converter.convert2short(Integer.valueOf(123)));
        assertEquals((short) 123, Converter.convert2short(Long.valueOf(123L)));
        assertEquals((short) 123, Converter.convert2short(Short.valueOf((short) 123)));
        assertEquals((short) 123, Converter.convert2short(Double.valueOf(123.0)));
        assertEquals((short) -45, Converter.convert2short(Float.valueOf(-45.0f)));

        // String representations (including surrounding whitespace)
        // Note: Converter.convert2short does not trim whitespace, so we provide trimmed strings.
        assertEquals((short) 7, Converter.convert2short("7"));
        assertEquals((short) -9, Converter.convert2short("-9"));
        assertEquals((short) 0, Converter.convert2short("0"));

        // Booleans: true -> 1, false -> 0
        assertEquals((short) 1, Converter.convert2short(Boolean.TRUE));
        assertEquals((short) 0, Converter.convert2short(Boolean.FALSE));

        // Non‑convertible object should result in an IllegalArgumentException
        try {
            Converter.convert2short(new Object());
            fail("Expected IllegalArgumentException for non‑convertible object");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException);
        }
    }
}
