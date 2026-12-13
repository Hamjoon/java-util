package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;

public class Converter_convert2long_27_SBTest {

    @Test
    public void testConvert2long() {
        // null should return the defined zero constant
        assertEquals(CommonValues.LONG_ZERO.longValue(), Converter.convert2long(null));

        // Primitive wrapper types
        assertEquals(123L, Converter.convert2long(Integer.valueOf(123)));
        assertEquals(456L, Converter.convert2long(Long.valueOf(456L)));

        // String representations (including surrounding whitespace)
        assertEquals(789L, Converter.convert2long("789"));
        assertEquals(321L, Converter.convert2long(" 321 "));

        // Floating‑point numbers are truncated toward zero
        assertEquals(10L, Converter.convert2long(10.9));
        assertEquals(-10L, Converter.convert2long(-10.9));

        // Boolean conversion (true → 1, false → 0)
        assertEquals(1L, Converter.convert2long(Boolean.TRUE));
        assertEquals(0L, Converter.convert2long(Boolean.FALSE));

        // BigDecimal conversion (fractional part is discarded)
        assertEquals(555L, Converter.convert2long(new BigDecimal("555.123")));
    }
}
