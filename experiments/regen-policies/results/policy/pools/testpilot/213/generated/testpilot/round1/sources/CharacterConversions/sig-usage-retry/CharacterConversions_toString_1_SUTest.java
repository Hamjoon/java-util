package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

public class CharacterConversions_toString_1_SUTest {

    @Test
    public void testToString() {
        // Arrange – create a mock Converter that returns a fixed string for any non‑String input
        Converter mockConverter = Mockito.mock(Converter.class);
        when(mockConverter.convert(any(), eq(String.class))).thenReturn("converted");

        // Act & Assert – null input should return null and never touch the converter
        assertNull(CharacterConversions.toString(null, mockConverter));
        verify(mockConverter, never()).convert(any(), any());

        // Act & Assert – a String should be returned unchanged (no conversion)
        String original = "hello world";
        assertEquals("String instances should be returned as‑is",
                original,
                CharacterConversions.toString(original, mockConverter));
        verify(mockConverter, never()).convert(eq(original), any());

        // Act & Assert – a Character should be converted to its one‑character String representation
        Character ch = 'Z';
        assertEquals("Character should become a one‑character String",
                "Z",
                CharacterConversions.toString(ch, mockConverter));
        verify(mockConverter, never()).convert(eq(ch), any());

        // Act & Assert – a char[] should be turned into a new String containing the same characters
        char[] chars = new char[]{'a', 'b', 'c'};
        assertEquals("char[] should be converted to a String with the same contents",
                "abc",
                CharacterConversions.toString(chars, mockConverter));
        verify(mockConverter, never()).convert(eq(chars), any());

        // Act & Assert – any other object (e.g., Integer) should be delegated to the Converter
        Integer number = 42;
        assertEquals("Non‑String, non‑character types should be delegated to the Converter",
                "converted",
                CharacterConversions.toString(number, mockConverter));
        verify(mockConverter, times(1)).convert(number, String.class);

        // Verify that no other interactions occurred with the mock
        verifyNoMoreInteractions(mockConverter);
    }
}
