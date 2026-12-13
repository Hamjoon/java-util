package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterArrayConversions_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Arrange: create a non‑empty Character array with ASCII and Unicode characters
        Character[] chars = new Character[] { 'H', 'e', 'l', 'l', 'o', ' ', '世', '界' };
        // Arrange: create a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        String result = CharacterArrayConversions.toString(chars, mockConverter);

        // Assert: the result should be the concatenation of the characters in order
        assertEquals("Hello 世界", result);

        // Additional check: an empty Character array should produce an empty string
        Character[] empty = new Character[0];
        String emptyResult = CharacterArrayConversions.toString(empty, mockConverter);
        assertEquals("", emptyResult);
    }
}
