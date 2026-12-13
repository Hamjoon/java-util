package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_skip_3_STest {

    @Test
    public void testSkip() throws Exception {
        // Prepare a known byte sequence
        byte[] data = new byte[] {0, 1, 2, 3, 4, 5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // 1. Skip a positive number within bounds
        long skipped = in.skip(2L);
        assertEquals("Skipping 2 bytes should return 2", 2L, skipped);
        // The next byte read should be the third element (value 2)
        assertEquals("After skipping 2 bytes, next read should be 2", 2, in.read());

        // 2. Skip zero bytes – should have no effect and return 0
        skipped = in.skip(0L);
        assertEquals("Skipping 0 bytes should return 0", 0L, skipped);
        // The next byte should still be the fourth element (value 3)
        assertEquals("After skipping 0 bytes, next read should be 3", 3, in.read());

        // 3. Skip more bytes than remain – should skip only the remaining bytes
        skipped = in.skip(10L); // only two bytes (4 and 5) are left
        assertEquals("Skipping beyond end should return remaining bytes (2)", 2L, skipped);
        // Stream should now be at EOF
        assertEquals("After skipping to end, read should return -1 (EOF)", -1, in.read());

        // 4. Attempt to skip after EOF – should return 0 and stay at EOF
        skipped = in.skip(5L);
        assertEquals("Skipping after EOF should return 0", 0L, skipped);
        assertEquals("Read after EOF should still return -1", -1, in.read());

        // 5. Reset stream and test negative skip (should behave like InputStream: return 0, no movement)
        in = new FastByteArrayInputStream(data);
        skipped = in.skip(-3L);
        assertEquals("Negative skip should return 0", 0L, skipped);
        // Position should be unchanged; first byte should be 0
        assertEquals("After negative skip, first read should be 0", 0, in.read());
    }
}
