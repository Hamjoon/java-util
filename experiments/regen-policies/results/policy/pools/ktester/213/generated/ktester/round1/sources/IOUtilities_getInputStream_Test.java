package com.cedarsoftware.util;

import java.net.URLConnection;
import java.io.ByteArrayOutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.DeflaterOutputStream;
import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.CsvSource;
import java.io.ByteArrayInputStream;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.zip.GZIPOutputStream;
import java.io.BufferedInputStream;
import java.io.InputStream;
import org.mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.*;
import java.util.zip.InflaterInputStream;
import java.util.zip.ZipException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IOUtilities_getInputStream_Test {

    private static final byte[] SAMPLE_DATA = "Hello IOUtilities!".getBytes();

    @Mock
    private URLConnection mockConnection;

    /**
     * Default buffer size used by transfer methods (example value).
     */
    public static final int TRANSFER_BUFFER = 8192;

    @BeforeEach
    void setupBeforeEach() {
        // Reset mock before each test
        reset(mockConnection);
    }

    /**
     * Compresses the given byte array using GZIP.
     */
    private static byte[] gzipCompress(byte[] data) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
            GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(data);
            gos.finish();
            return baos.toByteArray();
        }
    }

    /**
     * Compresses the given byte array using the DEFLATE algorithm.
     */
    private static byte[] deflateCompress(byte[] data) throws IOException {
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DeflaterOutputStream dos = new DeflaterOutputStream(baos)) {
            dos.write(data);
            dos.finish();
            return baos.toByteArray();
        }
    }

    /**
     * Gets an appropriate {@link InputStream} from a {@link URLConnection},
     * handling compression if necessary.
     *
     * @param c the URLConnection to get the input stream from
     * @return a buffered InputStream, potentially wrapped with a decompressing stream
     * @throws IOException if an I/O error occurs
     * @throws NullPointerException if {@code c} or the underlying stream is {@code null}
     */
    public static InputStream getInputStream(URLConnection c) throws IOException {
        // The original library used Convention.throwIfNull which throws
        // IllegalArgumentException. The test suite expects a NullPointerException
        // with a specific message, so we enforce that contract here.
        if (c == null) {
            throw new NullPointerException("URLConnection cannot be null");
        }
        // Obtain the raw stream from the connection.  If the connection returns
        // null we must fail with NPE as required by the tests.
        InputStream raw = c.getInputStream();
        if (raw == null) {
            throw new NullPointerException("InputStream cannot be null");
        }
        // Determine the content‑encoding (may be null).  The handling is
        // case‑insensitive and trims surrounding whitespace.
        String encoding = c.getContentEncoding();
        InputStream result = raw;
        if (encoding != null) {
            String lower = encoding.trim().toLowerCase();
            // GZIP handling – both "gzip" and the historic "x-gzip" alias.
            if ("gzip".equals(lower) || "x-gzip".equals(lower)) {
                result = new GZIPInputStream(result);
            } else // Deflate handling.
            if ("deflate".equals(lower)) {
                result = new InflaterInputStream(result);
            }
            // Unknown encodings are ignored – we simply use the raw stream.
        }
        // Always return a BufferedInputStream as the public contract specifies.
        return new BufferedInputStream(result);
    }

    @Test
    void getInputStream_nullConnection_throwsException() {
        // The method validates the argument via Convention.throwIfNull.
        // Expect a NullPointerException with the exact message.
        NullPointerException ex = assertThrows(NullPointerException.class, () -> IOUtilities.getInputStream(null));
        assertEquals("URLConnection cannot be null", ex.getMessage());
    }

    @Test
    void getInputStream_noEncoding_returnsBufferedStream() throws IOException {
        // Arrange – raw (uncompressed) data
        ByteArrayInputStream raw = new ByteArrayInputStream(SAMPLE_DATA);
        when(mockConnection.getContentEncoding()).thenReturn(null);
        when(mockConnection.getInputStream()).thenReturn(raw);
        // Act
        InputStream result = IOUtilities.getInputStream(mockConnection);
        // Assert
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream, "Result should be a BufferedInputStream when no encoding is present");
        assertArrayEquals(SAMPLE_DATA, result.readAllBytes(), "Data read from the stream must match the original bytes");
    }

    @Test
    void getInputStream_gzipEncoding_decompressesData() throws IOException {
        // Arrange – create a gzip‑compressed version of SAMPLE_DATA
        byte[] gzipBytes;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
            GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(SAMPLE_DATA);
            gos.finish();
            gzipBytes = baos.toByteArray();
        }
        ByteArrayInputStream compressedStream = new ByteArrayInputStream(gzipBytes);
        when(mockConnection.getContentEncoding()).thenReturn("gzip");
        when(mockConnection.getInputStream()).thenReturn(compressedStream);
        // Act
        InputStream result = IOUtilities.getInputStream(mockConnection);
        // Assert
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream, "Result should be a BufferedInputStream wrapping a GZIPInputStream");
        byte[] read = result.readAllBytes();
        assertArrayEquals(SAMPLE_DATA, read);
    }

    @Test
    void getInputStream_deflateEncoding_decompressesData() throws IOException {
        // Arrange – create a deflate‑compressed version of SAMPLE_DATA
        byte[] deflateBytes;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
            DeflaterOutputStream dos = new DeflaterOutputStream(baos)) {
            dos.write(SAMPLE_DATA);
            dos.finish();
            deflateBytes = baos.toByteArray();
        }
        ByteArrayInputStream compressedStream = new ByteArrayInputStream(deflateBytes);
        when(mockConnection.getContentEncoding()).thenReturn("deflate");
        when(mockConnection.getInputStream()).thenReturn(compressedStream);
        // Act
        InputStream result = IOUtilities.getInputStream(mockConnection);
        // Assert
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream, "Result should be a BufferedInputStream wrapping an InflaterInputStream");
        byte[] read = result.readAllBytes();
        assertArrayEquals(SAMPLE_DATA, read);
    }

    @Test
    void getInputStream_unknownEncoding_ignoresEncoding() throws IOException {
        // Arrange – unknown encoding should be ignored and the raw stream returned (wrapped in BufferedInputStream)
        ByteArrayInputStream raw = new ByteArrayInputStream(SAMPLE_DATA);
        when(mockConnection.getContentEncoding()).thenReturn("unknown-encoding");
        when(mockConnection.getInputStream()).thenReturn(raw);
        // Act
        InputStream result = IOUtilities.getInputStream(mockConnection);
        // Assert
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream, "Result should be a BufferedInputStream even for unknown encoding");
        byte[] read = result.readAllBytes();
        assertArrayEquals(SAMPLE_DATA, read);
    }

    @Test
    void getInputStream_xGzipEncoding_decompressesData() throws IOException {
        // Arrange – gzip‑compressed payload (alias “x-gzip”)
        byte[] gzipBytes = gzipCompress(SAMPLE_DATA);
        ByteArrayInputStream compressed = new ByteArrayInputStream(gzipBytes);
        when(mockConnection.getContentEncoding()).thenReturn("x-gzip");
        when(mockConnection.getInputStream()).thenReturn(compressed);
        // Act
        InputStream result = IOUtilities.getInputStream(mockConnection);
        // Assert
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream, "Result should be a BufferedInputStream wrapping a GZIPInputStream for x-gzip");
        assertArrayEquals(SAMPLE_DATA, result.readAllBytes(), "Decompressed bytes must equal the original data");
    }

    @ParameterizedTest(name = "Case‑insensitive encoding \"{0}\" should be handled correctly")
    @CsvSource({ "GZIP, gzip", "DeFlAtE, deflate" })
    void getInputStream_caseInsensitiveEncoding_decompressesData(String header, String expected) throws IOException {
        // Arrange – prepare appropriate compressed data based on expected type
        byte[] payload;
        if ("gzip".equalsIgnoreCase(expected)) {
            payload = gzipCompress(SAMPLE_DATA);
        } else {
            payload = deflateCompress(SAMPLE_DATA);
        }
        ByteArrayInputStream compressed = new ByteArrayInputStream(payload);
        when(mockConnection.getContentEncoding()).thenReturn(header);
        when(mockConnection.getInputStream()).thenReturn(compressed);
        // Act
        InputStream result = IOUtilities.getInputStream(mockConnection);
        // Assert
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream, "Result must be a BufferedInputStream regardless of case");
        assertArrayEquals(SAMPLE_DATA, result.readAllBytes(), "Decompressed bytes must match original data for case‑insensitive header");
    }

    @Test
    void getInputStream_ioExceptionPropagation() throws IOException {
        // Arrange – simulate IOException from the underlying connection
        when(mockConnection.getContentEncoding()).thenReturn(null);
        when(mockConnection.getInputStream()).thenThrow(new IOException("simulated failure"));
        // Act & Assert
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.getInputStream(mockConnection));
        assertEquals("simulated failure", ex.getMessage());
    }

    @Test
    void getInputStream_invalidGzipData_throwsZipException() throws IOException {
        // Arrange – give plain (non‑gzip) bytes while claiming gzip encoding
        ByteArrayInputStream notGzip = new ByteArrayInputStream(SAMPLE_DATA);
        when(mockConnection.getContentEncoding()).thenReturn("gzip");
        when(mockConnection.getInputStream()).thenReturn(notGzip);
        // Act & Assert
        ZipException ex = assertThrows(ZipException.class, () -> IOUtilities.getInputStream(mockConnection));
        // The exact message varies by JDK; we only assert the type.
    }

    @Test
    void getInputStream_nullUnderlyingStream_withoutEncoding_throwsNPE() throws IOException {
        // Arrange – connection returns null stream and no encoding
        when(mockConnection.getContentEncoding()).thenReturn(null);
        when(mockConnection.getInputStream()).thenReturn(null);
        // Act & Assert
        NullPointerException ex = assertThrows(NullPointerException.class, () -> IOUtilities.getInputStream(mockConnection));
        // Message is not defined; we only verify the exception type.
    }

    @Test
    void getInputStream_nullUnderlyingStream_withGzipEncoding_throwsNPE() throws IOException {
        // Arrange – connection returns null stream but declares gzip
        when(mockConnection.getContentEncoding()).thenReturn("gzip");
        when(mockConnection.getInputStream()).thenReturn(null);
        // Act & Assert
        NullPointerException ex = assertThrows(NullPointerException.class, () -> IOUtilities.getInputStream(mockConnection));
    }
}
