package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharBufferConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class CharBufferConversions_toByteBuffer_3_SBTest {

    @Test
    public void testToByteBuffer() {
        // Arrange – mock a Converter whose options return UTF‑8 charset
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getCharset()).thenReturn(StandardCharsets.UTF_8);

        // Act – convert a simple CharBuffer to a ByteBuffer
        String sourceString = "Hello, 世界!";
        CharBuffer source = CharBuffer.wrap(sourceString);
        ByteBuffer buffer = CharBufferConversions.toByteBuffer(source, converter);

        // Assert – the buffer contains the UTF‑8 bytes of the source string
        byte[] expected = sourceString.getBytes(StandardCharsets.UTF_8);
        assertEquals("ByteBuffer should have the same number of bytes as the UTF‑8 representation",
                expected.length, buffer.remaining());

        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        assertArrayEquals("ByteBuffer content must match UTF‑8 encoded bytes", expected, actual);

        // Additionally verify that the underlying CharBuffer conversion works as expected
        // (toCharBuffer is used internally – we can indirectly test it by checking the charset handling)
        CharBuffer directCharBuffer = CharBuffer.wrap(sourceString);
        ByteBuffer expectedBuffer = StandardCharsets.UTF_8.encode(directCharBuffer);
        expectedBuffer.rewind(); // ensure position is 0 for comparison
        buffer.rewind();
        assertEquals("Encoded ByteBuffer should be identical to direct Charset.encode result",
                expectedBuffer, buffer);
    }
}
