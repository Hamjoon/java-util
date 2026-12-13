package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2char_19_SBTest {

    @Test
    public void testConvert2char() {
        // null should be converted to the null character (value 0)
        assertEquals('\0', Converter.convert2char(null));

        // A Character instance should be returned unchanged
        Character charObj = 'z';
        assertEquals('z', Converter.convert2char(charObj));

        // A numeric value that corresponds to a Unicode code point should be converted
        Integer intVal = 65; // Unicode code point for 'A'
        assertEquals('A', Converter.convert2char(intVal));

        // A single‑character String should be converted to that character
        String str = "b";
        assertEquals('b', Converter.convert2char(str));
    }
}
