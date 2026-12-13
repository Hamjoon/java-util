package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_convert2double_31_SDTest {

    @Test
    public void testConvert2doubleValid() {
        // null should be converted to 0.0
        assertEquals(0.0d, Converter.convert2double(null), 0.0d);

        // Integer conversion
        assertEquals(42.0d, Converter.convert2double(Integer.valueOf(42)), 0.0d);

        // Long conversion
        assertEquals(123456789.0d, Converter.convert2double(Long.valueOf(123456789L)), 0.0d);

        // Float conversion
        assertEquals(2.5d, Converter.convert2double(Float.valueOf(2.5f)), 0.0d);

        // Double conversion (already a double)
        assertEquals(-7.89d, Converter.convert2double(Double.valueOf(-7.89)), 0.0d);

        // String conversion (numeric string)
        assertEquals(3.14159d, Converter.convert2double("3.14159"), 0.0d);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvert2doubleInvalidStringThrows() {
        // String conversion (non‑numeric string) – should throw IllegalArgumentException
        Converter.convert2double("not a number");
    }
}
