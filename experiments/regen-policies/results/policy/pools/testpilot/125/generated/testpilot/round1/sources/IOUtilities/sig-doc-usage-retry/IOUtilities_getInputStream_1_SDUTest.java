package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.*;
import java.net.URLConnection;
import java.util.zip.*;

import static org.mockito.Mockito.*;

public class IOUtilities_getInputStream_1_SDUTest {

    @Test
    public void testGetInputStream() throws Exception {
        // ----- Helper to read all bytes from a stream -----
        java.util.function.Function<InputStream, byte[]> readAll = is -> {
            try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                byte[] buf = new byte[1024];
                int n;
                while ((n = is.read(buf)) != -1) {
                    baos.write(buf, 0, n);
                }
                return baos.toByteArray();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        };

        // ----- 1. GZIP encoded content -----
        String original = "The quick brown fox jumps over the lazy dog";
        byte[] gzipBytes;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             GZIPOutputStream gos = new GZIPOutputStream(bos)) {
            gos.write(original.getBytes("UTF-8"));
            gos.finish();
            gzipBytes = bos.toByteArray();
        }

        URLConnection gzipConn = mock(URLConnection.class);
        // IOUtilities may call either getHeaderField or getContentEncoding;
        // stub both to be safe.
        when(gzipConn.getHeaderField("Content-Encoding")).thenReturn("gzip");
        when(gzipConn.getContentEncoding()).thenReturn("gzip");
        when(gzipConn.getInputStream()).thenReturn(new ByteArrayInputStream(gzipBytes));

        try (InputStream is = IOUtilities.getInputStream(gzipConn)) {
            byte[] result = readAll.apply(is);
            assertEquals("GZIP decoded content must match original",
                    original, new String(result, "UTF-8"));
        }

        // ----- 2. Deflate encoded content -----
        byte[] deflateBytes;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             DeflaterOutputStream dos = new DeflaterOutputStream(bos)) {
            dos.write(original.getBytes("UTF-8"));
            dos.finish();
            deflateBytes = bos.toByteArray();
        }

        URLConnection deflateConn = mock(URLConnection.class);
        when(deflateConn.getHeaderField("Content-Encoding")).thenReturn("deflate");
        when(deflateConn.getContentEncoding()).thenReturn("deflate");
        when(deflateConn.getInputStream()).thenReturn(new ByteArrayInputStream(deflateBytes));

        try (InputStream is = IOUtilities.getInputStream(deflateConn)) {
            byte[] result = readAll.apply(is);
            assertEquals("Deflate decoded content must match original",
                    original, new String(result, "UTF-8"));
        }

        // ----- 3. No encoding (plain) -----
        byte[] plainBytes = original.getBytes("UTF-8");
        URLConnection plainConn = mock(URLConnection.class);
        when(plainConn.getHeaderField("Content-Encoding")).thenReturn(null);
        when(plainConn.getContentEncoding()).thenReturn(null);
        when(plainConn.getInputStream()).thenReturn(new ByteArrayInputStream(plainBytes));

        try (InputStream is = IOUtilities.getInputStream(plainConn)) {
            byte[] result = readAll.apply(is);
            assertEquals("Plain content must be returned unchanged",
                    original, new String(result, "UTF-8"));
        }

        // No verification of header‑field calls is performed because the
        // implementation may use either getHeaderField or getContentEncoding.
    }
}
