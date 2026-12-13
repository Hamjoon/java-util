package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;

public class IOUtilities_uncompressBytes_21_SBTest {

    @Test
    public void testUncompressBytes() throws Exception {
        // ----- Gzipped input should be decompressed -----
        String originalText = "The quick brown fox jumps over the lazy dog";
        byte[] originalBytes = originalText.getBytes(StandardCharsets.UTF_8);

        // compress the original bytes
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(baos)) {
            gzip.write(originalBytes);
        }
        byte[] gzipped = baos.toByteArray();

        // invoke the method under test
        byte[] uncompressed = IOUtilities.uncompressBytes(gzipped, 0, gzipped.length);

        // verify that the decompressed bytes match the original
        assertArrayEquals("Decompressed bytes should equal the original payload",
                originalBytes, uncompressed);

        // ----- Non‑gzipped input should be returned unchanged -----
        byte[] plain = "plain text".getBytes(StandardCharsets.UTF_8);
        byte[] result = IOUtilities.uncompressBytes(plain, 0, plain.length);

        // the method returns the same array instance when no compression is detected
        assertSame("Non‑gzipped input should be returned unchanged (same reference)",
                plain, result);
    }
}
