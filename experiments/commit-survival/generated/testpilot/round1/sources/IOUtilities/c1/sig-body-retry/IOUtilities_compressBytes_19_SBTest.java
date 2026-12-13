package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.GZIPInputStream;

public class IOUtilities_compressBytes_19_SBTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Original data
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Compress a sub‑range of the original array (skip first 5 bytes)
        int offset = 5;
        int len = original.length - offset;
        byte[] compressed = IOUtilities.compressBytes(original, offset, len);

        // The compressed data should not be null and should contain something (may be larger than the slice for very small data)
        assertNotNull("Compressed result should not be null", compressed);
        assertTrue("Compressed result should contain at least one byte", compressed.length > 0);

        // Decompress the data using GZIPInputStream and verify it matches the original slice
        ByteArrayInputStream bais = new ByteArrayInputStream(compressed);
        GZIPInputStream gis = new GZIPInputStream(bais);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[256];
        int read;
        while ((read = gis.read(buffer)) != -1) {
            baos.write(buffer, 0, read);
        }
        byte[] decompressed = baos.toByteArray();
        byte[] expectedSlice = Arrays.copyOfRange(original, offset, offset + len);
        assertArrayEquals("Decompressed data must equal the original slice", expectedSlice, decompressed);

        // Edge case: compress an empty slice – should return a non‑null array.
        // If the implementation returns a GZIP header for an empty input, decompress it and verify the result is empty.
        byte[] emptyCompressed = IOUtilities.compressBytes(original, 0, 0);
        assertNotNull("Result for empty slice should not be null", emptyCompressed);

        // Decompress the empty slice (if any bytes were produced) and verify the output is empty.
        if (emptyCompressed.length > 0) {
            ByteArrayInputStream emptyBais = new ByteArrayInputStream(emptyCompressed);
            GZIPInputStream emptyGis = new GZIPInputStream(emptyBais);
            ByteArrayOutputStream emptyBaos = new ByteArrayOutputStream();
            while ((read = emptyGis.read(buffer)) != -1) {
                emptyBaos.write(buffer, 0, read);
            }
            byte[] emptyDecompressed = emptyBaos.toByteArray();
            assertEquals("Decompressed empty slice should have length 0", 0, emptyDecompressed.length);
        } else {
            // If the implementation returns a zero‑length array, that's also acceptable.
            assertEquals("Compressed empty slice should have length 0", 0, emptyCompressed.length);
        }
    }
}
