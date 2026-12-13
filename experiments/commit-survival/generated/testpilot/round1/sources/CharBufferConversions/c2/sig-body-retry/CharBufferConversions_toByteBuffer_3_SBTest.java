package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class CharBufferConversions_toByteBuffer_3_SBTest {

    @Test
    public void testToByteBuffer() {
        // Arrange – a simple String input and a mock Converter that supplies UTF‑8 charset
        String input = "hello";

        // Mock the Converter and its Options
        Converter mockConverter = mock(Converter.class);
        Converter.Options mockOptions = mock(Converter.Options.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Act – invoke the method under test
        ByteBuffer byteBuffer = CharBufferConversions.toByteBuffer(input, mockConverter);

        // Assert – the ByteBuffer must contain the UTF‑8 bytes of the original string
        assertNotNull("Resulting ByteBuffer should not be null", byteBuffer);
        byte[] expected = input.getBytes(StandardCharsets.UTF_8);
        byte[] actual = new byte[byteBuffer.remaining()];
        byteBuffer.get(actual);
        assertArrayEquals("ByteBuffer content does not match expected UTF‑8 bytes", expected, actual);
    }
}
