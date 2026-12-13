package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

/**
 * Tests for {@link IOUtilities#compressBytes(byte[])}.
 * The test verifies that compression produces a non‑null, non‑identical byte array
 * and that the compressed data can be round‑tripped back to the original content
 * using {@link IOUtilities#uncompressBytes(byte[])}. It also checks the behaviour
 * with an empty input array.
 */
public class IOUtilities_compressBytes_18_SBUTest {

    @Test
    public void testCompressBytes() {
        // ----- Normal data -----
        byte[] original = "The quick brown fox jumps over the lazy dog. The quick brown fox jumps over the lazy dog."
                .repeat(10).getBytes(); // repetitive data to ensure compression

        // compress
        byte[] compressed = IOUtilities.compressBytes(original);
        assertNotNull("Compressed result should not be null", compressed);
        // compressed data should be smaller than the original for repetitive content
        assertTrue("Compressed data should be smaller than original", compressed.length < original.length);
        // compressed data should not be identical to original (i.e., actually transformed)
        assertFalse("Compressed data should differ from original", Arrays.equals(original, compressed));

        // round‑trip: uncompress and compare
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertNotNull("Uncompressed result should not be null", uncompressed);
        assertArrayEquals("Uncompressed data must match the original", original, uncompressed);

        // ----- Empty array -----
        byte[] empty = new byte[0];
        byte[] compressedEmpty = IOUtilities.compressBytes(empty);
        assertNotNull("Compressed empty array should not be null", compressedEmpty);
        // Uncompressing an empty compressed array should yield an empty array
        byte[] uncompressedEmpty = IOUtilities.uncompressBytes(compressedEmpty);
        assertArrayEquals("Uncompressed empty array must be empty", empty, uncompressedEmpty);
    }
}
