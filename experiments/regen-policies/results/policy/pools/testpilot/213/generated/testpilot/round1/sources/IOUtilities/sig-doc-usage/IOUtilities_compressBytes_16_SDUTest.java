package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class IOUtilities_compressBytes_16_SDUTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare a reasonably compressible payload
        String payload = "This is some test data that will be compressed. "
                + "This is some test data that will be compressed. "
                + "This is some test data that will be compressed.";
        byte[] originalBytes = payload.getBytes(StandardCharsets.UTF_8);

        // Write the payload into the original ByteArrayOutputStream
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write(originalBytes);

        // Destination stream for the compressed data
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();

        // Perform compression
        IOUtilities.compressBytes(original, compressed);

        // Verify that something was written
        byte[] compressedBytes = compressed.toByteArray();
        assertNotNull("Compressed byte array should not be null", compressedBytes);
        assertTrue("Compressed data should be smaller than original",
                compressedBytes.length < originalBytes.length);

        // Decompress using the complementary utility method and compare
        byte[] uncompressed = IOUtilities.uncompressBytes(compressedBytes);
        assertArrayEquals("Uncompressed data must match the original payload",
                originalBytes, uncompressed);
    }
}
