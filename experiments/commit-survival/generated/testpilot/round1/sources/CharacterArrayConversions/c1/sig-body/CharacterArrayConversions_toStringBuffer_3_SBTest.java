package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterArrayConversions_toStringBuffer_3_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Character[] chars = new Character[] { 'J', 'u', 'n', 'i', 't' };
        Character[] empty = new Character[0];

        // Act
        StringBuffer result = CharacterArrayConversions.toStringBuffer(chars, mockConverter);
        StringBuffer emptyResult = CharacterArrayConversions.toStringBuffer(empty, mockConverter);

        // Assert
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertEquals("JUnit", result.toString());

        assertNotNull("Resulting StringBuffer for empty array should not be null", emptyResult);
        assertEquals(0, emptyResult.length());

        // Verify that the converter is not used by the method
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
