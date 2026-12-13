package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code ByteBufferConversions.toStringBuffer(Object, Converter)} method.
 */
public class ByteBufferConversions_toStringBuffer_6_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange – create a mock Converter that will return a known char[] for a given input
        Converter converter = Mockito.mock(Converter.class);
        String source = "hello world";
        char[] expectedChars = source.toCharArray();

        // Stub the convert method: when asked to convert the source String to a char[] it returns expectedChars
        Mockito.when(converter.convert(source, char[].class)).thenReturn(expectedChars);

        // Act – invoke the method under test
        StringBuffer result = ByteBufferConversions.toStringBuffer(source, converter);

        // Assert – the returned StringBuffer should contain the same characters as the source string
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertEquals("StringBuffer content should match the source string", source, result.toString());

        // Verify – the converter was called exactly once with the expected arguments
        Mockito.verify(converter, Mockito.times(1)).convert(source, char[].class);
    }
}
