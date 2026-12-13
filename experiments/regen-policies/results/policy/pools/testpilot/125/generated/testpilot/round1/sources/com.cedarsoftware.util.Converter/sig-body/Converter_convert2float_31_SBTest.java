package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2float_31_SBTest {

    @Test
    public void testConvert2float() {
        // null should return the defined zero constant
        float fromNull = Converter.convert2float(null);
        assertEquals("Null conversion should yield CommonValues.FLOAT_ZERO",
                     CommonValues.FLOAT_ZERO, fromNull, 0.0f);

        // Integer conversion – should be the same numeric value as a float
        int intValue = 42;
        float fromInt = Converter.convert2float(intValue);
        assertEquals("Integer conversion should match its float representation",
                     42.0f, fromInt, 0.0f);

        // String conversion – numeric string should be parsed to float
        String numericString = "3.1415";
        float fromString = Converter.convert2float(numericString);
        assertEquals("String numeric conversion should be parsed correctly",
                     3.1415f, fromString, 0.0001f);
    }
}
