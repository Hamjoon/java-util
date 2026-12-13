package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2byte_21_SBTest {

    @Test
    public void testConvert2byte() {
        // null should yield the default byte value 0
        assertEquals(0, (int) Converter.convert2byte(null));

        // Direct Byte instance should be returned unchanged
        Byte originalByte = (byte) -5;
        assertEquals((int) originalByte.byteValue(),
                     (int) Converter.convert2byte(originalByte));

        // Integer values should be converted, with overflow wrapping as per Java casting rules
        assertEquals((int) (byte) 127, (int) Converter.convert2byte(127));
        assertEquals((int) (byte) -128, (int) Converter.convert2byte(128)); // 128 overflows to -128

        // String containing a numeric value should be parsed
        assertEquals((int) (byte) 10, (int) Converter.convert2byte("10"));

        // Double values should be truncated toward zero when converted to byte
        assertEquals((int) (byte) 12, (int) Converter.convert2byte(12.9));
        assertEquals((int) (byte) -12, (int) Converter.convert2byte(-12.9));
    }
}
