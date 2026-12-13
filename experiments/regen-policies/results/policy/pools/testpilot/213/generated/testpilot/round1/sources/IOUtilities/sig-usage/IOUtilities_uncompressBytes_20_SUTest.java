package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class IOUtilities_uncompressBytes_20_SUTest {

    @Test
    public void testUncompressBytes() {
        // Arrange: create a known byte array
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes();

        // Act: compress then uncompress
        byte[] compressed = IOUtilities.compressBytes(original);
        assertNotNull("Compressed data should not be null", compressed);
        assertTrue("Compressed data should be different from original", compressed.length != original.length || !java.util.Arrays.equals(compressed, original));

        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertNotNull("Uncompressed data should not be null", uncompressed);

        // Assert: the uncompressed data matches the original
        assertArrayEquals("Uncompressed bytes must equal the original bytes", original, uncompressed);

        // Additional check: passing null should result in a NullPointerException
        try {
            IOUtilities.uncompressBytes(null);
            fail("Calling uncompressBytes(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
