package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2byte_23_SBDTest {

    @Test
    public void testConvert2byte() {
        // null should return 0
        assertEquals((byte) 0, Converter.convert2byte(null));

        // direct numeric types
        assertEquals((byte) 5, Converter.convert2byte((byte) 5));
        assertEquals((byte) 5, Converter.convert2byte((short) 5));
        assertEquals((byte) 5, Converter.convert2byte(5));
        assertEquals((byte) -12, Converter.convert2byte(-12L));

        // floating point values are truncated toward zero
        assertEquals((byte) 5, Converter.convert2byte(5.9));
        assertEquals((byte) -5, Converter.convert2byte(-5.1f));

        // String values that represent numbers
        assertEquals((byte) 7, Converter.convert2byte("7"));
        assertEquals((byte) -3, Converter.convert2byte("-3"));

        // String that does not represent a number should throw an IllegalArgumentException
        try {
            Converter.convert2byte("not-a-number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // Boolean values
        assertEquals((byte) 1, Converter.convert2byte(true));
        assertEquals((byte) 0, Converter.convert2byte(false));

        // Values that overflow the byte range are cast like a normal Java cast
        assertEquals((byte) (130), Converter.convert2byte(130));   // 130 -> -126
        assertEquals((byte) (-130), Converter.convert2byte(-130)); // -130 -> 126
    }
}
