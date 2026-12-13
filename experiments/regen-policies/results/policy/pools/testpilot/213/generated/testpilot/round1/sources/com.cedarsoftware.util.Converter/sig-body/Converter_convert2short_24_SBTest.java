package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2short_24_SBTest {

    @Test
    public void testConvert2short() {
        // null should be converted to the default short value 0
        assertEquals((short) 0, Converter.convert2short(null));

        // direct numeric conversion
        assertEquals((short) 123, Converter.convert2short(Integer.valueOf(123)));
        assertEquals((short) -32768, Converter.convert2short(Integer.valueOf(Short.MIN_VALUE)));
        assertEquals(Short.MAX_VALUE, Converter.convert2short(Integer.valueOf(Short.MAX_VALUE)));

        // conversion from a String representation of a number
        assertEquals((short) 45, Converter.convert2short("45"));
        assertEquals((short) -12, Converter.convert2short("-12"));
    }
}
