package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2short_23_SBTest {

    @Test
    public void testConvert2short() {
        // null should be converted to the default short value 0
        assertEquals((short) 0, Converter.convert2short(null));

        // Integer → short
        assertEquals((short) 123, Converter.convert2short(Integer.valueOf(123)));

        // String → short
        assertEquals((short) 45, Converter.convert2short("45"));

        // Short (already a short) → short (no change)
        assertEquals((short) 7, Converter.convert2short(Short.valueOf((short) 7)));

        // Boolean true → short (expected 1) – this follows the library’s typical conversion rules
        assertEquals((short) 1, Converter.convert2short(Boolean.TRUE));

        // Boolean false → short (expected 0)
        assertEquals((short) 0, Converter.convert2short(Boolean.FALSE));
    }
}
