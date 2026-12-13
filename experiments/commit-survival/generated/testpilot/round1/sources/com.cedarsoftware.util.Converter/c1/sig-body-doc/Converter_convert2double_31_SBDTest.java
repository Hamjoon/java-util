package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2double_31_SBDTest {

    @Test
    public void testConvert2double() {
        // null should be converted to 0.0
        assertEquals(0.0d, Converter.convert2double(null), 0.0d);

        // Integer should be converted to its double representation
        assertEquals(42.0d, Converter.convert2double(Integer.valueOf(42)), 0.0d);

        // Long should be converted to its double representation
        assertEquals(1234567890123.0d, Converter.convert2double(Long.valueOf(1234567890123L)), 0.0d);

        // Float should be converted preserving the fractional part
        assertEquals(3.14d, Converter.convert2double(Float.valueOf(3.14f)), 0.0d);

        // Double should be returned unchanged
        assertEquals(-7.89d, Converter.convert2double(Double.valueOf(-7.89d)), 0.0d);

        // Numeric string should be parsed to double
        assertEquals(99.99d, Converter.convert2double("99.99"), 0.0d);

        // Boolean true should be converted to 1.0, false to 0.0 (as per Converter's default behavior)
        assertEquals(1.0d, Converter.convert2double(Boolean.TRUE), 0.0d);
        assertEquals(0.0d, Converter.convert2double(Boolean.FALSE), 0.0d);
    }
}
