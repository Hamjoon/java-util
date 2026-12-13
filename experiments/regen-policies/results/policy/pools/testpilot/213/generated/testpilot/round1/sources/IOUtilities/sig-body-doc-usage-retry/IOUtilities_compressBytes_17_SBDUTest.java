package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class IOUtilities_compressBytes_17_SBDUTest {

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

        // Assert: compressed data should be non‑null and have a positive length
        assertNotNull("Compressed byte array should not be null", compressedBytes);
        assertTrue("Compressed data should have length > 0", compressedBytes.length > 0);

        // Act: uncompress and verify content matches original
        byte[] uncompressedBytes = IOUtilities.uncompressBytes(compressedBytes);
        assertArrayEquals("Uncompressed bytes must match the original input", originalBytes, uncompressedBytes);
    }
}
