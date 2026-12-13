package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

/**
 * Tests for {@link IOUtilities#compressBytes(FastByteArrayOutputStream, FastByteArrayOutputStream)}.
 */
public class IOUtilities_compressBytes_17_STest {

    @Test
    public void testCompressBytes() throws IOException {
        // Arrange: create a highly compressible byte array
        byte[] originalData = new byte[1024];
        for (int i = 0; i < originalData.length; i++) {
            originalData[i] = (byte) (i % 4); // pattern 0,1,2,3 repeated
        }

        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write(originalData);
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();

        // Act: compress the data
        IOUtilities.compressBytes(original, compressed);

        // Assert: compressed data should be smaller than original data
        assertTrue("Compressed data should be smaller than original",
                compressed.size() < original.size());

        // Decompress to verify integrity
        byte[] compressedBytes = compressed.toByteArray();
        ByteArrayInputStream bais = new ByteArrayInputStream(compressedBytes);
        GZIPInputStream gzipIn = new GZIPInputStream(bais);
        byte[] decompressed = new byte[originalData.length];
        int offset = 0;
        int read;
        while ((read = gzipIn.read(decompressed, offset, decompressed.length - offset)) != -1) {
            offset += read;
        }
        gzipIn.close();

        // Verify that the decompressed bytes match the original bytes
        assertArrayEquals("Decompressed data must match the original", originalData, decompressed);
    }
}
