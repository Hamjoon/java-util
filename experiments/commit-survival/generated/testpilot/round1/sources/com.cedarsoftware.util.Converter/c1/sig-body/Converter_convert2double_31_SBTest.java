package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2double_31_SBTest {

    @Test
    public void testConvert2double() {
        // null should be converted to the defined zero constant
        double nullResult = Converter.convert2double(null);
        assertEquals("Null conversion should return CommonValues.DOUBLE_ZERO",
                CommonValues.DOUBLE_ZERO, nullResult, 0.0);

        // Integer conversion
        double intResult = Converter.convert2double(Integer.valueOf(7));
        assertEquals("Integer conversion should produce a matching double value",
                7.0, intResult, 0.0);

        // Double conversion (already a double)
        double doubleResult = Converter.convert2double(Double.valueOf(3.1415));
        assertEquals("Double conversion should preserve the original value",
                3.1415, doubleResult, 0.0);

        // String conversion
        double stringResult = Converter.convert2double("12.34");
        assertEquals("String conversion should parse the numeric value",
                12.34, stringResult, 0.0);
    }
}
