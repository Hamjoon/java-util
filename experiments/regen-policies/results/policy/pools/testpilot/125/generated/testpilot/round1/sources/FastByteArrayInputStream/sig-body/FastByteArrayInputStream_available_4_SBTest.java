package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_available_4_SBTest {

    @Test
    public void testAvailable() throws Exception {
        // Prepare a known byte array
        byte[] data = new byte[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9};

        // Create the FastByteArrayInputStream
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // Initially, available() should report the full length
        assertEquals("Initial available should equal array length", data.length, in.available());

        // Read the first 4 bytes
        byte[] buf = new byte[4];
        int read = in.read(buf);
        assertEquals("Should read 4 bytes", 4, read);
        assertEquals("Available after reading 4 bytes", data.length - 4, in.available());

        // Skip the next 2 bytes
        long skipped = in.skip(2);
        assertEquals("Should skip 2 bytes", 2, skipped);
        assertEquals("Available after skipping 2 bytes", data.length - 4 - 2, in.available());

        // Exhaust the stream by reading until EOF
        while (in.read() != -1) {
            // consume remaining bytes
        }
        assertEquals("Available after reading to EOF should be 0", 0, in.available());

        // Further reads should return -1 and available() must stay 0
        assertEquals("Read after EOF should return -1", -1, in.read());
        assertEquals("Available after EOF read should still be 0", 0, in.available());
    }
}
