package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_convertToCharacter_20_SBDTest {

    @Test
    public void testConvertToCharacter() {
        // null input should return null
        assertNull(Converter.convertToCharacter(null));

        // Character input should be returned unchanged
        Character fromChar = Converter.convertToCharacter('Z');
        assertEquals(Character.valueOf('Z'), fromChar);

        // String of length 1 should be converted to the corresponding Character
        Character fromString = Converter.convertToCharacter("M");
        assertEquals(Character.valueOf('M'), fromString);

        // Numeric input should be interpreted as a Unicode code point
        Character fromInt = Converter.convertToCharacter(66); // 66 == 'B'
        assertEquals(Character.valueOf('B'), fromInt);

        // String longer than 1 character should cause an IllegalArgumentException
        try {
            Converter.convertToCharacter("TooLong");
            fail("Expected IllegalArgumentException for String longer than one character");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
