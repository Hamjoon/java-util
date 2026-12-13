package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToCharacter_22_STest {

    @Test
    public void testConvertToCharacter() {
        // null input should return null
        assertNull("null should convert to null", Converter.convertToCharacter(null));

        // Character input should be returned unchanged
        Character original = 'z';
        assertEquals("Character should be unchanged", original, Converter.convertToCharacter(original));

        // Single‑character String should be converted to that character
        assertEquals("String \"x\" should become 'x'",
                Character.valueOf('x'), Converter.convertToCharacter("x"));

        // Empty String should convert to the null‑character (as per current library behavior)
        assertEquals("Empty string should convert to null‑character",
                Character.valueOf('\0'), Converter.convertToCharacter(""));

        // Integer (numeric) input should be cast to char (e.g., 65 -> 'A')
        assertEquals("Integer 65 should become 'A'",
                Character.valueOf('A'), Converter.convertToCharacter(65));

        // A String longer than one character should cause an IllegalArgumentException
        try {
            Converter.convertToCharacter("ab");
            fail("Expected IllegalArgumentException for multi‑character string");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }
}
