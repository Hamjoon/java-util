package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_isGzipped_3_SBDTest {

    @Test
    public void testIsGzipped() {
        // A minimal gzip header (0x1f, 0x8b) – should be recognised as gzipped
        byte[] gzippedHeader = new byte[] { (byte) 0x1f, (byte) 0x8b, 0x08, 0x00 };
        assertTrue("Header starting with 0x1f,0x8b must be reported as gzipped",
                ByteUtilities.isGzipped(gzippedHeader));

        // Same header but with a different second byte – must NOT be recognised as gzipped
        byte[] notGzippedHeader = new byte[] { (byte) 0x1f, (byte) 0x00, 0x08, 0x00 };
        assertFalse("Header not starting with 0x1f,0x8b must be reported as not gzipped",
                ByteUtilities.isGzipped(notGzippedHeader));

        // Empty or too‑short array – the implementation should safely return false
        byte[] shortArray = new byte[] { 0x00 };
        assertFalse("Array shorter than two bytes must be reported as not gzipped",
                ByteUtilities.isGzipped(shortArray));

        // Null input – also expected to be reported as not gzipped (defensive check)
        assertFalse("Null input must be reported as not gzipped",
                ByteUtilities.isGzipped(null));
    }
}
