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
        // Arrange: create a large, highly compressible source byte array
        StringBuilder sb = new StringBuilder();
        // repeat a short pattern many times to guarantee compression
        for (int i = 0; i < 2000; i++) {
            sb.append("ABCDABCDABCDABCDABCD");
        }
        byte[] source = sb.toString().getBytes(StandardCharsets.UTF_8);

        // Choose a slice that covers most of the data (still highly compressible)
        int offset = 10;                     // start a little after the beginning
        int len = source.length - 20;        // exclude a few bytes at each end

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
