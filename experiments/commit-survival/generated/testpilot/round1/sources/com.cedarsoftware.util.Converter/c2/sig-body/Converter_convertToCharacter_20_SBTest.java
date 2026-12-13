package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToCharacter_20_SBTest {

    @Test
    public void testConvertToCharacter() {
        // null input should return null
        assertNull(Converter.convertToCharacter(null));

        // Input already a Character should be returned unchanged
        Character original = 'Z';
        assertEquals(original, Converter.convertToCharacter(original));

        // Single‑character String should be converted to the corresponding Character
        assertEquals(Character.valueOf('x'), Converter.convertToCharacter("x"));

        // Multi‑character String should cause an IllegalArgumentException
        try {
            Converter.convertToCharacter("ab");
            fail("Expected IllegalArgumentException for a String longer than one character");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Numeric value should be converted to the corresponding Unicode character
        assertEquals(Character.valueOf('A'), Converter.convertToCharacter(65));
    }
}
