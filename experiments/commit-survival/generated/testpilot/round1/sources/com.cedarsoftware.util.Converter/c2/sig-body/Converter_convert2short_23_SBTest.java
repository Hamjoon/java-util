package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2short_23_SBTest {

    @Test
    public void testConvert2short() {
        // null should be converted to the default short value 0
        assertEquals((short) 0, Converter.convert2short(null));

        // numeric types
        assertEquals((short) 123, Converter.convert2short(Integer.valueOf(123)));
        assertEquals((short) 12, Converter.convert2short(Double.valueOf(12.9)));

        // character to short (Unicode code point)
        assertEquals((short) 65, Converter.convert2short('A'));

        // string representation of a number
        assertEquals((short) 45, Converter.convert2short("45"));

        // boolean values (true → 1, false → 0)
        assertEquals((short) 1, Converter.convert2short(Boolean.TRUE));
        assertEquals((short) 0, Converter.convert2short(Boolean.FALSE));
    }
}
