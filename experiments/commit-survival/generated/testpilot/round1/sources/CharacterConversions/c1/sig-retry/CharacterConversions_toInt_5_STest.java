package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class CharacterConversions_toInt_5_STest {

    @Test
    public void testToIntWithCharacter() {
        // Direct conversion of a Character should return its Unicode code point.
        int charResult = CharacterConversions.toInt('A', null);
        assertEquals("Character 'A' should convert to its code point 65", 65, charResult);
    }

    @Test(expected = ClassCastException.class)
    public void testToIntWithNonCharacterThrows() {
        // When the source object is not a Character, the current implementation
        // throws a ClassCastException (fallback to Converter is not supported).
        CharacterConversions.toInt("42", null);
    }
}
