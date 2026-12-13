package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code CharBufferConversions.toByteBuffer(Object, Converter)} method.
 */
public class CharBufferConversions_toByteBuffer_3_SBTest {

    @Test
    public void testToByteBuffer() {
        // Arrange: create a mock Converter that returns an Options object whose charset is UTF‑8.
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);

        String input = "Hello, 世界"; // include ASCII and non‑ASCII characters
        CharBuffer inputBuffer = CharBuffer.wrap(input);
        byte[] expectedBytes = input.getBytes(StandardCharsets.UTF_8);

        // Act: invoke the method under test.
        ByteBuffer byteBuffer = CharBufferConversions.toByteBuffer(inputBuffer, mockConverter);

        // Assert: the resulting ByteBuffer contains exactly the UTF‑8 encoded bytes of the input string.
        assertNotNull("ByteBuffer should not be null", byteBuffer);
        assertEquals("ByteBuffer should have the expected number of bytes",
                expectedBytes.length, byteBuffer.remaining());

        byte[] actualBytes = new byte[byteBuffer.remaining()];
        byteBuffer.get(actualBytes);
        assertArrayEquals("Encoded bytes must match UTF‑8 representation of the input string",
                expectedBytes, actualBytes);
    }
}
