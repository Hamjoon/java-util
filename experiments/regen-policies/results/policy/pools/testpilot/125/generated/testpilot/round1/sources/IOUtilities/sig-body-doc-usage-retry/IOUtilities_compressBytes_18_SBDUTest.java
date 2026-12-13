package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class IOUtilities_compressBytes_18_SBDUTest {

    @Test
    public void testCompressBytes() {
        // ----- Scenario 1: normal data -----
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes();
        // compress
        byte[] compressed = IOUtilities.compressBytes(original);
        // basic sanity checks
        assertNotNull("Compressed array should not be null", compressed);
        // The GZIP header/footer adds overhead, so the compressed data may be
        // equal in size to the original for short strings.  We only require that
        // it is not larger than the original.
        assertTrue("Compressed data should not be larger than original",
                compressed.length <= original.length);
        // uncompress and verify round‑trip integrity
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("Uncompressed data must match the original", original, uncompressed);

        // ----- Scenario 2: empty array -----
        byte[] empty = new byte[0];
        byte[] compressedEmpty = IOUtilities.compressBytes(empty);
        assertNotNull("Compressed empty array should not be null", compressedEmpty);
        // GZIP of an empty array still yields a non‑zero length (header/footer)
        assertTrue("Compressed empty array should have length > 0", compressedEmpty.length > 0);
        byte[] uncompressedEmpty = IOUtilities.uncompressBytes(compressedEmpty);
        assertArrayEquals("Uncompressed empty array must be empty", empty, uncompressedEmpty);
    }
}
