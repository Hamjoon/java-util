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
        // original data
        final byte[] original = "Hello World – testing IOUtilities".getBytes(StandardCharsets.UTF_8);

        // ---------- GZIP ----------
        ByteArrayOutputStream gzipOut = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(gzipOut)) {
            gos.write(original);
        }
        byte[] gzipBytes = gzipOut.toByteArray();

        URLConnection gzipConn = Mockito.mock(URLConnection.class);
        Mockito.when(gzipConn.getInputStream()).thenReturn(new ByteArrayInputStream(gzipBytes));
        Mockito.when(gzipConn.getContentEncoding()).thenReturn("gzip");

        try (InputStream is = IOUtilities.getInputStream(gzipConn)) {
            byte[] result = readAll(is);
            assertArrayEquals("GZIP decoded data must match original", original, result);
        }

        // ---------- DEFLATE ----------
        ByteArrayOutputStream deflateOut = new ByteArrayOutputStream();
        try (DeflaterOutputStream dos = new DeflaterOutputStream(deflateOut)) {
            dos.write(original);
        }
        byte[] deflateBytes = deflateOut.toByteArray();

        URLConnection deflateConn = Mockito.mock(URLConnection.class);
        Mockito.when(deflateConn.getInputStream()).thenReturn(new ByteArrayInputStream(deflateBytes));
        Mockito.when(deflateConn.getContentEncoding()).thenReturn("deflate");

        try (InputStream is = IOUtilities.getInputStream(deflateConn)) {
            byte[] result = readAll(is);
            assertArrayEquals("Deflate decoded data must match original", original, result);
        }

        // ---------- NO ENCODING ----------
        URLConnection plainConn = Mockito.mock(URLConnection.class);
        Mockito.when(plainConn.getInputStream()).thenReturn(new ByteArrayInputStream(original));
        Mockito.when(plainConn.getContentEncoding()).thenReturn(null);

        try (InputStream is = IOUtilities.getInputStream(plainConn)) {
            byte[] result = readAll(is);
            assertArrayEquals("Plain data must match original", original, result);
        }
    }

    /** Utility to read an InputStream fully into a byte array. */
    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = in.read(buf)) != -1) {
            baos.write(buf, 0, n);
        }
        return baos.toByteArray();
    }
}
