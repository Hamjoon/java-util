package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#compressBytes(byte[], int, int)}.
 */
public class IOUtilities_compressBytes_19_SBDUTest {

    @Test
    public void testCompressBytes() {
        // Arrange: create a source byte array with known content
        byte[] source = "Hello World! This is a test string for compression".getBytes(StandardCharsets.UTF_8);
        int offset = 6;                     // start at the 'W' of "World"
        int len = 11;                       // "World! This"

        // Act: compress only the selected slice
        byte[] compressed = IOUtilities.compressBytes(source, offset, len);

        // Assert: compressed data should be non‑null and smaller than the uncompressed slice
        assertNotNull("Compressed result must not be null", compressed);
        assertTrue("Compressed data should be smaller than original slice",
                compressed.length < len);

        // Uncompress and verify the slice matches the original portion
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        byte[] expectedSlice = Arrays.copyOfRange(source, offset, offset + len);
        assertArrayEquals("Uncompressed bytes must equal the original slice", expectedSlice, uncompressed);
    }
}
