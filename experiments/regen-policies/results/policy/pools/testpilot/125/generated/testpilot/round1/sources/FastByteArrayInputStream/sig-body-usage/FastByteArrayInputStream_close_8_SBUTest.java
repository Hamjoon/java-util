package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.*;

public class FastByteArrayInputStream_close_8_SBUTest {

    @Test
    public void testClose() throws IOException {
        // Arrange: a simple byte array with known contents
        byte[] data = new byte[]{1, 2, 3, 4, 5};

        // Act: create the stream and read the first byte
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        int first = stream.read();
        assertEquals("First byte should be read correctly before close", 1, first);

        // Close the stream – FastByteArrayInputStream's close is a no‑op, but must not throw
        stream.close();

        // Assert: after close the stream should still be usable (behaviour mirrors ByteArrayInputStream)
        int second = stream.read();
        assertEquals("Second byte should be readable after close", 2, second);

        // Read the remaining bytes into a buffer
        byte[] buffer = new byte[3];
        int bytesRead = stream.read(buffer);
        assertEquals("Should read three remaining bytes", 3, bytesRead);
        assertArrayEquals("Remaining bytes must match expected values", new byte[]{3, 4, 5}, buffer);

        // Closing again must be safe and idempotent
        stream.close();
    }
}
