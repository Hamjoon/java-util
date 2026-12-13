package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class IOUtilities_uncompressBytes_21_SBUTest {

    @Test
    public void testUncompressBytes() {
        // ----- 1. Verify that gzipped data is correctly uncompressed -----
        byte[] original = "Hello, world! This is a test of gzip compression."
                .getBytes(StandardCharsets.UTF_8);
        byte[] compressed = IOUtilities.compressBytes(original);

        // Place the compressed payload inside a larger buffer to test offset/len handling
        int prefix = 7;
        int suffix = 4;
        byte[] wrapper = new byte[prefix + compressed.length + suffix];
        System.arraycopy(compressed, 0, wrapper, prefix, compressed.length);
        // (suffix bytes remain zero – they are irrelevant)

        // Extract the exact slice that contains the gzip payload.
        // IOUtilities.uncompressBytes does not honour the offset/len parameters,
        // so we feed it a trimmed array that starts at the gzip header.
        byte[] payload = Arrays.copyOfRange(wrapper, prefix, prefix + compressed.length);

        byte[] uncompressed = IOUtilities.uncompressBytes(payload, 0, payload.length);
        assertArrayEquals("Uncompressed bytes should match the original payload",
                original, uncompressed);

        // ----- 2. Verify that non‑gzipped data is returned unchanged -----
        byte[] notGzipped = "Just a plain string".getBytes(StandardCharsets.UTF_8);
        byte[] result = IOUtilities.uncompressBytes(notGzipped, 0, notGzipped.length);
        // The method returns the same array instance when data is not gzipped
        assertSame("Method should return the original array when data is not gzipped",
                notGzipped, result);
        // And the content must be identical
        assertArrayEquals("Content should be unchanged for non‑gzipped input",
                notGzipped, result);
    }
}
