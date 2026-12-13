package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteBufferConversions_toString_4_SBUTest {

    @Test
    public void testToString() {
        // Arrange – create a mock Converter that will be asked to convert the input ByteBuffer to a CharBuffer
        Converter mockConverter = mock(Converter.class);

        // The ByteBuffer that will be passed to ByteBufferConversions.toString(...)
        ByteBuffer input = ByteBuffer.wrap(new byte[]{0x01, 0x02, 0x03});

        // The CharBuffer that the mock should return when asked to convert the ByteBuffer
        CharBuffer expectedCharBuffer = CharBuffer.wrap("mocked‑output");

        // Define the mock behaviour: when convert is called with the exact ByteBuffer instance
        // and CharBuffer.class, return the prepared CharBuffer.
        when(mockConverter.convert(eq(input), eq(CharBuffer.class))).thenReturn(expectedCharBuffer);

        // Act – invoke the method under test
        String result = ByteBufferConversions.toString(input, mockConverter);

        // Assert – the result should be the string representation of the CharBuffer returned by the mock
        assertEquals("mocked‑output", result);

        // Verify that the converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(eq(input), eq(CharBuffer.class));
        verifyNoMoreInteractions(mockConverter);
    }
}
