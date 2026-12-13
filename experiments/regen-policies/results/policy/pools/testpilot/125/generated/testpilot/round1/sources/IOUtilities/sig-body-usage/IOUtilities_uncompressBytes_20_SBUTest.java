package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class IOUtilities_uncompressBytes_20_SBUTest {

    @Test
    public void testUncompressBytes() {
        // 1. Normal round‑trip: compress then uncompress and verify equality
        String originalString = "The quick brown fox jumps over the lazy dog 1234567890 !@#$%^&*()";
        byte[] original = originalString.getBytes();
        byte[] compressed = IOUtilities.compressBytes(original);
        assertNotNull("Compressed data should not be null", compressed);
        assertTrue("Compressed data should be smaller than original for compressible input",
                compressed.length < original.length);

        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertNotNull("Uncompressed data should not be null", uncompressed);
        assertArrayEquals("Uncompressed data must match the original", original, uncompressed);

        // 2. Edge case: empty array should round‑trip to an empty array
        byte[] empty = new byte[0];
        byte[] compressedEmpty = IOUtilities.compressBytes(empty);
        // Some implementations may return an empty array or a minimal header; both are acceptable.
        assertNotNull(compressedEmpty);
        byte[] uncompressedEmpty = IOUtilities.uncompressBytes(compressedEmpty);
        assertArrayEquals("Uncompressing an empty array should yield an empty array", empty, uncompressedEmpty);
    }
}
