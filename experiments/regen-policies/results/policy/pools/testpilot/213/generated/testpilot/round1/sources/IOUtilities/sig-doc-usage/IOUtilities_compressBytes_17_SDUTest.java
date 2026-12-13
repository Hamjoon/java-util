package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;

public class IOUtilities_compressBytes_17_SDUTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange: original data
        byte[] originalBytes = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write(originalBytes);

        // Act: compress into another FastByteArrayOutputStream
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        byte[] compressedBytes = compressed.toByteArray();

        // Assert: compressed data should be non‑empty and smaller (or at least not larger) than original
        assertTrue("Compressed data should not be empty", compressedBytes.length > 0);
        assertTrue("Compressed data should be smaller or equal to original", compressedBytes.length <= originalBytes.length);

        // Uncompress and verify the content matches the original
        byte[] uncompressedBytes = IOUtilities.uncompressBytes(compressedBytes);
        assertArrayEquals("Uncompressed data must match the original", originalBytes, uncompressedBytes);
    }
}
