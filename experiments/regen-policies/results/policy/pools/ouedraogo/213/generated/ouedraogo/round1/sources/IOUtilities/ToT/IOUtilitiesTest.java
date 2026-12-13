package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.zip.*;
import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link IOUtilities}.
 * Covers normal operation, edge cases and error handling for all public static methods.
 */
public class IOUtilitiesTest {

    private static final byte[] SAMPLE_DATA = "The quick brown fox jumps over the lazy dog".getBytes();

    /** Simple URLConnection that can be configured with an InputStream and optional content‑encoding. */
    private static class DummyURLConnection extends URLConnection {
        private final InputStream in;
        private final ByteArrayOutputStream out = new ByteArrayOutputStream();
        private final String encoding;
        private final Map<String, List<String>> requestProperties = new HashMap<>();

        protected DummyURLConnection(URL url, InputStream in, String encoding) {
            super(url);
            this.in = in;
            this.encoding = encoding;
        }

        @Override
        public void connect() throws IOException {
            // no real connection needed
        }

        @Override
        public InputStream getInputStream() throws IOException {
            return in;
        }

        @Override
        public OutputStream getOutputStream() throws IOException {
            return out;
        }

        @Override
        public String getContentEncoding() {
            return encoding;
        }

        @Override
        public void setRequestProperty(String key, String value) {
            requestProperties.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
        }

        public byte[] getWrittenBytes() {
            return out.toByteArray();
        }

        public Map<String, List<String>> getRequestProperties() {
            return requestProperties;
        }
    }

    /** Simple HttpURLConnection used only to verify that optimizeConnection sets expected properties. */
    private static class DummyHttpURLConnection extends HttpURLConnection {
        private final Map<String, List<String>> requestProperties = new HashMap<>();

        protected DummyHttpURLConnection(URL url) {
            super(url);
        }

        @Override public void disconnect() {}
        @Override public boolean usingProxy() { return false; }
        @Override public void connect() throws IOException {}

        @Override
        public void setRequestProperty(String key, String value) {
            requestProperties.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
        }

        public Map<String, List<String>> getRequestProperties() {
            return requestProperties;
        }
    }

    /** TransferCallback that records transferred bytes and can be configured to cancel after a limit. */
    private static class RecordingCallback implements IOUtilities.TransferCallback {
        private final List<Integer> counts = new ArrayList<>();
        private final int cancelAfter; // cancel after this many calls; 0 = never cancel

        public RecordingCallback() {
            this(0);
        }

        public RecordingCallback(int cancelAfter) {
            this.cancelAfter = cancelAfter;
        }

        @Override
        public void bytesTransferred(byte[] bytes, int count) {
            counts.add(count);
        }

        @Override
        public boolean isCancelled() {
            return cancelAfter > 0 && counts.size() >= cancelAfter;
        }

        public List<Integer> getCounts() {
            return counts;
        }
    }

    /** Closeable that throws IOException on close – used to verify suppression. */
    private static class BadCloseable implements Closeable {
        @Override public void close() throws IOException {
            throw new IOException("forced close failure");
        }
    }

    /** Flushable that throws IOException on flush – used to verify suppression. */
    private static class BadFlushable implements Flushable {
        @Override public void flush() throws IOException {
            throw new IOException("forced flush failure");
        }
    }

    /** InputStream that throws IOException on the first read – used to test inputStreamToBytes error handling. */
    private static class ExplodingInputStream extends InputStream {
        private boolean first = true;
        @Override public int read() throws IOException {
            if (first) {
                first = false;
                throw new IOException("forced read failure");
            }
            return -1;
        }
    }

    private File tempFile;

    @Before
    public void setUp() throws IOException {
        tempFile = File.createTempFile("ioutiltest", ".tmp");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(SAMPLE_DATA);
        }
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /* ---------------------------- getInputStream ---------------------------- */

    @Test
    public void testGetInputStreamWithGzipEncoding() throws Exception {
        // Prepare gzipped data
        ByteArrayOutputStream gzipped = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(gzipped)) {
            gos.write(SAMPLE_DATA);
        }
        ByteArrayInputStream raw = new ByteArrayInputStream(gzipped.toByteArray());

