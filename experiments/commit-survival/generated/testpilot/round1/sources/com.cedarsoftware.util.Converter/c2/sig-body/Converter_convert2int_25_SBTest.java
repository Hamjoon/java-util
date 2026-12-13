package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2int_25_SBTest {

    @Test
    public void testConvert2int() {
        // null should be converted to 0
        assertEquals(0, Converter.convert2int(null));

        // direct numeric types
        assertEquals(42, Converter.convert2int(Integer.valueOf(42)));
        assertEquals(123, Converter.convert2int(Long.valueOf(123L)));

        // numeric string
        assertEquals(56, Converter.convert2int("56"));

        // boolean values
        assertEquals(1, Converter.convert2int(Boolean.TRUE));
        assertEquals(0, Converter.convert2int(Boolean.FALSE));
    }
}
