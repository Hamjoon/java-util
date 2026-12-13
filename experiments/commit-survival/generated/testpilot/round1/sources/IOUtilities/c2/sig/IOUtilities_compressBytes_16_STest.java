package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertTrue;

public class IOUtilities_compressBytes_16_STest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare original data with repetitive pattern to ensure compression actually reduces size
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        for (int i = 0; i < 1024; i++) {
            original.write("The quick brown fox jumps over the lazy dog. ".getBytes());
        }
        byte[] originalBytes = original.toByteArray();

        // Destination stream for compressed data
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();

        // Call the method under test
        IOUtilities.compressBytes(original, compressed);

        // Verify that the original stream content has not been altered
        assertArrayEquals("Original stream should remain unchanged after compression",
                originalBytes, original.toByteArray());

        // Verify that compression actually reduced the size
        assertTrue("Compressed data should be smaller than original",
                compressed.size() < originalBytes.length);

        // Decompress the data and verify it matches the original bytes
        byte[] compressedBytes = compressed.toByteArray();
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
