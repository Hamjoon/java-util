package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.nio.charset.StandardCharsets;

public class IOUtilities_compressBytes_19_SBUTest {

    @Test
    public void testCompressBytes() {
        // Prepare a source array with recognizable content
        byte[] source = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789".getBytes(StandardCharsets.UTF_8);

        // Define an offset/length that selects a middle slice of the source
        int offset = 10;                 // start at 'K'
        int len    = 30;                 // include 30 bytes

        // Expected slice (what we will compare after decompression)
        byte[] expectedSlice = Arrays.copyOfRange(source, offset, offset + len);

        // Compress only the slice using the overload with offset/len
        byte[] compressed = IOUtilities.compressBytes(source, offset, len);

        // Basic sanity checks
        assertNotNull("Compressed result should not be null", compressed);
        assertTrue("Compressed result should contain data", compressed.length > 0);
        // Compression should usually make the data smaller (given the repetitive nature of the test string)
        assertTrue("Compressed data should be smaller than the original slice", compressed.length < len);

        // Decompress and verify we get back exactly the slice we compressed
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("Decompressed bytes must match the original slice", expectedSlice, uncompressed);
    }
}
