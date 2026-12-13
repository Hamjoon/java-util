package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;

import static org.junit.Assert.*;

public class IOUtilities_compressBytes_16_SBDUTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare original data – a repetitive string to ensure compression reduces size
        String data = "The quick brown fox jumps over the lazy dog. ".repeat(100);
        byte[] originalBytes = data.getBytes("UTF-8");

        // Write data into a ByteArrayOutputStream
        ByteArrayOutputStream originalStream = new ByteArrayOutputStream();
        originalStream.write(originalBytes);

        // Destination stream for compressed data
        ByteArrayOutputStream compressedStream = new ByteArrayOutputStream();

        // Perform compression
        IOUtilities.compressBytes(originalStream, compressedStream);

        // Verify that something was written to the compressed stream
        byte[] compressedBytes = compressedStream.toByteArray();
        assertNotNull("Compressed byte array should not be null", compressedBytes);
        assertTrue("Compressed byte array should have length > 0", compressedBytes.length > 0);

        // In most cases compression should shrink the data (except for very small inputs)
        assertTrue("Compressed data should be smaller than original",
                compressedBytes.length < originalBytes.length);

        // Decompress using the complementary utility method and verify integrity
        byte[] uncompressedBytes = IOUtilities.uncompressBytes(compressedBytes);
        assertArrayEquals("Uncompressed bytes must match the original bytes",
                originalBytes, uncompressedBytes);

        // Additionally, verify that the uncompressed content matches the original string
        String roundTrip = new String(uncompressedBytes, "UTF-8");
        assertEquals("Round‑trip string must be identical to the original", data, roundTrip);
    }
}
