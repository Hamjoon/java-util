package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ByteUtilities_isGzipped_3_SBDUTest {

    @Test
    public void testIsGzipped() {
        // Null input should be reported as not gzipped
        assertFalse(ByteUtilities.isGzipped(null));

        // Empty array – not enough bytes for the GZIP header
        assertFalse(ByteUtilities.isGzipped(new byte[] {}));

        // Single‑byte array – still insufficient
        assertFalse(ByteUtilities.isGzipped(new byte[] { (byte) 0x1f }));

        // Two bytes that are not the GZIP magic number
        assertFalse(ByteUtilities.isGzipped(new byte[] { (byte) 0x00, (byte) 0x00 }));

        // Exact GZIP magic header
        assertTrue(ByteUtilities.isGzipped(new byte[] { (byte) 0x1f, (byte) 0x8b }));

        // Longer array that starts with the GZIP magic header
        assertTrue(ByteUtilities.isGzipped(new byte[] { (byte) 0x1f, (byte) 0x8b, 0x00, 0x01 }));

        // Magic bytes not at the start – should be false
        assertFalse(ByteUtilities.isGzipped(new byte[] { 0x00, (byte) 0x1f, (byte) 0x8b }));
    }
}
