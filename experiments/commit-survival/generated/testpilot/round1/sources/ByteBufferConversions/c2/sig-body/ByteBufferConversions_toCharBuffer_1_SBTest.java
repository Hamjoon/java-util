package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import org.junit.Test;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ByteBufferConversions_toCharBuffer_1_SBTest {

    @Test
    public void testToCharBuffer() {
        // Arrange – create a ByteBuffer containing the UTF‑8 bytes of a known string
        String original = "hello world";
        ByteBuffer byteBuffer = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));

        // Mock the Converter and its Options to supply the UTF‑8 charset
        Converter mockConverter = mock(Converter.class);
        // Options is an inner class of Converter (com.cedarsoftware.util.convert.Converter.Options)
        // We mock it only for the getCharset() method.
        Converter.Options mockOptions = mock(Converter.Options.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Act – invoke the method under test
        CharBuffer charBuffer = ByteBufferConversions.toCharBuffer(byteBuffer, mockConverter);

        // Assert – the CharBuffer should contain the original string
        assertNotNull("Resulting CharBuffer must not be null", charBuffer);
        assertEquals("CharBuffer content should match original string", original, charBuffer.toString());

        // Additionally verify that the charset was obtained from the options exactly once
        verify(mockOptions, times(1)).getCharset();
        verify(mockConverter, times(1)).getOptions();
    }
}
