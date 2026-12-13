package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.net.URLConnection;
import java.util.zip.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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

    @Test
    void testGetInputStream_NoEncoding_ReturnsBufferedStream() throws Exception {
        // Arrange – a plain (uncompressed) stream
        URLConnection conn = mock(URLConnection.class);
        when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(ORIGINAL));
        when(conn.getContentEncoding()).thenReturn(null);
        // Act
        InputStream result = IOUtilities.getInputStream(conn);
        // Assert – the stream should be a BufferedInputStream and return the original bytes unchanged
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream, "Result should be a BufferedInputStream");
        byte[] read = readAll(result);
        assertArrayEquals(ORIGINAL, read, "Bytes read must match the original payload");
    }

    @Test
    void testGetInputStream_GzipEncoding_ReturnsGzipWrappedBufferedStream() throws Exception {
        // Arrange – gzip‑compressed data
        byte[] gzipped = gzipCompress(ORIGINAL);
        URLConnection conn = mock(URLConnection.class);
        when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(gzipped));
        when(conn.getContentEncoding()).thenReturn("gzip");
        // Act
        InputStream result = IOUtilities.getInputStream(conn);
        // Assert – the returned stream must decompress to the original payload
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream, "Result should be a BufferedInputStream");
        byte[] read = readAll(result);
        assertArrayEquals(ORIGINAL, read, "Decompressed bytes must equal the original payload");
    }

    @Test
    void testGetInputStream_DeflateEncoding_ReturnsInflaterWrappedBufferedStream() throws Exception {
        // Arrange – deflate‑compressed data
        byte[] deflated = deflateCompress(ORIGINAL);
        URLConnection conn = mock(URLConnection.class);
        when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(deflated));
        when(conn.getContentEncoding()).thenReturn("deflate");
        // Act
        InputStream result = IOUtilities.getInputStream(conn);
        // Assert – the returned stream must decompress to the original payload
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream, "Result should be a BufferedInputStream");
        byte[] read = readAll(result);
        assertArrayEquals(ORIGINAL, read, "Decompressed bytes must equal the original payload");
    }

    @Test
    void testGetInputStream_UnknownEncoding_TreatedAsPlain() throws Exception {
        // Arrange – unknown encoding, but we still provide raw data
        URLConnection conn = mock(URLConnection.class);
        when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(ORIGINAL));
        when(conn.getContentEncoding()).thenReturn("unknown-encoding");
        // Act
        InputStream result = IOUtilities.getInputStream(conn);
        // Assert – should behave like the no‑encoding case
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream, "Result should be a BufferedInputStream");
        byte[] read = readAll(result);
        assertArrayEquals(ORIGINAL, read, "Bytes read must match the original payload");
    }

    @ParameterizedTest(name = "Encoding ''{0}'' (case‑insensitive) should be treated as GZIP")
    @CsvSource({ "gzip", "x-gzip", "GzIp", "X-GZIP" })
    void testGetInputStream_GzipVariations(String encoding) throws Exception {
        byte[] gzipped = gzipCompress(ORIGINAL);
        URLConnection conn = mockConnection(new ByteArrayInputStream(gzipped), encoding);
        InputStream result = IOUtilities.getInputStream(conn);
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream, "Result must be BufferedInputStream");
        // The underlying stream is a GZIPInputStream – we verify by reading the decompressed bytes
        assertArrayEquals(ORIGINAL, readAll(result));
    }

    @ParameterizedTest(name = "Encoding ''{0}'' (case‑insensitive) should be treated as DEFLATE")
    @CsvSource({ "deflate", "DeFlAtE" })
    void testGetInputStream_DeflateVariations(String encoding) throws Exception {
        byte[] deflated = deflateCompress(ORIGINAL);
        URLConnection conn = mockConnection(new ByteArrayInputStream(deflated), encoding);
        InputStream result = IOUtilities.getInputStream(conn);
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream, "Result must be BufferedInputStream");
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
        // Provide gzip‑compressed payload but with surrounding spaces in the header.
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
        // Data that is not a valid gzip stream
        byte[] notGzip = "not a gzip".getBytes();
        URLConnection conn = mockConnection(new ByteArrayInputStream(notGzip), "gzip");
        InputStream result = IOUtilities.getInputStream(conn);
        assertNotNull(result);
        // The exception is thrown when we attempt to read
        ZipException ze = assertThrows(ZipException.class, () -> readAll(result));
        assertTrue(ze.getMessage().contains("Not in GZIP format") || ze.getMessage().contains("invalid GZIP header"));
    }

    @Test
    void testGetInputStream_GzipHeaderCorruption_ConstructorThrowsZipException() throws Exception {
        // First two bytes are not the GZIP magic number (0x1f,0x8b)
        byte[] corrupted = new byte[] { 0x00, 0x00, 0x01, 0x02 };
        URLConnection conn = mockConnection(new ByteArrayInputStream(corrupted), "gzip");
        // The GZIPInputStream constructor validates the header immediately
        assertThrows(ZipException.class, () -> IOUtilities.getInputStream(conn));
    }

    @Test
    void testGetInputStream_InvalidDeflateData_ThrowsIOExceptionOnRead() throws Exception {
        // Provide plain text but claim "deflate"
        byte[] notDeflate = "plain text".getBytes();
        URLConnection conn = mockConnection(new ByteArrayInputStream(notDeflate), "deflate");
        InputStream result = IOUtilities.getInputStream(conn);
        assertNotNull(result);
        // InflaterInputStream reads the data lazily; an invalid stream results in an IOException
        IOException ioe = assertThrows(IOException.class, () -> readAll(result));
        // The exact message may vary (DataFormatException wrapped in IOException)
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
