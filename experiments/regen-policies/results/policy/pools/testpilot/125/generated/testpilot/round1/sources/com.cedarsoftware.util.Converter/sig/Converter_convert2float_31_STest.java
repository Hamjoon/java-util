package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2float_31_STest {

    @Test
    public void testConvert2float() {
        // Integer to float
        assertEquals(5.0f, Converter.convert2float(Integer.valueOf(5)), 0.00001f);

        // Double to float
        assertEquals(2.5f, Converter.convert2float(Double.valueOf(2.5)), 0.00001f);

        // String containing a numeric value
        assertEquals(3.14f, Converter.convert2float("3.14"), 0.00001f);

        // Boolean true should become 1.0f
        assertEquals(1.0f, Converter.convert2float(Boolean.TRUE), 0.00001f);

        // Boolean false should become 0.0f
        assertEquals(0.0f, Converter.convert2float(Boolean.FALSE), 0.00001f);

        // Null should be treated as 0.0f
        assertEquals(0.0f, Converter.convert2float(null), 0.00001f);

        // An object that cannot be converted should throw IllegalArgumentException
        try {
            Converter.convert2float(new Object());
            fail("Expected IllegalArgumentException for non‑convertible object");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
