package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import org.mockito.Mockito;

import java.io.*;
import java.net.URLConnection;
import java.util.zip.GZIPOutputStream;

public class IOUtilities_getInputStream_1_SBDTest {

    @Test
    public void testGetInputStream() throws Exception {
        // ----- Scenario 1: gzip‑encoded content -----
        String original = "Hello World – gzip test";
        // compress the original string
        ByteArrayOutputStream gzOut = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(gzOut)) {
            gos.write(original.getBytes("UTF-8"));
        }
        byte[] gzipBytes = gzOut.toByteArray();

        // mock a URLConnection that reports gzip encoding
        URLConnection gzipConn = Mockito.mock(URLConnection.class);
        Mockito.when(gzipConn.getContentEncoding()).thenReturn("gzip");
        Mockito.when(gzipConn.getInputStream()).thenReturn(new ByteArrayInputStream(gzipBytes));

        // invoke the method under test
        InputStream gzipResult = IOUtilities.getInputStream(gzipConn);

        // verify we got a BufferedInputStream (the outer wrapper)
        assertThat(gzipResult, instanceOf(BufferedInputStream.class));

        // read all data and verify it is correctly decompressed
        String decompressed = readAll(gzipResult);
        assertEquals(original, decompressed);

        // ----- Scenario 2: no content encoding (plain data) -----
        byte[] plainBytes = original.getBytes("UTF-8");
        URLConnection plainConn = Mockito.mock(URLConnection.class);
        Mockito.when(plainConn.getContentEncoding()).thenReturn(null);
        Mockito.when(plainConn.getInputStream()).thenReturn(new ByteArrayInputStream(plainBytes));

        InputStream plainResult = IOUtilities.getInputStream(plainConn);
        assertThat(plainResult, instanceOf(BufferedInputStream.class));

        String plainRead = readAll(plainResult);
        assertEquals(original, plainRead);
    }

    /** Helper that reads an InputStream fully and returns its UTF‑8 string representation. */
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
