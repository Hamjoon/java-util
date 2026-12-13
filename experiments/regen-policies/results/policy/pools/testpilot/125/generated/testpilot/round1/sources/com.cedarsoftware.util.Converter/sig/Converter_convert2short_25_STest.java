package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2short_25_STest {

    @Test
    public void testConvert2short() {
        // null should return the library's defined null short value (usually 0)
        assertEquals(CommonValues.NULL_SHORT, Converter.convert2short(null));

        // numeric types
        assertEquals((short) 42, Converter.convert2short(42));                 // Integer
        assertEquals((short) -7, Converter.convert2short((short) -7));           // Short
        assertEquals((short) 127, Converter.convert2short((byte) 127));        // Byte
        assertEquals((short) 12345, Converter.convert2short(12345L));           // Long
        assertEquals((short) 3, Converter.convert2short(3.99d));               // Double (truncates)
        assertEquals((short) -2, Converter.convert2short(-2.5f));              // Float (truncates)

        // String representations
        assertEquals((short) 256, Converter.convert2short("256"));
        assertEquals((short) -12, Converter.convert2short("-12"));

        // Boolean conversion: true -> 1, false -> 0
        assertEquals((short) 1, Converter.convert2short(Boolean.TRUE));
        assertEquals((short) 0, Converter.convert2short(Boolean.FALSE));

        // Character conversion: numeric value of the character
        assertEquals((short) 'A', Converter.convert2short('A'));

        // Invalid numeric string should cause a NumberFormatException
        try {
            Converter.convert2short("not-a-number");
            fail("Expected NumberFormatException for non‑numeric string");
        } catch (NumberFormatException ignored) {
            // expected
        }

        // Unsupported type should cause IllegalArgumentException
        try {
            Converter.convert2short(new Object());
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
