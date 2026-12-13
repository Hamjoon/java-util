package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;
import java.util.Arrays;

public class IOUtilities_compressBytes_19_SBDTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange: create a source array with repetitive data (highly compressible)
        String base = "The quick brown fox jumps over the lazy dog. ";
        byte[] source = (base + base + base + base).getBytes("UTF-8"); // 4 repetitions
        int offset = 10;                     // start somewhere inside the first repetition
        int len = 50;                        // length that spans across repetitions

        // Expected slice of the source array
        byte[] expectedSlice = Arrays.copyOfRange(source, offset, offset + len);

        // Act: compress the slice
        byte[] compressed = IOUtilities.compressBytes(source, offset, len);

        // NOTE: For very small inputs GZIP can be larger than the original due to header overhead.
        // The important property is that decompression restores the original data.
        // Therefore we only assert that the decompressed bytes match the original slice.

        // Decompress the result to verify integrity
        byte[] decompressed = decompressGzip(compressed);

        // Verify that decompressed bytes exactly match the original slice
        assertArrayEquals("Decompressed bytes must equal the original slice", expectedSlice, decompressed);
    }

    // Helper method to decompress a GZIP‑compressed byte array
    private static byte[] decompressGzip(byte[] compressed) throws IOException {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(compressed);
             GZIPInputStream gis = new GZIPInputStream(bais)) {

            // Read all bytes from the GZIPInputStream
            byte[] buffer = new byte[1024];
            int read;
            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            while ((read = gis.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            return baos.toByteArray();
        }
    }
}
