package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_isGzipped_4_SBUTest {

    @Test
    public void testIsGzipped() {
        // Null input should be reported as not gzipped
        assertFalse(ByteUtilities.isGzipped(null));

        // Empty array and arrays shorter than 2 bytes cannot be gzipped
        assertFalse(ByteUtilities.isGzipped(new byte[] {}));
        assertFalse(ByteUtilities.isGzipped(new byte[] {(byte) 0x1f}));

        // Correct GZIP magic numbers – should be true
        assertTrue(ByteUtilities.isGzipped(new byte[] {(byte) 0x1f, (byte) 0x8b}));
        // Correct magic numbers with additional payload – still true
        assertTrue(ByteUtilities.isGzipped(new byte[] {(byte) 0x1f, (byte) 0x8b, 0x00, 0x01}));

        // Incorrect first byte – false
        assertFalse(ByteUtilities.isGzipped(new byte[] {(byte) 0x1e, (byte) 0x8b}));
        // Incorrect second byte – false
        assertFalse(ByteUtilities.isGzipped(new byte[] {(byte) 0x1f, (byte) 0x8c}));
        // Both bytes incorrect – false
        assertFalse(ByteUtilities.isGzipped(new byte[] {(byte) 0x00, (byte) 0x00}));
    }
}
