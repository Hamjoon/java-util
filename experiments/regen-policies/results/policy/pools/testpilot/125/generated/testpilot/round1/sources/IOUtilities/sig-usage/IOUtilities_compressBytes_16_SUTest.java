package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;

public class IOUtilities_compressBytes_16_SUTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare a repetitive payload that compresses well
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append("The quick brown fox jumps over the lazy dog. ");
        }
        byte[] originalBytes = sb.toString().getBytes("UTF-8");

        // Write the payload into a ByteArrayOutputStream (the "original" stream)
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write(originalBytes);

        // Destination stream for the compressed data
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();

        // Perform compression
        IOUtilities.compressBytes(original, compressed);

        byte[] compressedBytes = compressed.toByteArray();

        // The compressed data should be smaller than the original data
        assertTrue("Compressed data should be smaller than original",
                compressedBytes.length < originalBytes.length);

        // Decompress and verify we get back the original payload
        byte[] uncompressedBytes = IOUtilities.uncompressBytes(compressedBytes);
        assertArrayEquals("Decompressed bytes must match the original", originalBytes, uncompressedBytes);
    }
}
