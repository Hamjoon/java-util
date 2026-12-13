package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2float_31_SBDTest {

    @Test
    public void testConvert2float() {
        // null should return the defined zero constant
        assertEquals("null input should return FLOAT_ZERO",
                CommonValues.FLOAT_ZERO,
                Converter.convert2float(null),
                0.0f);

        // Integer conversion
        assertEquals("Integer 5 should convert to 5.0f",
                5.0f,
                Converter.convert2float(Integer.valueOf(5)),
                0.0f);

        // Float conversion (identity)
        assertEquals("Float 3.14f should stay the same",
                3.14f,
                Converter.convert2float(Float.valueOf(3.14f)),
                0.00001f);

        // String numeric conversion
        assertEquals("String \"12.34\" should convert to 12.34f",
                12.34f,
                Converter.convert2float("12.34"),
                0.0001f);

        // Double conversion
        assertEquals("Double 7.89 should convert to 7.89f",
                7.89f,
                Converter.convert2float(Double.valueOf(7.89)),
                0.0001f);
    }
}
