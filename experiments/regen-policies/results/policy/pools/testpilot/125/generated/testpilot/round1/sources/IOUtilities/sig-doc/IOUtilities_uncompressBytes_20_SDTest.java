package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;

public class IOUtilities_uncompressBytes_20_SDTest {

    @Test
    public void testUncompressBytes() throws IOException {
        // ----- Test with GZIP‑compressed data -----
        String original = "Hello, GZIP!";
        byte[] originalBytes = original.getBytes(StandardCharsets.UTF_8);

        // Compress the original bytes using GZIP
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzipOut = new GZIPOutputStream(baos)) {
            gzipOut.write(originalBytes);
        }
        byte[] compressed = baos.toByteArray();

        // Uncompress via the method under test
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);

        // Verify that the uncompressed bytes match the original content
        assertArrayEquals("Uncompressed bytes should equal the original bytes", originalBytes, uncompressed);

        // ----- Test with non‑compressed data -----
        byte[] plain = "Not compressed".getBytes(StandardCharsets.UTF_8);

        // The method should return the same array instance unchanged
        byte[] result = IOUtilities.uncompressBytes(plain);

        // Verify reference equality and content equality
        assertSame("Non‑compressed input should be returned unchanged (same reference)", plain, result);
        assertArrayEquals("Returned bytes should be identical to the original plain bytes", plain, result);
    }
}
