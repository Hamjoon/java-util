package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2byte_21_STest {

    @Test
    public void testConvert2byte() {
        // null should be converted to the default byte value (0)
        assertEquals((byte) 0, Converter.convert2byte(null));

        // direct byte instance
        assertEquals((byte) 5, Converter.convert2byte((byte) 5));

        // numeric types – truncation / casting to byte
        assertEquals((byte) 42, Converter.convert2byte(Integer.valueOf(42)));
        assertEquals((byte) 5, Converter.convert2byte(Double.valueOf(5.9)));

        // boolean values – true => 1, false => 0
        assertEquals((byte) 1, Converter.convert2byte(Boolean.TRUE));
        assertEquals((byte) 0, Converter.convert2byte(Boolean.FALSE));

        // numeric strings
        assertEquals((byte) 7, Converter.convert2byte("7"));

        // overflow handling – Java byte overflow semantics apply
        // 130 as a byte is -126 (130 - 256)
        assertEquals((byte) -126, Converter.convert2byte(Integer.valueOf(130)));
    }
}
