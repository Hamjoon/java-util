package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2String_6_SBDTest {

    @Test
    public void testConvert2String() {
        // Null input should return an empty string
        assertEquals("", Converter.convert2String(null));

        // Passing a String should return the same string
        assertEquals("hello world", Converter.convert2String("hello world"));

        // Numeric wrappers are converted to their textual representation
        assertEquals("123", Converter.convert2String(Integer.valueOf(123)));
        assertEquals("45.67", Converter.convert2String(Double.valueOf(45.67)));

        // Boolean values are converted to "true"/"false"
        assertEquals("true", Converter.convert2String(Boolean.TRUE));
        assertEquals("false", Converter.convert2String(Boolean.FALSE));
    }
}
