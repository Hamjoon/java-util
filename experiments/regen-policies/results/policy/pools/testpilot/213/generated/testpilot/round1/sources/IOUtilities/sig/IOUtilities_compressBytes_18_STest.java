package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class IOUtilities_compressBytes_18_STest {

    @Test
    public void testCompressBytes() {
        // Prepare a reasonably large, compressible byte array
        byte[] original = new byte[2048];
        for (int i = 0; i < original.length; i++) {
            // Repeating pattern to make compression effective
            original[i] = (byte) (i % 16);
        }

        // Compress the byte array
        byte[] compressed = IOUtilities.compressBytes(original);

        // Verify that compression produced a non‑null result
        assertNotNull("Compressed array should not be null", compressed);
        // Verify that compression actually reduced the size (except for pathological cases)
        assertTrue("Compressed data should be smaller than original",
                compressed.length < original.length);

        // Decompress the data back to its original form
        byte[] decompressed = IOUtilities.decompressBytes(compressed);

        // Verify that the decompressed data matches the original byte‑by‑byte
        assertArrayEquals("Decompressed data should match the original", original, decompressed);
    }
}
