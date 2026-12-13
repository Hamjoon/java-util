package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_skip_3_STest {

    @Test
    public void testSkip() throws Exception {
        // Prepare a known byte array
        byte[] data = new byte[] {0, 1, 2, 3, 4, 5, 6, 7, 8, 9};

        // Create the FastByteArrayInputStream
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // 1. Skip a normal amount within bounds
        long skipped = in.skip(5L);
        assertEquals("skip(5) should return 5", 5L, skipped);
        // After skipping 5 bytes, the next byte should be data[5] == 5
        int next = in.read();
        assertEquals("Byte after skipping 5 should be 5", 5, next);

        // 2. Skip more than the remaining bytes
        // At this point the stream position is 6 (after reading one byte)
        long remaining = data.length - 6; // 4 bytes left
        skipped = in.skip(100L);
        assertEquals("skip(100) should only skip remaining bytes", remaining, skipped);
        // Stream should now be at EOF
        assertEquals("Read after exhausting stream should return -1", -1, in.read());

        // 3. Verify that skipping a negative number does nothing and returns 0
        FastByteArrayInputStream in2 = new FastByteArrayInputStream(data);
        skipped = in2.skip(-3L);
        assertEquals("skip(-3) should return 0", 0L, skipped);
        // Position should still be at the start; first byte should be 0
        assertEquals("First byte after negative skip should still be 0", 0, in2.read());
    }
}
