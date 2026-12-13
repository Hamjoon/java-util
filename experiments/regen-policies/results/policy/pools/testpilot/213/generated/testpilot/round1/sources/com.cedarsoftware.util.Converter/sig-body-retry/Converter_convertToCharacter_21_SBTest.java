package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToCharacter_21_SBTest {

    @Test
    public void testConvertToCharacter() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToCharacter(null));

        // Input already a Character should be returned unchanged
        Character original = 'z';
        assertSame("Character input should be returned unchanged", original,
                Converter.convertToCharacter(original));

        // Single‑character String should be converted to the corresponding Character
        assertEquals("String \"a\" should convert to Character 'a'",
                Character.valueOf('a'), Converter.convertToCharacter("a"));

        // Numeric input should be cast to char (e.g., 65 -> 'A')
        assertEquals("Integer 65 should convert to Character 'A'",
                Character.valueOf('A'), Converter.convertToCharacter(65));

        // Boolean input is converted to its numeric representation:
        // true -> (char)1, false -> (char)0
        assertEquals("Boolean TRUE should convert to character with code 1",
                Character.valueOf((char) 1), Converter.convertToCharacter(Boolean.TRUE));
        assertEquals("Boolean FALSE should convert to character with code 0",
                Character.valueOf((char) 0), Converter.convertToCharacter(Boolean.FALSE));

        // Empty String should return null (no character to extract)
        assertNull("Empty string should return null", Converter.convertToCharacter(""));

        // Multi‑character String should return the first character
        assertEquals("String \"hello\" should convert to first character 'h'",
                Character.valueOf('h'), Converter.convertToCharacter("hello"));
    }
}
