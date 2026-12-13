package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

/**
 * Tests for {@link IOUtilities#compressBytes(FastByteArrayOutputStream, FastByteArrayOutputStream)}.
 */
public class IOUtilities_compressBytes_17_SBTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange: create an original stream with highly compressible data
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append("abcde12345"); // repetitive pattern
        }
        byte[] originalBytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        original.write(originalBytes);

        // Act: compress the original into a new stream
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);

        // Assert: compressed data should be smaller than the original
        assertTrue("Compressed data should not be empty", compressed.size() > 0);
        assertTrue("Compressed data should be smaller than original", compressed.size() < original.size());

        // Decompress the data to verify integrity
        ByteArrayInputStream bais = new ByteArrayInputStream(compressed.toByteArray());
        GZIPInputStream gis = new GZIPInputStream(bais);
        ByteArrayOutputStream decompressedOut = new ByteArrayOutputStream();

        byte[] buffer = new byte[4096];
        int read;
        while ((read = gis.read(buffer)) != -1) {
            decompressedOut.write(buffer, 0, read);
        }
        gis.close();

        byte[] decompressedBytes = decompressedOut.toByteArray();

        // The decompressed bytes must be identical to the original bytes
        assertArrayEquals("Decompressed bytes must match the original", originalBytes, decompressedBytes);
    }
}
