package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class CharArrayConversions_toByteBuffer_1_STest {

    @Test
    public void testToByteBuffer() {
        // Arrange: a simple char array
        char[] chars = new char[] {'h', 'e', 'l', 'l', 'o'};

        // Act: convert the char array to a ByteBuffer (no Converter needed for this path)
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(chars, null);

        // Assert: buffer is not null and contains the UTF‑8 bytes of the original chars
        assertNotNull("ByteBuffer should not be null", buffer);
        assertEquals("ByteBuffer should contain exactly the number of bytes as the char array",
                     chars.length, buffer.remaining());

        byte[] expected = new String(chars).getBytes(StandardCharsets.UTF_8);
        byte[] actual = new byte[buffer.remaining()];
        buffer.get(actual);

        assertArrayEquals("ByteBuffer content does not match expected UTF‑8 bytes", expected, actual);
    }
}
