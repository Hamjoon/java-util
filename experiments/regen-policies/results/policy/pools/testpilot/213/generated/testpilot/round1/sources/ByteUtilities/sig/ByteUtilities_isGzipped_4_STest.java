package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.util.zip.GZIPOutputStream;
import java.io.IOException;

public class ByteUtilities_isGzipped_4_STest {

    @Test
    public void testIsGzipped() throws IOException {
        // Plain (non‑gzipped) data
        byte[] plain = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        assertFalse("Plain byte array should not be reported as gzipped", ByteUtilities.isGzipped(plain));

        // Gzipped data
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(plain);
        }
        byte[] gzipped = baos.toByteArray();
        assertTrue("Gzipped byte array should be reported as gzipped", ByteUtilities.isGzipped(gzipped));

        // Edge case: empty array (not gzipped)
        byte[] empty = new byte[0];
        assertFalse("Empty byte array should not be reported as gzipped", ByteUtilities.isGzipped(empty));
    }
}
