package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2double_31_SBDTest {

    @Test
    public void testConvert2double() {
        // null should be converted to 0.0
        assertEquals(0.0, Converter.convert2double(null), 0.0);

        // Integer conversion
        Integer intVal = 42;
        assertEquals(42.0, Converter.convert2double(intVal), 0.0);

        // Long conversion
        Long longVal = 123456789L;
        assertEquals(123456789.0, Converter.convert2double(longVal), 0.0);

        // Double conversion (already a double)
        Double doubleVal = 3.14159;
        assertEquals(3.14159, Converter.convert2double(doubleVal), 0.0);

        // String conversion (numeric string)
        String numericString = "-7.5";
        assertEquals(-7.5, Converter.convert2double(numericString), 0.0);
    }
}
