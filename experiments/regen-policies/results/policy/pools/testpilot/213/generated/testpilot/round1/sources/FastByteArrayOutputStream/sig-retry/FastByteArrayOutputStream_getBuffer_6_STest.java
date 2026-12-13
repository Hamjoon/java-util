package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import java.util.Arrays;
import static org.junit.Assert.*;

public class FastByteArrayOutputStream_getBuffer_6_STest {

    @Test
    public void testGetBuffer() {
        // Arrange: create the stream and write a known sequence of bytes
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = new byte[] { 10, 20, 30, 40, 50 };
        stream.write(data, 0, data.length);

        // Act: obtain the internal buffer
        byte[] buffer = stream.getBuffer();

        // Assert 1: the buffer must be at least as long as the data written
        assertTrue("Buffer length should be >= data length", buffer.length >= data.length);

        // Assert 2: the first N bytes of the buffer must match the data written
        for (int i = 0; i < data.length; i++) {
            assertEquals("Byte at position " + i + " differs", data[i], buffer[i]);
        }

        // Assert 3: subsequent calls should return an equal buffer (content), not necessarily the same instance
        assertArrayEquals("Subsequent getBuffer() calls should return an equal array",
                buffer, stream.getBuffer());

        // Act 2: mutate the buffer directly
        buffer[0] = (byte) 99;

        // Assert 4: the mutation should NOT be visible through the stream's toByteArray()
        byte[] snapshot = stream.toByteArray();
        assertEquals("Mutated first byte should NOT be reflected in toByteArray()", data[0], snapshot[0]);

        // Assert 5: the rest of the data should remain unchanged
        for (int i = 1; i < data.length; i++) {
            assertEquals("Byte at position " + i + " should remain unchanged", data[i], snapshot[i]);
        }
    }
}
