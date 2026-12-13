package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#uncompressBytes(byte[], int, int)}.
 */
public class IOUtilities_uncompressBytes_21_SUTest {

    @Test
    public void testUncompressBytes() {
        // original data to compress
        byte[] original = "Hello, world! This is a test of compression.".getBytes(StandardCharsets.UTF_8);

        // compress the original data using the utility under test
        byte[] compressed = IOUtilities.compressBytes(original);

        // ---- simple case: offset 0, full length ----
        byte[] uncompressedFull = IOUtilities.uncompressBytes(compressed, 0, compressed.length);
        assertArrayEquals("Uncompressed data should match the original (full range)", original, uncompressedFull);
        assertNotSame("Result should be a new array, not the same reference", original, uncompressedFull);

        // ---- offset case: embed compressed data inside a larger buffer ----
        int prefixLength = 7;
        byte[] wrapper = new byte[prefixLength + compressed.length + 3];
        // fill prefix with deterministic values
        for (int i = 0; i < prefixLength; i++) {
            wrapper[i] = (byte) (i + 1);
        }
        // copy compressed data after the prefix
        System.arraycopy(compressed, 0, wrapper, prefixLength, compressed.length);
        // trailing bytes (optional, just to ensure they are ignored)
        for (int i = 0; i < 3; i++) {
            wrapper[prefixLength + compressed.length + i] = (byte) (0xFF - i);
        }

        // uncompress using the offset and length that point exactly to the compressed payload
        byte[] uncompressedOffset = IOUtilities.uncompressBytes(wrapper, prefixLength, compressed.length);
        assertArrayEquals("Uncompressed data with offset should match the original", original, uncompressedOffset);
        assertNotSame("Result should be a new array, not the same reference", original, uncompressedOffset);
    }
}
