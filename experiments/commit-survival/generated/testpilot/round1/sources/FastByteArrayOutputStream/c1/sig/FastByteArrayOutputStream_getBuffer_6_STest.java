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

        // Assert: repeated calls return the same array instance
        assertSame("Subsequent calls to getBuffer() should return the same instance",
                buffer, stream.getBuffer());

        // Act: mutate the buffer directly
        buffer[0] = (byte) 99;

        // Assert: the mutation is reflected in the stream's view of its data
        byte[] afterMutation = stream.toByteArray();
        assertEquals("Mutating the buffer should affect the stream's data",
                (byte) 99, afterMutation[0]);

        // Also verify that the rest of the data remains unchanged
        for (int i = 1; i < input.length; i++) {
            assertEquals("Byte at position " + i + " should remain unchanged after mutation",
                    input[i], afterMutation[i]);
        }
    }
}
