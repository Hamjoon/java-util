package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToCharacter_22_SBTest {

    @Test
    public void testConvertToCharacter() {
        // null input should return null
        assertNull("Null input should produce null", Converter.convertToCharacter(null));

        // Character input should return the same character (or an equal one)
        Character original = 'Z';
        Character resultChar = Converter.convertToCharacter(original);
        assertNotNull("Result should not be null for Character input", resultChar);
        assertEquals("Character conversion should preserve value", original, resultChar);

        // String of length 1 should be converted to the corresponding Character
        assertEquals("String \"A\" should convert to Character 'A'",
                Character.valueOf('A'), Converter.convertToCharacter("A"));

        // Integer representing a Unicode code point should be converted to the corresponding Character
        assertEquals("Integer 65 should convert to Character 'A'",
                Character.valueOf('A'), Converter.convertToCharacter(65));

        // Byte value should also be converted correctly
        assertEquals("Byte 66 should convert to Character 'B'",
                Character.valueOf('B'), Converter.convertToCharacter((byte)66));
    }
}
