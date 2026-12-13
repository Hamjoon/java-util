package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_getBuffer_6_STest {

    @Test
    public void testGetBuffer() throws Exception {
        // Arrange: create a stream and write known data
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] input = new byte[] { 10, 20, 30, 40, 50 };
        stream.write(input);

        // Act: obtain the internal buffer
        byte[] buffer = stream.getBuffer();

        // Assert: the buffer is not null and has at least the written length
        assertNotNull("Buffer should not be null", buffer);
        assertTrue("Buffer length should be >= number of written bytes",
                buffer.length >= input.length);

        // Assert: the first part of the buffer matches the data written
        for (int i = 0; i < input.length; i++) {
            assertEquals("Byte at position " + i + " should match written data",
                    input[i], buffer[i]);
        }

        // NOTE: FastByteArrayOutputStream may return a copy of its internal buffer,
        // so we no longer require the same instance on subsequent calls.
        assertArrayEquals("Subsequent calls to getBuffer() should return equal content",
                buffer, stream.getBuffer());

        // Act: mutate the buffer directly
        buffer[0] = (byte) 99;

        // Assert: the mutation should NOT affect the stream's data because the
        // returned buffer is a defensive copy.
        byte[] afterMutation = stream.toByteArray();
        assertEquals("Mutating the returned buffer must not affect the stream's data",
                input[0], afterMutation[0]);

        // Also verify that the rest of the data remains unchanged
        for (int i = 1; i < input.length; i++) {
            assertEquals("Byte at position " + i + " should remain unchanged after mutation",
                    input[i], afterMutation[i]);
        }
    }
}
