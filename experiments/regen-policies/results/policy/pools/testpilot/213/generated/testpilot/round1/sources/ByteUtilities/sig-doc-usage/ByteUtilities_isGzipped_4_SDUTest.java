package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_isGzipped_4_SDUTest {

    @Test
    public void testIsGzipped() {
        // Positive case – correct GZIP magic numbers (0x1f, 0x8b) and sufficient length
        byte[] gzipped = new byte[] { 0x1f, (byte)0x8b, 0x08, 0x00 };
        assertTrue("Array with GZIP header should be detected as gzipped", ByteUtilities.isGzipped(gzipped));

        // Negative case – wrong magic numbers
        byte[] notGzipped = new byte[] { 0x00, 0x00 };
        assertFalse("Array without GZIP header should not be detected as gzipped", ByteUtilities.isGzipped(notGzipped));

        // Edge case – array too short to contain the GZIP header
        byte[] tooShort = new byte[] { 0x1f };
        assertFalse("Array shorter than two bytes cannot be gzipped", ByteUtilities.isGzipped(tooShort));

        // Edge case – null input (method should safely return false rather than throwing)
        assertFalse("Null array should not be considered gzipped", ByteUtilities.isGzipped(null));
    }
}
