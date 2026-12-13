package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;

public class IOUtilities_uncompressBytes_20_SBDTest {

    @Test
    public void testUncompressBytes() throws Exception {
        // ----- Test with GZIP‑compressed data -----
        String original = "Hello, world! This is a test.";
        byte[] originalBytes = original.getBytes(StandardCharsets.UTF_8);

        // Compress the original bytes using GZIP
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(originalBytes);
        }
        byte[] compressed = baos.toByteArray();

        // Uncompress via the method under test
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);

        // Verify that the uncompressed bytes match the original content
        assertArrayEquals("Uncompressed bytes should equal the original bytes", originalBytes, uncompressed);

        // ----- Test with non‑compressed data -----
        byte[] notCompressed = "Not compressed".getBytes(StandardCharsets.UTF_8);

        // The method should return the same array instance unchanged
        byte[] result = IOUtilities.uncompressBytes(notCompressed);
        assertSame("Method should return the original array when data is not GZIP‑compressed", notCompressed, result);
        assertArrayEquals("Returned array should have the same content as the input", notCompressed, result);
    }
}
