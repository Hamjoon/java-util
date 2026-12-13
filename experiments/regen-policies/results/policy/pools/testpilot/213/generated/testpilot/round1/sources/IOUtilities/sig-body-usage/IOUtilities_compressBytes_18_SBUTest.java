package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.nio.charset.StandardCharsets;

public class IOUtilities_compressBytes_18_SBUTest {

    @Test
    public void testCompressBytes() {
        // ----- 1. Normal, compressible data -----
        String repeated = "The quick brown fox jumps over the lazy dog. ";
        // repeat to make it highly compressible
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            sb.append(repeated);
        }
        byte[] original = sb.toString().getBytes(StandardCharsets.UTF_8);

        // compress
        byte[] compressed = IOUtilities.compressBytes(original);
        assertNotNull("Compressed result should not be null", compressed);
        // compressed data should be smaller than the original for this repetitive input
        assertTrue("Compressed data should be smaller than original",
                compressed.length < original.length);

        // uncompress and verify round‑trip integrity
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("Uncompressed data must match the original", original, uncompressed);

        // ----- 2. Empty array -----
        byte[] empty = new byte[0];
        byte[] compressedEmpty = IOUtilities.compressBytes(empty);
        assertNotNull("Compressed empty array should not be null", compressedEmpty);
        // Uncompressing an empty (or trivially compressed) array should give back an empty array
        byte[] uncompressedEmpty = IOUtilities.uncompressBytes(compressedEmpty);
        assertArrayEquals("Uncompressed empty array must be empty", empty, uncompressedEmpty);
    }
}
