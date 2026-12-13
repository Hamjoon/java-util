package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IOUtilities_compressBytes_18_SDUTest {

    @Test
    public void testCompressBytes() {
        // Arrange: create a sample payload
        String payload = "The quick brown fox jumps over the lazy dog. The quick brown fox jumps over the lazy dog.";
        byte[] original = payload.getBytes();

        // Act: compress the payload
        byte[] compressed = IOUtilities.compressBytes(original);

        // Assert: compressed data is not null and smaller than the original (typical for repetitive text)
        assertNotNull("Compressed array should not be null", compressed);
        assertTrue("Compressed data should be smaller than original for repetitive input",
                compressed.length < original.length);

        // Act: uncompress the data back to its original form
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);

        // Assert: the uncompressed data matches the original byte‑by‑byte
        assertArrayEquals("Uncompressed bytes should equal the original bytes", original, uncompressed);
    }
}
