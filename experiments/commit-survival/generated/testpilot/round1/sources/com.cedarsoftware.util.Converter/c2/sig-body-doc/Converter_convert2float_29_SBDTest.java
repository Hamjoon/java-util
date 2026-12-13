package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Converter#convert2float(Object)}.
 */
public class Converter_convert2float_29_SBDTest {

    @Test
    public void testConvert2float() {
        // null should return the defined zero constant
        assertEquals(0.0f, Converter.convert2float(null), 0.0f);

        // Integer conversion
        assertEquals(5.0f, Converter.convert2float(Integer.valueOf(5)), 0.0f);

        // String conversion (numeric string)
        assertEquals(3.14f, Converter.convert2float("3.14"), 0.0001f);

        // Double conversion
        assertEquals(2.5f, Converter.convert2float(Double.valueOf(2.5)), 0.0f);
    }
}
