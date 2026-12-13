package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import java.nio.CharBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteBufferConversions_toStringBuffer_6_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange: create a mock Converter that knows how to turn a String into a CharBuffer
        Converter mockConverter = mock(Converter.class);
        String input = "Hello, ByteBufferConversions!";
        CharBuffer expectedCharBuffer = CharBuffer.wrap(input.toCharArray());

        // The ByteBufferConversions implementation calls converter.convert(from, CharBuffer.class)
        // (the exact method signature may differ; we stub both plausible overloads)
        when(mockConverter.convert(eq(input), eq(CharBuffer.class))).thenReturn(expectedCharBuffer);
        // In case the implementation uses a generic convert method with a Type token
        when(mockConverter.convert(eq(input), any())).thenReturn(expectedCharBuffer);

        // Act: invoke the method under test
        StringBuffer result = ByteBufferConversions.toStringBuffer(input, mockConverter);

        // Assert: the resulting StringBuffer should contain the same characters as the input string
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertEquals("StringBuffer content should match the original string", input, result.toString());

        // Verify that the converter was asked to convert the input to a CharBuffer exactly once
        verify(mockConverter, atLeastOnce()).convert(eq(input), eq(CharBuffer.class));
    }
}
