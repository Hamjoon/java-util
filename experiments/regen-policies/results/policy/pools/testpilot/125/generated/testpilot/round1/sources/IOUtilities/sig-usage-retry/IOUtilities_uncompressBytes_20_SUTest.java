package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class IOUtilities_uncompressBytes_20_SUTest {

    @Test
    public void testUncompressBytes() {
        // Arrange: create original data
        String originalString = "The quick brown fox jumps over the lazy dog 1234567890 !@#$%^&*()";
        byte[] originalBytes = originalString.getBytes();

        // Act: compress then uncompress
        byte[] compressed = IOUtilities.compressBytes(originalBytes);
        assertNotNull("Compressed data should not be null", compressed);
        // The compressed output may be larger than the input for very small or already‑compressed data.
        // We only need to ensure that something was produced.
        assertTrue("Compressed data should contain at least one byte", compressed.length > 0);

        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);

        // Assert: uncompressed data matches the original
        assertNotNull("Uncompressed data should not be null", uncompressed);
        assertArrayEquals("Uncompressed bytes must equal the original bytes", originalBytes, uncompressed);
    }
}
