package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2byte_23_SBTest {

    @Test
    public void testConvert2byte() {
        // null should return the default byte value 0
        assertEquals((byte) 0, Converter.convert2byte(null));

        // direct byte value
        assertEquals((byte) 5, Converter.convert2byte((byte) 5));

        // numeric types that can be safely cast to byte
        assertEquals((byte) 7, Converter.convert2byte((short) 7));
        assertEquals((byte) 9, Converter.convert2byte(9));
        assertEquals((byte) 12, Converter.convert2byte(12L));
        assertEquals((byte) 13, Converter.convert2byte(13.0f));
        assertEquals((byte) 14, Converter.convert2byte(14.0d));

        // numeric string
        assertEquals((byte) 15, Converter.convert2byte("15"));

        // boolean values (true -> 1, false -> 0)
        assertEquals((byte) 1, Converter.convert2byte(Boolean.TRUE));
        assertEquals((byte) 0, Converter.convert2byte(Boolean.FALSE));
    }
}
