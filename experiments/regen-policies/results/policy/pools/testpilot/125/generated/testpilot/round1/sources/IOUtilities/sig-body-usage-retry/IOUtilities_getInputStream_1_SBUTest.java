package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.*;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.zip.*;

public class IOUtilities_getInputStream_1_SBUTest {

    @Test
    public void testGetInputStream() throws Exception {
        // original data to be returned after decompression (or directly)
        final byte[] original = "Hello, IOUtilities!".getBytes(StandardCharsets.UTF_8);

        // ---------- 1. No encoding (plain) ----------
        URLConnection plainConn = Mockito.mock(URLConnection.class);
        Mockito.when(plainConn.getContentEncoding()).thenReturn(null);
        Mockito.when(plainConn.getInputStream()).thenReturn(new ByteArrayInputStream(original));

        InputStream plainResult = IOUtilities.getInputStream(plainConn);
        assertThat(plainResult, Matchers.instanceOf(BufferedInputStream.class));
        byte[] plainRead = readAllBytes(plainResult);
        assertArrayEquals(original, plainRead);
        plainResult.close();

        // ---------- 2. GZIP encoding ----------
        // compress original data with GZIP
        ByteArrayOutputStream gzipBaos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(gzipBaos)) {
            gos.write(original);
        }
        byte[] gzipBytes = gzipBaos.toByteArray();

        URLConnection gzipConn = Mockito.mock(URLConnection.class);
        Mockito.when(gzipConn.getContentEncoding()).thenReturn("gzip");
        Mockito.when(gzipConn.getInputStream()).thenReturn(new ByteArrayInputStream(gzipBytes));

        InputStream gzipResult = IOUtilities.getInputStream(gzipConn);
        assertThat(gzipResult, Matchers.instanceOf(BufferedInputStream.class));
        byte[] gzipRead = readAllBytes(gzipResult);
        assertArrayEquals(original, gzipRead);
        gzipResult.close();

        // ---------- 3. Deflate encoding ----------
        // compress original data with Deflater (standard ZLIB format, NOT raw)
        Deflater deflater = new Deflater(Deflater.DEFAULT_COMPRESSION); // nowrap = false (default)
        deflater.setInput(original);
        deflater.finish();

        ByteArrayOutputStream deflateBaos = new ByteArrayOutputStream();
        byte[] buffer = new byte[256];
        while (!deflater.finished()) {
            int count = deflater.deflate(buffer);
            deflateBaos.write(buffer, 0, count);
        }
        deflater.end(); // clean up native resources

        byte[] deflateBytes = deflateBaos.toByteArray();

        URLConnection deflateConn = Mockito.mock(URLConnection.class);
        Mockito.when(deflateConn.getContentEncoding()).thenReturn("deflate");
        Mockito.when(deflateConn.getInputStream()).thenReturn(new ByteArrayInputStream(deflateBytes));

        InputStream deflateResult = IOUtilities.getInputStream(deflateConn);
        assertThat(deflateResult, Matchers.instanceOf(BufferedInputStream.class));
        byte[] deflateRead = readAllBytes(deflateResult);
        assertArrayEquals(original, deflateRead);
        deflateResult.close();
    }

    /** Utility method to read an InputStream fully into a byte array. */
    private static byte[] readAllBytes(InputStream is) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[512];
        int n;
        while ((n = is.read(buf)) != -1) {
            baos.write(buf, 0, n);
        }
        return baos.toByteArray();
    }
}
