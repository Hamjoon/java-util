package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

import static org.junit.Assert.*;

public class IOUtilities_compressBytes_17_SDTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare original data – a repetitive string that compresses well
        String originalString = "The quick brown fox jumps over the lazy dog. ".repeat(100);
        byte[] originalBytes = originalString.getBytes("UTF-8");

        // Write the data into a FastByteArrayOutputStream
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write(originalBytes);
        original.flush();

        // Destination stream for the compressed data
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();

        // Call the method under test
        IOUtilities.compressBytes(original, compressed);

        // Verify that something was written to the compressed stream
        byte[] compressedBytes = compressed.toByteArray();
        assertNotNull("Compressed byte array should not be null", compressedBytes);
        assertTrue("Compressed data should be smaller than original for repetitive content",
                compressedBytes.length < originalBytes.length);

        // Decompress the data to verify integrity
        ByteArrayInputStream bais = new ByteArrayInputStream(compressedBytes);
        GZIPInputStream gzipIn = new GZIPInputStream(bais);
        FastByteArrayOutputStream decompressed = new FastByteArrayOutputStream();

        byte[] buffer = new byte[1024];
        int read;
        while ((read = gzipIn.read(buffer)) != -1) {
            decompressed.write(buffer, 0, read);
        }
        gzipIn.close();

        byte[] decompressedBytes = decompressed.toByteArray();

        // The decompressed bytes must match the original bytes exactly
        assertArrayEquals("Decompressed data must be identical to the original", originalBytes, decompressedBytes);
    }
}
