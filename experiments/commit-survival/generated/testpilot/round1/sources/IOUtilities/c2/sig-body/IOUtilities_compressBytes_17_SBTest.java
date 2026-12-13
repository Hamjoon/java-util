package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPInputStream;

/**
 * Tests for {@link IOUtilities#compressBytes(FastByteArrayOutputStream, FastByteArrayOutputStream)}.
 */
public class IOUtilities_compressBytes_17_SBTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare original data – a repetitive string that compresses well.
        String payload = "The quick brown fox jumps over the lazy dog. "
                       + "The quick brown fox jumps over the lazy dog. "
                       + "The quick brown fox jumps over the lazy dog.";
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write(payload.getBytes("UTF-8"));

        // Destination stream for the compressed data.
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();

        // Exercise the method under test.
        IOUtilities.compressBytes(original, compressed);

        // Verify that something was written and that it is smaller than the original.
        byte[] compressedBytes = compressed.toByteArray();
        assertNotNull("Compressed byte array should not be null", compressedBytes);
        assertTrue("Compressed data should be smaller than original",
                compressedBytes.length < original.size());

        // Decompress the data to ensure it round‑trips correctly.
        ByteArrayInputStream bais = new ByteArrayInputStream(compressedBytes);
        GZIPInputStream gis = new GZIPInputStream(bais);
        ByteArrayOutputStream decompressedOut = new ByteArrayOutputStream();

        byte[] buffer = new byte[1024];
        int read;
        while ((read = gis.read(buffer)) != -1) {
            decompressedOut.write(buffer, 0, read);
        }
        gis.close();

        byte[] decompressed = decompressedOut.toByteArray();

        // The decompressed bytes must match the original bytes exactly.
        assertArrayEquals("Decompressed data must equal the original data",
                original.toByteArray(), decompressed);
    }
}
