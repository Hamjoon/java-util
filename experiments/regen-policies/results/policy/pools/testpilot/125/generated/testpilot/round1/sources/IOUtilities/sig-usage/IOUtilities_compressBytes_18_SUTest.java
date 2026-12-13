package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.nio.charset.StandardCharsets;

public class IOUtilities_compressBytes_18_SUTest {

    @Test
    public void testCompressBytes() {
        // Arrange: create a relatively large, highly compressible byte array
        String data = "The quick brown fox jumps over the lazy dog. "
                    + "The quick brown fox jumps over the lazy dog. ";
        byte[] original = data.repeat(10).getBytes(StandardCharsets.UTF_8);

        // Act: compress the byte array
        byte[] compressed = IOUtilities.compressBytes(original);

        // Assert: compressed result is not null and smaller than the original
        assertNotNull("Compressed array should not be null", compressed);
        assertTrue("Compressed data should be smaller than original for repetitive input",
                compressed.length < original.length);

        // Assert: round‑trip compression/decompression yields the original data
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("Uncompressed data should equal the original", original, uncompressed);
    }
}
