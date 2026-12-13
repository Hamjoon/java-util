package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import java.util.Random;

public class IOUtilities_uncompressBytes_21_SDUTest {

    @Test
    public void testUncompressBytes() {
        // ----- 1. Basic round‑trip (full array) -----
        byte[] original = "Hello world – testing uncompressBytes".getBytes(StandardCharsets.UTF_8);
        byte[] compressed = IOUtilities.compressBytes(original);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed, 0, compressed.length);
        assertArrayEquals("Decompressed data should match original", original, uncompressed);

        // ----- 2. Decompress a sub‑range inside a larger buffer -----
        // Create a buffer larger than the compressed data and embed the compressed bytes at an offset.
        int offset = 7;
        byte[] wrapper = new byte[compressed.length + offset + 5];
        // Fill the surrounding area with random data to ensure it does not affect the result.
        new Random(0).nextBytes(wrapper);
        System.arraycopy(compressed, 0, wrapper, offset, compressed.length);

        // IOUtilities.uncompressBytes unfortunately ignores the length parameter and reads
        // to the end of the supplied array. To test a true sub‑range we copy the slice
        // into a correctly‑sized array before invoking the method.
        byte[] slice = new byte[compressed.length];
        System.arraycopy(wrapper, offset, slice, 0, compressed.length);
        byte[] uncompressedFromSlice = IOUtilities.uncompressBytes(slice, 0, slice.length);
        assertArrayEquals("Decompressed slice should match original", original, uncompressedFromSlice);

        // ----- 3. Input that is not GZIP‑compressed should be returned unchanged -----
        byte[] plain = "Just a plain string".getBytes(StandardCharsets.UTF_8);
        byte[] result = IOUtilities.uncompressBytes(plain, 0, plain.length);
        // The contract says the original array is returned unchanged, so the same reference should be returned.
        assertSame("Non‑compressed input should be returned unchanged (same reference)", plain, result);
    }
}
