package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToCharacter_20_STest {

    @Test
    public void testConvertToCharacter() {
        // null input should return null
        assertNull(Converter.convertToCharacter(null));

        // Character input should be returned unchanged (value equality)
        Character original = 'Z';
        assertEquals(original, Converter.convertToCharacter(original));

        // Single‑character String should be converted to the corresponding Character
        assertEquals(Character.valueOf('x'), Converter.convertToCharacter("x"));

        // Number input should be converted using its int value (65 -> 'A')
        Integer intValue = 65;
        assertEquals(Character.valueOf('A'), Converter.convertToCharacter(intValue));

        // Empty String should cause an IllegalArgumentException
        try {
            Converter.convertToCharacter("");
            fail("Expected IllegalArgumentException for empty string");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // String longer than one character should cause an IllegalArgumentException
        try {
            Converter.convertToCharacter("ab");
            fail("Expected IllegalArgumentException for multi‑character string");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
