package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_isGzipped_4_SBDUTest {

    @Test
    public void testIsGzipped() {
        // Null input should be false
        assertFalse(ByteUtilities.isGzipped(null));

        // Arrays that are too short should be false
        assertFalse(ByteUtilities.isGzipped(new byte[] {}));
        assertFalse(ByteUtilities.isGzipped(new byte[] { (byte) 0x1f }));

        // Incorrect magic numbers should be false
        assertFalse(ByteUtilities.isGzipped(new byte[] { 0x00, 0x00 }));
        assertFalse(ByteUtilities.isGzipped(new byte[] { (byte) 0x1f, 0x00 }));
        assertFalse(ByteUtilities.isGzipped(new byte[] { 0x00, (byte) 0x8b }));

        // Correct gzip magic numbers should be true
        assertTrue(ByteUtilities.isGzipped(new byte[] { (byte) 0x1f, (byte) 0x8b }));
        // Longer array with correct prefix should also be true
        assertTrue(ByteUtilities.isGzipped(new byte[] { (byte) 0x1f, (byte) 0x8b, 0x01, 0x02, 0x03 }));
    }
}
