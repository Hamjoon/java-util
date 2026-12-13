package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteBufferConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link ByteBufferConversions#toCharBuffer(Object, Converter)}.
 */
public class ByteBufferConversions_toCharBuffer_1_SBTest {

    @Test
    public void testToCharBuffer() {
        // Arrange – set up a mock Converter that returns an Options object with UTF‑8 charset.
        Charset charset = StandardCharsets.UTF_8;

        // Mock the Options class (inner class of Converter) – only getCharset() is needed.
        Converter.Options mockOptions = Mockito.mock(Converter.Options.class);
        Mockito.when(mockOptions.getCharset()).thenReturn(charset);

        // Mock the Converter itself.
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Prepare a ByteBuffer that contains the UTF‑8 bytes of the test string.
        String original = "hello";
        ByteBuffer byteBuffer = ByteBuffer.wrap(original.getBytes(charset));

        // Act – invoke the method under test.
        CharBuffer charBuffer = ByteBufferConversions.toCharBuffer(byteBuffer, mockConverter);

        // Assert – the CharBuffer should decode to the original string.
        assertNotNull("Resulting CharBuffer must not be null", charBuffer);
        assertEquals("Decoded characters must match the original string", original, charBuffer.toString());

        // Verify that the converter's options were consulted.
        Mockito.verify(mockConverter, Mockito.atLeastOnce()).getOptions();
        Mockito.verify(mockOptions, Mockito.atLeastOnce()).getCharset();
    }
}
