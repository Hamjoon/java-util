package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_skip_3_SBTest {

    @Test
    public void testSkip() throws Exception {
        // Arrange: a simple byte array with known values
        byte[] data = new byte[] {0, 1, 2, 3, 4, 5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // 1. Skip a positive number within bounds
        long skipped = in.skip(2L);
        assertEquals("skip(2) should return 2", 2L, skipped);
        assertEquals("next byte after skipping 2 should be 2", 2, in.read());

        // 2. Skip zero bytes – should have no effect
        skipped = in.skip(0L);
        assertEquals("skip(0) should return 0", 0L, skipped);
        assertEquals("position should be unchanged, next byte still 3", 3, in.read());

        // 3. Skip a negative number – should be treated as 0
        skipped = in.skip(-5L);
        assertEquals("skip(-5) should return 0", 0L, skipped);
        // position unchanged, next byte still 4
        assertEquals("after negative skip, next byte should be 4", 4, in.read());

        // 4. Skip beyond the remaining bytes – should only skip what is left
        // At this point, only one byte (value 5) remains
        skipped = in.skip(100L);
        assertEquals("skip(100) should return remaining bytes (1)", 1L, skipped);
        // Stream is now at EOF
        assertEquals("reading after skipping to end should return -1", -1, in.read());

        // 5. Subsequent skip after EOF should return 0
        skipped = in.skip(10L);
        assertEquals("skip after EOF should return 0", 0L, skipped);
    }
}
