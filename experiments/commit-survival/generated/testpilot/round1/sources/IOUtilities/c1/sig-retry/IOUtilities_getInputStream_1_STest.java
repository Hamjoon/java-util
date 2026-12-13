package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.BufferedInputStream;
import java.net.URLConnection;
import java.util.zip.GZIPOutputStream;

/**
 * Tests for {@link IOUtilities#getInputStream(java.net.URLConnection)}.
 */
public class IOUtilities_getInputStream_1_STest {

    @Test
    public void testGetInputStream() throws Exception {
        // ----- Prepare a gzipped payload -----
        String original = "Hello, Cedar!";
        byte[] gzipped;
        try (java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream();
             GZIPOutputStream gos = new GZIPOutputStream(bos)) {
            gos.write(original.getBytes("UTF-8"));
            gos.finish();
            gzipped = bos.toByteArray();
        }

        // ----- Mock a URLConnection that reports gzip encoding -----
        URLConnection gzipConn = Mockito.mock(URLConnection.class);
        Mockito.when(gzipConn.getContentEncoding()).thenReturn("gzip");
        Mockito.when(gzipConn.getInputStream()).thenReturn(new ByteArrayInputStream(gzipped));

        // ----- Call the method under test (gzip path) -----
        InputStream resultStream = IOUtilities.getInputStream(gzipConn);

        // ----- Verify that the stream is automatically decompressed -----
        byte[] buffer = new byte[1024];
        int read = resultStream.read(buffer);
        String decoded = new String(buffer, 0, read, "UTF-8");
        assertEquals("Decompressed content should match original", original, decoded);
        resultStream.close();

        // ----- Now test the non‑gzip path in the same test method -----
        InputStream plainStream = new ByteArrayInputStream(original.getBytes("UTF-8"));
        URLConnection plainConn = Mockito.mock(URLConnection.class);
        Mockito.when(plainConn.getContentEncoding()).thenReturn(null);
        Mockito.when(plainConn.getInputStream()).thenReturn(plainStream);

        InputStream resultPlain = IOUtilities.getInputStream(plainConn);

        // The implementation wraps the original stream in a BufferedInputStream.
        // Verify that the wrapper type is as expected.
        assertTrue("When no encoding is present the stream should be wrapped in a BufferedInputStream",
                resultPlain instanceof BufferedInputStream);

        // Also verify that the content read from the returned stream matches the original.
        byte[] plainBuffer = new byte[1024];
        int plainRead = resultPlain.read(plainBuffer);
        String plainDecoded = new String(plainBuffer, 0, plainRead, "UTF-8");
        assertEquals("Content read from non‑gzip stream should match original", original, plainDecoded);

        resultPlain.close();
    }
}
