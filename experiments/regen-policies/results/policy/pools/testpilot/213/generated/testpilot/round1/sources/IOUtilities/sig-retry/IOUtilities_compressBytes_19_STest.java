package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class IOUtilities_compressBytes_19_STest {

    @Test
    public void testCompressBytes() {
        // Prepare a predictable, compressible byte array (0..255 repeated)
        byte[] original = new byte[1024];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) (i % 256);
        }

        // 1) Compress the whole array using offset 0, len = original.length
        byte[] compressedFull = IOUtilities.compressBytes(original, 0, original.length);
        assertNotNull("Compressed result should not be null", compressedFull);
        assertTrue("Compressed data should be smaller than original", compressedFull.length < original.length);

        // Decompress and verify equality
        byte[] decompressedFull = IOUtilities.decompressBytes(compressedFull, 0, compressedFull.length);
        assertArrayEquals("Decompressed data must match the original (full)", original, decompressedFull);

        // 2) Embed the original data inside a larger buffer and compress only the middle part
        int prefix = 15;
        int suffix = 20;
        byte[] buffer = new byte[prefix + original.length + suffix];
        // Fill prefix and suffix with distinct values to ensure they are not part of the compressed segment
        for (int i = 0; i < prefix; i++) {
            buffer[i] = (byte) 0x55;
        }
        for (int i = 0; i < suffix; i++) {
            buffer[buffer.length - suffix + i] = (byte) 0xAA;
        }
        System.arraycopy(original, 0, buffer, prefix, original.length);

        // Compress only the original segment inside the buffer
        byte[] compressedSegment = IOUtilities.compressBytes(buffer, prefix, original.length);
        assertNotNull("Compressed segment should not be null", compressedSegment);
        assertTrue("Compressed segment should be smaller than the original segment", compressedSegment.length < original.length);

        // Decompress and verify that we get exactly the original segment back
        byte[] decompressedSegment = IOUtilities.decompressBytes(compressedSegment, 0, compressedSegment.length);
        assertArrayEquals("Decompressed segment must match the original data", original, decompressedSegment);
    }
}
