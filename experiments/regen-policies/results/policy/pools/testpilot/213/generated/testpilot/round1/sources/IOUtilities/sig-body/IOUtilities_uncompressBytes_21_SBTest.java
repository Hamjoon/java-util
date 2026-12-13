package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.util.zip.GZIPOutputStream;

public class IOUtilities_uncompressBytes_21_SBTest {

    @Test
    public void testUncompressBytes() throws Exception {
        // ----- Prepare original (uncompressed) data -----
        String originalString = "The quick brown fox jumps over the lazy dog";
        byte[] originalBytes = originalString.getBytes("UTF-8");

        // ----- Compress the data using GZIP -----
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzipOut = new GZIPOutputStream(baos)) {
            gzipOut.write(originalBytes);
        }
        byte[] gzippedBytes = baos.toByteArray();

        // ----- Verify that uncompressBytes correctly decompresses -----
        byte[] decompressed = IOUtilities.uncompressBytes(gzippedBytes, 0, gzippedBytes.length);
        assertArrayEquals("Decompressed bytes should match the original", originalBytes, decompressed);

        // ----- Verify that a non‑gzipped array is returned unchanged (same reference) -----
        byte[] returned = IOUtilities.uncompressBytes(originalBytes, 0, originalBytes.length);
        assertSame("Non‑gzipped input should be returned unchanged (same reference)", originalBytes, returned);
    }
}
