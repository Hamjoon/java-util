package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class ByteBufferConversions_toCharBuffer_1_SBTest {

    @Test
    public void testToCharBuffer() {
        // Arrange – create a ByteBuffer containing the UTF‑8 bytes of a known string
        String original = "hello world";
        ByteBuffer byteBuffer = ByteBuffer.wrap(original.getBytes(StandardCharsets.UTF_8));

        // Use a real Converter instance (its default Options use UTF‑8)
        Converter converter = new Converter();

        // Act – invoke the method under test
        CharBuffer charBuffer = ByteBufferConversions.toCharBuffer(byteBuffer, converter);

        // Assert – the CharBuffer should contain the original string
        assertNotNull("Resulting CharBuffer must not be null", charBuffer);
        assertEquals("CharBuffer content should match original string", original, charBuffer.toString());
    }
}
