package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToCharacter_21_SDTest {

    @Test
    public void testConvertToCharacter() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToCharacter(null));

        // Character input should be returned unchanged
        Character ch = 'A';
        assertEquals("Character input should be returned unchanged", ch, Converter.convertToCharacter(ch));

        // Single‑character String should be converted to the corresponding Character
        assertEquals("String \"z\" should convert to Character 'z'",
                Character.valueOf('z'), Converter.convertToCharacter("z"));

        // Numeric input should be converted using the numeric value as a Unicode code point
        Integer intVal = 65; // Unicode for 'A'
        assertEquals("Integer 65 should convert to Character 'A'",
                Character.valueOf('A'), Converter.convertToCharacter(intVal));

        // A String longer than one character should cause an IllegalArgumentException
        try {
            Converter.convertToCharacter("too long");
            fail("Expected IllegalArgumentException for multi‑character String");
        } catch (IllegalArgumentException e) {
            // expected – test passes
        }

        // Boolean values are converted to '1' for true and '0' for false
        assertEquals("Boolean TRUE should convert to Character '1'",
                Character.valueOf('1'), Converter.convertToCharacter(Boolean.TRUE));
        assertEquals("Boolean FALSE should convert to Character '0'",
                Character.valueOf('0'), Converter.convertToCharacter(Boolean.FALSE));

        // A non‑convertible type (e.g., an arbitrary Object) should cause an IllegalArgumentException
        try {
            Converter.convertToCharacter(new Object());
            fail("Expected IllegalArgumentException for unsupported Object input");
        } catch (IllegalArgumentException e) {
            // expected – test passes
        }
    }
}
