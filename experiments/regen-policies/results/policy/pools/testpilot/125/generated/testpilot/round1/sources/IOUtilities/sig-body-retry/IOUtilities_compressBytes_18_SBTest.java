package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.zip.Inflater;
import java.util.zip.DataFormatException;
import java.io.ByteArrayOutputStream;

/**
 * Tests for {@link IOUtilities#compressBytes(byte[])}.
 */
public class IOUtilities_compressBytes_18_SBTest {

    @Test
    public void testCompressBytes() throws Exception {
        // Arrange: create a highly compressible byte array (repeating pattern)
        byte[] original = new byte[1024];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) ('A' + (i % 26)); // "ABCDEFGHIJKLMNOPQRSTUVWXYZ..."
        }

        // Act: compress the byte array
        byte[] compressed = IOUtilities.compressBytes(original);

        // Assert: compressed data is not null and smaller than the original
        assertNotNull("Compressed result should not be null", compressed);
        assertTrue("Compressed data should be smaller than original", compressed.length < original.length);

        // Decompress using java.util.zip.Inflater.
        // IOUtilities.compressBytes uses Deflater with 'nowrap' = true (raw DEFLATE),
        // therefore we must create the Inflater with the same setting.
        Inflater inflater = new Inflater(true); // 'true' = no ZLIB header/footer
        inflater.setInput(compressed);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[256];
        try {
            while (!inflater.finished()) {
                int count = inflater.inflate(buffer);
                if (count == 0) {
                    if (inflater.needsInput()) {
                        break; // no more input – should not happen for well‑formed data
                    }
                    // If count == 0 but not finished and not needsInput, avoid infinite loop
                    continue;
                }
                baos.write(buffer, 0, count);
            }
        } catch (DataFormatException e) {
            fail("Decompression failed with DataFormatException: " + e.getMessage());
        } finally {
            inflater.end();
        }

        byte[] decompressed = baos.toByteArray();

        // Verify that the decompressed bytes match the original input
        assertArrayEquals("Decompressed bytes should equal the original input", original, decompressed);
    }
}
