package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#compressBytes(FastByteArrayOutputStream, FastByteArrayOutputStream)}.
 */
public class IOUtilities_compressBytes_17_SDUTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare original data
        String payload = "The quick brown fox jumps over the lazy dog. ".repeat(20);
        byte[] originalBytes = payload.getBytes(StandardCharsets.UTF_8);

        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write(originalBytes);

        // Compress into a second FastByteArrayOutputStream
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);

        // Verify that something was written and that it is smaller than the input
        byte[] compressedBytes = compressed.toByteArray();
        assertNotNull("Compressed byte array should not be null", compressedBytes);
        assertTrue("Compressed data should have a positive length", compressedBytes.length > 0);
        assertTrue("Compressed data should be smaller than original", compressedBytes.length < originalBytes.length);

        // Decompress and verify the content matches the original
        byte[] uncompressedBytes = IOUtilities.uncompressBytes(compressedBytes);
        assertArrayEquals("Decompressed data must equal the original", originalBytes, uncompressedBytes);
    }
}
