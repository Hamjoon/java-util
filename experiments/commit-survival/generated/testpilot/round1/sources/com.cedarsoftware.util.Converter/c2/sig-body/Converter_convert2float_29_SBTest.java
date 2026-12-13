package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class Converter_convert2float_29_SBTest {

    @Test
    public void testConvert2float() {
        // 1. Null input should return the defined zero constant.
        assertEquals(CommonValues.FLOAT_ZERO, Converter.convert2float(null), 0.0f);

        // 2. Converting an Integer should yield the same numeric value as a float.
        assertEquals(5.0f, Converter.convert2float(Integer.valueOf(5)), 0.0f);

        // 3. Converting a numeric String should parse the string and return the correct float.
        assertEquals(2.5f, Converter.convert2float("2.5"), 0.0f);
    }
}
