package com.cedarsoftware.util;

import com.cedarsoftware.util.FastByteArrayInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class FastByteArrayInputStream_markSupported_7_STest {

    @Test
    public void testMarkSupported() {
        byte[] data = new byte[] {1, 2, 3, 4, 5};
        FastByteArrayInputStream in = new FastByteArrayInputStream(data);

        // Verify that markSupported reports true
        assertTrue("markSupported should return true", in.markSupported());

        // Read first two bytes
        assertEquals(1, in.read());
        assertEquals(2, in.read());

        // Mark at this position with a sufficient readlimit
        in.mark(10);

        // Read next two bytes
        assertEquals(3, in.read());
        assertEquals(4, in.read());

        // Reset back to the mark
        in.reset();

        // After reset, the same bytes should be read again
        assertEquals(3, in.read());
        assertEquals(4, in.read());

        // Read the final byte and verify end‑of‑stream
        assertEquals(5, in.read());
        assertEquals(-1, in.read());
    }
}
