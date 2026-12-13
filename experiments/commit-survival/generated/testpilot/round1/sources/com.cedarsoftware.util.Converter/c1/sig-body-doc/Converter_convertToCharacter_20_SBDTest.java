package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToCharacter_20_SBDTest {

    @Test
    public void testConvertToCharacter() {
        // null input should return null
        assertNull("null input must return null", Converter.convertToCharacter(null));

        // Input already a Character should be returned unchanged
        Character fromChar = Converter.convertToCharacter('x');
        assertEquals("Character input should be returned unchanged", Character.valueOf('x'), fromChar);

        // Numeric input should be converted using its int value (65 -> 'A')
        Character fromInt = Converter.convertToCharacter(65);
        assertEquals("Integer 65 should convert to character 'A'", Character.valueOf('A'), fromInt);

        // String of length 1 should be converted to its sole character
        Character fromString = Converter.convertToCharacter("z");
        assertEquals("String \"z\" should convert to character 'z'", Character.valueOf('z'), fromString);

        // String longer than 1 character – the converter returns the first character
        Character fromLongString = Converter.convertToCharacter("hello");
        assertEquals("String \"hello\" should convert to its first character 'h'", Character.valueOf('h'), fromLongString);
    }
}
