package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2char_21_SBTest {

    @Test
    public void testConvert2char() {
        // null should be converted to the null character (value 0)
        assertEquals('\0', Converter.convert2char(null));

        // A Character instance should be returned unchanged
        Character boxedA = 'A';
        assertEquals('A', Converter.convert2char(boxedA));

        // A single‑character String should be converted to that character
        assertEquals('B', Converter.convert2char("B"));

        // An Integer representing an ASCII/Unicode code point should be converted to the corresponding char
        assertEquals('C', Converter.convert2char(67)); // 67 == 'C'

        // A Long value should also be handled correctly
        assertEquals('D', Converter.convert2char(68L)); // 68 == 'D'

        // A Boolean true should be converted to the character '1' (the typical numeric conversion)
        assertEquals('1', Converter.convert2char(true));

        // A Boolean false should be converted to the character '0'
        assertEquals('0', Converter.convert2char(false));
    }
}
