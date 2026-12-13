package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.util.zip.Inflater;
import java.util.zip.DataFormatException;

public class IOUtilities_compressBytes_18_STest {

    @Test
    public void testCompressBytes() throws Exception {
        // Arrange: create a reasonably compressible byte array
        byte[] original = new byte[1024];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) (i % 16); // repeating pattern makes compression effective
        }

        // Act: compress the byte array
        byte[] compressed = IOUtilities.compressBytes(original);

        // Assert: compressed data is not null and smaller than the original
        assertNotNull("Compressed result should not be null", compressed);
        assertTrue("Compressed data should be smaller than original", compressed.length < original.length);

        // Decompress the data to verify it round‑trips correctly
        Inflater inflater = new Inflater();
        inflater.setInput(compressed);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[256];
        try {
            while (!inflater.finished()) {
                int count = inflater.inflate(buffer);
                if (count == 0 && inflater.needsInput()) {
                    break; // safety break – should not happen for well‑formed data
                }
                baos.write(buffer, 0, count);
            }
        } catch (DataFormatException e) {
            fail("Decompression failed with DataFormatException: " + e.getMessage());
        }

        byte[] decompressed = baos.toByteArray();

        // Verify that the decompressed bytes match the original input
        assertArrayEquals("Decompressed bytes should equal the original", original, decompressed);
    }
}
