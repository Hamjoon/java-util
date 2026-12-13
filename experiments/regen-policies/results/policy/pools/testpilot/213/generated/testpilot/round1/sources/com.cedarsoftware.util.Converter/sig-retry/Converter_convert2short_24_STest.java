package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2short_24_STest {

    @Test
    public void testConvert2short() {
        // null should be converted to 0
        assertEquals((short) 0, Converter.convert2short(null));

        // Boolean values
        assertEquals((short) 1, Converter.convert2short(Boolean.TRUE));
        assertEquals((short) 0, Converter.convert2short(Boolean.FALSE));

        // Numeric primitive wrappers
        assertEquals((short) 123, Converter.convert2short(Byte.valueOf((byte) 123)));
        assertEquals((short) 321, Converter.convert2short(Short.valueOf((short) 321)));
        assertEquals((short) 4567, Converter.convert2short(Integer.valueOf(4567)));
        assertEquals((short) 40000, Converter.convert2short(Long.valueOf(40000L)));
        assertEquals((short) 12, Converter.convert2short(Float.valueOf(12.9f)));
        assertEquals((short) 34, Converter.convert2short(Double.valueOf(34.7)));

        // String representations of numbers
        assertEquals((short) 77, Converter.convert2short("77"));
        assertEquals((short) -55, Converter.convert2short("-55"));

        // String that cannot be parsed – should throw IllegalArgumentException
        try {
            Converter.convert2short("not a number");
            fail("Expected IllegalArgumentException for non‑numeric string");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // Overflow behavior – should throw IllegalArgumentException
        try {
            Converter.convert2short(32768); // 32768 is outside short range
            fail("Expected IllegalArgumentException for overflow value 32768");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        try {
            Converter.convert2short(65535); // 65535 is outside short range
            fail("Expected IllegalArgumentException for overflow value 65535");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
