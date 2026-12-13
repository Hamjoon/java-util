package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToCharacter_20_SDTest {

    @Test
    public void testConvertToCharacter() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToCharacter(null));

        // already a Character – should be returned unchanged
        Character ch = 'z';
        assertEquals("Character input should be returned unchanged", ch, Converter.convertToCharacter(ch));

        // single‑character String – should be converted to the first (and only) char
        assertEquals("String \"x\" should convert to character 'x'",
                Character.valueOf('x'), Converter.convertToCharacter("x"));

        // Number – the numeric value is cast to a char (65 -> 'A')
        assertEquals("Integer 65 should convert to character 'A'",
                Character.valueOf('A'), Converter.convertToCharacter(Integer.valueOf(65)));

        // Boolean – true maps to '1', false maps to '0' (as defined by the Converter)
        assertEquals("Boolean TRUE should convert to character '1'",
                Character.valueOf('1'), Converter.convertToCharacter(Boolean.TRUE));
        assertEquals("Boolean FALSE should convert to character '0'",
                Character.valueOf('0'), Converter.convertToCharacter(Boolean.FALSE));
    }
}
