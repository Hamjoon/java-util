package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_skip_3_SBTest {

    @Test
    public void testSkip() throws Exception {
        // Prepare a simple byte array
        byte[] data = new byte[]{0, 1, 2, 3, 4};

        // -------------------------------------------------
        // 1. Normal skip within the bounds of the stream
        // -------------------------------------------------
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(2);
        assertEquals("Skipping 2 bytes should return 2", 2L, skipped);
        // After skipping 2 bytes, the next byte read should be the third element (value 2)
        assertEquals("Next byte after skipping 2 should be 2", 2, in.read());

        // -------------------------------------------------
        // 2. Skip beyond the remaining bytes
        // -------------------------------------------------
        // At this point 3 bytes remain (values 3,4 and EOF)
        skipped = in.skip(10);
        assertEquals("Skipping beyond the end should return the remaining count (2)", 2L, skipped);
        // Stream is now at EOF; further skip should return 0
        skipped = in.skip(1);
        assertEquals("Skipping at EOF should return 0", 0L, skipped);

        // -------------------------------------------------
        // 3. Negative skip should be treated as 0
        // -------------------------------------------------
        FastByteArrayInputStream inNeg = new FastByteArrayInputStream(data);
        skipped = inNeg.skip(-5);
        assertEquals("Negative skip should return 0", 0L, skipped);
        // Position must be unchanged; first byte should still be 0
        assertEquals("First byte after negative skip should be unchanged (0)", 0, inNeg.read());
    }
}
