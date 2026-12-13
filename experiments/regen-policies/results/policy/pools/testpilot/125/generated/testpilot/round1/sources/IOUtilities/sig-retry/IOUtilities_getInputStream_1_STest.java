package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;

/**
 * Tests for {@link IOUtilities#getInputStream(java.net.URLConnection)}.
 */
public class IOUtilities_getInputStream_1_STest {

    @Test
    public void testGetInputStream() throws Exception {
        // --- Prepare a gzipped payload ---
        String originalText = "Hello World from IOUtilities!";
        byte[] originalBytes = originalText.getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream gzipOut = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(gzipOut)) {
            gos.write(originalBytes);
        }
        byte[] gzippedBytes = gzipOut.toByteArray();

        // --- Mock a URLConnection that reports gzip encoding ---
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        // IOUtilities may use either getHeaderField("Content-Encoding") or getContentEncoding()
        Mockito.when(mockConn.getHeaderField("Content-Encoding")).thenReturn("gzip");
        Mockito.when(mockConn.getContentEncoding()).thenReturn("gzip");
        Mockito.when(mockConn.getInputStream()).thenReturn(new ByteArrayInputStream(gzippedBytes));

        // --- Invoke the method under test ---
        InputStream resultStream = IOUtilities.getInputStream(mockConn);
        assertNotNull("Resulting InputStream should not be null", resultStream);

        // --- Read all bytes from the returned stream ---
        ByteArrayOutputStream resultOut = new ByteArrayOutputStream();
        byte[] buffer = new byte[256];
        int read;
        while ((read = resultStream.read(buffer)) != -1) {
            resultOut.write(buffer, 0, read);
        }
        String resultText = resultOut.toString(StandardCharsets.UTF_8.name());

        // --- Verify that the stream was automatically decompressed ---
        assertEquals("Decompressed content should match original", originalText, resultText);
    }
}
