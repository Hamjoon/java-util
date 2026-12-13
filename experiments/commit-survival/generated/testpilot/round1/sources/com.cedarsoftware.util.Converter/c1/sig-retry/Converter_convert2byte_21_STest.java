package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2byte_21_STest {

    @Test
    public void testConvert2byte() {
        // null input should yield the default byte value 0
        assertEquals((byte) 0, Converter.convert2byte(null));

        // direct Byte instance
        assertEquals((byte) 5, Converter.convert2byte(Byte.valueOf((byte) 5)));

        // Number subclasses are converted via byteValue()
        assertEquals((byte) 123, Converter.convert2byte(Integer.valueOf(123)));
        assertEquals((byte) 12, Converter.convert2byte(Double.valueOf(12.9)));

        // Boolean conversion: true -> 1, false -> 0
        assertEquals((byte) 1, Converter.convert2byte(Boolean.TRUE));
        assertEquals((byte) 0, Converter.convert2byte(Boolean.FALSE));

        // Character conversion uses the Unicode code point
        assertEquals((byte) 65, Converter.convert2byte(Character.valueOf('A')));

        // String containing a valid byte literal
        assertEquals((byte) 7, Converter.convert2byte("7"));

        // Empty string is treated as zero
        assertEquals((byte) 0, Converter.convert2byte(""));

        // Invalid numeric string should result in IllegalArgumentException
        try {
            Converter.convert2byte("abc");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
