package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.util.zip.GZIPOutputStream;
import java.nio.charset.StandardCharsets;

public class ByteUtilities_isGzipped_3_STest {

    @Test
    public void testIsGzipped() throws Exception {
        // ----- Gzipped data should be detected as gzipped -----
        byte[] gzipped = compress("gzip test payload");
        assertTrue("Byte array produced by GZIPOutputStream should be reported as gzipped",
                ByteUtilities.isGzipped(gzipped));

        // ----- Plain (non‑gzipped) data must not be reported as gzipped -----
        byte[] plain = "plain test payload".getBytes(StandardCharsets.UTF_8);
        assertFalse("Plain byte array must not be reported as gzipped",
                ByteUtilities.isGzipped(plain));

        // ----- Empty array must not be reported as gzipped -----
        byte[] empty = new byte[0];
        assertFalse("Empty byte array must not be reported as gzipped",
                ByteUtilities.isGzipped(empty));
    }

    /**
     * Helper that returns a GZIP‑compressed representation of the supplied string.
     */
    private static byte[] compress(String data) throws Exception {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(baos)) {
            gzip.write(data.getBytes(StandardCharsets.UTF_8));
        }
        return baos.toByteArray();
    }
}
