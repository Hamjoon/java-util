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
    public void testToStringBuilder_usesConverterWhenSourceIsNotCharArray() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        Integer input = 123;                                   // a type that is NOT a char[]
        String expectedString = input.toString();             // "123"
        char[] expectedChars = expectedString.toCharArray();  // ['1','2','3']

        // Stub the converter to return the char[] when asked to convert the Integer to char[]
        Mockito.when(mockConverter.convert(input, char[].class)).thenReturn(expectedChars);

        // Act
        StringBuilder result = CharArrayConversions.toStringBuilder(input, mockConverter);

        // Assert
        assertNotNull("Resulting StringBuilder should not be null", result);
        assertEquals("StringBuilder should contain the characters produced by the converter",
                     expectedString, result.toString());

        // Verify that the converter was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(input, char[].class);
    }
}
