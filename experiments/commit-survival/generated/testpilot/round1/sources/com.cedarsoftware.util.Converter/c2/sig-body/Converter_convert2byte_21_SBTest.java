package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2byte_21_SBTest {

    @Test
    public void testConvert2byte() {
        // null should yield the default byte value 0
        assertEquals((byte) 0, Converter.convert2byte(null));

        // Direct Byte instance should be returned unchanged
        Byte originalByte = (byte) -5;
        assertEquals(originalByte, Converter.convert2byte(originalByte));

        // Integer values should be converted, with overflow wrapping as per Java casting rules
        assertEquals((byte) 127, Converter.convert2byte(127));
        assertEquals((byte) -128, Converter.convert2byte(128)); // 128 overflows to -128

        // String containing a numeric value should be parsed
        assertEquals((byte) 10, Converter.convert2byte("10"));

        // Double values should be truncated toward zero when converted to byte
        assertEquals((byte) 12, Converter.convert2byte(12.9));
        assertEquals((byte) -12, Converter.convert2byte(-12.9));
    }
}
