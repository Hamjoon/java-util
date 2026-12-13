package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

/**
 * Tests for {@link IOUtilities#compressBytes(byte[])}.
 */
public class IOUtilities_compressBytes_18_SDTest {

    @Test
    public void testCompressBytes() throws Exception {
        // Arrange: a repeatable string that compresses well
        String originalString = "The quick brown fox jumps over the lazy dog. "
                + "The quick brown fox jumps over the lazy dog. "
                + "The quick brown fox jumps over the lazy dog.";
        byte[] originalBytes = originalString.getBytes(StandardCharsets.UTF_8);

        // Act: compress the byte array
        byte[] compressed = IOUtilities.compressBytes(originalBytes);

        // Assert: compression produced a non‑null, non‑empty result
        assertNotNull("Compressed array should not be null", compressed);
        assertTrue("Compressed array should have length > 0", compressed.length > 0);

        // The compressed data should be smaller than the original for this repetitive input
        assertTrue("Compressed data should be smaller than original",
                compressed.length < originalBytes.length);

        // Decompress the result and verify it matches the original input
        byte[] decompressed = decompressGzip(compressed);
        assertArrayEquals("Decompressed bytes must equal the original bytes", originalBytes, decompressed);
    }

    /**
     * Helper that inflates a GZIP‑compressed byte array.
     */
    private static byte[] decompressGzip(byte[] compressed) throws Exception {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(compressed);
             GZIPInputStream gis = new GZIPInputStream(bais);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int read;
            while ((read = gis.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            return baos.toByteArray();
        }
    }
}
