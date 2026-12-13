package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class IOUtilities_uncompressBytes_20_SDUTest {

    @Test
    public void testUncompressBytes() throws Exception {
        // ----- Scenario 1: proper GZIP‑compressed data -----
        byte[] original = "Test data for compression".getBytes(StandardCharsets.UTF_8);
        // Use the class under test to produce a valid compressed payload
        byte[] compressed = IOUtilities.compressBytes(original);
        // Uncompress and verify the content matches the original
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("Uncompressed data should equal the original", original, uncompressed);

        // ----- Scenario 2: input that is NOT compressed -----
        byte[] plain = "Plain data".getBytes(StandardCharsets.UTF_8);
        byte[] result = IOUtilities.uncompressBytes(plain);
        // The contract states the original array is returned unchanged
        assertSame("Non‑compressed input should be returned unchanged (same reference)", plain, result);

        // ----- Scenario 3: corrupted GZIP data should be treated as non‑compressed -----
        byte[] corrupted = compressed.clone();
        // Corrupt the GZIP header so decompression is no longer recognised
        corrupted[0] = (byte) 0xFF;
        byte[] corruptedResult = IOUtilities.uncompressBytes(corrupted);
        // The method should fall back to returning the original (corrupted) array unchanged
        assertSame("Corrupted compressed input should be returned unchanged (same reference)", corrupted, corruptedResult);
    }
}
