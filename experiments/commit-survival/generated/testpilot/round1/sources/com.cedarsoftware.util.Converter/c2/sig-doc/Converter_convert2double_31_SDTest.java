package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_convert2double_31_SDTest {

    @Test
    public void testConvert2double() {
        // null should be converted to 0.0
        assertEquals(0.0d, Converter.convert2double(null), 0.0d);

        // Integer conversion
        Integer intVal = 42;
        assertEquals(42.0d, Converter.convert2double(intVal), 0.0d);

        // Long conversion
        Long longVal = 123456789L;
        assertEquals(123456789.0d, Converter.convert2double(longVal), 0.0d);

        // Float conversion
        Float floatVal = 2.5f;
        assertEquals(2.5d, Converter.convert2double(floatVal), 0.0d);

        // Double conversion (already a double)
        Double doubleVal = -7.89;
        assertEquals(-7.89d, Converter.convert2double(doubleVal), 0.0d);

        // String conversion (numeric string)
        String numericString = "3.14159";
        assertEquals(3.14159d, Converter.convert2double(numericString), 0.0d);

        // String conversion (non‑numeric string) – expected to return 0.0 according to typical Converter behavior
        String nonNumeric = "not a number";
        assertEquals(0.0d, Converter.convert2double(nonNumeric), 0.0d);
    }
}
