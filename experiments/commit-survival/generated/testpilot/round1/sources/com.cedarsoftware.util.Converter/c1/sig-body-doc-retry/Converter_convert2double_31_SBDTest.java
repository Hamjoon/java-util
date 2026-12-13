package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2double_31_SBDTest {

    private static final double DELTA = 1e-6; // tolerance for floating‑point comparisons

    @Test
    public void testConvert2double() {
        // null should be converted to 0.0
        assertEquals(0.0d, Converter.convert2double(null), DELTA);

        // Integer should be converted to its double representation
        assertEquals(42.0d, Converter.convert2double(Integer.valueOf(42)), DELTA);

        // Long should be converted to its double representation
        assertEquals(1234567890123.0d, Converter.convert2double(Long.valueOf(1234567890123L)), DELTA);

        // Float should be converted preserving the fractional part (allowing for rounding error)
        assertEquals(3.14d, Converter.convert2double(Float.valueOf(3.14f)), DELTA);

        // Double should be returned unchanged
        assertEquals(-7.89d, Converter.convert2double(Double.valueOf(-7.89d)), DELTA);

        // Numeric string should be parsed to double
        assertEquals(99.99d, Converter.convert2double("99.99"), DELTA);

        // Boolean true should be converted to 1.0, false to 0.0 (as per Converter's default behavior)
        assertEquals(1.0d, Converter.convert2double(Boolean.TRUE), DELTA);
        assertEquals(0.0d, Converter.convert2double(Boolean.FALSE), DELTA);
    }
}
