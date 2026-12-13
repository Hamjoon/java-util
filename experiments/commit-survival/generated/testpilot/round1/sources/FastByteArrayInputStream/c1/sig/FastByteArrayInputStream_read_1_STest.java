package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_read_1_STest {

    @Test
    public void testRead() {
        // Normal data array
        byte[] data = new byte[] {0, 1, 2, (byte) -1, 127};
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);

        // Expected unsigned values for each byte
        int[] expected = new int[] {0, 1, 2, 255, 127};

        for (int i = 0; i < expected.length; i++) {
            int read = stream.read();
            assertEquals("Byte at index " + i + " should match", expected[i], read);
        }

        // After all bytes have been read, read() must return -1
        assertEquals("Stream should be exhausted", -1, stream.read());
        // Subsequent calls must continue to return -1
        assertEquals("Subsequent reads after exhaustion must still return -1", -1, stream.read());

        // Edge case: empty array
        FastByteArrayInputStream emptyStream = new FastByteArrayInputStream(new byte[0]);
        assertEquals("Empty stream should immediately return -1", -1, emptyStream.read());
    }
}
