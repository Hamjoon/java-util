package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.nio.charset.StandardCharsets;

public class IOUtilities_compressBytes_19_SBUTest {

    @Test
    public void testCompressBytes() {
        // ----- Normal compression with offset/length -----
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        int offset = 10;               // start at "brown ..."
        int len = 20;                  // length of the slice we want to compress
        byte[] expectedSlice = Arrays.copyOfRange(data, offset, offset + len);

        // compress the slice using the method under test
        byte[] compressed = IOUtilities.compressBytes(data, offset, len);
        assertNotNull("Compressed result should not be null", compressed);
        assertTrue("Compressed data should have a positive length", compressed.length > 0);

        // uncompress and verify we get back exactly the original slice
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("Uncompressed bytes must match the original slice", expectedSlice, uncompressed);

        // ----- Edge case: null input should be rejected -----
        try {
            IOUtilities.compressBytes(null, 0, 0);
            fail("Expected an exception when compressing a null byte array");
        } catch (Exception e) {
            // The implementation throws a RuntimeException wrapping the original IllegalArgumentException,
            // but some versions may throw IllegalArgumentException directly.
            // Accept either as a correct failure mode.
            assertTrue("Exception should be IllegalArgumentException or RuntimeException",
                    e instanceof IllegalArgumentException || e instanceof RuntimeException);
        }
    }
}
