package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toStringBuffer(Object, Converter)}.
 */
public class CharArrayConversions_toStringBuffer_4_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange
        Object source = new Object();                     // the object we will ask the converter to handle
        char[] expectedChars = new char[] {'J', 'U', 'N', 'I', 'T'}; // what the mock converter will return

        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the converter so that it returns the expected char[] when asked to convert the source object.
        // Use an explicit generic type hint to avoid Mockito treating the return type as Object.
        Mockito.<char[]>when(mockConverter.convert(source, char[].class)).thenReturn(expectedChars);

        // Act
        StringBuffer result = CharArrayConversions.toStringBuffer(source, mockConverter);

        // Assert
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertEquals("StringBuffer content should match the characters supplied by the converter",
                     new String(expectedChars), result.toString());

        // Verify that the converter was invoked exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, char[].class);
    }
}
