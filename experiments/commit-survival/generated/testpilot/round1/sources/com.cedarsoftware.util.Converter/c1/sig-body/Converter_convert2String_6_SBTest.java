package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2String_6_SBTest {

    @Test
    public void testConvert2String() {
        // When the input is null the method must return an empty string.
        assertEquals("Null input should yield empty string", "", Converter.convert2String(null));

        // When the input is a non‑null object the method should delegate to the internal
        // converter and return the String representation.  For a simple Integer the
        // expected result is its decimal representation.
        Integer number = 123;
        String converted = Converter.convert2String(number);
        assertEquals("Integer conversion should produce its decimal string", "123", converted);
    }
}
