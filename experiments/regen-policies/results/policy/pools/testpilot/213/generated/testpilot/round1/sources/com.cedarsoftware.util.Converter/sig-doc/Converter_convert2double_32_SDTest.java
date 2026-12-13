package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2double_32_SDTest {

    @Test
    public void testConvert2double() {
        // null should be converted to 0.0
        assertEquals(0.0, Converter.convert2double(null), 0.0);

        // Integer should be converted to its double representation
        assertEquals(5.0, Converter.convert2double(Integer.valueOf(5)), 0.0);

        // Double should be returned unchanged
        assertEquals(3.14, Converter.convert2double(Double.valueOf(3.14)), 0.0);

        // Numeric string should be parsed to a double
        assertEquals(2.5, Converter.convert2double("2.5"), 0.0);
    }
}
