package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;

import static org.junit.Assert.*;

public class IOUtilities_getInputStream_1_SDUTest {

    @Test
    public void testGetInputStream() throws Exception {
        // ----- Prepare test data -----
        byte[] original = "Hello World – testing gzip".getBytes(StandardCharsets.UTF_8);

        // GZIP‑compress the data
        ByteArrayOutputStream gzipOut = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(gzipOut)) {
            gos.write(original);
        }
        byte[] gzipBytes = gzipOut.toByteArray();

        // ----- Mock a URLConnection that reports gzip encoding -----
        URLConnection gzipConn = Mockito.mock(URLConnection.class);
        Mockito.when(gzipConn.getHeaderField("Content-Encoding")).thenReturn("gzip");
        // Some implementations use getContentEncoding()
        Mockito.when(gzipConn.getContentEncoding()).thenReturn("gzip");
        Mockito.when(gzipConn.getInputStream()).thenReturn(new ByteArrayInputStream(gzipBytes));

        // ----- Call the method under test for gzip case -----
        try (InputStream is = IOUtilities.getInputStream(gzipConn)) {
            ByteArrayOutputStream result = new ByteArrayOutputStream();
            byte[] buf = new byte[64];
            int n;
            while ((n = is.read(buf)) != -1) {
                result.write(buf, 0, n);
            }
            assertArrayEquals("Decompressed bytes must match original", original, result.toByteArray());
        }

        // ----- Mock a URLConnection with no compression -----
        URLConnection plainConn = Mockito.mock(URLConnection.class);
        Mockito.when(plainConn.getHeaderField("Content-Encoding")).thenReturn(null);
        Mockito.when(plainConn.getContentEncoding()).thenReturn(null);
        Mockito.when(plainConn.getInputStream()).thenReturn(new ByteArrayInputStream(original));

        // ----- Call the method under test for plain case -----
        try (InputStream is = IOUtilities.getInputStream(plainConn)) {
            ByteArrayOutputStream result = new ByteArrayOutputStream();
            byte[] buf = new byte[64];
            int n;
            while ((n = is.read(buf)) != -1) {
                result.write(buf, 0, n);
            }
            assertArrayEquals("Raw bytes must match original when no encoding", original, result.toByteArray());
        }
    }
}
