package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2char_19_STest {

    @Test
    public void testConvert2char() {
        // null should return the default char value (usually '\0')
        assertEquals(CommonValues.CHAR_DEFAULT, Converter.convert2char(null));

        // Character instance should be returned unchanged
        assertEquals('a', Converter.convert2char(Character.valueOf('a')));

        // Number (Integer) should be cast to char (65 -> 'A')
        assertEquals('A', Converter.convert2char(Integer.valueOf(65)));

        // String with more than one character should return the first character
        assertEquals('x', Converter.convert2char("xyz"));

        // Empty string should return the default char value
        assertEquals(CommonValues.CHAR_DEFAULT, Converter.convert2char(""));

        // An object whose toString returns a non‑empty string should yield the first char of that string
        Object obj = new Object() {
            @Override
            public String toString() {
                return "hello";
            }
        };
        assertEquals('h', Converter.convert2char(obj));
    }
}
