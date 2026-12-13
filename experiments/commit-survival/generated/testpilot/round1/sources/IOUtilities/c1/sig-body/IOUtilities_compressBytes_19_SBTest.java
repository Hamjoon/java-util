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

        // The compressed data should not be null and should be smaller than the uncompressed slice
        assertNotNull("Compressed result should not be null", compressed);
        assertTrue("Compressed data should be smaller than original slice",
                compressed.length < len);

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

        // Edge case: compress an empty slice – should return an empty array (no exception)
        byte[] emptyCompressed = IOUtilities.compressBytes(original, 0, 0);
        assertNotNull("Result for empty slice should not be null", emptyCompressed);
        assertEquals("Compressed empty slice should have length 0", 0, emptyCompressed.length);
    }
}
