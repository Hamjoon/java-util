package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2double_33_STest {

    @Test
    public void testConvert2double() {
        // null should be treated as 0.0
        assertEquals(0.0, Converter.convert2double(null), 0.0);

        // Numbers are converted via doubleValue()
        assertEquals(5.0, Converter.convert2double(Integer.valueOf(5)), 0.0);
        assertEquals(2.5, Converter.convert2double(Double.valueOf(2.5)), 0.0);
        assertEquals(-3.75, Converter.convert2double(Float.valueOf(-3.75f)), 0.0);

        // Booleans: true → 1.0, false → 0.0
        assertEquals(1.0, Converter.convert2double(Boolean.TRUE), 0.0);
        assertEquals(0.0, Converter.convert2double(Boolean.FALSE), 0.0);

        // Strings that represent numbers are parsed
        assertEquals(3.14, Converter.convert2double("3.14"), 0.000001);
        assertEquals(7.0, Converter.convert2double(" 7 "), 0.0); // leading/trailing whitespace

        // Empty string is treated as 0.0
        assertEquals(0.0, Converter.convert2double(""), 0.0);

        // Non‑numeric strings should cause an IllegalArgumentException (as implemented by Converter)
        try {
            Converter.convert2double("abc");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
