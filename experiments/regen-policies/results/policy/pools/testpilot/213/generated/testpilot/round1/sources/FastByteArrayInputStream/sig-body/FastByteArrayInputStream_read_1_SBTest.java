package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_read_1_SBTest {

    @Test
    public void testRead() {
        // Prepare a buffer with a mixture of positive, zero and negative byte values.
        byte[] data = new byte[] {0, 1, 2, 127, (byte) -1, (byte) 0x80};

        // Create the stream under test.
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Verify that each call to read() returns the unsigned value of the corresponding byte.
        for (int i = 0; i < data.length; i++) {
            int expected = data[i] & 0xFF;          // unsigned conversion
            int actual   = stream.read();           // method under test
            assertEquals("Byte at index " + i + " was not read correctly", expected, actual);
        }

        // After all bytes have been consumed, read() must return -1.
        assertEquals("Stream should signal end-of-file with -1", -1, stream.read());

        // Subsequent reads must continue to return -1 (idempotent EOF).
        assertEquals("Subsequent EOF reads should still return -1", -1, stream.read());

        // Additional sanity check: an empty stream returns -1 immediately.
        FastByteArrayInputStream emptyStream = new FastByteArrayInputStream(new byte[0]);
        assertEquals("Empty stream should return -1 on first read", -1, emptyStream.read());
    }
}
