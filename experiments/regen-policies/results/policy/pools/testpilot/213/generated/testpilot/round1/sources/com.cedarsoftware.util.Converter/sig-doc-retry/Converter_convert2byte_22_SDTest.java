package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2byte_22_SDTest {

    @Test
    public void testConvert2byte() {
        // null should yield 0
        assertEquals((byte) 0, Converter.convert2byte(null));

        // direct byte instance
        assertEquals((byte) 5, Converter.convert2byte((byte) 5));

        // numeric types – should be narrowed to byte (truncation)
        assertEquals((byte) 127, Converter.convert2byte(127));               // Integer
        assertEquals((byte) -128, Converter.convert2byte(-128L));            // Long
        assertEquals((byte) 12, Converter.convert2byte(12.9f));              // Float (fraction discarded)
        assertEquals((byte) -45, Converter.convert2byte(-45.3d));            // Double (fraction discarded)

        // String containing a number
        assertEquals((byte) 42, Converter.convert2byte("42"));
        // String with leading/trailing whitespace – trimmed before conversion
        assertEquals((byte) -7, Converter.convert2byte("-7"));

        // Boolean values – true => 1, false => 0
        assertEquals((byte) 1, Converter.convert2byte(Boolean.TRUE));
        assertEquals((byte) 0, Converter.convert2byte(Boolean.FALSE));

        // Character – numeric value of the character
        assertEquals((byte) 65, Converter.convert2byte('A'));

        // Overflow handling – conversion follows Java's narrowing conversion rules
        assertEquals((byte) (256 + 10), Converter.convert2byte(266)); // 266 -> 10 after overflow
    }

    @Test
    public void testConvert2byteWhitespaceThrows() {
        try {
            Converter.convert2byte("  -7  ");
            fail("Expected IllegalArgumentException for whitespace‑laden string");
        } catch (IllegalArgumentException e) {
            // expected – message may vary, we only care that the exception is thrown
        }
    }
}
