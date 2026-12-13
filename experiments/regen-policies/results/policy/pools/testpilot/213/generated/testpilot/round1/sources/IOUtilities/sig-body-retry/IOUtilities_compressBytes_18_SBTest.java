package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#compressBytes(byte[])}.
 */
public class IOUtilities_compressBytes_18_SBTest {

    @Test
    public void testCompressBytes() throws IOException {
        // ----- Test with a non‑empty payload -----
        String originalString = "The quick brown fox jumps over the lazy dog. "
                + "Repeated text to ensure the data is compressible. "
                + "The quick brown fox jumps over the lazy dog.";
        byte[] original = originalString.getBytes(StandardCharsets.UTF_8);

        // compress
        byte[] compressed = IOUtilities.compressBytes(original);
        assertNotNull("Compressed result should not be null", compressed);
        // compressed data should be smaller than the original for this repetitive input
        assertTrue("Compressed data should be smaller than original", compressed.length < original.length);

        // decompress using GZIPInputStream (IOUtilities.compressBytes uses GZIP)
        byte[] decompressed = decompressGzip(compressed);
        assertEquals("Decompressed length should match original length", original.length, decompressed.length);
        String roundTrip = new String(decompressed, StandardCharsets.UTF_8);
        assertEquals("Round‑trip string should equal original", originalString, roundTrip);

        // ----- Test with an empty array -----
        byte[] empty = new byte[0];
        byte[] compressedEmpty = IOUtilities.compressBytes(empty);
        assertNotNull("Compressed empty array should not be null", compressedEmpty);

        // Decompress the empty payload
        byte[] decompressedEmpty = decompressGzip(compressedEmpty);
        assertEquals("Decompressed empty length should be zero", 0, decompressedEmpty.length);
    }

    /**
     * Helper that inflates a GZIP‑compressed byte array.
     */
    private static byte[] decompressGzip(byte[] compressed) throws IOException {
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
