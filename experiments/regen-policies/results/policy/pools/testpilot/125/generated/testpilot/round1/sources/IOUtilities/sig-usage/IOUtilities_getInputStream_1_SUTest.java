package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPOutputStream;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class IOUtilities_getInputStream_1_SUTest {

    @Test
    public void testGetInputStream() throws Exception {
        // ----- Prepare a gzipped payload -----
        String original = "Hello World from IOUtilities!";
        byte[] gzipped;
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
             GZIPOutputStream gos = new GZIPOutputStream(bos)) {
            gos.write(original.getBytes(StandardCharsets.UTF_8));
            gos.finish();
            gzipped = bos.toByteArray();
        }

        // ----- Mock a URLConnection that reports gzip encoding -----
        URLConnection conn = mock(URLConnection.class);
        when(conn.getHeaderField("Content-Encoding")).thenReturn("gzip");
        when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(gzipped));

        // ----- Invoke the method under test -----
        InputStream is = IOUtilities.getInputStream(conn);
        byte[] resultBytes = is.readAllBytes();
        String result = new String(resultBytes, StandardCharsets.UTF_8);
        is.close();

        // ----- Verify that the stream was correctly decompressed -----
        assertEquals("The decompressed content should match the original string", original, result);

        // ----- Also verify the fallback path (no encoding) in the same test -----
        // Reset mock for a plain (non‑gzip) stream
        String plain = "Plain content without compression";
        when(conn.getHeaderField("Content-Encoding")).thenReturn(null);
        when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(plain.getBytes(StandardCharsets.UTF_8)));

        InputStream plainIs = IOUtilities.getInputStream(conn);
        byte[] plainResultBytes = plainIs.readAllBytes();
        String plainResult = new String(plainResultBytes, StandardCharsets.UTF_8);
        plainIs.close();

        assertEquals("When no encoding is specified the raw bytes should be returned unchanged",
                     plain, plainResult);
    }
}
