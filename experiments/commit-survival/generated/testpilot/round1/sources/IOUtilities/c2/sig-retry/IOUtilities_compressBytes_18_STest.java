package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.zip.Inflater;
import java.util.zip.DataFormatException;
import java.util.zip.GZIPInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;

/**
 * Tests for {@link IOUtilities#compressBytes(byte[])}.
 */
public class IOUtilities_compressBytes_18_STest {

    @Test
    public void testCompressBytes() throws IOException, DataFormatException {
        // Arrange: create a highly compressible byte array (repeating pattern)
        byte[] original = new byte[1024];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) (i % 4); // pattern 0,1,2,3,0,1,2,3,...
        }

        // Act: compress the byte array
        byte[] compressed = IOUtilities.compressBytes(original);

        // Assert: compression produced a non‑null result that is smaller than the input
        assertNotNull("Compressed array should not be null", compressed);
        assertTrue("Compressed data should be smaller than original",
                compressed.length < original.length);

        // Additionally verify that decompression restores the original data
        byte[] decompressed = decompress(compressed, original.length);
        assertArrayEquals("Decompressed data must match the original", original, decompressed);
    }

    /**
     * Helper that inflates a byte array that was compressed with {@link IOUtilities#compressBytes(byte[])}.
     *
     * @param data   the compressed data
     * @param expectedLength the expected length of the uncompressed data (used to size the buffer)
     * @return the uncompressed byte array
     * @throws DataFormatException if the compressed data format is invalid
     * @throws IOException         if an I/O error occurs
     */
    private static byte[] decompress(byte[] data, int expectedLength) throws DataFormatException, IOException {
        // IOUtilities.compressBytes uses GZIP format, so we must decompress with GZIPInputStream.
        try (ByteArrayInputStream bais = new ByteArrayInputStream(data);
             GZIPInputStream gis = new GZIPInputStream(bais);
             ByteArrayOutputStream baos = new ByteArrayOutputStream(expectedLength)) {

            byte[] buffer = new byte[256];
            int count;
            while ((count = gis.read(buffer)) != -1) {
                baos.write(buffer, 0, count);
            }
            return baos.toByteArray();
        }
    }
}
