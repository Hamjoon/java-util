package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2byte_23_STest {

    @Test
    public void testConvert2byte() {
        // null should convert to the default byte value (0)
        assertEquals((byte)0, Converter.convert2byte(null));

        // Numbers within byte range
        assertEquals((byte)100, Converter.convert2byte(Integer.valueOf(100)));
        assertEquals((byte)-50, Converter.convert2byte(Short.valueOf((short)-50)));

        // Numbers outside the byte range are truncated to the low‑order 8 bits
        assertEquals((byte)200, Converter.convert2byte(Long.valueOf(200L))); // 200 -> -56
        assertEquals((byte)-56, Converter.convert2byte(Long.valueOf(200L)));

        // String representations of numbers
        assertEquals((byte)127, Converter.convert2byte("127"));
        assertEquals((byte)-128, Converter.convert2byte("-128"));

        // Boolean values
        assertEquals((byte)1, Converter.convert2byte(Boolean.TRUE));
        assertEquals((byte)0, Converter.convert2byte(Boolean.FALSE));

        // Character conversion (ASCII/Unicode code point)
        assertEquals((byte)65, Converter.convert2byte('A'));

        // Invalid string should result in an IllegalArgumentException (or NumberFormatException)
        try {
            Converter.convert2byte("not-a-number");
            fail("Expected an IllegalArgumentException for non‑numeric string");
        } catch (Exception e) {
            // The exact exception type may vary between implementations; accept either.
            assertTrue(e instanceof IllegalArgumentException || e instanceof NumberFormatException);
        }
    }
}
