package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.Deflater;

/**
 * Tests for {@link IOUtilities#uncompressBytes(byte[])}.
 */
public class IOUtilities_uncompressBytes_20_SBTest {

    @Test
    public void testUncompressBytes() throws Exception {
        // Arrange: create a known byte array and compress it using the same algorithm
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

        // Use a Deflater that produces *raw* deflate data (no ZLIB header) because
        // IOUtilities.uncompressBytes expects raw deflate streams.
        Deflater deflater = new Deflater(Deflater.DEFAULT_COMPRESSION, true);
        deflater.setInput(original);
        deflater.finish();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[256];
        while (!deflater.finished()) {
            int count = deflater.deflate(buffer);
            baos.write(buffer, 0, count);
        }
        deflater.end(); // clean up native resources
        byte[] compressed = baos.toByteArray();

        // Act: uncompress the data using the method under test
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);

        // Assert: the uncompressed data must match the original
        assertArrayEquals("Uncompressed bytes should equal the original input", original, uncompressed);

        // Additional sanity check: uncompressing an empty array should yield an empty array
        byte[] emptyCompressed = new byte[0];
        byte[] emptyResult = IOUtilities.uncompressBytes(emptyCompressed);
        assertArrayEquals("Uncompressing an empty array should return an empty array", new byte[0], emptyResult);
    }
}
