package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2char_21_SBDTest {

    @Test
    public void testConvert2char() {
        // null should return the null‑char (char)0
        assertEquals('\0', Converter.convert2char(null));

        // Direct Character instance should be returned unchanged
        assertEquals('z', Converter.convert2char(Character.valueOf('z')));

        // String conversion – a single‑character string is converted to that char
        assertEquals('h', Converter.convert2char("h"));

        // Numeric conversion – the numeric value is cast to char
        assertEquals('B', Converter.convert2char(Integer.valueOf(66)));
        assertEquals('A', Converter.convert2char(Long.valueOf(65L)));
    }
}
