package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert_1_SBTest {

    @Test
    public void testConvert() {
        // Simple numeric to String conversion
        String fromInt = Converter.convert(123, String.class);
        assertEquals("123", fromInt);

        // String to Integer conversion
        Integer fromString = Converter.convert("456", Integer.class);
        assertEquals(Integer.valueOf(456), fromString);

        // String to Boolean conversion (case‑insensitive)
        Boolean fromBool = Converter.convert("TrUe", Boolean.class);
        assertTrue(fromBool);

        // Null input should throw IllegalArgumentException for unsupported conversion
        try {
            Converter.convert(null, Object.class);
            fail("Expected IllegalArgumentException when converting null source");
        } catch (IllegalArgumentException e) {
            // expected exception
        }

        // Converting an object to its own type should return the same instance
        String original = "hello world";
        String same = Converter.convert(original, String.class);
        assertSame("Conversion to same type should return the original instance", original, same);
    }
}
