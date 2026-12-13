package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToCharacter_20_SDTest {

    @Test
    public void testConvertToCharacter() {
        // null input should return null
        assertNull("Null input must return null", Converter.convertToCharacter(null));

        // Character input should be returned unchanged
        Character fromChar = 'x';
        assertEquals("Character input should be returned unchanged",
                fromChar, Converter.convertToCharacter(fromChar));

        // Single‑character String should be converted to the corresponding Character
        String fromString = "Z";
        assertEquals("String of length 1 should be converted to its Character value",
                Character.valueOf('Z'), Converter.convertToCharacter(fromString));

        // Integer (or any Number) should be converted using its int value as a Unicode code point
        Integer fromInt = 65; // Unicode code point for 'A'
        assertEquals("Number should be converted to the Character represented by its int value",
                Character.valueOf('A'), Converter.convertToCharacter(fromInt));

        // Boolean conversion follows the library's definition:
        // true  -> character with code point 1
        // false -> character with code point 0
        assertEquals("Boolean true should be converted to character code point 1",
                Character.valueOf((char) 1), Converter.convertToCharacter(Boolean.TRUE));
        assertEquals("Boolean false should be converted to character code point 0",
                Character.valueOf((char) 0), Converter.convertToCharacter(Boolean.FALSE));
    }
}
