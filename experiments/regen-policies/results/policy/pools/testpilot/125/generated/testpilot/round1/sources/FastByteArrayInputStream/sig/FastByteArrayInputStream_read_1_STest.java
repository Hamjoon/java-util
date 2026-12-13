package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_read_1_STest {

    @Test
    public void testRead() {
        // Test normal data, including negative byte values that should be returned as unsigned ints.
        byte[] data = new byte[] {0, 1, -1, 127, -128};
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        int[] expected = new int[] {0, 1, 255, 127, 128};
        for (int exp : expected) {
            int read = stream.read();
            assertEquals("Unexpected byte value read from stream", exp, read);
        }

        // After all bytes are consumed, read() must return -1.
        assertEquals("Stream should signal end-of-file with -1", -1, stream.read());

        // Verify that an empty array also returns -1 immediately.
        FastByteArrayInputStream emptyStream = new FastByteArrayInputStream(new byte[0]);
        assertEquals("Empty stream should return -1 on first read", -1, emptyStream.read());
    }
}
