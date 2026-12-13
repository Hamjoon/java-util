package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link CharacterConversions#toString(Object, Converter)}.
 */
public class CharacterConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // ---------- Test conversion of a char[] (delegates to Converter) ----------
        char[] charArray = new char[] {'h', 'i'};
        Converter arrayConverter = mock(Converter.class);
        // The current implementation does not handle char[] directly, so we expect it to delegate.
        when(arrayConverter.convert(charArray, String.class)).thenReturn("hi");
        String fromArray = CharacterConversions.toString(charArray, arrayConverter);
        assertEquals("hi", fromArray);
        // Verify that the converter was invoked exactly once with the expected arguments.
        verify(arrayConverter, times(1)).convert(charArray, String.class);
        verifyNoMoreInteractions(arrayConverter);

        // ---------- Test conversion of a Character (direct handling) ----------
        Character character = 'Z';
        Converter charConverter = mock(Converter.class);
        String fromChar = CharacterConversions.toString(character, charConverter);
        assertEquals("Z", fromChar);
        // Character is handled directly – no interaction with the mock.
        verifyNoInteractions(charConverter);

        // ---------- Test conversion of a non‑character type (delegates to Converter) ----------
        Integer number = 123;
        Converter intConverter = mock(Converter.class);
        when(intConverter.convert(number, String.class)).thenReturn("123");
        String fromInt = CharacterConversions.toString(number, intConverter);
        assertEquals("123", fromInt);
        // Verify that the converter was invoked exactly once with the expected arguments.
        verify(intConverter, times(1)).convert(number, String.class);
        verifyNoMoreInteractions(intConverter);

        // ---------- Test null handling ----------
        Converter nullConverter = mock(Converter.class);
        assertNull(CharacterConversions.toString(null, nullConverter));
        // No interaction should occur for a null source.
        verifyNoInteractions(nullConverter);
    }
}
