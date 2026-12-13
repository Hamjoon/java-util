package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToCharacter_20_STest {

    @Test
    public void testConvertToCharacter() {
        // null input should return null
        assertNull(Converter.convertToCharacter(null));

        // Already a Character should be returned unchanged
        Character ch = 'Z';
        assertSame(ch, Converter.convertToCharacter(ch));

        // Single‑character String should be converted to that character
        assertEquals(Character.valueOf('A'), Converter.convertToCharacter("A"));

        // Multi‑character String – should throw IllegalArgumentException
        try {
            Converter.convertToCharacter("Mango");
            fail("Expected IllegalArgumentException for multi‑character string");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Numeric types are converted via their int value
        assertEquals(Character.valueOf('A'), Converter.convertToCharacter(Integer.valueOf(65)));
        assertEquals(Character.valueOf('B'), Converter.convertToCharacter(Byte.valueOf((byte) 66)));
        assertEquals(Character.valueOf('C'), Converter.convertToCharacter(Long.valueOf(67L)));

        // Boolean true/false are converted to '1' and '0' respectively
        assertEquals(Character.valueOf('1'), Converter.convertToCharacter(Boolean.TRUE));
        assertEquals(Character.valueOf('0'), Converter.convertToCharacter(Boolean.FALSE));
    }
}
