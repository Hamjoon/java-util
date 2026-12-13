package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import java.io.IOException;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_available_4_STest {

    @Test
    public void testAvailable() throws IOException {
        // Prepare a known byte array
        byte[] data = new byte[] {10, 20, 30, 40, 50};

        // Create the stream and verify the initial available count
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        assertEquals("Initial available should equal array length", data.length, stream.available());

        // Read a single byte and check the available count decreased by one
        int firstByte = stream.read();
        assertEquals("First byte should be 10", 10, firstByte);
        assertEquals("Available after one read", data.length - 1, stream.available());

        // Read two more bytes into a buffer and verify the count
        byte[] buffer = new byte[2];
        int bytesRead = stream.read(buffer);
        assertEquals("Should read two bytes into buffer", 2, bytesRead);
        assertArrayEquals("Buffer contents should match next two bytes", new byte[] {20, 30}, buffer);
        assertEquals("Available after reading three bytes total", data.length - 3, stream.available());

        // Skip the remaining bytes and ensure available reaches zero
        long skipped = stream.skip(2);
        assertEquals("Should skip the last two bytes", 2, skipped);
        assertEquals("Available after skipping remaining bytes", 0, stream.available());

        // Verify that further reads return -1 (end of stream) and available stays zero
        assertEquals("Read at EOF should return -1", -1, stream.read());
        assertEquals("Available after EOF read should remain zero", 0, stream.available());
    }
}
