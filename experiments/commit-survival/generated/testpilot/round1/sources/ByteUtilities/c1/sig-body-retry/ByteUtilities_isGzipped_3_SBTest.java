package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_isGzipped_3_SBTest {

    @Test
    public void testIsGzipped() {
        // Positive case – proper gzip header (0x1f, 0x8b)
        byte[] gzipped = new byte[] { (byte)0x1f, (byte)0x8b, 0x00, 0x01 };
        assertTrue("Array with gzip header should be recognized as gzipped",
                ByteUtilities.isGzipped(gzipped));

        // Negative case – different header
        byte[] notGzipped = new byte[] { (byte)0x00, (byte)0x00, (byte)0x1f, (byte)0x8b };
        assertFalse("Array without gzip header should not be recognized as gzipped",
                ByteUtilities.isGzipped(notGzipped));

        // Edge case – array too short (only one byte). Should return false, not throw.
        byte[] tooShort = new byte[] { (byte)0x1f };
        assertFalse("Array shorter than 2 bytes should not be recognized as gzipped",
                ByteUtilities.isGzipped(tooShort));
    }
}
