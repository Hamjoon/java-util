package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.zip.GZIPInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class IOUtilities_compressBytes_19_SBDTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare a deterministic byte array with repeating pattern
        byte[] source = new byte[1024];
        for (int i = 0; i < source.length; i++) {
            source[i] = (byte) (i % 256);
        }

        // Define a slice that does NOT start at 0 and is smaller than the whole array
        int offset = 100;
        int len = 500;

        // Compress the slice
        byte[] compressed = IOUtilities.compressBytes(source, offset, len);

        // Basic sanity checks
        assertNotNull("Compressed result should not be null", compressed);
        assertTrue("Compressed data should be smaller than the original slice",
                compressed.length < len);
        assertTrue("Compressed data should be non‑empty", compressed.length > 0);

        // Decompress the data using standard GZIPInputStream
        ByteArrayInputStream bais = new ByteArrayInputStream(compressed);
        GZIPInputStream gis = new GZIPInputStream(bais);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        byte[] buffer = new byte[256];
        int read;
        while ((read = gis.read(buffer)) != -1) {
            baos.write(buffer, 0, read);
        }
        byte[] decompressed = baos.toByteArray();

        // Verify that decompressed data matches the original slice
        byte[] expected = Arrays.copyOfRange(source, offset, offset + len);
        assertArrayEquals("Decompressed bytes must equal the original slice", expected, decompressed);

        // Additional sanity: compress the whole array and verify round‑trip as well
        byte[] compressedFull = IOUtilities.compressBytes(source, 0, source.length);
        assertNotNull(compressedFull);
        assertTrue(compressedFull.length < source.length);

        ByteArrayInputStream fullBais = new ByteArrayInputStream(compressedFull);
        GZIPInputStream fullGis = new GZIPInputStream(fullBais);
        ByteArrayOutputStream fullBaos = new ByteArrayOutputStream();
        while ((read = fullGis.read(buffer)) != -1) {
            fullBaos.write(buffer, 0, read);
        }
        byte[] decompressedFull = fullBaos.toByteArray();
        assertArrayEquals("Full round‑trip must reproduce the original array", source, decompressedFull);
    }
}
