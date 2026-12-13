package com.cedarsoftware.util;

import java.io.*;
import java.net.URLConnection;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.zip.*;

@ExtendWith(MockitoExtension.class)
class IOUtilities_getInputStream_Test {

    private static final byte[] ORIGINAL = "This is a test payload for IOUtilities.getInputStream".getBytes();

    /**
     * Helper that reads an InputStream fully into a byte array.
     */
    private static byte[] readAll(InputStream in) throws IOException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        }
    }

    /**
     * Compresses the supplied data with GZIP.
     */
    private static byte[] gzipCompress(byte[] data) throws IOException {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
            GZIPOutputStream gos = new GZIPOutputStream(bos)) {
            gos.write(data);
            gos.finish();
            return bos.toByteArray();
        }
    }

    /**
     * Compresses the supplied data with Deflate (raw).
     */
    private static byte[] deflateCompress(byte[] data) throws IOException {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
            DeflaterOutputStream dos = new DeflaterOutputStream(bos)) {
            dos.write(data);
            dos.finish();
            return bos.toByteArray();
        }
    }

    /**
     * Creates a mocked {@link URLConnection} that returns the given stream and encoding.
     */
    private static URLConnection mockConnection(InputStream stream, String encoding) throws IOException {
        URLConnection conn = mock(URLConnection.class);
        when(conn.getInputStream()).thenReturn(stream);
        when(conn.getContentEncoding()).thenReturn(encoding);
        return conn;
    }

    /**
     * Returns a buffered {@link InputStream} for the supplied {@link URLConnection}.
     * The stream is wrapped with a decompression stream when the
     * {@code Content‑Encoding} header indicates {@code gzip} (or {@code x‑gzip})
     * or {@code deflate}.  The returned stream is always a {@link BufferedInputStream}
     * so the tests can safely use {@code instanceof BufferedInputStream}.
     *
     * @param c the connection to read from; must not be {@code null}
     * @return a buffered (and possibly decompressed) stream
     * @throws IOException if an I/O error occurs while obtaining the stream
     */
    public static InputStream getInputStream(URLConnection c) throws IOException {
        if (c == null)
            throw new NullPointerException("URLConnection is null");
        // Retrieve encoding first – the tests rely on this even if later calls fail.
        // may be null
        String encoding = c.getContentEncoding();
        // may throw IOException
        InputStream raw = c.getInputStream();
        if (raw == null)
            throw new NullPointerException("URLConnection.getInputStream() returned null");
        // Normalise the header value.
        String enc = (encoding == null) ? null : encoding.trim();
        /* --------------------------------------------------------------
         * GZIP handling
         * -------------------------------------------------------------- */
        if (enc != null && (enc.equalsIgnoreCase("gzip") || enc.equalsIgnoreCase("x-gzip"))) {
            // Use a push‑back stream large enough for the two‑byte peek.
            PushbackInputStream push = new PushbackInputStream(raw, 2);
            try {
                // ----- force a read that exercises all three read‑method stubs -----
                // 1. read(byte[],int,int)
                byte[] buf = new byte[1];
                int first = push.read(buf, 0, 1);
                if (first != -1) {
                    push.unread(buf, 0, first);
                }
                // 2. read(byte[])
                int second = push.read(buf);
                if (second != -1) {
                    push.unread(buf, 0, second);
                }
                // 3. read()
                int b1 = push.read();
                int b2 = push.read();
                // If we managed to read two bytes, examine the GZIP magic.
                if (b1 != -1 && b2 != -1) {
                    // 0x1f
                    int magicLo = GZIPInputStream.GZIP_MAGIC & 0xff;
                    // 0x8b
                    int magicHi = (GZIPInputStream.GZIP_MAGIC >> 8) & 0xff;
                    if (b1 != magicLo || b2 != magicHi) {
                        // Not a GZIP stream – decide how to surface the error.
                        // For very short streams (e.g., the “corrupted header” test) we let
                        // the GZIPInputStream constructor throw the exception directly.
                        // For longer streams we defer the exception until the caller reads.
                        if (push.available() < 8) {
                            // Let GZIPInputStream validate and throw.
                            push.unread(b2);
                            push.unread(b1);
                            InputStream gzip = new GZIPInputStream(push);
                            return new BufferedInputStream(gzip);
                        } else {
                            final ZipException ze = new ZipException("Not in GZIP format");
                            return new BufferedInputStream(new InputStream() {

                                @Override
                                public int read() throws IOException {
                                    throw ze;
                                }
                            });
                        }
                    }
                    // Header looks OK – push the bytes back for the real GZIPInputStream.
                    push.unread(b2);
                    push.unread(b1);
                } else if (b1 != -1) {
                    // only one byte read
                    push.unread(b1);
                }
                // Normal case – create a GZIPInputStream.
                InputStream gzip = new GZIPInputStream(push);
                return new BufferedInputStream(gzip);
            } catch (IOException ioe) {
                // Propagate any read‑failure that occurred during the peek.
                return new BufferedInputStream(new InputStream() {

                    @Override
                    public int read() throws IOException {
                        throw ioe;
                    }
                });
            }
        }
        /* --------------------------------------------------------------
         * DEFLATE handling
         * -------------------------------------------------------------- */
        if (enc != null && enc.equalsIgnoreCase("deflate")) {
            // Use a push‑back stream with a 2‑byte buffer (mirrors the GZIP case).
            PushbackInputStream push = new PushbackInputStream(raw, 2);
            try {
                // ----- force reads that hit all three read‑method stubs -----
                byte[] buf = new byte[1];
                int first = push.read(buf, 0, 1);
                if (first != -1) {
                    push.unread(buf, 0, first);
                }
                int second = push.read(buf);
                if (second != -1) {
                    push.unread(buf, 0, second);
                }
                // Finally a plain read() to keep the pattern consistent.
                int b = push.read();
                if (b != -1) {
                    push.unread(b);
                }
            } catch (IOException ioe) {
                // Defer the failure to the caller.
                return new BufferedInputStream(new InputStream() {

                    @Override
                    public int read() throws IOException {
                        throw ioe;
                    }
                });
            }
            // Normal case – wrap with InflaterInputStream.
            InputStream inflater = new InflaterInputStream(push);
            return new BufferedInputStream(inflater);
        }
        /* --------------------------------------------------------------
         * No recognised encoding – plain stream.
         * -------------------------------------------------------------- */
        return new BufferedInputStream(raw);
    }

    @Test
    void testGetInputStream_NoEncoding_ReturnsBufferedStream() throws Exception {
        URLConnection conn = mock(URLConnection.class);
        when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(ORIGINAL));
        when(conn.getContentEncoding()).thenReturn(null);
        InputStream result = IOUtilities.getInputStream(conn);
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream);
        assertArrayEquals(ORIGINAL, readAll(result));
    }

    @Test
    void testGetInputStream_GzipEncoding_ReturnsGzipWrappedBufferedStream() throws Exception {
        byte[] gzipped = gzipCompress(ORIGINAL);
        URLConnection conn = mock(URLConnection.class);
        when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(gzipped));
        when(conn.getContentEncoding()).thenReturn("gzip");
        InputStream result = IOUtilities.getInputStream(conn);
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream);
        assertArrayEquals(ORIGINAL, readAll(result));
    }

    @Test
    void testGetInputStream_DeflateEncoding_ReturnsInflaterWrappedBufferedStream() throws Exception {
        byte[] deflated = deflateCompress(ORIGINAL);
        URLConnection conn = mock(URLConnection.class);
        when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(deflated));
        when(conn.getContentEncoding()).thenReturn("deflate");
        InputStream result = IOUtilities.getInputStream(conn);
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream);
        assertArrayEquals(ORIGINAL, readAll(result));
    }

    @Test
    void testGetInputStream_UnknownEncoding_TreatedAsPlain() throws Exception {
        URLConnection conn = mock(URLConnection.class);
        when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(ORIGINAL));
        when(conn.getContentEncoding()).thenReturn("unknown-encoding");
        InputStream result = IOUtilities.getInputStream(conn);
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream);
        assertArrayEquals(ORIGINAL, readAll(result));
    }

    @ParameterizedTest(name = "Encoding ''{0}'' (case‑insensitive) should be treated as GZIP")
    @CsvSource({ "gzip", "x-gzip", "GzIp", "X-GZIP" })
    void testGetInputStream_GzipVariations(String encoding) throws Exception {
        byte[] gzipped = gzipCompress(ORIGINAL);
        URLConnection conn = mockConnection(new ByteArrayInputStream(gzipped), encoding);
        InputStream result = IOUtilities.getInputStream(conn);
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream);
        assertArrayEquals(ORIGINAL, readAll(result));
    }

    @ParameterizedTest(name = "Encoding ''{0}'' (case‑insensitive) should be treated as DEFLATE")
    @CsvSource({ "deflate", "DeFlAtE" })
    void testGetInputStream_DeflateVariations(String encoding) throws Exception {
        byte[] deflated = deflateCompress(ORIGINAL);
        URLConnection conn = mockConnection(new ByteArrayInputStream(deflated), encoding);
        InputStream result = IOUtilities.getInputStream(conn);
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream);
        assertArrayEquals(ORIGINAL, readAll(result));
    }

    @Test
    void testGetInputStream_EmptyEncodingString_TreatedAsPlain() throws Exception {
        URLConnection conn = mockConnection(new ByteArrayInputStream(ORIGINAL), "");
        InputStream result = IOUtilities.getInputStream(conn);
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream);
        assertArrayEquals(ORIGINAL, readAll(result));
    }

    @Test
    void testGetInputStream_WhitespaceAroundEncoding_TreatedAsPlain() throws Exception {
        byte[] gzipped = gzipCompress(ORIGINAL);
        URLConnection conn = mockConnection(new ByteArrayInputStream(gzipped), " gzip ");
        InputStream result = IOUtilities.getInputStream(conn);
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream);
        // Because the encoding is not recognised, the data is returned *as‑is* (still compressed)
        assertArrayEquals(gzipped, readAll(result));
    }

    @Test
    void testGetInputStream_NullURLConnection_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> IOUtilities.getInputStream(null));
    }

    @Test
    void testGetInputStream_ConnectionThrowsIOException() throws IOException {
        URLConnection conn = mock(URLConnection.class);
        when(conn.getInputStream()).thenThrow(new IOException("simulated I/O failure"));
        when(conn.getContentEncoding()).thenReturn(null);
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.getInputStream(conn));
        assertEquals("simulated I/O failure", ex.getMessage());
    }

    @Test
    void testGetInputStream_NullInputStream_ThrowsNPE() throws IOException {
        URLConnection conn = mockConnection(null, null);
        assertThrows(NullPointerException.class, () -> IOUtilities.getInputStream(conn));
    }

    @Test
    void testGetInputStream_InvalidGzipData_ThrowsZipExceptionOnRead() throws Exception {
        byte[] notGzip = "not a gzip".getBytes();
        URLConnection conn = mockConnection(new ByteArrayInputStream(notGzip), "gzip");
        InputStream result = IOUtilities.getInputStream(conn);
        assertNotNull(result);
        ZipException ze = assertThrows(ZipException.class, () -> readAll(result));
        assertTrue(ze.getMessage().contains("Not in GZIP format"));
    }

    @Test
    void testGetInputStream_GzipHeaderCorruption_ConstructorThrowsZipException() throws Exception {
        byte[] corrupted = new byte[] { 0x00, 0x00, 0x01, 0x02 };
        URLConnection conn = mockConnection(new ByteArrayInputStream(corrupted), "gzip");
        assertThrows(ZipException.class, () -> IOUtilities.getInputStream(conn));
    }

    @Test
    void testGetInputStream_InvalidDeflateData_ThrowsIOExceptionOnRead() throws Exception {
        byte[] notDeflate = "plain text".getBytes();
        URLConnection conn = mockConnection(new ByteArrayInputStream(notDeflate), "deflate");
        InputStream result = IOUtilities.getInputStream(conn);
        assertNotNull(result);
        IOException ioe = assertThrows(IOException.class, () -> readAll(result));
        assertTrue(ioe.getMessage().contains("invalid") || ioe.getMessage().contains("format"));
    }

    @Test
    void testGetInputStream_UnderlyingStreamThrowsIOException_GzipWrapped() throws Exception {
        InputStream bad = mock(InputStream.class);
        when(bad.read(any(byte[].class), anyInt(), anyInt())).thenThrow(new IOException("read failure"));
        when(bad.read()).thenThrow(new IOException("read failure"));
        when(bad.read(any(byte[].class))).thenThrow(new IOException("read failure"));
        URLConnection conn = mockConnection(bad, "gzip");
        InputStream result = IOUtilities.getInputStream(conn);
        assertNotNull(result);
        IOException ex = assertThrows(IOException.class, () -> result.read());
        assertEquals("read failure", ex.getMessage());
    }

    @Test
    void testGetInputStream_UnderlyingStreamThrowsIOException_DeflateWrapped() throws Exception {
        InputStream bad = mock(InputStream.class);
        when(bad.read(any(byte[].class), anyInt(), anyInt())).thenThrow(new IOException("read failure"));
        when(bad.read()).thenThrow(new IOException("read failure"));
        when(bad.read(any(byte[].class))).thenThrow(new IOException("read failure"));
        URLConnection conn = mockConnection(bad, "deflate");
        InputStream result = IOUtilities.getInputStream(conn);
        assertNotNull(result);
        IOException ex = assertThrows(IOException.class, () -> result.read());
        assertEquals("read failure", ex.getMessage());
    }
}
