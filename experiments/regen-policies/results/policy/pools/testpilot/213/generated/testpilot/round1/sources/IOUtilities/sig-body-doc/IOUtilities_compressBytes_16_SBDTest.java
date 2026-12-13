package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

/**
 * Tests for {@link IOUtilities#compressBytes(ByteArrayOutputStream, ByteArrayOutputStream)}.
 */
public class IOUtilities_compressBytes_16_SBDTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange: create original data
        String originalText = "The quick brown fox jumps over the lazy dog. "
                + "The quick brown fox jumps over the lazy dog. "
                + "The quick brown fox jumps over the lazy dog.";
        byte[] originalBytes = originalText.getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write(originalBytes);

        // Act: compress the data
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);

        // Assert: compressed data should be smaller than original
        assertThat("Compressed data should be smaller than original",
                compressed.size(), Matchers.lessThan(original.size()));

        // Decompress and verify content matches original
        try (GZIPInputStream gzipIn = new GZIPInputStream(
                new ByteArrayInputStream(compressed.toByteArray()));
             ByteArrayOutputStream decompressed = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int read;
            while ((read = gzipIn.read(buffer)) != -1) {
                decompressed.write(buffer, 0, read);
            }

            byte[] decompressedBytes = decompressed.toByteArray();
            assertArrayEquals("Decompressed bytes must equal original bytes",
                    originalBytes, decompressedBytes);
        }
    }
}
