package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;

public class ByteUtilities_isGzipped_3_STest {

    @Test
    public void testIsGzipped() throws IOException {
        // ----- Positive case: a real GZIP byte array -----
        String original = "The quick brown fox jumps over the lazy dog";
        byte[] gzipped = compressToGzip(original.getBytes(StandardCharsets.UTF_8));
        assertTrue("Byte array should be detected as gzipped", ByteUtilities.isGzipped(gzipped));

        // ----- Negative case: plain (non‑gzipped) data -----
        byte[] plain = original.getBytes(StandardCharsets.UTF_8);
        assertFalse("Plain byte array should NOT be detected as gzipped", ByteUtilities.isGzipped(plain));
    }

    /**
     * Helper that compresses the supplied byte array using GZIP and returns the resulting byte array.
     */
    private static byte[] compressToGzip(byte[] data) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(bos)) {
            gos.write(data);
        }
        return bos.toByteArray();
    }
}
