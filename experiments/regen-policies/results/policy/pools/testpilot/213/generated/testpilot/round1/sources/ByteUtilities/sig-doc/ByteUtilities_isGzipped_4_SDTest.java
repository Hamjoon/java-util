package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.util.zip.GZIPOutputStream;
import java.nio.charset.StandardCharsets;
import java.io.IOException;

public class ByteUtilities_isGzipped_4_SDTest {

    @Test
    public void testIsGzipped() throws IOException {
        // ----- Gzipped data -------------------------------------------------
        byte[] original = "Test data for gzip".getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(original);
        }
        byte[] gzipped = baos.toByteArray();

        // The utility should report true for gzipped content
        assertTrue("Byte array should be recognised as gzipped", ByteUtilities.isGzipped(gzipped));

        // ----- Plain (non‑gzipped) data ------------------------------------
        byte[] plain = "Just some plain text".getBytes(StandardCharsets.UTF_8);

        // The utility should report false for ordinary content
        assertFalse("Byte array should NOT be recognised as gzipped", ByteUtilities.isGzipped(plain));
    }
}
