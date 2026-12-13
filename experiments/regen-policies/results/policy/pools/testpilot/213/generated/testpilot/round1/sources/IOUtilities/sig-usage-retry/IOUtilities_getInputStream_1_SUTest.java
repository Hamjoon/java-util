package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URLConnection;
import java.util.zip.GZIPOutputStream;

/**
 * Tests for {@link IOUtilities#getInputStream(java.net.URLConnection)}.
 */
public class IOUtilities_getInputStream_1_SUTest {

    @Test
    public void testGetInputStream() throws Exception {
        // Original data that we expect to read back after decompression
        final String original = "Hello, world!";

        // Compress the original string using GZIP
        ByteArrayOutputStream compressedBytes = new ByteArrayOutputStream();
        try (GZIPOutputStream gzipOut = new GZIPOutputStream(compressedBytes)) {
            gzipOut.write(original.getBytes("UTF-8"));
        }
        byte[] gzipData = compressedBytes.toByteArray();

        // Mock a URLConnection that reports gzip encoding and supplies the compressed stream
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getInputStream())
               .thenReturn(new ByteArrayInputStream(gzipData));
        // IOUtilities checks the content encoding via getContentEncoding()
        Mockito.when(mockConn.getContentEncoding())
               .thenReturn("gzip");
        // Some implementations also look at the header field directly; mock it as well for safety
        Mockito.when(mockConn.getHeaderField("Content-Encoding"))
               .thenReturn("gzip");

        // Invoke the method under test
        InputStream resultStream = IOUtilities.getInputStream(mockConn);

        // Read all bytes from the returned stream
        ByteArrayOutputStream resultBytes = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int read;
        while ((read = resultStream.read(buffer)) != -1) {
            resultBytes.write(buffer, 0, read);
        }
        resultStream.close();

        // Verify that the decompressed content matches the original string
        String decoded = new String(resultBytes.toByteArray(), "UTF-8");
        assertEquals("Decompressed content should equal the original", original, decoded);
    }
}
