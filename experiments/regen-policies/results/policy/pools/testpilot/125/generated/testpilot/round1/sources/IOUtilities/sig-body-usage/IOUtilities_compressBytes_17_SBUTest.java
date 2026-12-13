package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

/**
 * Tests for {@link IOUtilities#compressBytes(FastByteArrayOutputStream, FastByteArrayOutputStream)}.
 */
public class IOUtilities_compressBytes_17_SBUTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange – create a repetitive payload that compresses well
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        byte[] payload = new byte[1024];
        for (int i = 0; i < payload.length; i++) {
            payload[i] = 'A';
        }
        original.write(payload);

        // Act – compress the payload
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        byte[] compressedBytes = compressed.toByteArray();

        // Assert – compressed data should be smaller and round‑trip correctly
        assertTrue("Compressed data should be smaller than the original",
                compressedBytes.length < payload.length);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressedBytes);
        assertArrayEquals("Uncompressed data must match the original payload", payload, uncompressed);
    }
}
