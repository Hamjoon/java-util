package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2char_19_SBTest {

    @Test
    public void testConvert2char() {
        // null input should return the null‑char (character with value 0)
        assertEquals('\0', Converter.convert2char(null));

        // direct Character instance – should be returned unchanged
        assertEquals('a', Converter.convert2char('a'));

        // single‑character String – should be converted to the same char
        assertEquals('Z', Converter.convert2char("Z"));

        // numeric value – the numeric value is interpreted as the Unicode code point
        // 65 is the code point for 'A'
        assertEquals('A', Converter.convert2char(65));

        // an object that cannot be converted should cause an IllegalArgumentException
        try {
            Converter.convert2char(new Object());
            fail("Expected IllegalArgumentException for unsupported conversion");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
