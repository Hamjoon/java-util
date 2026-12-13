package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ByteBufferConversions;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteBufferConversions_toStringBuffer_6_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange: create a mock Converter that knows how to turn a ByteBuffer into a CharBuffer
        Converter mockConverter = mock(Converter.class);
        String input = "Hello, ByteBufferConversions!";

        // Build a ByteBuffer that contains the UTF‑8 bytes of the input string
        ByteBuffer byteBuffer = ByteBuffer.wrap(input.getBytes(StandardCharsets.UTF_8));

        // The expected CharBuffer that the mock should return
        CharBuffer expectedCharBuffer = CharBuffer.wrap(input.toCharArray());

        // Stub the Converter – the implementation may call either overload of convert()
        when(mockConverter.convert(eq(byteBuffer), eq(CharBuffer.class))).thenReturn(expectedCharBuffer);
        when(mockConverter.convert(eq(byteBuffer), any())).thenReturn(expectedCharBuffer);

        // Act: invoke the method under test
        StringBuffer result = ByteBufferConversions.toStringBuffer(byteBuffer, mockConverter);

        // Assert: the resulting StringBuffer should contain the same characters as the input string
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertEquals("StringBuffer content should match the original string", input, result.toString());

        // Verify that the converter was asked to convert the input to a CharBuffer at least once
        verify(mockConverter, atLeastOnce()).convert(eq(byteBuffer), eq(CharBuffer.class));
    }
}
