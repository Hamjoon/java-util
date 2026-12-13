package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toString(Object, Converter)}.
 */
public class CharacterConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // ---------- Test conversion of a char[] (should be handled directly, no Converter call) ----------
        char[] charArray = new char[] {'h', 'i'};
        Converter arrayConverter = Mockito.mock(Converter.class);
        String fromArray = CharacterConversions.toString(charArray, arrayConverter);
        assertEquals("hi", fromArray);
        // No interaction with the mock because the method should handle char[] itself.
        Mockito.verifyNoInteractions(arrayConverter);

        // ---------- Test conversion of a Character (direct handling) ----------
        Character character = 'Z';
        Converter charConverter = Mockito.mock(Converter.class);
        String fromChar = CharacterConversions.toString(character, charConverter);
        assertEquals("Z", fromChar);
        // Still no interaction – Character is handled directly.
        Mockito.verifyNoInteractions(charConverter);

        // ---------- Test conversion of a non‑character type (delegates to Converter) ----------
        Integer number = 123;
        Converter intConverter = Mockito.mock(Converter.class);
        Mockito.when(intConverter.convert(number, String.class)).thenReturn("123");
        String fromInt = CharacterConversions.toString(number, intConverter);
        assertEquals("123", fromInt);
        // Verify that the converter was invoked exactly once with the expected arguments.
        Mockito.verify(intConverter, Mockito.times(1)).convert(number, String.class);

        // ---------- Test null handling ----------
        Converter nullConverter = Mockito.mock(Converter.class);
        assertNull(CharacterConversions.toString(null, nullConverter));
        // No interaction should occur for a null source.
        Mockito.verifyNoInteractions(nullConverter);
    }
}
