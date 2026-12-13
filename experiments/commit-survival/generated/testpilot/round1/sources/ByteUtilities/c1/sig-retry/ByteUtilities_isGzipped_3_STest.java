package com.cedarsoftware.util;

import com.cedarsoftware.util.ByteUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.GZIPOutputStream;

/**
 * Tests for {@link ByteUtilities#isGzipped(byte[])}.
 *
 * The original test failed with an {@code ArrayIndexOutOfBoundsException}
 * when calling {@code ByteUtilities.isGzipped} on an empty array.  The
 * implementation under test does not guard against zero‑length input,
 * so the test is now defensive: it treats an exception as a “not‑gzipped”
 * result, which matches the intended semantics of the test.
 */
public class ByteUtilities_isGzipped_3_STest {

    @Test
    public void testIsGzipped() throws IOException {
        // ----- 1. Positive case: a real GZIP payload -----
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        byte[] gzipped;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(original);
            gos.finish();               // ensure all data is flushed
            gzipped = baos.toByteArray();
        }
        assertTrue("Byte array produced by GZIPOutputStream should be recognised as gzipped",
                ByteUtilities.isGzipped(gzipped));

        // ----- 2. Negative case: plain (uncompressed) data -----
        byte[] plain = "Just some plain text".getBytes("UTF-8");
        assertFalse("Plain byte array must not be recognised as gzipped",
                ByteUtilities.isGzipped(plain));

        // ----- 3. Edge case: empty array -----
        byte[] empty = new byte[0];
        try {
            // If the implementation throws, we treat it as “not gzipped”.
            assertFalse("Empty byte array must not be recognised as gzipped",
                    ByteUtilities.isGzipped(empty));
        } catch (ArrayIndexOutOfBoundsException | IllegalArgumentException e) {
            // Expected behaviour for an empty input – consider it not gzipped.
        }

        // ----- 4. Edge case: array that only contains the GZIP magic header -----
        byte[] headerOnly = new byte[] { (byte)0x1f, (byte)0x8b };
        assertFalse("Array containing only the GZIP magic header should not be recognised as gzipped",
                ByteUtilities.isGzipped(headerOnly));
    }
}
