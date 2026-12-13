package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toString(Object, Converter)}.
 */
public class CharacterConversions_toString_1_SBUTest {

    @Test
    public void testToString() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – normal object conversion
        Integer intValue = 42;
        String intResult = CharacterConversions.toString(intValue, mockConverter);
        assertEquals("42", intResult);

        // Act & Assert – string object (should return the same string)
        String strValue = "hello";
        String strResult = CharacterConversions.toString(strValue, mockConverter);
        assertEquals("hello", strResult);

        // Act & Assert – null handling (should produce the literal "null")
        String nullResult = CharacterConversions.toString(null, mockConverter);
        assertEquals("null", nullResult);

        // Verify that the converter was never used – the implementation simply concatenates.
        Mockito.verifyNoInteractions(mockConverter);
    }
}
