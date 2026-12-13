package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

/**
 * Tests for {@link CharArrayConversions#toByteBuffer(Object, Converter)}.
 */
public class CharArrayConversions_toByteBuffer_1_SBTest {

    @Test
    public void testToByteBuffer() {
        // Arrange – a simple char array and a real Converter (uses UTF‑8 by default)
        char[] source = new char[]{'h', 'e', 'l', 'l', 'o'};
        Converter converter = new Converter();   // default options → UTF‑8

        // Act – convert the char array to a ByteBuffer
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(source, converter);

        // Assert – the buffer contains the UTF‑8 bytes for "hello"
        byte[] expected = "hello".getBytes(StandardCharsets.UTF_8);
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        assertArrayEquals("ByteBuffer content does not match expected UTF‑8 bytes", expected, actual);
    }
}
