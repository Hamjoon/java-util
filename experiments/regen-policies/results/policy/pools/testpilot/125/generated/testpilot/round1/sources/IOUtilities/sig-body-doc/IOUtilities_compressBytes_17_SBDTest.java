package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

import static org.junit.Assert.*;

public class IOUtilities_compressBytes_17_SBDTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare original data – a highly compressible string
        String repeated = "The quick brown fox jumps over the lazy dog. ".repeat(100);
        byte[] originalBytes = repeated.getBytes(StandardCharsets.UTF_8);

        // Write data into a FastByteArrayOutputStream
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write(originalBytes);

        // Destination stream for the compressed data
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();

        // Invoke the method under test
        IOUtilities.compressBytes(original, compressed);

        // Basic sanity checks
        assertTrue("Compressed stream should not be empty", compressed.size() > 0);
        assertTrue("Compressed data should be smaller than original for compressible input",
                compressed.size() < original.size());

        // Decompress the data to verify integrity
        byte[] compressedBytes = compressed.toByteArray();
        try (ByteArrayInputStream bais = new ByteArrayInputStream(compressedBytes);
             GZIPInputStream gis = new GZIPInputStream(bais);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int read;
            while ((read = gis.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }

            byte[] decompressed = baos.toByteArray();
            assertArrayEquals("Decompressed data must match the original", originalBytes, decompressed);
        }
    }
}
