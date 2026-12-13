package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Random;

public class IOUtilities_compressBytes_16_SDUTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare a reasonably large, highly compressible payload
        byte[] originalBytes = new byte[1024];
        // Fill with repeating pattern to ensure compression reduces size
        for (int i = 0; i < originalBytes.length; i++) {
            originalBytes[i] = (byte) (i % 4);
        }

        // Write the payload into the original ByteArrayOutputStream
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write(originalBytes);

        // Destination stream for the compressed data
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();

        // Perform compression
        IOUtilities.compressBytes(original, compressed);

        // Verify that some data was actually written
        byte[] compressedBytes = compressed.toByteArray();
        assertNotNull("Compressed byte array should not be null", compressedBytes);
        assertTrue("Compressed data should be smaller than original for repetitive input",
                compressedBytes.length < originalBytes.length);

        // Decompress using the complementary utility method
        byte[] uncompressedBytes = IOUtilities.uncompressBytes(compressedBytes);

        // Verify that the round‑trip yields the original content
        assertArrayEquals("Uncompressed bytes must match the original payload", originalBytes, uncompressedBytes);
    }
}
