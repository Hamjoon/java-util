package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPOutputStream;

/**
 * Tests for {@link ByteUtilities#isGzipped(byte[])}.
 */
public class ByteUtilities_isGzipped_3_SDTest {

    @Test
    public void testIsGzipped() throws IOException {
        // ----- Gzipped data -------------------------------------------------
        String text = "The quick brown fox jumps over the lazy dog";
        byte[] gzipped;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(text.getBytes("UTF-8"));
            gos.finish();                     // ensure all bytes are written
            gzipped = baos.toByteArray();
        }

        // The utility must recognise the gzipped byte array
        assertTrue("Byte array should be recognised as gzipped",
                ByteUtilities.isGzipped(gzipped));

        // ----- Plain (non‑gzipped) data --------------------------------------
        byte[] plain = text.getBytes("UTF-8");

        // The utility must NOT recognise plain data as gzipped
        assertFalse("Plain byte array must not be recognised as gzipped",
                ByteUtilities.isGzipped(plain));

        // ----- Edge case: empty array ----------------------------------------
        assertFalse("Empty array must not be recognised as gzipped",
                ByteUtilities.isGzipped(new byte[0]));
    }
}
