package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

import static org.junit.Assert.*;

public class IOUtilities_compressBytes_16_STest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange: create a highly compressible payload
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        String payload = "The quick brown fox jumps over the lazy dog. ".repeat(200);
        original.write(payload.getBytes(StandardCharsets.UTF_8));

        ByteArrayOutputStream compressed = new ByteArrayOutputStream();

        // Act: compress the original bytes into the compressed stream
        IOUtilities.compressBytes(original, compressed);

        // Assert: compressed data should be non‑empty and smaller than the original
        assertTrue("Compressed output should not be empty", compressed.size() > 0);
        assertTrue("Compressed output should be smaller than original", compressed.size() < original.size());

        // Decompress the result to verify integrity
        ByteArrayInputStream bais = new ByteArrayInputStream(compressed.toByteArray());
        GZIPInputStream gis = new GZIPInputStream(bais);
        ByteArrayOutputStream decompressed = new ByteArrayOutputStream();

        byte[] buffer = new byte[1024];
        int read;
        while ((read = gis.read(buffer)) != -1) {
            decompressed.write(buffer, 0, read);
        }
        gis.close();

        // The decompressed bytes must match the original bytes exactly
        assertArrayEquals("Decompressed bytes must equal the original bytes",
                original.toByteArray(),
                decompressed.toByteArray());
    }
}
