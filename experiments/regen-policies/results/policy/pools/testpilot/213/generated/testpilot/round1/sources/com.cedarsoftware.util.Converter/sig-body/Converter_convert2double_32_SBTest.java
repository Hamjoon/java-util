package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2double_32_SBTest {

    @Test
    public void testConvert2double() {
        // null should return the predefined zero constant
        assertEquals(CommonValues.DOUBLE_ZERO, Converter.convert2double(null), 0.0);

        // Integer conversion to double
        assertEquals(42.0, Converter.convert2double(Integer.valueOf(42)), 0.0);

        // Long conversion to double
        assertEquals(1234567890123.0, Converter.convert2double(Long.valueOf(1234567890123L)), 0.0);

        // String conversion to double
        assertEquals(3.14159, Converter.convert2double("3.14159"), 0.0);
    }
}
