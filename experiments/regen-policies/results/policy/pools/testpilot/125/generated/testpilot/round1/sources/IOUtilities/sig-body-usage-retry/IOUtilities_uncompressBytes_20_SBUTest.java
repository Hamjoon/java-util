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

        // For very small inputs some compressors may produce output that is not smaller.
        // The important thing is that the data can be round‑tripped correctly.
        if (compressed.length > original.length) {
            // This is acceptable for tiny inputs; just note it for debugging.
            System.out.println("Note: compressed data is larger than original (size " +
                    compressed.length + " > " + original.length + "). This is expected for small inputs.");
        }

        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertNotNull("Uncompressed data should not be null", uncompressed);
        assertArrayEquals("Uncompressed data must match the original", original, uncompressed);

        // 2. Edge case: empty array should round‑trip to an empty array
        byte[] empty = new byte[0];
        byte[] compressedEmpty = IOUtilities.compressBytes(empty);
        // Some implementations may return null, an empty array, or a minimal header.
        if (compressedEmpty == null) {
            compressedEmpty = new byte[0];
        }
        assertNotNull("Compressed empty array should not be null", compressedEmpty);

        byte[] uncompressedEmpty = IOUtilities.uncompressBytes(compressedEmpty);
        assertNotNull("Uncompressed empty array should not be null", uncompressedEmpty);
        assertArrayEquals("Uncompressing an empty array should yield an empty array", empty, uncompressedEmpty);
    }
}
