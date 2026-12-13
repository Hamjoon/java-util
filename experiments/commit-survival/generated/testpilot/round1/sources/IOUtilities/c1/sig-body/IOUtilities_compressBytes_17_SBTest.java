package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.zip.GZIPInputStream;

/**
 * Tests for {@link IOUtilities#compressBytes(FastByteArrayOutputStream, FastByteArrayOutputStream)}.
 */
public class IOUtilities_compressBytes_17_SBTest {

    @Test
    public void testCompressBytes() throws Exception {
        // Prepare a reasonably large, highly compressible payload
        String payload = "The quick brown fox jumps over the lazy dog. ".repeat(100);
        byte[] originalBytes = payload.getBytes("UTF-8");

        // Original stream containing the data
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write(originalBytes);

        // Destination stream for the compressed data
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();

        // Exercise the method under test
        IOUtilities.compressBytes(original, compressed);

        // Verify that compression actually reduced the size
        assertTrue("Compressed data should be smaller than original",
                compressed.size() < original.size());

        // Decompress the data to verify integrity
        ByteArrayInputStream bais = new ByteArrayInputStream(compressed.toByteArray());
        GZIPInputStream gzipIn = new GZIPInputStream(bais);
        ByteArrayOutputStream decompressedOut = new ByteArrayOutputStream();

        byte[] buffer = new byte[1024];
        int read;
        while ((read = gzipIn.read(buffer)) != -1) {
            decompressedOut.write(buffer, 0, read);
        }
        gzipIn.close();

        byte[] decompressedBytes = decompressedOut.toByteArray();

        // The decompressed bytes must match the original payload exactly
        assertArrayEquals("Decompressed bytes must equal the original bytes",
                originalBytes, decompressedBytes);
    }
}
