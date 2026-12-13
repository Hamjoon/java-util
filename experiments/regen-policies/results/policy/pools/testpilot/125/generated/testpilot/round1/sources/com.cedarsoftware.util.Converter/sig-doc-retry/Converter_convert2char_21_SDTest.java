package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2char_21_SDTest {

    @Test
    public void testConvert2char() {
        // null should return the null character
        assertEquals('\0', Converter.convert2char(null));

        // Direct Character instance
        assertEquals('Z', Converter.convert2char(Character.valueOf('Z')));

        // Numeric conversion – int value cast to char
        assertEquals('A', Converter.convert2char(Integer.valueOf(65)));

        // String of length 1 – returns that character
        assertEquals('x', Converter.convert2char("x"));

        // Boolean true – converted to "true", first char 't'
        assertEquals('t', Converter.convert2char(Boolean.TRUE));

        // Boolean false – converted to "false", first char 'f'
        assertEquals('f', Converter.convert2char(Boolean.FALSE));

        // String longer than 1 – should throw IllegalArgumentException
        try {
            Converter.convert2char("hello");
            fail("Expected IllegalArgumentException for multi‑character string");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // Empty string – should also throw IllegalArgumentException
        try {
            Converter.convert2char("");
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
