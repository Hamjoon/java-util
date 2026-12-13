package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2float_29_SDTest {

    @Test
    public void testConvert2float() {
        // null should return 0.0f
        assertEquals(0.0f, Converter.convert2float(null), 0.0f);

        // Integer conversion
        assertEquals(10.0f, Converter.convert2float(Integer.valueOf(10)), 0.0f);

        // Double conversion
        assertEquals(5.5f, Converter.convert2float(Double.valueOf(5.5)), 0.0f);

        // String conversion
        assertEquals(123.45f, Converter.convert2float("123.45"), 0.0f);

        // Boolean true conversion (expected 1.0f)
        assertEquals(1.0f, Converter.convert2float(Boolean.TRUE), 0.0f);

        // Boolean false conversion (expected 0.0f)
        assertEquals(0.0f, Converter.convert2float(Boolean.FALSE), 0.0f);

        // Invalid type should throw IllegalArgumentException
        try {
            Converter.convert2float(new Object());
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException expected) {
            // test passes
        }
    }
}
