package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class IOUtilities_compressBytes_17_SUTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange – create an original FastByteArrayOutputStream with known data
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        byte[] payload = "This is some test data that should be compressible".getBytes(StandardCharsets.UTF_8);
        original.write(payload);

        // Act – compress the original stream into a second FastByteArrayOutputStream
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        byte[] compressedBytes = compressed.toByteArray();

        // Assert – the compressed byte array is not null/empty and smaller than the original
        assertNotNull("Compressed byte array should not be null", compressedBytes);
        assertTrue("Compressed byte array should contain data", compressedBytes.length > 0);
        assertTrue("Compressed data should be smaller than original", compressedBytes.length < payload.length);

        // Uncompress the data and verify it matches the original payload
        byte[] uncompressed = IOUtilities.uncompressBytes(compressedBytes);
        assertArrayEquals("Uncompressed data must equal the original payload", payload, uncompressed);
    }
}
