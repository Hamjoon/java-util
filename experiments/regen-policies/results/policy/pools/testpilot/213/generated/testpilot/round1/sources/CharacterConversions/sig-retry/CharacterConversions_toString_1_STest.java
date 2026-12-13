package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterConversions_toString_1_STest {

    @Test
    public void testToString() {
        // When the source value is null the conversion returns the literal string "null"
        assertEquals("null", CharacterConversions.toString(null, null));

        // String input should be returned unchanged (same instance)
        String original = "hello world";
        assertSame(original, CharacterConversions.toString(original, null));

        // Primitive char should be converted to a one‑character string
        assertEquals("a", CharacterConversions.toString('a', null));

        // Character object should be converted to a one‑character string
        Character charObj = Character.valueOf('b');
        assertEquals("b", CharacterConversions.toString(charObj, null));

        // char[] should be concatenated into a string
        char[] chars = new char[] { 'x', 'y', 'z' };
        assertEquals("xyz", CharacterConversions.toString(chars, null));

        // Any other object should be delegated to the provided Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer number = 123;
        Mockito.when(mockConverter.convert(number, String.class)).thenReturn("123");

        assertEquals("123", CharacterConversions.toString(number, mockConverter));
        Mockito.verify(mockConverter).convert(number, String.class);
    }
}
