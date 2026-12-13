package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

public class IOUtilities_uncompressBytes_21_SUTest {

    @Test
    public void testUncompressBytes() {
        // Original data to compress
        byte[] original = "Test data for compression".getBytes(StandardCharsets.UTF_8);

        // Compress the original data
        byte[] compressed = IOUtilities.compressBytes(original);
        assertNotNull("Compressed data should not be null", compressed);

        // For very small inputs the compressed representation can be larger than the original.
        // Therefore we only assert that the operation succeeded, not the size relationship.
        // (If you still want a size check you could use a larger payload.)

        // Uncompress using the exact offset/length of the compressed array
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed, 0, compressed.length);
        assertArrayEquals("Uncompressed data should match the original", original, uncompressed);

        // Create a wrapper array that contains some leading and trailing garbage bytes
        byte[] wrapper = new byte[compressed.length + 10];
        System.arraycopy(compressed, 0, wrapper, 5, compressed.length); // place compressed data at offset 5

        // Uncompress using the offset and length that point to the real compressed payload
        byte[] uncompressedFromWrapper = IOUtilities.uncompressBytes(wrapper, 5, compressed.length);
        assertArrayEquals("Uncompressed data from wrapper should also match the original", original, uncompressedFromWrapper);
    }
}
