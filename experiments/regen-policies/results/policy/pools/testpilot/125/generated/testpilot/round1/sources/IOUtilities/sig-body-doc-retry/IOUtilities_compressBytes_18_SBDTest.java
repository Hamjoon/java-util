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
 * Tests for {@link IOUtilities#compressBytes(byte[])}.
 */
public class IOUtilities_compressBytes_18_SBDTest {

    @Test
    public void testCompressBytes() throws IOException {
        // ----- 1. Normal non‑empty payload -------------------------------------------------
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        byte[] compressed = IOUtilities.compressBytes(original);

        // basic sanity checks
        assertNotNull("Compressed result must not be null", compressed);
        assertTrue("Compressed result must contain data", compressed.length > 0);

        // The GZIP format adds a small header/footer, so the compressed size may be
        // slightly larger than the original for very short inputs.  We only assert that
        // the size is reasonable (i.e., not absurdly larger).
        assertTrue("Compressed data should not be excessively larger than original",
                compressed.length <= original.length + 50);

        // decompress and verify round‑trip integrity
        byte[] roundTrip = decompressGzip(compressed);
        assertArrayEquals("Decompressed bytes must equal the original payload", original, roundTrip);

        // ----- 2. Empty payload -----------------------------------------------------------
        byte[] empty = new byte[0];
        byte[] compressedEmpty = IOUtilities.compressBytes(empty);
        assertNotNull("Compressed empty array must not be null", compressedEmpty);
        // GZIP of an empty array still has a few header bytes, but decompressing must yield empty array
        byte[] roundTripEmpty = decompressGzip(compressedEmpty);
        assertArrayEquals("Decompressed empty array must be empty", empty, roundTripEmpty);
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
