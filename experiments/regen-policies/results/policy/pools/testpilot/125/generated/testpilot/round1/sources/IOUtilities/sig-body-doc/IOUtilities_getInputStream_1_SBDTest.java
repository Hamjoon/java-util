package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.*;
import java.net.URLConnection;
import java.util.zip.*;

public class IOUtilities_getInputStream_1_SBDTest {

    @Test
    public void testGetInputStream() throws Exception {
        // The original (uncompressed) payload
        final String payload = "The quick brown fox jumps over the lazy dog";

        // ---------- GZIP case ----------
        // compress payload
        byte[] gzipBytes;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(payload.getBytes("UTF-8"));
            gos.finish();
            gzipBytes = baos.toByteArray();
        }

        // mock URLConnection for gzip
        URLConnection gzipConn = Mockito.mock(URLConnection.class);
        Mockito.when(gzipConn.getInputStream()).thenReturn(new ByteArrayInputStream(gzipBytes));
        Mockito.when(gzipConn.getContentEncoding()).thenReturn("gzip");

        // invoke method under test
        InputStream gzipResult = IOUtilities.getInputStream(gzipConn);
        String gzipOutput = readAll(gzipResult);
        assertThat("GZIP decoded content must match original", gzipOutput, Matchers.equalTo(payload));

        // ---------- DEFLATE case ----------
        // compress payload using Deflater (raw deflate, no zlib header)
        byte[] deflateBytes;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             DeflaterOutputStream dos = new DeflaterOutputStream(baos, new Deflater(Deflater.DEFAULT_COMPRESSION, true))) {
            dos.write(payload.getBytes("UTF-8"));
            dos.finish();
            deflateBytes = baos.toByteArray();
        }

        // mock URLConnection for deflate
        URLConnection deflateConn = Mockito.mock(URLConnection.class);
        Mockito.when(deflateConn.getInputStream()).thenReturn(new ByteArrayInputStream(deflateBytes));
        Mockito.when(deflateConn.getContentEncoding()).thenReturn("deflate");

        InputStream deflateResult = IOUtilities.getInputStream(deflateConn);
        String deflateOutput = readAll(deflateResult);
        assertThat("Deflate decoded content must match original", deflateOutput, Matchers.equalTo(payload));

        // ---------- No encoding case ----------
        // raw (uncompressed) bytes
        byte[] rawBytes = payload.getBytes("UTF-8");

        URLConnection rawConn = Mockito.mock(URLConnection.class);
        Mockito.when(rawConn.getInputStream()).thenReturn(new ByteArrayInputStream(rawBytes));
        Mockito.when(rawConn.getContentEncoding()).thenReturn(null); // no encoding

        InputStream rawResult = IOUtilities.getInputStream(rawConn);
        String rawOutput = readAll(rawResult);
        assertThat("Raw content must match original", rawOutput, Matchers.equalTo(payload));
    }

    /**
     * Helper that reads an InputStream fully and returns its UTF‑8 string representation.
     */
    private static String readAll(InputStream in) throws IOException {
        try (InputStream is = in;
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[1024];
            int n;
            while ((n = is.read(buffer)) != -1) {
                baos.write(buffer, 0, n);
            }
            return baos.toString("UTF-8");
        }
    }
}
