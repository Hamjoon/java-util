package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2String_6_SDTest {

    @Test
    public void testConvert2String() {
        // null should become an empty string
        assertEquals("", Converter.convert2String(null));

        // Strings are returned unchanged
        assertEquals("hello world", Converter.convert2String("hello world"));

        // Primitive wrapper types are converted using their standard toString()
        assertEquals("42", Converter.convert2String(Integer.valueOf(42)));
        assertEquals("3.14", Converter.convert2String(Double.valueOf(3.14)));
        assertEquals("true", Converter.convert2String(Boolean.TRUE));

        // An object that does not have a supported conversion should throw IllegalArgumentException
        class Custom {
            @Override
            public String toString() {
                return "custom-toString";
            }
        }
        try {
            Converter.convert2String(new Custom());
            fail("Expected IllegalArgumentException for unsupported conversion");
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }
}
