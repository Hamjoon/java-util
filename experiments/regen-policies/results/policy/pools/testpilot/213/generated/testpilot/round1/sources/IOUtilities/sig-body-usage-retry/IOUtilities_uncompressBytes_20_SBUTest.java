package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class IOUtilities_uncompressBytes_20_SBUTest {

    @Test
    public void testUncompressBytes() {
        // Prepare a non‑trivial string to ensure compression actually does something
        String originalString = "The quick brown fox jumps over the lazy dog 1234567890!@#$%^&*()";
        byte[] originalBytes = originalString.getBytes(StandardCharsets.UTF_8);

        // Compress the original data
        byte[] compressed = IOUtilities.compressBytes(originalBytes);
        assertNotNull("Compressed data should not be null", compressed);
        // For very small inputs compression may produce output that is equal or larger.
        // The important thing is that we get a non‑null result; size comparison is not reliable.
        // Hence we no longer assert compressed.length <= originalBytes.length.

        // Uncompress and verify it matches the original
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertNotNull("Uncompressed data should not be null", uncompressed);
        assertArrayEquals("Uncompressed bytes must equal the original bytes", originalBytes, uncompressed);

        // Edge case: empty array
        byte[] empty = new byte[0];
        byte[] compressedEmpty = IOUtilities.compressBytes(empty);
        assertNotNull("Compressed empty array should not be null", compressedEmpty);
        byte[] uncompressedEmpty = IOUtilities.uncompressBytes(compressedEmpty);
        assertArrayEquals("Uncompressed empty array must equal the original empty array", empty, uncompressedEmpty);
    }
}
