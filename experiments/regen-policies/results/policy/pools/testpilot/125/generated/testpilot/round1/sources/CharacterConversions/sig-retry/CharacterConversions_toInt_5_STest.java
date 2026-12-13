package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toInt(Object, Converter)}.
 */
public class CharacterConversions_toInt_5_STest {

    @Test
    public void testToInt() {
        // 1) Verify conversion of a Character (no custom Converter needed)
        // CharacterConversions.toInt returns the Unicode code point of the character.
        // For '7' the code point is 55, not the numeric digit value 7.
        int fromChar = CharacterConversions.toInt('7', null);
        assertEquals("Character '7' should be converted to its code point 55", 55, fromChar);

        // 2) Verify conversion of a numeric String using a custom Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        // The library expects the Converter to be asked to convert the source object to Integer
        Mockito.when(mockConverter.convert("123", Integer.class)).thenReturn(123);

        int fromString = CharacterConversions.toInt("123", mockConverter);
        assertEquals("String \"123\" should be converted to int 123 via the mock Converter", 123, fromString);

        // Ensure the mock was actually invoked with the expected arguments
        Mockito.verify(mockConverter).convert("123", Integer.class);
    }
}
