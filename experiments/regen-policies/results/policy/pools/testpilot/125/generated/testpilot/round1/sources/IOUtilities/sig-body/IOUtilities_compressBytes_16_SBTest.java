package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

/**
 * Tests for {@link IOUtilities#compressBytes(ByteArrayOutputStream, ByteArrayOutputStream)}.
 */
public class IOUtilities_compressBytes_16_SBTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange: create an original stream with repetitive data (compressible)
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        for (int i = 0; i < 1024; i++) {
            original.write("The quick brown fox jumps over the lazy dog. ".getBytes("UTF-8"));
        }
        byte[] originalBytes = original.toByteArray();

        // Act: compress the original bytes into a new stream
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        byte[] compressedBytes = compressed.toByteArray();

        // Assert 1: compressed data should be smaller than the original for this repetitive input
        assertTrue("Compressed data should be smaller than original", compressedBytes.length < originalBytes.length);

        // Assert 2: decompress and verify the content matches the original
        ByteArrayInputStream bais = new ByteArrayInputStream(compressedBytes);
        GZIPInputStream gzipIn = new GZIPInputStream(bais);
        ByteArrayOutputStream decompressed = new ByteArrayOutputStream();

        byte[] buffer = new byte[4096];
        int read;
        while ((read = gzipIn.read(buffer)) != -1) {
            decompressed.write(buffer, 0, read);
        }
        gzipIn.close();

        byte[] decompressedBytes = decompressed.toByteArray();
        assertArrayEquals("Decompressed bytes must equal the original bytes", originalBytes, decompressedBytes);
    }
}
