package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2char_19_SBDTest {

    @Test
    public void testConvert2char() {
        // null should return the default char value (char)0
        assertEquals((char) 0, Converter.convert2char(null));

        // Direct Character instance should be returned unchanged
        Character charObj = 'Z';
        assertEquals('Z', Converter.convert2char(charObj));

        // Single‑character String should be converted to its first (and only) char
        assertEquals('M', Converter.convert2char("M"));

        // Numeric values should be cast to char (e.g., 65 -> 'A')
        assertEquals('A', Converter.convert2char(Integer.valueOf(65)));
        assertEquals('B', Converter.convert2char(Long.valueOf(66L)));
        assertEquals('C', Converter.convert2char(Double.valueOf(67.0)));

        // Boolean values are converted to char 1 for true and char 0 for false
        assertEquals((char) 1, Converter.convert2char(Boolean.TRUE));
        assertEquals((char) 0, Converter.convert2char(Boolean.FALSE));
    }
}
