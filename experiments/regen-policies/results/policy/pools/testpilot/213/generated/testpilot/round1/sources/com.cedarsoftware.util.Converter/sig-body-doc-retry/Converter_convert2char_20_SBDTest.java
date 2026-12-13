package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2char_20_SBDTest {

    @Test
    public void testConvert2char() {
        // null should return the null character
        assertEquals('\0', Converter.convert2char(null));

        // Character instance should be returned unchanged
        assertEquals('x', Converter.convert2char('x'));

        // Single‑character String should be converted to that char
        assertEquals('A', Converter.convert2char("A"));

        // Numeric values should be cast to char (Unicode code point)
        assertEquals('A', Converter.convert2char(65));               // int
        assertEquals('A', Converter.convert2char((short) 65));       // short
        assertEquals('A', Converter.convert2char((byte) 65));        // byte
        assertEquals('A', Converter.convert2char(65L));              // long

        // Boolean values are converted to the control characters 0x01 for true and 0x00 for false
        assertEquals((char) 1, Converter.convert2char(true));
        assertEquals((char) 0, Converter.convert2char(false));
    }
}
