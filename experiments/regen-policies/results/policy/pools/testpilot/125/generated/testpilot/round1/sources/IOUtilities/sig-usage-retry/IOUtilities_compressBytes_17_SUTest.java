package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Random;

/**
 * Tests for {@link IOUtilities#compressBytes(FastByteArrayOutputStream, FastByteArrayOutputStream)}.
 */
public class IOUtilities_compressBytes_17_SUTest {

    @Test
    public void testCompressBytes() throws Exception {
        // Arrange: create a source stream with highly compressible data
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        byte[] sourceData = new byte[1024];
        // Fill with a repeating pattern (e.g., all zeros) which compresses well
        for (int i = 0; i < sourceData.length; i++) {
            sourceData[i] = 0;
        }
        original.write(sourceData);

        // Act: compress the data into a second FastByteArrayOutputStream
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        byte[] compressedBytes = compressed.toByteArray();

        // Assert: the compressed payload should be smaller than the original (non‑trivial data)
        assertTrue("Compressed data should be smaller than original", compressedBytes.length < sourceData.length);

        // Assert: decompressing the result must yield the original byte sequence
        byte[] uncompressed = IOUtilities.uncompressBytes(compressedBytes);
        assertArrayEquals("Decompressed data must equal the original", sourceData, uncompressed);
    }
}
