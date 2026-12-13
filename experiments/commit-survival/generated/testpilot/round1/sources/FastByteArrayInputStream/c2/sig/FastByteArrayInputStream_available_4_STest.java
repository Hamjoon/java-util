package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_available_4_STest {

    @Test
    public void testAvailable() throws Exception {
        // Create a stream with known content
        byte[] data = new byte[]{10, 20, 30, 40, 50};
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Initially all bytes are available
        assertEquals("Initial available bytes", 5, stream.available());

        // Read two bytes and verify the remaining count
        assertEquals("First byte value", 10, stream.read());
        assertEquals("Second byte value", 20, stream.read());
        assertEquals("Available after reading two bytes", 3, stream.available());

        // Skip one byte and verify the count again
        long skipped = stream.skip(1);
        assertEquals("Skipped bytes", 1, skipped);
        assertEquals("Available after skip", 2, stream.available());

        // Read the remaining bytes
        assertEquals("Third byte value", 40, stream.read());
        assertEquals("Fourth byte value", 50, stream.read());
        assertEquals("Available after reading all bytes", 0, stream.available());

        // Reading past the end should return -1 and not change available()
        assertEquals("Read after EOF", -1, stream.read());
        assertEquals("Available after EOF read", 0, stream.available());

        // Verify behavior with an empty array
        FastByteArrayInputStream emptyStream = new FastByteArrayInputStream(new byte[0]);
        assertEquals("Available on empty stream", 0, emptyStream.available());
    }
}
