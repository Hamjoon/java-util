package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_convert2byte_21_SBDTest {

    @Test
    public void testConvert2byte() {
        // null should return 0
        assertEquals((byte) 0, Converter.convert2byte(null));

        // numeric types
        assertEquals((byte) 123, Converter.convert2byte(Integer.valueOf(123)));
        assertEquals((byte) 45, Converter.convert2byte("45"));
        assertEquals((byte) 12, Converter.convert2byte(12.9));          // double truncates
        assertEquals((byte) 200, Converter.convert2byte(200));          // overflow wraps to (byte)200

        // boolean conversion (true → 1, false → 0)
        assertEquals((byte) 1, Converter.convert2byte(Boolean.TRUE));
        assertEquals((byte) 0, Converter.convert2byte(Boolean.FALSE));

        // non‑numeric string should cause a NumberFormatException
        try {
            Converter.convert2byte("not-a-number");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (Exception e) {
            assertTrue(e instanceof NumberFormatException);
        }
    }
}
