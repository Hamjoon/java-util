package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2float_29_STest {

    @Test
    public void testConvert2float() {
        // null should be converted to the default float value (0.0f)
        assertEquals(0.0f, Converter.convert2float(null), 0.0f);

        // Numbers are converted via their floatValue()
        assertEquals(5.0f, Converter.convert2float(Integer.valueOf(5)), 0.0f);
        assertEquals(5.0f, Converter.convert2float(Long.valueOf(5L)), 0.0f);
        assertEquals(5.5f, Converter.convert2float(Double.valueOf(5.5)), 0.0f);

        // Strings that represent a valid float are parsed
        assertEquals(3.14f, Converter.convert2float("3.14"), 0.0f);

        // Booleans are converted: true → 1.0f, false → 0.0f
        assertEquals(1.0f, Converter.convert2float(Boolean.TRUE), 0.0f);
        assertEquals(0.0f, Converter.convert2float(Boolean.FALSE), 0.0f);

        // An invalid numeric string should cause an IllegalArgumentException
        try {
            Converter.convert2float("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
