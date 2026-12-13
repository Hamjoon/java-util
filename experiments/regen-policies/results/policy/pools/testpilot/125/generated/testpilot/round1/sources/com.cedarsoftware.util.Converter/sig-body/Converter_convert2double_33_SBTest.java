package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class Converter_convert2double_33_SBTest {

    @Test
    public void testConvert2double() {
        // null should return the defined zero constant
        double nullResult = Converter.convert2double(null);
        assertEquals("Null conversion should return CommonValues.DOUBLE_ZERO",
                CommonValues.DOUBLE_ZERO, nullResult, 0.0);

        // Integer conversion
        double intResult = Converter.convert2double(Integer.valueOf(42));
        assertEquals("Integer conversion failed", 42.0, intResult, 0.0);

        // Double conversion (already a double)
        double doubleResult = Converter.convert2double(Double.valueOf(5.5));
        assertEquals("Double conversion failed", 5.5, doubleResult, 0.0);

        // String conversion
        double stringResult = Converter.convert2double("3.14");
        assertEquals("String conversion failed", 3.14, stringResult, 0.0);

        // BigDecimal conversion
        double bigDecimalResult = Converter.convert2double(new BigDecimal("123.456"));
        assertEquals("BigDecimal conversion failed", 123.456, bigDecimalResult, 0.0);
    }
}
