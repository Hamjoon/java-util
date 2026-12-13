package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Unit tests for {@link IOUtilities#compressBytes(byte[])}.
 */
public class IOUtilities_compressBytes_18_SDUTest {

    @Test
    public void testCompressBytes() {
        // Arrange: a reasonably large, highly compressible payload
        String payload = "The quick brown fox jumps over the lazy dog. ";
        // repeat to make the data sizable
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            sb.append(payload);
        }
        byte[] original = sb.toString().getBytes(StandardCharsets.UTF_8);

        // Act: compress the byte array
        byte[] compressed = IOUtilities.compressBytes(original);

        // Assert: compression produced a non‑null result
        assertNotNull("Compressed array should not be null", compressed);
        // Assert: compressed data should be smaller than the original for this repetitive input
        assertTrue("Compressed data should be smaller than original",
                compressed.length < original.length);
        // Assert: decompressing yields the original content
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("Decompressed data must match the original", original, uncompressed);
    }
}
