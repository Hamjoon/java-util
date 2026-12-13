package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#uncompressBytes(byte[], int, int)}.
 */
public class IOUtilities_uncompressBytes_21_STest {

    @Test
    public void testUncompressBytes() {
        // Original data to be compressed and later uncompressed
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Compress using the companion utility method
        byte[] compressed = IOUtilities.compressBytes(original);
        assertNotNull("Compressed data should not be null", compressed);
        // For very small inputs compression may actually increase size, so only verify that we got some data back
        assertTrue("Compressed data should contain at least one byte", compressed.length > 0);

        // Embed the compressed payload inside a larger buffer to test offset/len handling
        int prefix = 4;
        int suffix = 4;
        byte[] wrapper = new byte[compressed.length + prefix + suffix];

        // Fill prefix with a known pattern
        for (int i = 0; i < prefix; i++) {
            wrapper[i] = (byte) 0x55;
        }

        // Copy the compressed payload
        System.arraycopy(compressed, 0, wrapper, prefix, compressed.length);

        // Fill suffix with a different pattern
        for (int i = wrapper.length - suffix; i < wrapper.length; i++) {
            wrapper[i] = (byte) 0xAA;
        }

        // Now uncompress using the offset and length that point exactly to the payload
        byte[] uncompressed = IOUtilities.uncompressBytes(wrapper, prefix, compressed.length);

        // Verify that the uncompressed data matches the original input
        assertArrayEquals("Uncompressed bytes should equal the original data", original, uncompressed);
    }
}
