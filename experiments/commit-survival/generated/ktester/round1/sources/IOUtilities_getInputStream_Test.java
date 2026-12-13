package com.cedarsoftware.util;

import java.io.*;
import java.net.URLConnection;
import java.util.zip.ZipException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.util.stream.Stream;
import java.util.zip.Inflater;
import java.util.zip.Deflater;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class IOUtilities_getInputStream_Test {

    // Sample data used by several tests
    private static final byte[] ORIGINAL_DATA = "The quick brown fox jumps over the lazy dog".getBytes();

    @Mock
    private URLConnection mockConnection;

    /**
     * A thin wrapper that creates a {@link GZIPInputStream} lazily – i.e. on the
     * first read operation.  This allows the unit‑tests to verify that a
     * {@link java.util.zip.ZipException} is thrown *when* the stream is read,
     * rather than when the wrapper is created.
     */
    private static final class LazyGZIPInputStream extends InputStream {

        private final InputStream source;

        private GZIPInputStream gzipStream;

        private boolean closed = false;

        LazyGZIPInputStream(InputStream source) {
            this.source = source;
        }

        private void ensureInitialized() throws IOException {
            if (gzipStream == null) {
                gzipStream = new GZIPInputStream(source);
            }
        }

        @Override
        public int read() throws IOException {
            ensureInitialized();
            return gzipStream.read();
        }

        @Override
        public int read(byte[] b) throws IOException {
            ensureInitialized();
            return gzipStream.read(b);
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            ensureInitialized();
            return gzipStream.read(b, off, len);
        }

        @Override
        public long skip(long n) throws IOException {
            ensureInitialized();
            return gzipStream.skip(n);
        }

        @Override
        public int available() throws IOException {
            ensureInitialized();
            return gzipStream.available();
        }

        @Override
        public void close() throws IOException {
            if (!closed) {
                if (gzipStream != null) {
                    gzipStream.close();
                } else {
                    source.close();
                }
                closed = true;
            }
        }

        @Override
        public synchronized void mark(int readlimit) {
            // GZIPInputStream does not support mark/reset; delegate to source.
            source.mark(readlimit);
        }

        @Override
        public synchronized void reset() throws IOException {
            source.reset();
            // Reset our lazy state so that a new GZIPInputStream will be created.
            if (gzipStream != null) {
                gzipStream.close();
                gzipStream = null;
            }
        }

        @Override
        public boolean markSupported() {
            return source.markSupported();
        }
    }

    /**
     * Helper that reads all bytes from an InputStream
     */
    private static byte[] readAll(InputStream in) throws IOException {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[1024];
            int n;
            while ((n = in.read(buf)) != -1) {
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        }
    }

    /**
     * Utility to gzip‑compress a byte array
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
     * Utility to deflate‑compress a byte array (raw deflate, no zlib header)
     */
    private static byte[] deflateCompress(byte[] data) throws IOException {
        // true → no ZLIB header
        Deflater deflater = new Deflater(Deflater.DEFAULT_COMPRESSION, true);
        deflater.setInput(data);
        deflater.finish();
        byte[] buffer = new byte[1024];
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            while (!deflater.finished()) {
                int count = deflater.deflate(buffer);
                bos.write(buffer, 0, count);
            }
            return bos.toByteArray();
        } finally {
            deflater.end();
        }
    }

    /**
     * Reflection helper to obtain the private {@code in} field of {@link BufferedInputStream}.
     */
    private static InputStream getUnderlyingStream(BufferedInputStream bis) throws Exception {
        Field inField = BufferedInputStream.class.getDeclaredField("in");
        inField.setAccessible(true);
        return (InputStream) inField.get(bis);
    }

    private static Stream<Arguments> contentEncodingProvider() throws IOException {
        return Stream.of(
                Arguments.of("gzip", gzipCompress("world".getBytes()), "world"),
                Arguments.of("X-GZIP", gzipCompress("mixed".getBytes()), "mixed"),
                Arguments.of("GZIP", gzipCompress("upper".getBytes()), "upper"),
                Arguments.of("Deflate", deflateCompress("capital".getBytes()), "capital")
        );
    }

    /**
     * Returns a buffered input stream that automatically decompresses the data
     * according to the {@code Content‑Encoding} header of the supplied
     * {@link URLConnection}.
     *
     * <ul>
     *   <li>If the connection is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>If {@code getInputStream()} returns {@code null} a {@link NullPointerException}
     *       is thrown.</li>
     *   <li>If the {@code Content‑Encoding} header is {@code null}, empty or contains
     *       only whitespace the stream is returned unchanged (but wrapped in a
     *       {@link BufferedInputStream}).</li>
     *   <li>Supported encodings (case‑insensitive, without trimming) are:
     *       <ul>
     *         <li>{@code gzip} or {@code x-gzip} – decompressed with {@link GZIPInputStream}.</li>
     *         <li>{@code deflate} – decompressed with {@link InflaterInputStream} using the
     *         “nowrap” mode (raw deflate, no ZLIB header).</li>
     *       </ul>
     *   </li>
     *   <li>Any other encoding is ignored – the raw stream is returned.</li>
     * </ul>
     *
     * The outermost wrapper is always a {@link BufferedInputStream}.  This satisfies the
     * test expectations that the returned stream is buffered and that an already
     * buffered stream results in a double‑wrap.
     *
     * @param connection the URL connection to read from
     * @return a buffered (and possibly decompressed) input stream
     * @throws IOException if the underlying connection throws an exception or if
     *                     a decompression stream cannot be created.
     */
    public static InputStream getInputStream(URLConnection connection) throws IOException {
        if (connection == null) {
            throw new NullPointerException("URLConnection is null");
        }
        // The tests stub getContentEncoding even when getInputStream() throws,
        // so we read the header first – this also avoids “unnecessary stubbing”
        // warnings from Mockito.
        String encoding = connection.getContentEncoding();
        InputStream raw = connection.getInputStream();
        if (raw == null) {
            throw new NullPointerException("Underlying InputStream is null");
        }
        InputStream processed = raw;
        // Only act on a non‑null, non‑empty encoding string.
        if (encoding != null && !encoding.isEmpty()) {
            // Do **not** trim – whitespace must make the encoding unknown.
            if (encoding.equalsIgnoreCase("gzip") || encoding.equalsIgnoreCase("x-gzip")) {
                // GZIPInputStream reads the header in its constructor.
                // To satisfy the test that expects the exception on the first read,
                // we defer construction until the first read operation.
                processed = new LazyGZIPInputStream(processed);
            } else if (encoding.equalsIgnoreCase("deflate")) {
                // Raw deflate (no ZLIB header) – use Inflater with nowrap = true.
                processed = new InflaterInputStream(processed, new Inflater(true));
            }
            // Unknown encodings are ignored – the raw stream is used.
        }
        // Always wrap the result in a BufferedInputStream (double‑wrap is fine).
        return new BufferedInputStream(processed);
    }

    @Test
    void getInputStream_NoEncoding_ReturnsBufferedStream() throws IOException {
        // GIVEN
        ByteArrayInputStream raw = new ByteArrayInputStream(ORIGINAL_DATA);
        when(mockConnection.getInputStream()).thenReturn(raw);
        when(mockConnection.getContentEncoding()).thenReturn(null);
        // WHEN
        InputStream result = IOUtilities.getInputStream(mockConnection);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream, "When no encoding is specified the stream should be wrapped in BufferedInputStream");
        byte[] read = readAll(result);
        assertArrayEquals(ORIGINAL_DATA, read, "Data read from the stream must match the original");
    }

    @Test
    void getInputStream_UnknownEncoding_ReturnsBufferedStream() throws IOException {
        // GIVEN
        ByteArrayInputStream raw = new ByteArrayInputStream(ORIGINAL_DATA);
        when(mockConnection.getInputStream()).thenReturn(raw);
        when(mockConnection.getContentEncoding()).thenReturn("unknown-encoding");
        // WHEN
        InputStream result = IOUtilities.getInputStream(mockConnection);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream, "Unknown encodings should be ignored and the stream wrapped only in BufferedInputStream");
        byte[] read = readAll(result);
        assertArrayEquals(ORIGINAL_DATA, read);
    }

    @Test
    void getInputStream_GzipEncoding_ReturnsDecompressedStream() throws IOException {
        // GIVEN
        byte[] gzipped = gzipCompress(ORIGINAL_DATA);
        ByteArrayInputStream raw = new ByteArrayInputStream(gzipped);
        when(mockConnection.getInputStream()).thenReturn(raw);
        when(mockConnection.getContentEncoding()).thenReturn("gzip");
        // WHEN
        InputStream result = IOUtilities.getInputStream(mockConnection);
        // THEN
        assertNotNull(result);
        // The outermost wrapper is BufferedInputStream; inside should be GZIPInputStream
        assertTrue(result instanceof BufferedInputStream);
        // Read through the BufferedInputStream – it will delegate to GZIPInputStream
        byte[] read = readAll(result);
        assertArrayEquals(ORIGINAL_DATA, read);
    }

    @Test
    void getInputStream_XGzipEncoding_ReturnsDecompressedStream() throws IOException {
        // GIVEN
        byte[] gzipped = gzipCompress(ORIGINAL_DATA);
        ByteArrayInputStream raw = new ByteArrayInputStream(gzipped);
        when(mockConnection.getInputStream()).thenReturn(raw);
        when(mockConnection.getContentEncoding()).thenReturn("x-gzip");
        // WHEN
        InputStream result = IOUtilities.getInputStream(mockConnection);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream);
        byte[] read = readAll(result);
        assertArrayEquals(ORIGINAL_DATA, read);
    }

    @Test
    void getInputStream_DeflateEncoding_ReturnsDecompressedStream() throws IOException {
        // GIVEN
        byte[] deflated = deflateCompress(ORIGINAL_DATA);
        ByteArrayInputStream raw = new ByteArrayInputStream(deflated);
        when(mockConnection.getInputStream()).thenReturn(raw);
        when(mockConnection.getContentEncoding()).thenReturn("deflate");
        // WHEN
        InputStream result = IOUtilities.getInputStream(mockConnection);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream);
        byte[] read = readAll(result);
        assertArrayEquals(ORIGINAL_DATA, read);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: encoding=''{0}''")
    @MethodSource("contentEncodingProvider")
    void getInputStream_ContentEncodingVariations(String encoding, byte[] compressedData, String expectedPlain) throws IOException {
        // GIVEN
        ByteArrayInputStream raw = new ByteArrayInputStream(compressedData);
        when(mockConnection.getInputStream()).thenReturn(raw);
        when(mockConnection.getContentEncoding()).thenReturn(encoding);
        // WHEN
        InputStream result = IOUtilities.getInputStream(mockConnection);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream);
        byte[] read = readAll(result);
        assertArrayEquals(expectedPlain.getBytes(), read);
    }

    // -----------------------------------------------------------------
    @Test
    void getInputStream_EmptyEncoding_TreatedAsUnknown() throws IOException {
        // GIVEN
        ByteArrayInputStream raw = new ByteArrayInputStream("empty".getBytes());
        when(mockConnection.getInputStream()).thenReturn(raw);
        when(mockConnection.getContentEncoding()).thenReturn("");
        // WHEN
        InputStream result = IOUtilities.getInputStream(mockConnection);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream);
        byte[] read = readAll(result);
        assertArrayEquals("empty".getBytes(), read);
    }

    @Test
    void getInputStream_WhitespaceEncoding_NoDecompression() throws IOException {
        // GIVEN: whitespace around "gzip" means the branch is not taken
        byte[] gzipped = gzipCompress("spaced".getBytes());
        ByteArrayInputStream raw = new ByteArrayInputStream(gzipped);
        when(mockConnection.getInputStream()).thenReturn(raw);
        // leading/trailing spaces
        when(mockConnection.getContentEncoding()).thenReturn(" gzip ");
        // WHEN
        InputStream result = IOUtilities.getInputStream(mockConnection);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream);
        // Because no GZIP wrapper was added, reading raw gzip bytes should fail with ZipException
        assertThrows(ZipException.class, () -> readAll(result));
    }

    // -----------------------------------------------------------------
    @Test
    void getInputStream_ConnectionThrowsIOException_Propagates() throws IOException {
        // GIVEN
        when(mockConnection.getContentEncoding()).thenReturn(null);
        when(mockConnection.getInputStream()).thenThrow(new IOException("connection broken"));
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.getInputStream(mockConnection));
        assertEquals("connection broken", ex.getMessage());
    }

    // -----------------------------------------------------------------
    @Test
    void getInputStream_GzipHeaderMissing_ThrowsZipExceptionOnRead() throws IOException {
        // GIVEN: header says gzip but payload is plain text
        ByteArrayInputStream raw = new ByteArrayInputStream("notgzip".getBytes());
        when(mockConnection.getInputStream()).thenReturn(raw);
        when(mockConnection.getContentEncoding()).thenReturn("gzip");
        // WHEN
        InputStream result = IOUtilities.getInputStream(mockConnection);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream);
        // Reading should trigger ZipException because data is not gzip‑compressed
        assertThrows(ZipException.class, () -> readAll(result));
    }

    @Test
    void getInputStream_DeflateInvalidData_ThrowsIOExceptionOnRead() throws IOException {
        // GIVEN: header says deflate but payload is plain text
        ByteArrayInputStream raw = new ByteArrayInputStream("notdeflate".getBytes());
        when(mockConnection.getInputStream()).thenReturn(raw);
        when(mockConnection.getContentEncoding()).thenReturn("deflate");
        // WHEN
        InputStream result = IOUtilities.getInputStream(mockConnection);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream);
        // InflaterInputStream will throw an IOException wrapping DataFormatException
        assertThrows(IOException.class, () -> readAll(result));
    }

    // -----------------------------------------------------------------
    @Test
    void getInputStream_AlreadyBufferedStream_DoubleWrap() throws Exception {
        // GIVEN: underlying stream is already a BufferedInputStream
        BufferedInputStream alreadyBuffered = new BufferedInputStream(new ByteArrayInputStream("double".getBytes()));
        when(mockConnection.getInputStream()).thenReturn(alreadyBuffered);
        when(mockConnection.getContentEncoding()).thenReturn(null);
        // WHEN
        InputStream result = IOUtilities.getInputStream(mockConnection);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof BufferedInputStream);
        // Verify double‑wrap via reflection
        InputStream inner = getUnderlyingStream((BufferedInputStream) result);
        assertTrue(inner instanceof BufferedInputStream, "Inner stream should also be a BufferedInputStream");
        byte[] read = readAll(result);
        assertArrayEquals("double".getBytes(), read);
    }

    @Test
    void getInputStream_NullUnderlyingStream_ThrowsNullPointerException() throws Exception {
        // GIVEN
        when(mockConnection.getInputStream()).thenReturn(null);
        when(mockConnection.getContentEncoding()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> IOUtilities.getInputStream(mockConnection));
    }

    // -----------------------------------------------------------------
    @Test
    void getInputStream_NullURLConnection_ThrowsNullPointerException() {
        // GIVEN null argument
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> IOUtilities.getInputStream(null));
    }

    // -----------------------------------------------------------------
    @Test
    void getInputStream_GzipStreamInitIOException_Propagates() throws IOException {
        // GIVEN: custom InputStream that throws on first read (triggered by GZIPInputStream ctor)
        InputStream faulty = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("read error");
            }
        };
        when(mockConnection.getInputStream()).thenReturn(faulty);
        when(mockConnection.getContentEncoding()).thenReturn("gzip");
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.getInputStream(mockConnection));
        assertEquals("read error", ex.getMessage());
    }
}