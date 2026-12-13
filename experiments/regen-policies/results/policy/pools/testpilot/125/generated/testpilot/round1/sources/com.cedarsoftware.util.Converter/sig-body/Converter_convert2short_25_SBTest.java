package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2short_25_SBTest {

    @Test
    public void testConvert2short() {
        // null should be converted to the default short value 0
        assertEquals((short) 0, Converter.convert2short(null));

        // Integer to short conversion
        assertEquals((short) 123, Converter.convert2short(Integer.valueOf(123)));

        // String containing a numeric value to short conversion
        assertEquals((short) -10, Converter.convert2short("-10"));

        // Boolean true should be converted to 1 (standard numeric conversion)
        assertEquals((short) 1, Converter.convert2short(Boolean.TRUE));

        // Boolean false should be converted to 0
        assertEquals((short) 0, Converter.convert2short(Boolean.FALSE));
    }
}
