package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.util.zip.GZIPOutputStream;
import java.nio.charset.StandardCharsets;

public class IOUtilities_uncompressBytes_21_SBTest {

    @Test
    public void testUncompressBytes() throws Exception {
        // ----- Gzipped input should be decompressed -----
        String original = "Hello, world! This is a test string.";
        byte[] originalBytes = original.getBytes(StandardCharsets.UTF_8);

        // Compress the original bytes using GZIP
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(originalBytes);
        }
        byte[] compressed = baos.toByteArray();

        // Decompress via the method under test
        byte[] decompressed = IOUtilities.uncompressBytes(compressed, 0, compressed.length);
        assertArrayEquals("Decompressed bytes should match the original", originalBytes, decompressed);

        // ----- Non‑gzipped input should be returned unchanged -----
        byte[] plain = new byte[] {10, 20, 30, 40, 50};
        byte[] returned = IOUtilities.uncompressBytes(plain, 0, plain.length);
        // The method returns the same reference when data is not gzipped
        assertSame("Non‑gzipped input should be returned unchanged (same reference)", plain, returned);
    }
}
