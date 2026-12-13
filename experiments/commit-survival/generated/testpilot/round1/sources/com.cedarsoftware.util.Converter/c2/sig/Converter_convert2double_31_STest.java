package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2double_31_STest {

    @Test
    public void testConvert2double() {
        // null should be treated as 0.0
        assertEquals(0.0, Converter.convert2double(null), 0.0);

        // Numbers are converted via doubleValue()
        assertEquals(5.0, Converter.convert2double(Integer.valueOf(5)), 0.0);
        assertEquals(3.14, Converter.convert2double(Double.valueOf(3.14)), 0.000001);

        // CharSequence (String) is parsed as a double
        assertEquals(2.5, Converter.convert2double("2.5"), 0.000001);

        // Booleans: true → 1.0, false → 0.0
        assertEquals(1.0, Converter.convert2double(Boolean.TRUE), 0.0);
        assertEquals(0.0, Converter.convert2double(Boolean.FALSE), 0.0);

        // Objects that are not directly convertible are handled via toString()
        Object numericToString = new Object() {
            @Override public String toString() { return "7.77"; }
        };
        assertEquals(7.77, Converter.convert2double(numericToString), 0.000001);

        // Non‑numeric strings should result in 0.0 (graceful fallback)
        assertEquals(0.0, Converter.convert2double("not a number"), 0.0);
    }
}
