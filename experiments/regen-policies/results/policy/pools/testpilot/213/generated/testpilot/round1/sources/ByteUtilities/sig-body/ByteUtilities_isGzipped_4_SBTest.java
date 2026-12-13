package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ByteUtilities_isGzipped_4_SBTest {

    @Test
    public void testIsGzipped() {
        // Null input should return false
        assertFalse("null array should not be considered gzipped", ByteUtilities.isGzipped(null));

        // Empty array should return false
        assertFalse("empty array should not be considered gzipped", ByteUtilities.isGzipped(new byte[0]));

        // Array with only one byte should return false
        assertFalse("single‑byte array should not be considered gzipped", ByteUtilities.isGzipped(new byte[]{(byte) 0x1f}));

        // Two‑byte array that does not match the gzip magic numbers should return false
        assertFalse("non‑gzip header should not be considered gzipped",
                ByteUtilities.isGzipped(new byte[]{0x00, 0x00}));

        // Two‑byte array with correct first byte but wrong second byte should return false
        assertFalse("incorrect second byte should not be considered gzipped",
                ByteUtilities.isGzipped(new byte[]{(byte) 0x1f, (byte) 0x00}));

        // Correct gzip header (0x1f, 0x8b) with additional data should return true
        byte[] gzipped = new byte[]{(byte) 0x1f, (byte) 0x8b, 0x00, 0x01};
        assertTrue("valid gzip header should be recognized", ByteUtilities.isGzipped(gzipped));

        // Using Hamcrest for a different style assertion
        assertThat("valid gzip header should be recognized (hamcrest)",
                ByteUtilities.isGzipped(gzipped), Matchers.is(true));
    }
}
