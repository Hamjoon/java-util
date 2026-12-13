package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_skip_3_SBTest {

    @Test
    public void testSkip() throws Exception {
        // Prepare a known byte array
        byte[] data = new byte[] {0, 1, 2, 3, 4};

        // -----------------------------------------------------------------
        // 1. Normal skip within bounds
        // -----------------------------------------------------------------
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);
        long skipped = in.skip(2L);
        assertEquals("Skipping 2 bytes should return 2", 2L, skipped);
        // After skipping 2 bytes, the next read should return the third element (value 2)
        assertEquals("Next byte after skipping 2 should be 2", 2, in.read());

        // -----------------------------------------------------------------
        // 2. Skip more than remaining bytes
        // -----------------------------------------------------------------
        // At this point the stream position is at index 3 (value 3)
        // Remaining bytes = 2 (values 3 and 4)
        skipped = in.skip(10L);
        assertEquals("Skipping beyond end should return remaining bytes (2)", 2L, skipped);
        // Stream should now be at EOF
        assertEquals("Reading after skipping to EOF should return -1", -1, in.read());

        // -----------------------------------------------------------------
        // 3. Skip zero bytes
        // -----------------------------------------------------------------
        FastByteArrayInputStream inZero = new FastByteArrayInputStream(data);
        skipped = inZero.skip(0L);
        assertEquals("Skipping 0 bytes should return 0", 0L, skipped);
        assertEquals("Position should not change after zero skip (first byte is 0)", 0, inZero.read());

        // -----------------------------------------------------------------
        // 4. Skip negative bytes (should be treated as 0)
        // -----------------------------------------------------------------
        FastByteArrayInputStream inNeg = new FastByteArrayInputStream(data);
        skipped = inNeg.skip(-5L);
        assertEquals("Skipping negative bytes should return 0", 0L, skipped);
        assertEquals("Position should not change after negative skip (first byte is 0)", 0, inNeg.read());

        // -----------------------------------------------------------------
        // 5. Skip after reaching EOF should return 0
        // -----------------------------------------------------------------
        FastByteArrayInputStream inEof = new FastByteArrayInputStream(data);
        // Consume all bytes
        while (inEof.read() != -1) { /* consume */ }
        skipped = inEof.skip(3L);
        assertEquals("Skipping after EOF should return 0", 0L, skipped);
    }
}
