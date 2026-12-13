package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

/**
 * Tests for {@link IOUtilities#compressBytes(byte[])}.
 */
public class IOUtilities_compressBytes_18_SDTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange: create a reasonably large, compressible byte array
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append("The quick brown fox jumps over the lazy dog. ");
        }
        byte[] original = sb.toString().getBytes("UTF-8");

        // Act: compress the byte array
        byte[] compressed = IOUtilities.compressBytes(original);

        // Assert: compressed data is not null and is smaller than the original
        assertNotNull("Compressed array should not be null", compressed);
        assertTrue("Compressed data should be smaller than original",
                compressed.length < original.length);

        // Decompress to verify integrity
        byte[] decompressed = decompressGzip(compressed);

        // Verify that the decompressed data matches the original
        assertArrayEquals("Decompressed data should equal the original", original, decompressed);
    }

    /**
     * Helper method to decompress a GZIP‑compressed byte array.
     *
     * @param compressed the GZIP‑compressed data
     * @return the original uncompressed byte array
     * @throws IOException if an I/O error occurs
     */
    private static byte[] decompressGzip(byte[] compressed) throws IOException {
        try (GZIPInputStream gis = new GZIPInputStream(new ByteArrayInputStream(compressed))) {
            // Read all bytes from the GZIPInputStream
            byte[] buffer = new byte[8192];
            int read;
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            while ((read = gis.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            return baos.toByteArray();
        }
    }
}
