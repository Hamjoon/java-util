package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.zip.*;
import org.mockito.Mockito;

public class IOUtilities_getInputStream_1_SBTest {

    @Test
    public void testGetInputStream() throws Exception {
        // original data to be read back from the stream
        final byte[] original = "Hello World – testing IOUtilities".getBytes(StandardCharsets.UTF_8);

        // ---------- 1. No content‑encoding (plain) ----------
        URLConnection plainConn = Mockito.mock(URLConnection.class);
        Mockito.when(plainConn.getInputStream()).thenReturn(new ByteArrayInputStream(original));
        Mockito.when(plainConn.getContentEncoding()).thenReturn(null);

        InputStream plainIs = IOUtilities.getInputStream(plainConn);
        assertTrue("Returned stream should be a BufferedInputStream", plainIs instanceof BufferedInputStream);
        byte[] plainResult = readAllBytes(plainIs);
        assertArrayEquals("Plain stream should return original bytes", original, plainResult);
        plainIs.close();

        // ---------- 2. GZIP content‑encoding ----------
        // compress original data with GZIP
        ByteArrayOutputStream gzipBaos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(gzipBaos)) {
            gos.write(original);
        }
        byte[] gzipCompressed = gzipBaos.toByteArray();

        URLConnection gzipConn = Mockito.mock(URLConnection.class);
        Mockito.when(gzipConn.getInputStream()).thenReturn(new ByteArrayInputStream(gzipCompressed));
        Mockito.when(gzipConn.getContentEncoding()).thenReturn("gzip");

        InputStream gzipIs = IOUtilities.getInputStream(gzipConn);
        assertTrue("Returned stream should be a BufferedInputStream", gzipIs instanceof BufferedInputStream);
        byte[] gzipResult = readAllBytes(gzipIs);
        assertArrayEquals("GZIP stream should decompress to original bytes", original, gzipResult);
        gzipIs.close();

        // ---------- 3. Deflate content‑encoding ----------
        // compress original data with Deflater (raw deflate, no ZLIB header)
        ByteArrayOutputStream deflateBaos = new ByteArrayOutputStream();
        Deflater deflater = new Deflater(Deflater.DEFAULT_COMPRESSION, true); // 'true' = no ZLIB header
        try (DeflaterOutputStream dos = new DeflaterOutputStream(deflateBaos, deflater)) {
            dos.write(original);
        }
        byte[] deflateCompressed = deflateBaos.toByteArray();

        URLConnection deflateConn = Mockito.mock(URLConnection.class);
        Mockito.when(deflateConn.getInputStream()).thenReturn(new ByteArrayInputStream(deflateCompressed));
        Mockito.when(deflateConn.getContentEncoding()).thenReturn("deflate");

        InputStream deflateIs = IOUtilities.getInputStream(deflateConn);
        assertTrue("Returned stream should be a BufferedInputStream", deflateIs instanceof BufferedInputStream);
        byte[] deflateResult = readAllBytes(deflateIs);
        assertArrayEquals("Deflate stream should decompress to original bytes", original, deflateResult);
        deflateIs.close();
    }

    /** Utility method to read an InputStream fully into a byte array. */
    private static byte[] readAllBytes(InputStream is) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int read;
        while ((read = is.read(buffer)) != -1) {
            baos.write(buffer, 0, read);
        }
        return baos.toByteArray();
    }
}
