package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2byte_21_SDTest {

    @Test
    public void testConvert2byte() {
        // null should be converted to 0
        assertEquals((byte) 0, Converter.convert2byte(null));

        // direct byte value
        assertEquals((byte) 5, Converter.convert2byte((byte) 5));

        // Integer within byte range
        assertEquals((byte) 10, Converter.convert2byte(Integer.valueOf(10)));

        // Long within byte range
        assertEquals((byte) 20, Converter.convert2byte(Long.valueOf(20L)));

        // String that parses to a number
        assertEquals((byte) 30, Converter.convert2byte("30"));

        // Double – fractional part is discarded
        assertEquals((byte) 12, Converter.convert2byte(Double.valueOf(12.7)));

        // Value outside the byte range should be truncated to low‑order 8 bits
        // 300 = 0x12C -> low 8 bits = 0x2C = 44
        assertEquals((byte) 44, Converter.convert2byte(Integer.valueOf(300)));
    }
}
