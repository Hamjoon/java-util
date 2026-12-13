package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2float_30_STest {

    @Test
    public void testConvert2float() {
        // null should convert to 0.0f
        assertEquals(0.0f, Converter.convert2float(null), 0.0f);

        // Integer conversion
        assertEquals(5.0f, Converter.convert2float(Integer.valueOf(5)), 0.0f);

        // Double conversion
        assertEquals(2.5f, Converter.convert2float(Double.valueOf(2.5)), 0.0f);

        // String numeric conversion
        assertEquals(3.14f, Converter.convert2float("3.14"), 0.0001f);

        // Boolean true conversion (expected 1.0f)
        assertEquals(1.0f, Converter.convert2float(Boolean.TRUE), 0.0f);

        // Boolean false conversion (expected 0.0f)
        assertEquals(0.0f, Converter.convert2float(Boolean.FALSE), 0.0f);

        // Invalid numeric string should throw IllegalArgumentException
        try {
            Converter.convert2float("not-a-number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
