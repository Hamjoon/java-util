package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharArrayConversions_toCharArray_7_STest {

    @Test
    public void testToCharArray() {
        // Arrange – a mock Converter that should not be used for a String input
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert a simple String
        char[] resultFromString = CharArrayConversions.toCharArray("JUnit", mockConverter);

        // Assert – the char array matches the String characters
        assertArrayEquals(new char[]{'J', 'u', 'n', 'i', 't'}, resultFromString);
        // Verify that the Converter was never invoked for a direct String conversion
        Mockito.verifyZeroInteractions(mockConverter);

        // Act – convert a null value (should return null and not invoke the converter)
        char[] resultFromNull = CharArrayConversions.toCharArray(null, mockConverter);

        // Assert – null input yields null output
        assertNull(resultFromNull);
        // Still no interactions with the mock
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
