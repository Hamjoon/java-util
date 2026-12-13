package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

/**
 * Tests the {@code ByteBufferConversions.toStringBuffer(Object, Converter)} method.
 */
public class ByteBufferConversions_toStringBuffer_6_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange – create a mock Converter that will return a known char[] for a given ByteBuffer input
        Converter converter = Mockito.mock(Converter.class);
        String source = "hello world";
        char[] expectedChars = source.toCharArray();

        // Create a ByteBuffer that contains the UTF‑8 bytes of the source string
        ByteBuffer byteBuffer = ByteBuffer.wrap(source.getBytes(StandardCharsets.UTF_8));

        // Stub the convert method: when asked to convert the ByteBuffer to a char[] it returns expectedChars
        Mockito.when(converter.convert(byteBuffer, char[].class)).thenReturn(expectedChars);

        // Act – invoke the method under test
        StringBuffer result = ByteBufferConversions.toStringBuffer(byteBuffer, converter);

        // Assert – the returned StringBuffer should contain the same characters as the source string
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertEquals("StringBuffer content should match the source string", source, result.toString());

        // Verify – the converter was called exactly once with the expected arguments
        Mockito.verify(converter, Mockito.times(1)).convert(byteBuffer, char[].class);
    }
}
