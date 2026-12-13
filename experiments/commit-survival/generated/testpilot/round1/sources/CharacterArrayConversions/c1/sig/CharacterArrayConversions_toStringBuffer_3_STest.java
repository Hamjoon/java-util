package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterArrayConversions#toStringBuffer(Object, Converter)}.
 */
public class CharacterArrayConversions_toStringBuffer_3_STest {

    @Test
    public void testToStringBuffer() {
        // Arrange – a mock Converter (the method under test should not need to call it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – char[] input
        char[] charArray = new char[]{'h', 'e', 'l', 'l', 'o'};
        StringBuffer sbFromCharArray = CharacterArrayConversions.toStringBuffer(charArray, mockConverter);
        assertNotNull("Result should not be null for char[]", sbFromCharArray);
        assertEquals("hello", sbFromCharArray.toString());

        // Act & Assert – Character[] input
        Character[] characterArray = new Character[]{'J', 'U', 'N', 'I', 'T'};
        StringBuffer sbFromCharacterArray = CharacterArrayConversions.toStringBuffer(characterArray, mockConverter);
        assertNotNull("Result should not be null for Character[]", sbFromCharacterArray);
        assertEquals("JUNIT", sbFromCharacterArray.toString());

        // Act & Assert – empty char[] input
        char[] emptyArray = new char[0];
        StringBuffer sbFromEmpty = CharacterArrayConversions.toStringBuffer(emptyArray, mockConverter);
        assertNotNull("Result should not be null for empty char[]", sbFromEmpty);
        assertEquals(0, sbFromEmpty.length());

        // Verify that the converter was never used – the conversion should be pure array handling
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
