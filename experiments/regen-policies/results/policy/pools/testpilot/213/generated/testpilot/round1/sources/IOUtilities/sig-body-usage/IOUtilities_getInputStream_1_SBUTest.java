package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URLConnection;
import java.util.zip.GZIPOutputStream;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IOUtilities_getInputStream_1_SBUTest {

    @Test
    public void testGetInputStream() throws Exception {
        // ----- Prepare test data -----
        String original = "Hello World – testing gzip handling!";
        byte[] originalBytes = original.getBytes("UTF-8");

        // Compress the data with GZIP for the "gzip" scenario
        ByteArrayOutputStream gzipOut = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(gzipOut)) {
            gos.write(originalBytes);
        }
        byte[] gzipCompressed = gzipOut.toByteArray();

        // ----- Mock a URLConnection for gzip encoding -----
        URLConnection gzipConn = mock(URLConnection.class);
        when(gzipConn.getContentEncoding()).thenReturn("gzip");
        when(gzipConn.getInputStream()).thenReturn(new ByteArrayInputStream(gzipCompressed));

        // ----- Invoke the method under test (gzip) -----
        try (InputStream is = IOUtilities.getInputStream(gzipConn)) {
            byte[] result = IOUtilities.inputStreamToBytes(is);
            assertArrayEquals("Decompressed gzip data must match original", originalBytes, result);
        }

        // ----- Mock a URLConnection with no encoding (plain) -----
        URLConnection plainConn = mock(URLConnection.class);
        when(plainConn.getContentEncoding()).thenReturn(null);
        when(plainConn.getInputStream()).thenReturn(new ByteArrayInputStream(originalBytes));

        // ----- Invoke the method under test (plain) -----
        try (InputStream is = IOUtilities.getInputStream(plainConn)) {
            byte[] result = IOUtilities.inputStreamToBytes(is);
            assertArrayEquals("Plain data must be returned unchanged", originalBytes, result);
        }

        // Verify that the mocked methods were called as expected
        verify(gzipConn, atLeastOnce()).getContentEncoding();
        verify(gzipConn, atLeastOnce()).getInputStream();
        verify(plainConn, atLeastOnce()).getContentEncoding();
        verify(plainConn, atLeastOnce()).getInputStream();
    }
}
