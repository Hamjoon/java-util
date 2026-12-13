package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.IOException;
import java.net.URLConnection;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;
import java.util.zip.GZIPInputStream;

/**
 * Tests for {@link IOUtilities#getInputStream(java.net.URLConnection)}.
 */
public class IOUtilities_getInputStream_1_STest {

    @Test
    public void testGetInputStream() throws IOException {
        // ---------- GZIP handling ----------
        String original = "The quick brown fox jumps over the lazy dog";
        // compress the original string to gzip bytes
        byte[] gzipBytes;
        try (java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
             GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(original.getBytes(StandardCharsets.UTF_8));
            gos.finish();
            gzipBytes = baos.toByteArray();
        }

        // mock a URLConnection that reports gzip encoding
        URLConnection gzipConn = Mockito.mock(URLConnection.class);
        Mockito.when(gzipConn.getInputStream()).thenReturn(new ByteArrayInputStream(gzipBytes));
        Mockito.when(gzipConn.getContentEncoding()).thenReturn("gzip");

        InputStream gzipResult = IOUtilities.getInputStream(gzipConn);
        // should be a GZIPInputStream that decompresses to the original text
        assertThat(gzipResult, instanceOf(GZIPInputStream.class));
        String decompressed = new java.util.Scanner(gzipResult, StandardCharsets.UTF_8.name())
                .useDelimiter("\\A").next();
        assertEquals(original, decompressed);

        // ---------- HTTP error stream handling ----------
        HttpURLConnection errorConn = Mockito.mock(HttpURLConnection.class);
        Mockito.when(errorConn.getResponseCode()).thenReturn(404);
        byte[] errorBytes = "Not Found".getBytes(StandardCharsets.UTF_8);
        InputStream errorStream = new ByteArrayInputStream(errorBytes);
        Mockito.when(errorConn.getErrorStream()).thenReturn(errorStream);
        // even if getInputStream would return something else, it must be ignored for error codes
        Mockito.when(errorConn.getInputStream()).thenReturn(new ByteArrayInputStream("should not be used".getBytes()));
        Mockito.when(errorConn.getContentEncoding()).thenReturn(null);

        InputStream resultError = IOUtilities.getInputStream(errorConn);
        // should be the same error stream we supplied
        assertSame(errorStream, resultError);
        String errorMessage = new java.util.Scanner(resultError, StandardCharsets.UTF_8.name())
                .useDelimiter("\\A").next();
        assertEquals("Not Found", errorMessage);
    }
}
