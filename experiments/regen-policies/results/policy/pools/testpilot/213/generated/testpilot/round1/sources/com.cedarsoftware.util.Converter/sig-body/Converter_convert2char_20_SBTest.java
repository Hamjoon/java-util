package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2char_20_SBTest {

    @Test
    public void testConvert2char() {
        // null input should yield the null character (value 0)
        assertEquals('\0', Converter.convert2char(null));

        // Direct char input should be returned unchanged
        assertEquals('x', Converter.convert2char('x'));

        // Numeric types are converted via their Unicode code point
        assertEquals('A', Converter.convert2char(65));          // int → 'A'
        assertEquals('B', Converter.convert2char(66L));         // long → 'B'

        // String containing a single character is converted to that character
        assertEquals('z', Converter.convert2char("z"));

        // String containing a numeric value is parsed and then converted
        assertEquals('C', Converter.convert2char("67"));        // "67" → 67 → 'C'
    }
}
