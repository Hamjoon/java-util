package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_isGzipped_4_SUTest {

    @Test
    public void testIsGzipped() {
        // Positive case – a minimal valid GZIP header (0x1f, 0x8b)
        byte[] gzipped = new byte[] {
                (byte) 0x1f, (byte) 0x8b, // magic numbers
                0x08, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00 // rest of minimal header
        };
        assertTrue("Valid GZIP header should be detected", ByteUtilities.isGzipped(gzipped));

        // Negative case – wrong second byte
        byte[] notGzipped = new byte[] { (byte) 0x1f, (byte) 0x88 };
        assertFalse("Incorrect second byte should not be detected as GZIP", ByteUtilities.isGzipped(notGzipped));

        // Negative case – null input
        assertFalse("Null array should not be considered GZIP", ByteUtilities.isGzipped(null));

        // Negative case – array shorter than two bytes
        byte[] tooShort = new byte[] { (byte) 0x1f };
        assertFalse("Array shorter than 2 bytes should not be considered GZIP", ByteUtilities.isGzipped(tooShort));
    }
}
