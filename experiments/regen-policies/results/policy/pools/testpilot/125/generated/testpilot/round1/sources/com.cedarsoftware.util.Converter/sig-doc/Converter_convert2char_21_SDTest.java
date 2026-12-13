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
        assertEquals((char)65, Converter.convert2char(Integer.valueOf(65))); // 'A'

        // String of length 1 – returns that character
        assertEquals('x', Converter.convert2char("x"));

        // String longer than 1 – returns the first character
        assertEquals('h', Converter.convert2char("hello"));

        // Empty string – should return the null character
        assertEquals('\0', Converter.convert2char(""));

        // Boolean true – converted to "true", first char 't'
        assertEquals('t', Converter.convert2char(Boolean.TRUE));

        // Boolean false – converted to "false", first char 'f'
        assertEquals('f', Converter.convert2char(Boolean.FALSE));
    }
}