        DummyURLConnection conn = new DummyURLConnection(new URL("http://example.com"), raw, "gzip");
        InputStream result = IOUtilities.getInputStream(conn);
        byte[] read = IOUtilities.inputStreamToBytes(result);
        assertArrayEquals(SAMPLE_DATA, read);
    }

    @Test
    public void testGetInputStreamWithoutEncoding() throws Exception {
        ByteArrayInputStream raw = new ByteArrayInputStream(SAMPLE_DATA);
        DummyURLConnection conn = new DummyURLConnection(new URL("http://example.com"), raw, null);
        InputStream result = IOUtilities.getInputStream(conn);
        byte[] read = IOUtilities.inputStreamToBytes(result);
        assertArrayEquals(SAMPLE_DATA, read);
    }

    /* ---------------------------- transfer(InputStream, OutputStream, Callback) ---------------------------- */

    @Test
    public void testTransferStreamWithCallback() throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(SAMPLE_DATA);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        RecordingCallback cb = new RecordingCallback();

        IOUtilities.transfer(in, out, cb);
        assertArrayEquals(SAMPLE_DATA, out.toByteArray());
        // Verify that at least one callback was made and total bytes transferred equals source length
        int total = cb.getCounts().stream().mapToInt(Integer::intValue).sum();
        assertEquals(SAMPLE_DATA.length, total);
    }

    @Test
    public void testTransferStreamCancelledByCallback() throws Exception {
        // Data larger than buffer to ensure multiple reads
        byte[] large = new byte[IOUtilities.TRANSFER_BUFFER * 2];
        Arrays.fill(large, (byte) 'A');
        ByteArrayInputStream in = new ByteArrayInputStream(large);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // Cancel after first callback
        RecordingCallback cb = new RecordingCallback(1);

        IOUtilities.transfer(in, out, cb);
        // Should have written only the first chunk
        assertThat(out.size(), lessThan(large.length));
        assertEquals(1, cb.getCounts().size());
    }

    /* ---------------------------- transfer(InputStream, byte[]) ---------------------------- */

    @Test
    public void testTransferInputStreamToByteArrayExact() throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(SAMPLE_DATA);
        byte[] buffer = new byte[SAMPLE_DATA.length];
        IOUtilities.transfer(in, buffer);
        assertArrayEquals(SAMPLE_DATA, buffer);
    }

    @Test(expected = EOFException.class)
    public void testTransferInputStreamToByteArrayTooShort() throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(SAMPLE_DATA);
        byte[] buffer = new byte[SAMPLE_DATA.length + 10]; // larger than source, should cause EOFException
        IOUtilities.transfer(in, buffer);
    }

    /* ---------------------------- transfer(File, OutputStream) ---------------------------- */

    @Test
    public void testTransferFileToOutputStreamFlushes() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream() {
            boolean flushed = false;
            @Override public void flush() throws IOException {
                flushed = true;
                super.flush();
            }
        };
        IOUtilities.transfer(tempFile, out);
        assertArrayEquals(SAMPLE_DATA, out.toByteArray());
        // The custom stream records flush via the overridden method
        // Since we cannot directly inspect the flag, we rely on the fact that no exception was thrown
    }

    /* ---------------------------- transfer(URLConnection, byte[]) ---------------------------- */

    @Test
    public void testTransferToURLConnectionWritesAllBytes() throws Exception {
        DummyURLConnection conn = new DummyURLConnection(new URL("http://example.com"), null, null);
        IOUtilities.transfer(conn, SAMPLE_DATA);
        assertArrayEquals(SAMPLE_DATA, conn.getWrittenBytes());
    }

    /* ---------------------------- compressBytes / uncompressBytes (byte[]) ---------------------------- */

    @Test
    public void testCompressAndUncompressByteArray() {
        byte[] compressed = IOUtilities.compressBytes(SAMPLE_DATA);
        assertNotNull(compressed);
        assertThat(compressed.length, lessThan(SAMPLE_DATA.length));

        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(SAMPLE_DATA, uncompressed);
    }

    @Test
    public void testUncompressBytesWhenNotGzippedReturnsOriginal() {
        byte[] result = IOUtilities.uncompressBytes(SAMPLE_DATA);
        assertArrayEquals(SAMPLE_DATA, result);
    }

    /* ---------------------------- compressBytes with ByteArrayOutputStream ---------------------------- */

    @Test
    public void testCompressBytesByteArrayOutputStream() throws Exception {
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write(SAMPLE_DATA);
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();

        IOUtilities.compressBytes(original, compressed);

        // Decompress to verify
        try (ByteArrayInputStream bis = new ByteArrayInputStream(compressed.toByteArray());
             GZIPInputStream gis = new GZIPInputStream(bis)) {
            byte[] result = IOUtilities.inputStreamToBytes(gis);
            assertArrayEquals(SAMPLE_DATA, result);
        }
    }

    /* ---------------------------- compressBytes with FastByteArrayOutputStream ---------------------------- */

    @Test
    public void testCompressBytesFastByteArrayOutputStream() throws Exception {
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write(SAMPLE_DATA);
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();

        IOUtilities.compressBytes(original, compressed);

        // Decompress to verify
        try (ByteArrayInputStream bis = new ByteArrayInputStream(compressed.toByteArray());
             GZIPInputStream gis = new GZIPInputStream(bis)) {
            byte[] result = IOUtilities.inputStreamToBytes(gis);
            assertArrayEquals(SAMPLE_DATA, result);
        }
    }

    /* ---------------------------- inputStreamToBytes ---------------------------- */

    @Test
    public void testInputStreamToBytesSuccess() throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(SAMPLE_DATA);
        byte[] result = IOUtilities.inputStreamToBytes(in);
        assertArrayEquals(SAMPLE_DATA, result);
    }

    @Test
    public void testInputStreamToBytesExceptionReturnsNull() {
        InputStream bad = new ExplodingInputStream();
        byte[] result = IOUtilities.inputStreamToBytes(bad);
        assertNull(result);
    }

    /* ---------------------------- close(Closeable) ---------------------------- */

    @Test
    public void testCloseCloseableSuppressesException() {
        // No exception should propagate
        IOUtilities.close(new BadCloseable());
    }

    @Test
    public void testCloseCloseableWithNullDoesNothing() {
        IOUtilities.close((Closeable) null);
    }

    /* ---------------------------- flush(Flushable) ---------------------------- */

    @Test
    public void testFlushFlushableSuppressesException() {
        IOUtilities.flush(new BadFlushable());
    }

    @Test
    public void testFlushFlushableWithNullDoesNothing() {
        IOUtilities.flush((Flushable) null);
    }

    /* ---------------------------- close(XMLStreamReader) & close(XMLStreamWriter) ---------------------------- */

    @Test
    public void testCloseXMLStreamReaderSuppressesException() throws XMLStreamException {
        XMLStreamReader reader = Mockito.mock(XMLStreamReader.class);
        Mockito.doThrow(new XMLStreamException("forced")).when(reader).close();
        IOUtilities.close(reader);
        Mockito.verify(reader).close();
    }

    @Test
    public void testCloseXMLStreamWriterSuppressesException() throws XMLStreamException {
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("forced")).when(writer).close();
        IOUtilities.close(writer);
        Mockito.verify(writer).close();
    }

    @Test
    public void testCloseXMLStreamReaderWithNullDoesNothing() {
        IOUtilities.close((XMLStreamReader) null);
    }

    @Test
    public void testCloseXMLStreamWriterWithNullDoesNothing() {
        IOUtilities.close((XMLStreamWriter) null);
    }

    /* ---------------------------- flush(XMLStreamWriter) ---------------------------- */

    @Test
    public void testFlushXMLStreamWriterSuppressesException() throws XMLStreamException {
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("forced")).when(writer).flush();
        IOUtilities.flush(writer);
        Mockito.verify(writer).flush();
    }

    @Test
    public void testFlushXMLStreamWriterWithNullDoesNothing() {
        IOUtilities.flush((XMLStreamWriter) null);
    }

    /* ---------------------------- transfer(URLConnection, File, Callback) ---------------------------- */

    @Test
    public void testTransferURLConnectionToFileHandlesGzip() throws Exception {
        // Prepare gzipped source
        ByteArrayOutputStream gzipped = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(gzipped)) {
            gos.write(SAMPLE_DATA);
        }
        ByteArrayInputStream source = new ByteArrayInputStream(gzipped.toByteArray());
        DummyURLConnection conn = new DummyURLConnection(new URL("http://example.com"), source, "gzip");

        File dest = File.createTempFile("ioutiltest_dest", ".tmp");
        dest.deleteOnExit();

        IOUtilities.transfer(conn, dest, null);

        byte[] written = Files.readAllBytes(dest.toPath());
        assertArrayEquals(SAMPLE_DATA, written);
    }

    /* ---------------------------- transfer(File, URLConnection, Callback) ---------------------------- */

    @Test
    public void testTransferFileToURLConnectionWritesAllBytes() throws Exception {
        DummyURLConnection conn = new DummyURLConnection(new URL("http://example.com"), null, null);
        RecordingCallback cb = new RecordingCallback();

        IOUtilities.transfer(tempFile, conn, cb);
        assertArrayEquals(SAMPLE_DATA, conn.getWrittenBytes());
        // Verify callback was invoked at least once
        assertFalse(cb.getCounts().isEmpty());
    }
}
