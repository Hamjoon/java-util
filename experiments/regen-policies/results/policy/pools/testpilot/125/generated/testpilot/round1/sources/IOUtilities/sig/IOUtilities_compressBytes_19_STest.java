package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class IOUtilities_compressBytes_19_STest {

    @Test
    public void testCompressBytes() {
        // Prepare a source array with a recognizable pattern
        byte[] source = new byte[100];
        for (int i = 0; i < source.length; i++) {
            source[i] = (byte) (i % 256);
        }

        // Define a sub‑range to compress (offset + length)
        int offset = 10;
        int length = 50;
        byte[] expected = Arrays.copyOfRange(source, offset, offset + length);

        // Exercise the method under test
        byte[] compressed = IOUtilities.compressBytes(source, offset, length);

        // Verify that compression produced a non‑null, smaller result
        assertNotNull("Compressed array should not be null", compressed);
        assertTrue("Compressed data should be smaller than the original slice",
                compressed.length < length);

        // Decompress and verify the content matches the original slice
        byte[] decompressed = IOUtilities.decompressBytes(compressed);
        assertArrayEquals("Decompressed data must equal the original slice", expected, decompressed);
    }
}
