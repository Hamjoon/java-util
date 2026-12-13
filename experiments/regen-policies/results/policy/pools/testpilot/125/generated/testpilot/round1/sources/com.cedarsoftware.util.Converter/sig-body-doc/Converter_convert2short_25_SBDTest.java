package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2short_25_SBDTest {

    @Test
    public void testConvert2short() {
        // null should return 0
        assertEquals((short) 0, Converter.convert2short(null));

        // numeric types
        assertEquals((short) 123, Converter.convert2short(Integer.valueOf(123)));
        assertEquals((short) 321, Converter.convert2short(Long.valueOf(321L)));
        assertEquals((short) 12, Converter.convert2short(Double.valueOf(12.9)));
        assertEquals((short) -45, Converter.convert2short("-45"));

        // boolean values
        assertEquals((short) 1, Converter.convert2short(Boolean.TRUE));
        assertEquals((short) 0, Converter.convert2short(Boolean.FALSE));

        // character (its Unicode value)
        assertEquals((short) 65, Converter.convert2short('A'));
    }
}
