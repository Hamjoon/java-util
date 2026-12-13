package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class IOUtilities_compressBytes_18_SUTest {

    @Test
    public void testCompressBytes() {
        // Arrange: a non‑empty sample string and an empty array
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        byte[] empty = new byte[0];

        // Act: compress both arrays
        byte[] compressed = IOUtilities.compressBytes(original);
        byte[] compressedEmpty = IOUtilities.compressBytes(empty);

        // Assert: compressed data should not be null and should be smaller (or equal for very small inputs)
        assertNotNull("Compressed result should not be null", compressed);
        assertTrue("Compressed data should be smaller than original for typical input",
                compressed.length < original.length || compressed.length == original.length);

        // Assert: compressing an empty array should still produce a non‑null result
        assertNotNull("Compressed empty array should not be null", compressedEmpty);

        // Act: uncompress the data back to original form
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        byte[] uncompressedEmpty = IOUtilities.uncompressBytes(compressedEmpty);

        // Assert: the round‑trip should yield the original content
        assertArrayEquals("Uncompressed data should match the original", original, uncompressed);
        assertArrayEquals("Uncompressed empty array should be empty", empty, uncompressedEmpty);
    }
}
