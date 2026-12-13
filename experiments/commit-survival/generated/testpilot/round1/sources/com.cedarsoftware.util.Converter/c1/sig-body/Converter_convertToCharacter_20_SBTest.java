package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToCharacter_20_SBTest {

    @Test
    public void testConvertToCharacter() {
        // null input should return null
        assertNull(Converter.convertToCharacter(null));

        // Input is already a Character
        Character original = 'Q';
        assertEquals(original, Converter.convertToCharacter(original));

        // Single‑character String should be converted to the same character
        assertEquals(Character.valueOf('Z'), Converter.convertToCharacter("Z"));

        // Numeric input should be treated as a Unicode code point
        assertEquals(Character.valueOf('A'), Converter.convertToCharacter(Integer.valueOf(65)));

        // Multi‑character String should cause an IllegalArgumentException
        try {
            Converter.convertToCharacter("AB");
            fail("Expected IllegalArgumentException for multi‑character String");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
