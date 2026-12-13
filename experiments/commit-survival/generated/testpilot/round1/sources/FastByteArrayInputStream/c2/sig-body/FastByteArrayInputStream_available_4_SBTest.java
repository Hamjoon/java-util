package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_available_4_SBTest {

    @Test
    public void testAvailable() {
        // 1. Verify available on a fresh stream reflects the full length
        byte[] data = {10, 20, 30, 40, 50};
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        assertEquals("Initial available should equal array length", data.length, stream.available());

        // 2. After reading a single byte, available should decrease by one
        int first = stream.read();
        assertEquals("First byte value should match", 10, first);
        assertEquals("Available after one read", data.length - 1, stream.available());

        // 3. After skipping two bytes, available should decrease accordingly
        long skipped = stream.skip(2);
        assertEquals("Skipped bytes count", 2, skipped);
        assertEquals("Available after skip", data.length - 3, stream.available());

        // 4. Read the remaining bytes and ensure available reaches zero
        while (stream.read() != -1) {
            // consume remaining bytes
        }
        assertEquals("Available after consuming all bytes", 0, stream.available());

        // 5. Edge case: an empty byte array should report zero available immediately
        FastByteArrayInputStream emptyStream = new FastByteArrayInputStream(new byte[0]);
        assertEquals("Available on empty stream", 0, emptyStream.available());
    }
}
