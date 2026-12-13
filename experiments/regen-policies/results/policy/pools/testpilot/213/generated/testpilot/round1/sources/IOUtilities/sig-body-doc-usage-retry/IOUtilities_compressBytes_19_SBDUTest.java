package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

/**
 * Tests for {@link IOUtilities#compressBytes(byte[], int, int)}.
 */
public class IOUtilities_compressBytes_19_SBDUTest {

    @Test
    public void testCompressBytes() {
        // Original data – a recognizable string.
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes();

        // Choose a slice that is not the whole array.
        int offset = 10;                     // start at "brown"
        int len    = 20;                     // "brown fox jumps ove"
        byte[] expectedSlice = Arrays.copyOfRange(original, offset, offset + len);

        // Compress only the slice.
        byte[] compressed = IOUtilities.compressBytes(original, offset, len);

        // Verify that something was returned.
        assertNotNull("Compressed result should not be null", compressed);

        // For very small inputs compression may not reduce size.
        // The only guarantee we need is that the compressed data is *not larger* than the input slice.
        assertTrue("Compressed data should not be larger than the uncompressed slice",
                compressed.length <= expectedSlice.length);

        // Decompress and verify we get back exactly the slice we compressed.
        byte[] decompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("Decompressed bytes must match the original slice",
                expectedSlice, decompressed);
    }
}
