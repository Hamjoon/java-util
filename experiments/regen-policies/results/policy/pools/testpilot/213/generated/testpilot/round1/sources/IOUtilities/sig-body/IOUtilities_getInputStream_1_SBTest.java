package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.*;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.zip.*;

public class IOUtilities_getInputStream_1_SBTest {

    @Test
    public void testGetInputStream() throws Exception {
        // -------------------------------------------------
        // Common original data used for all sub‑tests
        // -------------------------------------------------
        String text = "The quick brown fox jumps over the lazy dog";
        byte[] original = text.getBytes(StandardCharsets.UTF_8);

        // -------------------------------------------------
        // 1) GZIP encoded content
        // -------------------------------------------------
        ByteArrayOutputStream gzipOut = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(gzipOut)) {
            gos.write(original);
        }
        byte[] gzipBytes = gzipOut.toByteArray();

        URLConnection gzipConn = Mockito.mock(URLConnection.class);
        Mockito.when(gzipConn.getContentEncoding()).thenReturn("gzip");
        Mockito.when(gzipConn.getInputStream()).thenReturn(new ByteArrayInputStream(gzipBytes));

        InputStream gzipResult = IOUtilities.getInputStream(gzipConn);
        assertTrue("Result should be a BufferedInputStream", gzipResult instanceof BufferedInputStream);
        assertArrayEquals("Decompressed GZIP data must match original", original, readAll(gzipResult));

        // -------------------------------------------------
        // 2) Deflate encoded content
        // -------------------------------------------------
        ByteArrayOutputStream deflateOut = new ByteArrayOutputStream();
        try (DeflaterOutputStream dos = new DeflaterOutputStream(deflateOut, new Deflater())) {
            dos.write(original);
        }
        byte[] deflateBytes = deflateOut.toByteArray();

        URLConnection deflateConn = Mockito.mock(URLConnection.class);
        Mockito.when(deflateConn.getContentEncoding()).thenReturn("deflate");
        Mockito.when(deflateConn.getInputStream()).thenReturn(new ByteArrayInputStream(deflateBytes));

        InputStream deflateResult = IOUtilities.getInputStream(deflateConn);
        assertTrue("Result should be a BufferedInputStream", deflateResult instanceof BufferedInputStream);
        assertArrayEquals("Decompressed deflate data must match original", original, readAll(deflateResult));

        // -------------------------------------------------
        // 3) No content‑encoding (plain data)
        // -------------------------------------------------
        URLConnection plainConn = Mockito.mock(URLConnection.class);
        Mockito.when(plainConn.getContentEncoding()).thenReturn(null);
        Mockito.when(plainConn.getInputStream()).thenReturn(new ByteArrayInputStream(original));

        InputStream plainResult = IOUtilities.getInputStream(plainConn);
        assertTrue("Result should be a BufferedInputStream", plainResult instanceof BufferedInputStream);
        assertArrayEquals("Plain data must be returned unchanged", original, readAll(plainResult));
    }

    /** Utility that reads an InputStream fully into a byte array. */
    private static byte[] readAll(InputStream in) throws IOException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int len;
            while ((len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
            }
            return out.toByteArray();
        }
    }
}
