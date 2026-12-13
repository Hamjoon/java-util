package com.cedarsoftware.util.convert;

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
        // Arrange – set up a mock Converter that returns a charset of UTF‑8.
        Charset charset = StandardCharsets.UTF_8;

        // Use a deep‑stubbed mock so we can stub the chained call getOptions().getCharset().
        Converter mockConverter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(mockConverter.getOptions().getCharset()).thenReturn(charset);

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
        Mockito.verify(mockConverter.getOptions(), Mockito.atLeastOnce()).getCharset();
    }
}
