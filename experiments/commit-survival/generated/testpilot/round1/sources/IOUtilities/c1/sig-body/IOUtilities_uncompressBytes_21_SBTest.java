package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.util.zip.GZIPOutputStream;
import java.util.Arrays;

public class IOUtilities_uncompressBytes_21_SBTest {

    @Test
    public void testUncompressBytes() throws Exception {
        // ----- 1. Prepare a gzipped payload -----
        String original = "The quick brown fox jumps over the lazy dog";
        byte[] originalBytes = original.getBytes("UTF-8");

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(baos)) {
            gzip.write(originalBytes);
        }
        byte[] gzipped = baos.toByteArray();

        // ----- 2. Verify that uncompressBytes correctly inflates the gzipped data -----
        byte[] uncompressed = IOUtilities.uncompressBytes(gzipped, 0, gzipped.length);
        assertArrayEquals("Decompressed bytes should match the original payload",
                originalBytes, uncompressed);

        // ----- 3. Verify that a non‑gzipped array is returned unchanged (same reference) -----
        byte[] plain = "plain text".getBytes("UTF-8");
        byte[] result = IOUtilities.uncompressBytes(plain, 0, plain.length);
        assertSame("Non‑gzipped input should be returned unchanged (same reference)",
                plain, result);
        assertArrayEquals("Returned bytes should equal the original plain bytes",
                plain, result);
    }
}
