package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2long_27_SBTest {

    @Test
    public void testConvert2long() {
        // null input should return the predefined zero constant
        assertEquals("null should convert to LONG_ZERO",
                CommonValues.LONG_ZERO.longValue(),
                Converter.convert2long(null));

        // Integer input should be converted to its long value
        Integer intVal = 42;
        assertEquals("Integer should be converted to long",
                42L,
                Converter.convert2long(intVal));

        // Long input should be returned unchanged
        Long longVal = 1234567890123L;
        assertEquals("Long should be returned unchanged",
                1234567890123L,
                Converter.convert2long(longVal));

        // String containing a numeric value should be parsed to long
        String numericString = "9876";
        assertEquals("Numeric String should be parsed to long",
                9876L,
                Converter.convert2long(numericString));
    }
}
