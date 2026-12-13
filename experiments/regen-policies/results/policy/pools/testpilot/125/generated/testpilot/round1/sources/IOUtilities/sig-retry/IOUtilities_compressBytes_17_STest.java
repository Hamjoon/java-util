package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Arrays;

import static org.junit.Assert.*;

public class IOUtilities_compressBytes_17_STest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange: create a highly compressible byte array (repeating pattern)
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        for (int i = 0; i < 10_000; i++) {
            original.write('A'); // ASCII 65, repeated many times
        }

        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();

        // Act: compress the original data
        IOUtilities.compressBytes(original, compressed);

        // Assert: compressed data should be smaller than the original
        assertTrue("Compressed data should be smaller than original",
                compressed.size() < original.size());

        // Round‑trip: decompress and verify we get the original bytes back
        FastByteArrayOutputStream decompressed = new FastByteArrayOutputStream();
        // IOUtilities.decompressBytes expects an InputStream and an OutputStream
        ByteArrayInputStream compressedIn = new ByteArrayInputStream(compressed.toByteArray());
        IOUtilities.decompressBytes(compressedIn, decompressed);

        byte[] originalBytes = original.toByteArray();
        byte[] decompressedBytes = decompressed.toByteArray();

        assertEquals("Decompressed size should match original size",
                originalBytes.length, decompressedBytes.length);
        assertTrue("Decompressed content should be identical to original",
                Arrays.equals(originalBytes, decompressedBytes));
    }
}
