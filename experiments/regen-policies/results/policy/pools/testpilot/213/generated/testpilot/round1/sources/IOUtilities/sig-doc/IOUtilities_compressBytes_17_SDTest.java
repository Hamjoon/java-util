package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

/**
 * Tests for {@link IOUtilities#compressBytes(FastByteArrayOutputStream, FastByteArrayOutputStream)}.
 */
public class IOUtilities_compressBytes_17_SDTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare original data – a repetitive string that compresses well.
        String payload = "The quick brown fox jumps over the lazy dog. ".repeat(100);
        byte[] originalBytes = payload.getBytes("UTF-8");

        // Write the data into a FastByteArrayOutputStream.
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write(originalBytes);
        original.flush();

        // Destination stream for the compressed data.
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();

        // Perform compression.
        IOUtilities.compressBytes(original, compressed);
        compressed.flush();

        // Verify that something was written.
        byte[] compressedBytes = compressed.toByteArray();
        assertNotNull("Compressed byte array should not be null", compressedBytes);
        assertTrue("Compressed data should be smaller than original for repetitive input",
                compressedBytes.length < originalBytes.length);

        // Decompress the data to verify integrity.
        ByteArrayInputStream bais = new ByteArrayInputStream(compressedBytes);
        GZIPInputStream gzipIn = new GZIPInputStream(bais);
        ByteArrayOutputStream decompressedOut = new ByteArrayOutputStream();

        byte[] buffer = new byte[1024];
        int read;
        while ((read = gzipIn.read(buffer)) != -1) {
            decompressedOut.write(buffer, 0, read);
        }
        gzipIn.close();

        byte[] decompressedBytes = decompressedOut.toByteArray();

        // The decompressed bytes must match the original bytes exactly.
        assertArrayEquals("Decompressed data must be identical to the original", originalBytes, decompressedBytes);
    }
}
