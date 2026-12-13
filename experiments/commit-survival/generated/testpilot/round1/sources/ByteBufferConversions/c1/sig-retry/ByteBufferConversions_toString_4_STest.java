package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.ByteBufferConversions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class ByteBufferConversions_toString_4_STest {

    @Test
    public void testToString() {
        // Arrange – a ByteBuffer containing the bytes for "hello"
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        ByteBuffer buffer = ByteBuffer.wrap(helloBytes.clone());

        // Arrange – a mock Converter that simply creates a String from a byte[]
        Converter mockConverter = mock(Converter.class);
        // Stub the conversion logic
        when(mockConverter.convert(any(byte[].class), eq(String.class))).thenAnswer(invocation -> {
            byte[] arg = invocation.getArgument(0);
            return new String(arg, StandardCharsets.UTF_8);
        });

        // Stub the options required by ByteBufferConversions (charset must be non‑null)
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        when(mockConverter.getOptions()).thenReturn(mockOptions);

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
