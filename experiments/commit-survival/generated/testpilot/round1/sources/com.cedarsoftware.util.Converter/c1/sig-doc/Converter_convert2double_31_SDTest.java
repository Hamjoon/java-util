package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2double_31_SDTest {

    @Test
    public void testConvert2double() {
        // null should return 0.0
        assertEquals(0.0, Converter.convert2double(null), 0.0);

        // numeric wrapper types
        assertEquals(5.0, Converter.convert2double(Integer.valueOf(5)), 0.0);
        assertEquals(7.0, Converter.convert2double(Long.valueOf(7L)), 0.0);
        assertEquals(2.5, Converter.convert2double(Double.valueOf(2.5)), 0.0);
        assertEquals(3.75, Converter.convert2double(Float.valueOf(3.75f)), 0.0);

        // numeric strings
        assertEquals(3.14, Converter.convert2double("3.14"), 0.0);
        assertEquals(-10.0, Converter.convert2double("-10"), 0.0);
        assertEquals(0.0, Converter.convert2double("   0   "), 0.0);

        // booleans (true → 1.0, false → 0.0)
        assertEquals(1.0, Converter.convert2double(Boolean.TRUE), 0.0);
        assertEquals(0.0, Converter.convert2double(Boolean.FALSE), 0.0);

        // non‑convertible object should throw IllegalArgumentException
        try {
            Converter.convert2double(new Object());
            fail("Expected IllegalArgumentException for non‑convertible object");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
