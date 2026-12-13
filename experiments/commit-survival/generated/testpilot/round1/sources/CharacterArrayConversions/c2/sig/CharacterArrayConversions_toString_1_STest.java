package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class CharacterArrayConversions_toString_1_STest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter that will be used for non‑character‑array inputs
        Converter mockConverter = mock(Converter.class);
        // When the mock is asked to convert an Integer to String, return the expected string
        when(mockConverter.convert(eq(123), eq(String.class))).thenReturn("123");

        // 1. char[] input – should be converted directly without invoking the Converter
        char[] charArray = new char[] { 'a', 'b', 'c' };
        String resultFromCharArray = CharacterArrayConversions.toString(charArray, mockConverter);
        assertEquals("abc", resultFromCharArray);
        // Verify that the mock Converter was NOT used for the char[] case
        verify(mockConverter, never()).convert(any(), any());

        // 2. Character[] input – also should be converted directly
        Character[] characterArray = new Character[] { 'x', 'y', 'z' };
        String resultFromCharacterArray = CharacterArrayConversions.toString(characterArray, mockConverter);
        assertEquals("xyz", resultFromCharacterArray);
        // Still no interaction with the mock Converter
        verify(mockConverter, never()).convert(any(), any());

        // 3. Non‑character‑array input – the method should delegate to the Converter
        Integer nonCharInput = 123;
        String resultFromNonChar = CharacterArrayConversions.toString(nonCharInput, mockConverter);
        assertEquals("123", resultFromNonChar);
        // Verify that the mock Converter was called exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(eq(nonCharInput), eq(String.class));
    }
}
