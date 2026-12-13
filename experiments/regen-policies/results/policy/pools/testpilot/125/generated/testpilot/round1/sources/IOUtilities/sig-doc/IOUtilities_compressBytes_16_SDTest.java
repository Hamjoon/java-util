package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

/**
 * Tests for {@link IOUtilities#compressBytes(ByteArrayOutputStream, ByteArrayOutputStream)}.
 */
public class IOUtilities_compressBytes_16_SDTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange: create a source stream with highly compressible data
        String repetitive = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        for (int i = 0; i < 1000; i++) {
            original.write(repetitive.getBytes("UTF-8"));
        }
        byte[] originalBytes = original.toByteArray();

        // Act: compress the data
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        byte[] compressedBytes = compressed.toByteArray();

        // Assert: compressed data should be smaller than the original
        assertThat("Compressed data should be smaller than original",
                compressedBytes.length, Matchers.lessThan(originalBytes.length));

        // Decompress to verify integrity
        ByteArrayInputStream bais = new ByteArrayInputStream(compressedBytes);
        GZIPInputStream gzipIn = new GZIPInputStream(bais);
        ByteArrayOutputStream decompressed = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int read;
        while ((read = gzipIn.read(buffer)) != -1) {
            decompressed.write(buffer, 0, read);
        }
        gzipIn.close();

        byte[] decompressedBytes = decompressed.toByteArray();

        // The decompressed bytes must be identical to the original bytes
        assertArrayEquals("Decompressed bytes must match the original", originalBytes, decompressedBytes);
    }
}
