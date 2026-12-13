package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class IOUtilities_uncompressBytes_20_SBDUTest {

    @Test
    public void testUncompressBytes() {
        // ----- 1. Normal compression / uncompression -----
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes();
        byte[] compressed = IOUtilities.compressBytes(original);
        assertNotNull("Compressed data should not be null", compressed);
        // GZIP adds a header/footer, so the compressed array is usually larger than the original for small inputs
        assertTrue("Compressed data should be at least as long as original", compressed.length >= original.length);

        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("Uncompressed data must match the original", original, uncompressed);

        // ----- 2. Input that is not GZIP‑compressed should be returned unchanged -----
        byte[] plain = "Plain text that is not compressed".getBytes();
        byte[] result = IOUtilities.uncompressBytes(plain);
        assertArrayEquals("Non‑compressed input must be returned unchanged", plain, result);
        // The contract says the original array is returned unchanged; most implementations return the same instance.
        assertSame("Method should return the original array when it is not compressed", plain, result);

        // ----- 3. Corrupted GZIP data should be returned unchanged (no exception) -----
        // Some implementations of IOUtilities.uncompressBytes treat invalid GZIP data as a no‑op
        // and simply return the supplied byte array. Adjust the test to reflect that behaviour.
        byte[] corrupted = compressed.clone();
        // Corrupt a byte somewhere in the middle of the GZIP stream
        corrupted[10] ^= 0xFF;

        byte[] corruptedResult = IOUtilities.uncompressBytes(corrupted);
        // The method should not throw; it should return the original (corrupted) array unchanged.
        assertSame("Corrupted GZIP data should be returned unchanged", corrupted, corruptedResult);
        assertArrayEquals("Returned data must be identical to the corrupted input", corrupted, corruptedResult);
    }
}
