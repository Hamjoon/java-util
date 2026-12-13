package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2byte_22_SBDTest {

    @Test
    public void testConvert2byte() {
        // null should yield 0
        assertEquals((byte) 0, Converter.convert2byte(null));

        // direct byte instance
        assertEquals((byte) 5, Converter.convert2byte((byte) 5));

        // Integer to byte
        assertEquals((byte) 10, Converter.convert2byte(Integer.valueOf(10)));

        // Long to byte
        assertEquals((byte) -12, Converter.convert2byte(Long.valueOf(-12L)));

        // Double to byte (truncates fractional part)
        assertEquals((byte) 3, Converter.convert2byte(Double.valueOf(3.99)));

        // String numeric to byte
        assertEquals((byte) 127, Converter.convert2byte("127"));
    }
}
