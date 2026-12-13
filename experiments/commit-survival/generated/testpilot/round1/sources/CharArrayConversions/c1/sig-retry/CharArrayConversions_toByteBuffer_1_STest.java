package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharArrayConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class CharArrayConversions_toByteBuffer_1_STest {

    @Test
    public void testToByteBuffer() {
        // Arrange: a simple char array
        char[] chars = new char[] {'h', 'e', 'l', 'l', 'o'};

        // Create a minimal mock Converter – CharArrayConversions expects a non‑null Converter
        // and calls getOptions() on it. Returning an empty map is sufficient for this test.
        Converter converter = Mockito.mock(Converter.class);
        Map<String, Object> emptyOptions = Collections.emptyMap();
        Mockito.when(converter.getOptions()).thenReturn(emptyOptions);

        // Act: convert the char array to a ByteBuffer using the mock Converter
        ByteBuffer buffer = CharArrayConversions.toByteBuffer(chars, converter);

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
