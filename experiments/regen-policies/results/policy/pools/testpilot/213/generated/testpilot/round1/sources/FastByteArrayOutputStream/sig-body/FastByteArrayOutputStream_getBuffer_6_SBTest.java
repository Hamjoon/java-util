package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class FastByteArrayOutputStream_getBuffer_6_SBTest {

    @Test
    public void testGetBuffer() {
        // Create a fresh stream and verify that an empty buffer is returned.
        FastByteArrayOutputStream baos = new FastByteArrayOutputStream();
        byte[] empty = baos.getBuffer();
        assertEquals("Buffer of a newly‑created stream should be empty", 0, empty.length);

        // Write a known byte sequence.
        byte[] data = "hello".getBytes(StandardCharsets.UTF_8);
        baos.write(data, 0, data.length);

        // Retrieve the buffer and verify its size and contents.
        byte[] buffer = baos.getBuffer();
        assertEquals("Buffer length should match number of written bytes", data.length, buffer.length);
        assertArrayEquals("Buffer contents should match the written data", data, buffer);

        // Mutate the returned array and ensure the stream's internal buffer is not affected
        // (i.e., getBuffer must return a copy, not the internal array itself).
        buffer[0] = (byte) 'H';
        byte[] bufferAfterMutation = baos.getBuffer();
        assertEquals("Original data should remain unchanged after external mutation",
                (byte) 'h', bufferAfterMutation[0]);
        assertArrayEquals("Buffer after mutation should still equal the original data",
                data, bufferAfterMutation);
    }
}
