package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToCharacter_22_SBDTest {

    @Test
    public void testConvertToCharacter() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToCharacter(null));

        // Input is already a Character – should return the same instance
        Character original = 'Z';
        assertSame("Character input must be returned unchanged", original,
                Converter.convertToCharacter(original));

        // Convert from a single‑character String
        assertEquals("String \"A\" should convert to Character 'A'",
                Character.valueOf('A'), Converter.convertToCharacter("A"));

        // Convert from an Integer (ASCII code)
        assertEquals("Integer 48 should convert to Character '0'",
                Character.valueOf('0'), Converter.convertToCharacter(Integer.valueOf(48)));

        // Convert from a Double (ASCII code, fractional part ignored)
        assertEquals("Double 66.0 should convert to Character 'B'",
                Character.valueOf('B'), Converter.convertToCharacter(Double.valueOf(66.0)));
    }
}
