package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URLConnection;
import java.util.zip.GZIPOutputStream;

/**
 * Tests for {@link IOUtilities#getInputStream(java.net.URLConnection)}.
 */
public class IOUtilities_getInputStream_1_SDTest {

    @Test
    public void testGetInputStream() throws Exception {
        // ----- Prepare test data -----
        final String original = "The quick brown fox jumps over the lazy dog";
        final byte[] originalBytes = original.getBytes("UTF-8");

        // GZIP‑compress the data for the "gzip" scenario
        ByteArrayOutputStream gzOut = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(gzOut)) {
            gzip.write(originalBytes);
        }
        final byte[] gzippedBytes = gzOut.toByteArray();

        // ----- Mock a URLConnection that reports gzip encoding -----
        URLConnection gzipConn = Mockito.mock(URLConnection.class);
        // IOUtilities checks getContentEncoding(), not the header map
        Mockito.when(gzipConn.getContentEncoding()).thenReturn("gzip");
        Mockito.when(gzipConn.getInputStream()).thenReturn(new ByteArrayInputStream(gzippedBytes));

        // ----- Invoke the method under test for gzip -----
        InputStream gzipResult = IOUtilities.getInputStream(gzipConn);
        byte[] gzipRead = readAllBytes(gzipResult);
        assertArrayEquals("Decompressed gzip data must match original", originalBytes, gzipRead);

        // ----- Mock a URLConnection with no compression -----
        URLConnection plainConn = Mockito.mock(URLConnection.class);
        Mockito.when(plainConn.getContentEncoding()).thenReturn(null);
        Mockito.when(plainConn.getInputStream()).thenReturn(new ByteArrayInputStream(originalBytes));

        // ----- Invoke the method under test for plain data -----
        InputStream plainResult = IOUtilities.getInputStream(plainConn);
        byte[] plainRead = readAllBytes(plainResult);
        assertArrayEquals("Plain data must be returned unchanged", originalBytes, plainRead);
    }

    /** Utility to read an InputStream fully into a byte array. */
    private static byte[] readAllBytes(InputStream in) throws Exception {
        try (InputStream src = in;
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int n;
            while ((n = src.read(buffer)) != -1) {
                out.write(buffer, 0, n);
            }
            return out.toByteArray();
        }
    }
}
