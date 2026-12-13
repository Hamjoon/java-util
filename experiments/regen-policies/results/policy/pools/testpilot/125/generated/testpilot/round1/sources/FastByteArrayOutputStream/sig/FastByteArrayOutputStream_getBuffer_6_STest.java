package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link FastByteArrayOutputStream#getBuffer()}.
 */
public class FastByteArrayOutputStream_getBuffer_6_STest {

    @Test
    public void testGetBuffer() throws Exception {
        // Arrange: create a stream and write known data into it
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] expected = "FastByteArrayOutputStream".getBytes(StandardCharsets.UTF_8);
        baos.write(expected);

        // Act: obtain the internal buffer
        byte[] buffer = baos.getBuffer();

        // Assert: the buffer is not null and is at least as large as the data written
        assertNotNull("Buffer should not be null", buffer);
        assertTrue("Buffer length must be >= data length", buffer.length >= expected.length);

        // Verify that the first N bytes of the buffer match the data written
        for (int i = 0; i < expected.length; i++) {
            assertEquals("Byte at position " + i + " differs", expected[i], buffer[i]);
        }

        // Mutate the buffer and ensure the stream reflects the change via toByteArray()
        buffer[0] = (byte) 'X';
        byte[] afterMutation = baos.toByteArray();
        assertEquals("Mutation of buffer should be visible through toByteArray()", (byte) 'X', afterMutation[0]);
    }
}
