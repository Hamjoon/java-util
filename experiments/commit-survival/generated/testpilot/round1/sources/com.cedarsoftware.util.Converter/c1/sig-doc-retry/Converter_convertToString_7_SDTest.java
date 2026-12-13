package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToString_7_SDTest {

    @Test
    public void testConvertToString() {
        // null should stay null
        assertNull("convertToString(null) must return null", Converter.convertToString(null));

        // primitive wrapper types
        assertEquals("123", Converter.convertToString(123));
        assertEquals("true", Converter.convertToString(Boolean.TRUE));
        assertEquals("a", Converter.convertToString('a'));

        // String is returned unchanged
        String original = "Hello, World!";
        assertEquals(original, Converter.convertToString(original));

        // An object that does NOT have a supported conversion should throw IllegalArgumentException
        Object custom = new Object() {
            @Override
            public String toString() {
                return "customString";
            }
        };
        try {
            Converter.convertToString(custom);
            fail("Expected IllegalArgumentException for unsupported conversion");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
