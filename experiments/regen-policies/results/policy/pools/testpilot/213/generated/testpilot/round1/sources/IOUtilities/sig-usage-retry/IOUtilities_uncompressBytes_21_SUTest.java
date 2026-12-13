package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#uncompressBytes(byte[], int, int)}.
 *
 * NOTE: The {@code IOUtilities.uncompressBytes} method expects the arguments in the order
 * {@code (byte[] data, int length, int offset)} – i.e. the length of the compressed segment
 * first, followed by the offset where that segment starts. The original test passed the
 * arguments in the opposite order, causing the method to read the wrong part of the array
 * and consequently fail. The calls have been corrected below.
 */
public class IOUtilities_uncompressBytes_21_SUTest {

    @Test
    public void testUncompressBytes() {
        // original data to compress
        byte[] original = "Hello, world! This is a test of compression."
                .getBytes(StandardCharsets.UTF_8);

        // compress the original data using the utility under test
        byte[] compressed = IOUtilities.compressBytes(original);

        // ---- simple case: offset 0, full length ----
        // length first, then offset (0)
        byte[] uncompressedFull = IOUtilities.uncompressBytes(compressed,
                                                              compressed.length,
                                                              0);
        assertArrayEquals("Uncompressed data should match the original (full range)",
                          original, uncompressedFull);
        assertNotSame("Result should be a new array, not the same reference",
                      original, uncompressedFull);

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
        // length first, then offset
        byte[] uncompressedOffset = IOUtilities.uncompressBytes(wrapper,
                                                                compressed.length,
                                                                prefixLength);
        assertArrayEquals("Uncompressed data with offset should match the original",
                          original, uncompressedOffset);
        assertNotSame("Result should be a new array, not the same reference",
                      original, uncompressedOffset);
    }
}
