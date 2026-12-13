package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_isGzipped_3_SUTest {

    @Test
    public void testIsGzipped() {
        // 1. Null input – should be reported as not gzipped (no NPE)
        assertFalse("null array should not be considered gzipped", ByteUtilities.isGzipped(null));

        // 2. Empty array – not gzipped
        assertFalse("empty array should not be considered gzipped", ByteUtilities.isGzipped(new byte[0]));

        // 3. Too short (only one byte) – not gzipped
        assertFalse("single‑byte array should not be considered gzipped", ByteUtilities.isGzipped(new byte[]{0x1f}));

        // 4. Correct GZIP magic numbers but insufficient length (less than typical header)
        // Many implementations only check the first two bytes, so this should still be true.
        byte[] gzipHeaderOnly = new byte[]{0x1f, (byte)0x8b};
        assertTrue("array with only the GZIP magic numbers should be considered gzipped", ByteUtilities.isGzipped(gzipHeaderOnly));

        // 5. Full minimal GZIP header (10 bytes) – should be true
        byte[] minimalGzip = new byte[]{
                0x1f, (byte)0x8b, // ID1, ID2
                0x08, // Compression method (deflate)
                0x00, // Flags
                0x00, 0x00, 0x00, 0x00, // MTIME
                0x00, // XFL
                (byte)0xff // OS
        };
        assertTrue("minimal valid GZIP header should be recognized as gzipped", ByteUtilities.isGzipped(minimalGzip));

        // 6. Non‑gzip data – should be false
        byte[] notGzip = new byte[]{0x00, 0x01, 0x02, 0x03};
        assertFalse("array without GZIP magic numbers should not be considered gzipped", ByteUtilities.isGzipped(notGzip));

        // 7. GZIP magic numbers appear later in the array – should be false (only prefix matters)
        byte[] laterGzip = new byte[]{0x00, 0x00, 0x1f, (byte)0x8b, 0x00};
        assertFalse("GZIP magic numbers not at the start should not be considered gzipped", ByteUtilities.isGzipped(laterGzip));
    }
}
