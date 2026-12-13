package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.util.zip.GZIPOutputStream;
import java.nio.charset.StandardCharsets;

public class IOUtilities_uncompressBytes_20_SDTest {

    @Test
    public void testUncompressBytes() throws Exception {
        // ----- 1. Verify that a GZIP‑compressed byte array is correctly uncompressed -----
        String originalText = "Hello, GZIP compression!";
        byte[] originalBytes = originalText.getBytes(StandardCharsets.UTF_8);

        // Compress the original bytes using GZIP
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(originalBytes);
        }
        byte[] compressedBytes = baos.toByteArray();

        // Call the method under test
        byte[] uncompressed = IOUtilities.uncompressBytes(compressedBytes);

        // The result should be equal to the original (content)
        assertArrayEquals("Uncompressed bytes should match the original data", originalBytes, uncompressed);

        // ----- 2. Verify that a non‑compressed byte array is returned unchanged -----
        byte[] plainBytes = "Just plain text".getBytes(StandardCharsets.UTF_8);
        byte[] result = IOUtilities.uncompressBytes(plainBytes);

        // The method should return the same instance (unchanged) and the content must match
        assertSame("Non‑compressed input should be returned unchanged (same reference)", plainBytes, result);
        assertArrayEquals("Returned bytes should be identical to the original plain bytes", plainBytes, result);
    }
}
