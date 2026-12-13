package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convert2char_21_STest {

    @Test
    public void testConvert2charValidValues() {
        // null should convert to the default char value (null character)
        assertEquals('\u0000', Converter.convert2char(null));

        // Character instance should be returned unchanged
        assertEquals('Z', Converter.convert2char(Character.valueOf('Z')));

        // String of length 1 should return the single character
        assertEquals('x', Converter.convert2char("x"));

        // Numeric values should be cast to char (e.g., 65 -> 'A')
        assertEquals('A', Converter.convert2char(Integer.valueOf(65)));
        assertEquals('B', Converter.convert2char(Long.valueOf(66L)));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testConvert2charInvalidString() {
        // Strings longer than 1 character are not considered valid char literals
        // and should cause an IllegalArgumentException.
        Converter.convert2char("hello");
    }
}
