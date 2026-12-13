package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class IOUtilities_compressBytes_17_SBDUTest {

    @Test
    public void testCompressBytes() throws Exception {
        // Prepare reproducible data that compresses well
        byte[] originalData = "ABCDABCDABCDABCDABCDABCDABCDABCDABCDABCD".getBytes(StandardCharsets.UTF_8);

        // Write data into a FastByteArrayOutputStream (the "original" stream)
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write(originalData);

        // Destination stream for the compressed bytes
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();

        // Perform compression
        IOUtilities.compressBytes(original, compressed);

        // Verify that some compression actually occurred
        byte[] compressedBytes = compressed.toByteArray();
        assertTrue("Compressed data should be smaller than the original",
                compressedBytes.length < originalData.length);

        // Decompress the result using the complementary utility method
        byte[] uncompressed = IOUtilities.uncompressBytes(compressedBytes);

        // The uncompressed bytes must match the original input exactly
        assertArrayEquals("Decompressed data must equal the original", originalData, uncompressed);
    }
}
