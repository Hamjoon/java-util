package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.nio.ByteBuffer;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteBufferConversions_toString_4_STest {

    @Test
    public void testToString() {
        // Arrange – a ByteBuffer containing the bytes for "hello"
        byte[] helloBytes = "hello".getBytes();
        ByteBuffer buffer = ByteBuffer.wrap(helloBytes.clone());

        // Arrange – a mock Converter that simply creates a String from a byte[]
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(byte[].class), eq(String.class))).thenAnswer(invocation -> {
            byte[] arg = invocation.getArgument(0);
            return new String(arg);
        });

        // Act – convert the ByteBuffer
        String resultFromBuffer = ByteBufferConversions.toString(buffer, mockConverter);
        // Assert – the result should be the original string
        assertEquals("hello", resultFromBuffer);

        // Act – convert a raw byte[] directly
        String resultFromArray = ByteBufferConversions.toString(helloBytes.clone(), mockConverter);
        // Assert – the result should again be the original string
        assertEquals("hello", resultFromArray);

        // Verify that the mock converter was invoked exactly twice (once per call)
        verify(mockConverter, times(2)).convert(any(byte[].class), eq(String.class));
    }
}
