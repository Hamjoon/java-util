package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2double_32_SBDTest {

    @Test
    public void testConvert2double() {
        // null should return 0.0
        assertEquals(0.0d, Converter.convert2double(null), 0.0d);

        // Integer conversion
        Integer intVal = 42;
        assertEquals(42.0d, Converter.convert2double(intVal), 0.0d);

        // Long conversion
        Long longVal = 123456789L;
        assertEquals(123456789.0d, Converter.convert2double(longVal), 0.0d);

        // Float conversion
        Float floatVal = 3.5f;
        assertEquals(3.5d, Converter.convert2double(floatVal), 0.0d);

        // Double conversion (already a double)
        Double doubleVal = -7.25;
        assertEquals(-7.25d, Converter.convert2double(doubleVal), 0.0d);

        // String numeric conversion
        String strVal = "6.283185307";
        assertEquals(6.283185307d, Converter.convert2double(strVal), 1e-12d);

        // Boolean true should be converted to 1.0 (as per typical conversion rules)
        assertEquals(1.0d, Converter.convert2double(Boolean.TRUE), 0.0d);

        // Boolean false should be converted to 0.0
        assertEquals(0.0d, Converter.convert2double(Boolean.FALSE), 0.0d);
    }
}
