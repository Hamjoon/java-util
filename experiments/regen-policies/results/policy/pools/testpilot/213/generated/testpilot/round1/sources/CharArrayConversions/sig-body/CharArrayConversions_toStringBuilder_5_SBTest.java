package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CharArrayConversions#toStringBuilder(Object, Converter)}.
 */
public class CharArrayConversions_toStringBuilder_5_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        String input = "hello world";
        char[] expectedChars = input.toCharArray();

        // Stub the converter to return the char[] when asked to convert to char[]
        Mockito.when(mockConverter.convert(input, char[].class)).thenReturn(expectedChars);

        // Act
        StringBuilder result = CharArrayConversions.toStringBuilder(input, mockConverter);

        // Assert
        assertNotNull("Resulting StringBuilder should not be null", result);
        assertEquals("StringBuilder should contain the same characters as the input string",
                     input, result.toString());

        // Verify that the converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(input, char[].class);
    }
}
