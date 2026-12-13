package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converter_convert2char_19_SBDTest {

    @Test
    public void testConvert2char() {
        // null should be converted to the null character (char)0
        assertEquals('\0', Converter.convert2char(null));

        // Character instance should be returned unchanged
        assertEquals('Z', Converter.convert2char('Z'));

        // String of length 1 should be converted to its sole character
        assertEquals('X', Converter.convert2char("X"));

        // String longer than 1 should cause an IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> Converter.convert2char("ABC"));

        // Numeric value should be converted using its Unicode code point
        // 66 decimal corresponds to the character 'B'
        assertEquals('B', Converter.convert2char(66));

        // A floating‑point number should be truncated to an int before conversion
        // 67.9 -> 67 -> 'C'
        assertEquals('C', Converter.convert2char(67.9));
    }
}
