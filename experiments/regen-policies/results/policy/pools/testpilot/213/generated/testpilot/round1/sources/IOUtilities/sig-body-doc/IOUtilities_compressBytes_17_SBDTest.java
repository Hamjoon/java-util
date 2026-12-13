package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

/**
 * Tests for {@link IOUtilities#compressBytes(FastByteArrayOutputStream, FastByteArrayOutputStream)}.
 */
public class IOUtilities_compressBytes_17_SBDTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare original data – a repetitive string that compresses well.
        String payload = "The quick brown fox jumps over the lazy dog. ".repeat(100);
        byte[] originalBytes = payload.getBytes("UTF-8");

        // Write data into a FastByteArrayOutputStream.
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write(originalBytes);
        original.flush();

        // Destination stream for the compressed data.
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();

        // Perform compression.
        IOUtilities.compressBytes(original, compressed);

        // Verify that something was written.
        assertTrue("Compressed stream should contain data", compressed.size() > 0);
        // For highly compressible data the compressed size should be smaller.
        assertTrue("Compressed data should be smaller than original", compressed.size() < original.size());

        // Decompress the data to verify integrity.
        byte[] compressedBytes = compressed.toByteArray();
        ByteArrayInputStream bais = new ByteArrayInputStream(compressedBytes);
        GZIPInputStream gzipIn = new GZIPInputStream(bais);
        FastByteArrayOutputStream decompressed = new FastByteArrayOutputStream();

        byte[] buffer = new byte[1024];
        int read;
        while ((read = gzipIn.read(buffer)) != -1) {
            decompressed.write(buffer, 0, read);
        }
        gzipIn.close();

        // Compare the decompressed bytes with the original bytes.
        assertArrayEquals("Decompressed data must match the original", originalBytes, decompressed.toByteArray());
    }
}
