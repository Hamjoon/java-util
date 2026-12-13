package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.InflaterInputStream;

import static org.junit.Assert.*;

public class IOUtilities_compressBytes_18_STest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare a reasonably large, compressible byte array
        byte[] original = new byte[2048];
        for (int i = 0; i < original.length; i++) {
            // Repeating pattern to make compression effective
            original[i] = (byte) (i % 16);
        }

        // Compress the byte array
        byte[] compressed = IOUtilities.compressBytes(original);

        // Verify that compression produced a non‑null result
        assertNotNull("Compressed array should not be null", compressed);
        // Verify that compression actually reduced the size (except for pathological cases)
        assertTrue("Compressed data should be smaller than original",
                compressed.length < original.length);

        // Decompress the data back to its original form using standard Java APIs
        byte[] decompressed = decompressBytes(compressed);

        // Verify that the decompressed data matches the original byte‑by‑byte
        assertArrayEquals("Decompressed data should match the original", original, decompressed);
    }

    /**
     * Decompresses a byte array that was compressed with {@link IOUtilities#compressBytes(byte[])}.
     * The implementation mirrors the typical GZIP/Deflater format used by {@code compressBytes}.
     *
     * @param data the compressed byte array
     * @return the original uncompressed data
     * @throws IOException if an I/O error occurs during decompression
     */
    private static byte[] decompressBytes(byte[] data) throws IOException {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(data);
             InflaterInputStream iis = new InflaterInputStream(bais);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int read;
            while ((read = iis.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            return baos.toByteArray();
        }
    }
}
