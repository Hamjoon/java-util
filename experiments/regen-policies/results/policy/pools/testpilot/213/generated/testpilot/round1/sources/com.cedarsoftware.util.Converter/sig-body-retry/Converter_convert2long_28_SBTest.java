package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2long_28_SBTest {

    @Test
    public void testConvert2long() {
        // null input should return the constant LONG_ZERO (0L)
        assertEquals(CommonValues.LONG_ZERO, Converter.convert2long(null));

        // direct numeric types
        assertEquals(123L, Converter.convert2long(Integer.valueOf(123)));
        assertEquals(789L, Converter.convert2long(Long.valueOf(789)));
        assertEquals(42L,  Converter.convert2long(Short.valueOf((short) 42)));
        assertEquals(7L,   Converter.convert2long(Byte.valueOf((byte) 7)));

        // numeric strings (including surrounding whitespace)
        assertEquals(456L, Converter.convert2long("456"));
        assertEquals(321L, Converter.convert2long(" 321 "));

        // floating‑point numbers should be truncated toward zero
        assertEquals(12L, Converter.convert2long(Double.valueOf(12.9)));
        assertEquals(-5L, Converter.convert2long(Float.valueOf(-5.3f)));
    }
}
