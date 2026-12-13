package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.zip.Deflater;

/**
 * Tests for {@link IOUtilities#uncompressBytes(byte[])}.
 */
public class IOUtilities_uncompressBytes_20_STest {

    @Test
    public void testUncompressBytes() throws Exception {
        // Arrange: original data to be compressed
        String original = "Hello world! This is a test string for compression.";
        byte[] originalBytes = original.getBytes("UTF-8");

        // Act: compress the data using the same algorithm that IOUtilities expects
        Deflater deflater = new Deflater();               // default (ZLIB) format
        deflater.setInput(originalBytes);
        deflater.finish();

        byte[] temp = new byte[1024];
        int compressedLength = deflater.deflate(temp);
        byte[] compressed = new byte[compressedLength];
        System.arraycopy(temp, 0, compressed, 0, compressedLength);

        // Now uncompress using the method under test
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);

        // Assert: the uncompressed bytes must be identical to the original bytes
        assertArrayEquals("The uncompressed data should be identical to the original",
                originalBytes, uncompressed);
    }
}
