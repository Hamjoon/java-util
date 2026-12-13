package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;

public class IOUtilities_uncompressBytes_20_SBDTest {

    @Test
    public void testUncompressBytes() throws IOException {
        // ----- Scenario 1: GZIP‑compressed input -----
        String original = "Hello, world! This is a test of GZIP compression.";
        byte[] originalBytes = original.getBytes(StandardCharsets.UTF_8);

        // Compress the original bytes using GZIP
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzipOut = new GZIPOutputStream(baos)) {
            gzipOut.write(originalBytes);
        }
        byte[] compressedBytes = baos.toByteArray();

        // Uncompress via the method under test
        byte[] uncompressed = IOUtilities.uncompressBytes(compressedBytes);

        // Verify that the uncompressed data matches the original content
        assertArrayEquals("Uncompressed bytes should equal the original bytes", originalBytes, uncompressed);

        // ----- Scenario 2: Non‑compressed input -----
        byte[] plainBytes = "Just a plain string".getBytes(StandardCharsets.UTF_8);
        byte[] result = IOUtilities.uncompressBytes(plainBytes);

        // The method should return the same array instance when the data is not GZIP‑compressed
        assertSame("When input is not GZIP‑compressed, the original array should be returned unchanged", plainBytes, result);
    }
}
