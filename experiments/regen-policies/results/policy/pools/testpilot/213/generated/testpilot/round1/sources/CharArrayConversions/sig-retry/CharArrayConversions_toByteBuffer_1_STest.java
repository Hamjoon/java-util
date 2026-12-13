package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class CharArrayConversions_toByteBuffer_1_STest {

    @Test
    public void testToByteBuffer() {
        // Arrange: a simple char array and a real Converter instance
        char[] chars = new char[] {'a', 'b', 'c'};
        Converter converter = new Converter(new ConverterOptions());

        // Act: invoke the static conversion method
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(chars, converter);

        // Assert: the result is a non‑null, correctly positioned ByteBuffer
        assertNotNull("ByteBuffer should not be null", buffer);
        assertEquals("ByteBuffer position should be at the start", 0, buffer.position());

        // The buffer should contain exactly the UTF‑8 bytes of the string "abc"
        byte[] expected = "abc".getBytes(StandardCharsets.UTF_8);
        assertEquals("ByteBuffer should have the expected number of bytes", expected.length, buffer.remaining());

        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);
        assertArrayEquals("ByteBuffer content does not match expected UTF‑8 bytes", expected, actual);
    }
}
