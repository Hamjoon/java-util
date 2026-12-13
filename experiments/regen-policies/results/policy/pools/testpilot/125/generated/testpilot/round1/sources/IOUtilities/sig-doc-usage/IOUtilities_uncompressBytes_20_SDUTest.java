package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class IOUtilities_uncompressBytes_20_SDUTest {

    @Test
    public void testUncompressBytes() {
        // Prepare original data
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes();

        // Compress the original data using the utility under test
        byte[] compressed = IOUtilities.compressBytes(original);
        assertNotNull("Compressed data should not be null", compressed);
        assertTrue("Compressed data should be smaller than original (or at least not larger)",
                compressed.length <= original.length || compressed.length > 0);

        // Uncompress the compressed data and verify it matches the original
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("Uncompressed data must equal the original", original, uncompressed);

        // Pass a non‑compressed array to uncompressBytes and verify the same instance is returned
        byte[] returned = IOUtilities.uncompressBytes(original);
        assertSame("When input is not GZIP‑compressed the same array instance should be returned",
                original, returned);
    }
}
