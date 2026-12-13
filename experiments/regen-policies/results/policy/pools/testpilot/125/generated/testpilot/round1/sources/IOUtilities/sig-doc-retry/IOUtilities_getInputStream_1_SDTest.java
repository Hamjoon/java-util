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

/**
 * Tests for {@link IOUtilities#getInputStream(java.net.URLConnection)}.
 */
public class IOUtilities_getInputStream_1_SDTest {

    @Test
    public void testGetInputStream() throws Exception {
        // ---------- GZIP encoded stream ----------
        // original payload
        final String payload = "Hello GZIP!";
        // compress payload
        ByteArrayOutputStream gzipBytes = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(gzipBytes)) {
            gos.write(payload.getBytes("UTF-8"));
        }
        byte[] compressed = gzipBytes.toByteArray();

        // mock a URLConnection that reports gzip encoding
        URLConnection gzipConn = Mockito.mock(URLConnection.class);
        // IOUtilities checks getContentEncoding(), not the header map directly
        Mockito.when(gzipConn.getContentEncoding()).thenReturn("gzip");
        // also stub the header field for completeness (some implementations may use it)
        Mockito.when(gzipConn.getHeaderField("Content-Encoding")).thenReturn("gzip");
        Mockito.when(gzipConn.getInputStream()).thenReturn(new ByteArrayInputStream(compressed));

        // invoke the method under test
        InputStream gzipResult = IOUtilities.getInputStream(gzipConn);
        // read all bytes
        ByteArrayOutputStream outGzip = new ByteArrayOutputStream();
        byte[] buf = new byte[64];
        int n;
        while ((n = gzipResult.read(buf)) != -1) {
            outGzip.write(buf, 0, n);
        }
        gzipResult.close();

        // verify that the decompressed content matches the original payload
        assertEquals(payload, outGzip.toString("UTF-8"));

        // ---------- Uncompressed (plain) stream ----------
        final String plainPayload = "Plain text payload";
        URLConnection plainConn = Mockito.mock(URLConnection.class);
        // No Content‑Encoding header (null) means plain data
        Mockito.when(plainConn.getContentEncoding()).thenReturn(null);
        Mockito.when(plainConn.getHeaderField("Content-Encoding")).thenReturn(null);
        Mockito.when(plainConn.getInputStream()).thenReturn(
                new ByteArrayInputStream(plainPayload.getBytes("UTF-8")));

        InputStream plainResult = IOUtilities.getInputStream(plainConn);
        ByteArrayOutputStream outPlain = new ByteArrayOutputStream();
        while ((n = plainResult.read(buf)) != -1) {
            outPlain.write(buf, 0, n);
        }
        plainResult.close();

        // verify that the returned bytes are exactly the original plain payload
        assertEquals(plainPayload, outPlain.toString("UTF-8"));
    }
}
