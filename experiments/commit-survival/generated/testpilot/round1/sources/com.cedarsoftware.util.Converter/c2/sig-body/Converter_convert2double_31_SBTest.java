package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2double_31_SBTest {

    @Test
    public void testConvert2double() {
        // null should be converted to 0.0 (CommonValues.DOUBLE_ZERO)
        assertEquals(0.0, Converter.convert2double(null), 0.0);

        // Integer should be converted to its double representation
        assertEquals(42.0, Converter.convert2double(Integer.valueOf(42)), 0.0);

        // Long should be converted to its double representation
        assertEquals(1234567890123.0, Converter.convert2double(Long.valueOf(1234567890123L)), 0.0);

        // Double should be returned unchanged
        assertEquals(-3.14159, Converter.convert2double(Double.valueOf(-3.14159)), 0.0);

        // Numeric string should be parsed to double
        assertEquals(3.14, Converter.convert2double("3.14"), 0.0);

        // String with leading/trailing spaces should also be parsed
        assertEquals(2.718, Converter.convert2double("  2.718  "), 0.0);
    }
}
