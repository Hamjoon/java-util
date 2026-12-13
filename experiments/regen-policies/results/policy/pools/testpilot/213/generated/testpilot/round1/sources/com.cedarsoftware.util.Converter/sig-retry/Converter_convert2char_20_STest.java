package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2char_20_STest {

    @Test
    public void testConvert2char() {
        // null should yield the default char value (null character)
        assertEquals('\0', Converter.convert2char(null));

        // Direct Character instance
        Character charObj = 'Z';
        assertEquals('Z', Converter.convert2char(charObj));

        // Primitive char (autoboxed to Character)
        assertEquals('Q', Converter.convert2char('Q'));

        // String of length 1
        assertEquals('M', Converter.convert2char("M"));

        // String longer than 1 – the converter should throw an IllegalArgumentException
        try {
            Converter.convert2char("Hello");
            fail("Expected IllegalArgumentException for multi‑character string");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the inability to parse the value
            assertTrue(e.getMessage().contains("Unable to parse"));
        }

        // Integer (numeric conversion to char)
        assertEquals('A', Converter.convert2char(65));          // 65 -> 'A'
        assertEquals('a', Converter.convert2char(97L));        // long 97 -> 'a'

        // Float / Double – numeric conversion via intValue()
        assertEquals(' ', Converter.convert2char(32.5f));       // 32 -> space character
        assertEquals('!', Converter.convert2char(33.9d));       // 33 -> '!'

        // Boolean – true maps to '1', false maps to '0' (as per library convention)
        assertEquals('1', Converter.convert2char(Boolean.TRUE));
        assertEquals('0', Converter.convert2char(Boolean.FALSE));
    }
}
