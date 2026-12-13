package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

import static org.junit.Assert.*;

public class IOUtilities_compressBytes_17_SBTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange: create a highly compressible payload
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append("ABCDEF1234567890"); // repeating pattern
        }
        byte[] payload = sb.toString().getBytes("UTF-8");
        original.write(payload);
        int originalSize = original.size();

        // Act: compress the payload
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        int compressedSize = compressed.size();

        // Assert: compressed data should be smaller than the original
        assertTrue("Compressed size should be less than original size", compressedSize < originalSize);
        assertTrue("Compressed size should be greater than zero", compressedSize > 0);

        // Decompress and verify the content matches the original payload
        ByteArrayInputStream bais = new ByteArrayInputStream(compressed.toByteArray());
        GZIPInputStream gzipIn = new GZIPInputStream(bais);
        ByteArrayOutputStream decompressed = new ByteArrayOutputStream();

        byte[] buffer = new byte[4096];
        int read;
        while ((read = gzipIn.read(buffer)) != -1) {
            decompressed.write(buffer, 0, read);
        }
        gzipIn.close();

        byte[] decompressedBytes = decompressed.toByteArray();
        assertArrayEquals("Decompressed bytes must equal the original payload", payload, decompressedBytes);
    }
}
