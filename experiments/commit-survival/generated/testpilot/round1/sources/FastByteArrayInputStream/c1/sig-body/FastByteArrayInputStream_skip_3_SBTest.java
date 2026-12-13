package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_skip_3_SBTest {

    @Test
    public void testSkip() throws Exception {
        // Prepare a known byte array
        byte[] data = new byte[] {10, 20, 30, 40, 50};

        // -------------------------------------------------
        // 1. Normal skip within bounds
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(2);
        assertEquals("skip(2) should skip exactly 2 bytes", 2L, skipped);
        // After skipping 2 bytes, the next read should return the 3rd element (30)
        int next = in.read();
        assertEquals("After skipping 2 bytes, next byte should be 30", 30, next);

        // -------------------------------------------------
        // 2. Skip beyond the remaining bytes
        // At this point 3 bytes have been consumed (2 skipped + 1 read)
        // Remaining bytes = 5 - 3 = 2
        skipped = in.skip(10);
        assertEquals("skip(10) should only skip the remaining 2 bytes", 2L, skipped);
        // Stream is now at EOF
        assertEquals("After skipping to EOF, read() should return -1", -1, in.read());

        // -------------------------------------------------
        // 3. Skip when already at EOF
        skipped = in.skip(1);
        assertEquals("skip after EOF should return 0", 0L, skipped);
        assertEquals("read() after EOF should still return -1", -1, in.read());

        // -------------------------------------------------
        // 4. Negative skip should be treated as 0 and not move the position
        FastByteArrayInputStream inNeg = new FastByteArrayInputStream(data);
        skipped = inNeg.skip(-5);
        assertEquals("negative skip should return 0", 0L, skipped);
        // Position should be unchanged; first byte should still be 10
        assertEquals("first byte after negative skip should be unchanged (10)", 10, inNeg.read());
    }
}
