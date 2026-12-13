package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2byte_23_SDTest {

    @Test
    public void testConvert2byte() {
        // null should return 0
        assertEquals((byte) 0, Converter.convert2byte(null));

        // direct byte
        assertEquals((byte) 5, Converter.convert2byte((byte) 5));

        // short, int, long (including overflow behavior)
        assertEquals((byte) 123, Converter.convert2byte((short) 123));
        assertEquals((byte) 0, Converter.convert2byte(256));          // 256 -> 0 (overflow)
        assertEquals((byte) -1, Converter.convert2byte(-1L));

        // floating point values are truncated toward zero
        assertEquals((byte) 12, Converter.convert2byte(12.7f));
        assertEquals((byte) -3, Converter.convert2byte(-3.9d));

        // boolean values
        assertEquals((byte) 1, Converter.convert2byte(true));
        assertEquals((byte) 0, Converter.convert2byte(false));

        // character value (ASCII code)
        assertEquals((byte) 65, Converter.convert2byte('A'));

        // numeric strings
        assertEquals((byte) 42, Converter.convert2byte("42"));

        // non‑numeric string should throw IllegalArgumentException
        try {
            Converter.convert2byte("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
