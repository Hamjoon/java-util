package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

import static org.junit.Assert.*;

public class IOUtilities_compressBytes_18_SBTest {

    /**
     * Helper that fully reads a GZIP‑compressed byte array.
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

    @Test
    public void testCompressBytes() throws IOException {
        // 1. Compress a highly compressible payload and verify size reduction.
        byte[] original = new byte[1000];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) 'a';
        }

        byte[] compressed = IOUtilities.compressBytes(original);
        assertNotNull("Compressed result should not be null", compressed);
        assertTrue("Compressed data should be smaller than original for repetitive input",
                compressed.length < original.length);

        // 2. Decompress using GZIPInputStream and verify we get the original back.
        byte[] decompressed = decompressGzip(compressed);
        assertArrayEquals("Decompressed bytes must equal the original bytes", original, decompressed);

        // 3. Edge case: compress an empty array – should still be decompressible to an empty array.
        byte[] empty = new byte[0];
        byte[] compressedEmpty = IOUtilities.compressBytes(empty);
        assertNotNull("Compressed empty array should not be null", compressedEmpty);

        // Decompress the empty payload and verify the result is an empty array.
        byte[] decompressedEmpty = decompressGzip(compressedEmpty);
        assertEquals("Decompressed empty array should have length 0", 0, decompressedEmpty.length);
    }
}
