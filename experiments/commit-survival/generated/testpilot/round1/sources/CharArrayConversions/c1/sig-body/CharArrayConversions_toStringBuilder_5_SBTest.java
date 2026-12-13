package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharArrayConversions_toStringBuilder_5_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        String input = "JUnitTest";
        char[] expectedChars = input.toCharArray();

        // Mock the conversion: when the converter is asked to convert the input to a char[],
        // it should return the expected character array.
        Mockito.when(mockConverter.convert(Mockito.eq(input), Mockito.eq(char[].class)))
               .thenReturn(expectedChars);

        // Act
        StringBuilder result = CharArrayConversions.toStringBuilder(input, mockConverter);

        // Assert
        assertNotNull("Resulting StringBuilder should not be null", result);
        assertEquals("StringBuilder content should match the original string",
                     input, result.toString());

        // Verify that the converter was invoked exactly once with the correct arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(input, char[].class);
    }
}
