package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.*;
import java.net.URLConnection;
import java.util.zip.GZIPOutputStream;
import java.util.zip.GZIPInputStream;

/**
 * Tests for {@link IOUtilities#getInputStream(java.net.URLConnection)}.
 */
public class IOUtilities_getInputStream_1_SBDUTest {

    @Test
    public void testGetInputStream() throws Exception {
        // ----- Scenario 1: gzip encoded content -----
        String original = "The quick brown fox jumps over the lazy dog";
        byte[] gzipBytes;
        // create gzip compressed representation of the original string
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(original.getBytes("UTF-8"));
            gos.finish();
            gzipBytes = baos.toByteArray();
        }

        // mock a URLConnection that reports gzip encoding and supplies the compressed stream
        URLConnection gzipConn = Mockito.mock(URLConnection.class);
        Mockito.when(gzipConn.getContentEncoding()).thenReturn("gzip");
        Mockito.when(gzipConn.getInputStream()).thenReturn(new ByteArrayInputStream(gzipBytes));

        // invoke the method under test
        InputStream gzipResult = IOUtilities.getInputStream(gzipConn);

        // verify that the returned stream is a BufferedInputStream (wrapping a GZIPInputStream)
        assertThat(gzipResult, Matchers.instanceOf(BufferedInputStream.class));

        // read all bytes and ensure they match the original content
        try (InputStream is = gzipResult) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[256];
            int n;
            while ((n = is.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            String decoded = out.toString("UTF-8");
            assertEquals("Decompressed content should equal original", original, decoded);
        }

        // ----- Scenario 2: no content encoding (plain data) -----
        byte[] plainBytes = original.getBytes("UTF-8");

        // mock a second URLConnection that reports no encoding
        URLConnection plainConn = Mockito.mock(URLConnection.class);
        Mockito.when(plainConn.getContentEncoding()).thenReturn(null);
        Mockito.when(plainConn.getInputStream()).thenReturn(new ByteArrayInputStream(plainBytes));

        InputStream plainResult = IOUtilities.getInputStream(plainConn);

        // verify that the returned stream is a BufferedInputStream (no extra wrapper)
        assertThat(plainResult, Matchers.instanceOf(BufferedInputStream.class));

        // read all bytes and ensure they match the original content
        try (InputStream is = plainResult) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[256];
            int n;
            while ((n = is.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            String decoded = out.toString("UTF-8");
            assertEquals("Plain content should equal original", original, decoded);
        }
    }
}
