package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class IOUtilities_compressBytes_17_SBUTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare original data
        String data = "This is a test string. This is a test string. This is a test string. " +
                      "This is a test string. This is a test string. This is a test string.";
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write(data.getBytes(StandardCharsets.UTF_8));

        // Compress into a second FastByteArrayOutputStream
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);

        // Verify that something was written
        byte[] compressedBytes = compressed.toByteArray();
        assertNotNull("Compressed byte array should not be null", compressedBytes);
        assertTrue("Compressed byte array should have length > 0", compressedBytes.length > 0);

        // Uncompress and compare with original
        byte[] uncompressed = IOUtilities.uncompressBytes(compressedBytes);
        assertArrayEquals("Uncompressed data should match original", original.toByteArray(), uncompressed);

        // Optional sanity check: compressed data should be smaller for repetitive input
        assertTrue("Compressed data should be smaller than original for repetitive input",
                compressedBytes.length < original.size());
    }
}
