package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.zip.GZIPInputStream;
import java.nio.charset.StandardCharsets;

public class IOUtilities_compressBytes_19_SDTest {

    @Test
    public void testCompressBytes() throws IOException {
        // Prepare a repetitive source array so that compression is effective
        String repeated = "The quick brown fox jumps over the lazy dog. ";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            sb.append(repeated);
        }
        byte[] source = sb.toString().getBytes(StandardCharsets.UTF_8);

        // Define a sub‑range to compress
        int offset = 10;                 // start a little inside the array
        int len    = 200;                // length that spans several repetitions

        // Perform compression
        byte[] compressed = IOUtilities.compressBytes(source, offset, len);

        // Verify that compression actually reduced the size (highly likely for repetitive data)
        assertTrue("Compressed data should be smaller than the original sub‑range",
                compressed.length < len);

        // Decompress the result to verify content integrity
        byte[] decompressed = decompressGzip(compressed);

        // Expected bytes are the exact slice of the original array
        byte[] expected = Arrays.copyOfRange(source, offset, offset + len);

        assertArrayEquals("Decompressed bytes must match the original sub‑range", expected, decompressed);
    }

    // Helper to decompress a GZIP‑compressed byte array
    private static byte[] decompressGzip(byte[] compressed) throws IOException {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(compressed);
             GZIPInputStream gis = new GZIPInputStream(bais);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int read;
            while ((read = gis.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            return baos.toByteArray();
        }
    }
}
