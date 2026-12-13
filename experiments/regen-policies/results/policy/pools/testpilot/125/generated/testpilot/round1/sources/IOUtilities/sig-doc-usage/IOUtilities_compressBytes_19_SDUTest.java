package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class IOUtilities_compressBytes_19_SDUTest {

    @Test
    public void testCompressBytes() {
        // Arrange: create a source byte array and define a sub‑range to compress.
        byte[] source = "Hello World! This is a test".getBytes();
        int offset = 6;               // start of the word "World"
        int len = 5;                  // length of the word "World"

        // Expected uncompressed segment.
        byte[] expected = new byte[len];
        System.arraycopy(source, offset, expected, 0, len);

        // Act: compress the defined segment.
        byte[] compressed = IOUtilities.compressBytes(source, offset, len);

        // Assert: compression should produce a non‑null result.
        assertNotNull("Compressed byte array must not be null", compressed);
        // The compressed data is typically smaller, but GZIP can be slightly larger for tiny inputs.
        // We only assert that we got some data back.
        assertTrue("Compressed byte array should contain data", compressed.length > 0);

        // Decompress and verify it matches the original segment.
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("Decompressed bytes must equal the original segment", expected, uncompressed);
    }
}
