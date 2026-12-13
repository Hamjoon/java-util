package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;
import java.io.*;
import java.net.URLConnection;
import java.net.HttpURLConnection;
import java.nio.file.Files;
import java.util.zip.GZIPOutputStream;

import static org.junit.Assert.*;

public class IOUtilitiesTest {

    /*** Helper classes ***/

    /** Simple URLConnection that can return a predefined InputStream and capture what is written to its OutputStream. */
    private static class ByteArrayURLConnection extends URLConnection {
        private final byte[] inputData;
        private ByteArrayOutputStream outputCapture;
        private String contentEncoding;

        protected ByteArrayURLConnection(URL url, byte[] inputData, String contentEncoding) {
            super(url);
            this.inputData = inputData;
            this.contentEncoding = contentEncoding;
        }

        @Override
        public void connect() {
            // no real connection needed
        }

        @Override
        public InputStream getInputStream() {
            return new ByteArrayInputStream(inputData);
        }

        @Override
        public OutputStream getOutputStream() {
            outputCapture = new ByteArrayOutputStream();
            return outputCapture;
        }

        @Override
        public String getContentEncoding() {
            return contentEncoding;
        }

        public byte[] getWrittenBytes() {
            return outputCapture != null ? outputCapture.toByteArray() : new byte[0];
        }
    }

    /** Closeable that throws IOException on close(). */
    private static class ExplodingCloseable implements Closeable {
        @Override
        public void close() throws IOException {
            throw new IOException("boom");
        }
    }

    /** Flushable that throws IOException on flush(). */
    private static class ExplodingFlushable implements Flushable {
        @Override
        public void flush() throws IOException {
            throw new IOException("flush fail");
        }
    }

    /** XMLStreamReader that throws XMLStreamException on close(). */
    private static class ExplodingXMLReader implements XMLStreamReader {
        @Override public void close() throws XMLStreamException { throw new XMLStreamException("reader fail"); }
        // All other methods can be left empty / default as they are never called.
        @Override public Object getProperty(String name) { return null; }
        @Override public int next() { return 0; }
        @Override public void require(int type, String namespaceURI, String localName) {}
        @Override public String getElementText() { return null; }
        @Override public int nextTag() { return 0; }
        @Override public boolean hasNext() { return false; }
        @Override public void closeStream() {}
        @Override public String getNamespaceURI(String prefix) { return null; }
        @Override public boolean isStartElement() { return false; }
        @Override public boolean isEndElement() { return false; }
        @Override public boolean isCharacters() { return false; }
        @Override public boolean isWhiteSpace() { return false; }
        @Override public String getAttributeValue(String namespaceURI, String localName) { return null; }
        @Override public int getAttributeCount() { return 0; }
        @Override public javax.xml.namespace.QName getAttributeName(int index) { return null; }
        @Override public String getAttributeNamespace(int index) { return null; }
        @Override public String getAttributeLocalName(int index) { return null; }
        @Override public String getAttributePrefix(int index) { return null; }
        @Override public String getAttributeType(int index) { return null; }
        @Override public String getAttributeValue(int index) { return null; }
        @Override public boolean isAttributeSpecified(int index) { return false; }
        @Override public int getNamespaceCount() { return 0; }
        @Override public String getNamespacePrefix(int index) { return null; }
        @Override public String getNamespaceURI(int index) { return null; }
        @Override public javax.xml.namespace.QName getName() { return null; }
        @Override public String getLocalName() { return null; }
        @Override public boolean hasName() { return false; }
        @Override public String getNamespaceURI() { return null; }
        @Override public String getPrefix() { return null; }
        @Override public String getVersion() { return null; }
        @Override public boolean isStandalone() { return false; }
        @Override public boolean standaloneSet() { return false; }
        @Override public String getCharacterEncodingScheme() { return null; }
        @Override public String getPITarget() { return null; }
        @Override public int getLocation() { return 0; }
        @Override public boolean hasText() { return false; }
        @Override public String getText() { return null; }
        @Override public char[] getTextCharacters() { return new char[0]; }
        @Override public int getTextStart() { return 0; }
        @Override public int getTextLength() { return 0; }
        @Override public String getEncoding() { return null; }
        @Override public boolean hasName(javax.xml.namespace.QName name) { return false; }
    }

    /** XMLStreamWriter that throws XMLStreamException on close() or flush(). */
    private static class ExplodingXMLWriter implements XMLStreamWriter {
        @Override public void close() throws XMLStreamException { throw new XMLStreamException("writer close fail"); }
        @Override public void flush() throws XMLStreamException { throw new XMLStreamException("writer flush fail"); }
        // Stub out other methods.
        @Override public void writeStartElement(String localName) {}
        @Override public void writeStartElement(String namespaceURI, String localName) {}
        @Override public void writeStartElement(String prefix, String localName, String namespaceURI) {}
        @Override public void writeEmptyElement(String namespaceURI, String localName) {}
        @Override public void writeEmptyElement(String prefix, String localName, String namespaceURI) {}
        @Override public void writeEmptyElement(String localName) {}
        @Override public void writeEndElement() {}
        @Override public void writeEndDocument() {}
        @Override public void closeTag() {}
        @Override public void writeAttribute(String localName, String value) {}
        @Override public void writeAttribute(String prefix, String namespaceURI, String localName, String value) {}
        @Override public void writeAttribute(String namespaceURI, String localName, String value) {}
        @Override public void writeNamespace(String prefix, String namespaceURI) {}
        @Override public void writeDefaultNamespace(String namespaceURI) {}
        @Override public void writeComment(String data) {}
        @Override public void writeProcessingInstruction(String target) {}
        @Override public void writeProcessingInstruction(String target, String data) {}
        @Override public void writeCData(String data) {}
        @Override public void writeDTD(String dtd) {}
        @Override public void writeEntityRef(String name) {}
        @Override public void writeStartDocument() {}
        @Override public void writeStartDocument(String version) {}
        @Override public void writeStartDocument(String encoding, String version) {}
        @Override public void writeCharacters(String text) {}
        @Override public void writeCharacters(char[] text, int start, int len) {}
        @Override public String getPrefix(String uri) { return null; }
        @Override public void setPrefix(String prefix, String uri) {}
        @Override public void setDefaultNamespace(String uri) {}
        @Override public void setNamespaceContext(javax.xml.namespace.NamespaceContext context) {}
        @Override public javax.xml.namespace.NamespaceContext getNamespaceContext() { return null; }
        @Override public Object getProperty(String name) { return null; }
    }

    /** Simple TransferCallback that records transferred bytes and can cancel after a limit. */
    private static class RecordingCallback implements TransferCallback {
        private final ByteArrayOutputStream recorded = new ByteArrayOutputStream();
        private final int cancelAfter; // number of bytes after which isCancelled() returns true

        public RecordingCallback() {
            this(-1);
        }

        public RecordingCallback(int cancelAfter) {
            this.cancelAfter = cancelAfter;
        }

        @Override
        public void bytesTransferred(byte[] bytes, int count) {
            recorded.write(bytes, 0, count);
        }

        @Override
        public boolean isCancelled() {
            return cancelAfter >= 0 && recorded.size() >= cancelAfter;
        }

        public byte[] getRecordedBytes() {
            return recorded.toByteArray();
        }
    }

    private File tempFile;

    @Before
    public void setUp() throws IOException {
        tempFile = File.createTempFile("ioutiltest", ".tmp");
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /*** Tests for getInputStream ***/

    @Test
    public void testGetInputStream_NoEncoding_ReturnsBufferedStream() throws Exception {
        byte[] data = "plain data".getBytes("UTF-8");
        ByteArrayURLConnection conn = new ByteArrayURLConnection(new java.net.URL("http://example.com"), data, null);
        InputStream is = IOUtilities.getInputStream(conn);
        assertNotNull(is);
        byte[] read = new byte[data.length];
        int len = is.read(read);
        assertEquals(data.length, len);
        assertArrayEquals(data, read);
        is.close();
    }

    @Test
    public void testGetInputStream_GzipEncoding_UncompressesAutomatically() throws Exception {
        byte[] original = "gzip compressed".getBytes("UTF-8");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(original);
        }
        byte[] gzipped = baos.toByteArray();

        ByteArrayURLConnection conn = new ByteArrayURLConnection(new java.net.URL("http://example.com"), gzipped, "gzip");
        InputStream is = IOUtilities.getInputStream(conn);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(is, out);
        assertArrayEquals(original, out.toByteArray());
    }

    @Test
    public void testGetInputStream_DeflateEncoding_UncompressesAutomatically() throws Exception {
        byte[] original = "deflate compressed".getBytes("UTF-8");
        java.util.zip.Deflater deflater = new java.util.zip.Deflater();
        deflater.setInput(original);
        deflater.finish();
        byte[] buffer = new byte[1024];
        int len = deflater.deflate(buffer);
        byte[] deflated = java.util.Arrays.copyOf(buffer, len);

        ByteArrayURLConnection conn = new ByteArrayURLConnection(new java.net.URL("http://example.com"), deflated, "deflate");
        InputStream is = IOUtilities.getInputStream(conn);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(is, out);
        assertArrayEquals(original, out.toByteArray());
    }

    /*** Tests for transfer(File, URLConnection, TransferCallback) ***/

    @Test
    public void testTransferFileToConnection_WritesAllBytes() throws Exception {
        byte[] payload = "file to connection".getBytes("UTF-8");
        Files.write(tempFile.toPath(), payload);
        ByteArrayURLConnection conn = new ByteArrayURLConnection(new java.net.URL("http://example.com"), new byte[0], null);
        IOUtilities.transfer(tempFile, conn, null);
        assertArrayEquals(payload, conn.getWrittenBytes());
    }

    @Test
    public void testTransferFileToConnection_WithCallback_CancelsMidway() throws Exception {
        byte[] payload = new byte[2000];
        for (int i = 0; i < payload.length; i++) payload[i] = (byte) i;
        Files.write(tempFile.toPath(), payload);
        ByteArrayURLConnection conn = new ByteArrayURLConnection(new java.net.URL("http://example.com"), new byte[0], null);
        RecordingCallback cb = new RecordingCallback(1000); // cancel after 1000 bytes
        IOUtilities.transfer(tempFile, conn, cb);
        assertTrue(cb.isCancelled());
        assertTrue(conn.getWrittenBytes().length < payload.length);
        assertEquals(1000, conn.getWrittenBytes().length);
    }

    /*** Tests for transfer(URLConnection, File, TransferCallback) ***/

    @Test
    public void testTransferConnectionToFile_Uncompressed() throws Exception {
        byte[] data = "connection to file".getBytes("UTF-8");
        ByteArrayURLConnection conn = new ByteArrayURLConnection(new java.net.URL("http://example.com"), data, null);
        IOUtilities.transfer(conn, tempFile, null);
        byte[] read = Files.readAllBytes(tempFile.toPath());
        assertArrayEquals(data, read);
    }

    @Test
    public void testTransferConnectionToFile_GzipEncoded() throws Exception {
        byte[] original = "gzip data for connection".getBytes("UTF-8");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(original);
        }
        byte[] gzipped = baos.toByteArray();
        ByteArrayURLConnection conn = new ByteArrayURLConnection(new java.net.URL("http://example.com"), gzipped, "gzip");
        IOUtilities.transfer(conn, tempFile, null);
        byte[] read = Files.readAllBytes(tempFile.toPath());
        assertArrayEquals(original, read);
    }

    /*** Tests for transfer(InputStream, File, TransferCallback) ***/

    @Test
    public void testTransferInputStreamToFile_WritesAllData() throws Exception {
        byte[] data = "stream to file".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        IOUtilities.transfer(in, tempFile, null);
        byte[] result = Files.readAllBytes(tempFile.toPath());
        assertArrayEquals(data, result);
    }

    @Test
    public void testTransferInputStreamToFile_WithCallback_Cancels() throws Exception {
        byte[] data = new byte[1500];
        for (int i = 0; i < data.length; i++) data[i] = (byte) i;
        InputStream in = new ByteArrayInputStream(data);
        RecordingCallback cb = new RecordingCallback(500);
        IOUtilities.transfer(in, tempFile, cb);
        byte[] result = Files.readAllBytes(tempFile.toPath());
        assertEquals(500, result.length);
    }

    /*** Tests for transfer(InputStream, OutputStream, TransferCallback) ***/

    @Test
    public void testTransferStreamToStream_WithCallback() throws Exception {
        byte[] data = "callback test".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        RecordingCallback cb = new RecordingCallback();
        IOUtilities.transfer(in, out, cb);
        assertArrayEquals(data, out.toByteArray());
        assertArrayEquals(data, cb.getRecordedBytes());
    }

    @Test
    public void testTransferStreamToStream_CancelMidTransfer() throws Exception {
        byte[] data = new byte[1024];
        for (int i = 0; i < data.length; i++) data[i] = (byte) i;
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        RecordingCallback cb = new RecordingCallback(256);
        IOUtilities.transfer(in, out, cb);
        assertEquals(256, out.size());
        assertEquals(256, cb.getRecordedBytes().length);
    }

    /*** Tests for transfer(InputStream, byte[]) ***/

    @Test
    public void testTransferInputStreamToByteArray_FullRead() throws Exception {
        byte[] data = "read fully".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        byte[] buffer = new byte[data.length];
        IOUtilities.transfer(in, buffer);
        assertArrayEquals(data, buffer);
    }

    @Test(expected = IOException.class)
    public void testTransferInputStreamToByteArray_EOFBeforeFull() throws Exception {
        byte[] data = "short".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        byte[] buffer = new byte[10]; // larger than available data
        IOUtilities.transfer(in, buffer); // should throw EOFException via DataInputStream.readFully
    }

    /*** Tests for transfer(InputStream, OutputStream) ***/

    @Test
    public void testTransferInputStreamToOutputStream() throws Exception {
        byte[] data = "simple transfer".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(in, out);
        assertArrayEquals(data, out.toByteArray());
    }

    /*** Tests for transfer(File, OutputStream) ***/

    @Test
    public void testTransferFileToOutputStream_FlushesAfterTransfer() throws Exception {
        byte[] data = "file to out".getBytes("UTF-8");
        Files.write(tempFile.toPath(), data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(tempFile, out);
        assertArrayEquals(data, out.toByteArray());
        // flush is silent; we just ensure no exception.
    }

    /*** Tests for close methods ***/

    @Test
    public void testCloseXmlStreamReader_Null_NoException() {
        IOUtilities.close((XMLStreamReader) null);
    }

    @Test
    public void testCloseXmlStreamReader_WithExceptionIsSilentlyIgnored() {
        IOUtilities.close(new ExplodingXMLReader()); // should not throw
    }

    @Test
    public void testCloseXmlStreamWriter_Null_NoException() {
        IOUtilities.close((XMLStreamWriter) null);
    }

    @Test
    public void testCloseXmlStreamWriter_WithExceptionIsSilentlyIgnored() {
        IOUtilities.close(new ExplodingXMLWriter()); // should not throw
    }

    @Test
    public void testCloseCloseable_Null_NoException() {
        IOUtilities.close((Closeable) null);
    }

    @Test
    public void testCloseCloseable_WithExceptionIsSilentlyIgnored() {
        IOUtilities.close(new ExplodingCloseable()); // should not throw
    }

    /*** Tests for flush methods ***/

    @Test
    public void testFlushFlushable_Null_NoException() {
        IOUtilities.flush((Flushable) null);
    }

    @Test
    public void testFlushFlushable_WithExceptionIsSilentlyIgnored() {
        IOUtilities.flush(new ExplodingFlushable()); // should not throw
    }

    @Test
    public void testFlushXmlStreamWriter_Null_NoException() {
        IOUtilities.flush((XMLStreamWriter) null);
    }

    @Test
    public void testFlushXmlStreamWriter_WithExceptionIsSilentlyIgnored() {
        IOUtilities.flush(new ExplodingXMLWriter()); // should not throw
    }

    /*** Tests for inputStreamToBytes ***/

    @Test
    public void testInputStreamToBytes_Normal() throws Exception {
        byte[] data = "some data".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        byte[] result = IOUtilities.inputStreamToBytes(in);
        assertArrayEquals(data, result);
    }

    @Test
    public void testInputStreamToBytes_OnExceptionReturnsNull() throws Exception {
        InputStream bad = new InputStream() {
            @Override public int read() throws IOException { throw new IOException("forced"); }
        };
        assertNull(IOUtilities.inputStreamToBytes(bad));
    }

    /*** Tests for transfer(URLConnection, byte[]) ***/

    @Test
    public void testTransferURLConnectionWithBytes_WritesAll() throws Exception {
        byte[] payload = "bytes to conn".getBytes("UTF-8");
        ByteArrayURLConnection conn = new ByteArrayURLConnection(new java.net.URL("http://example.com"), new byte[0], null);
        IOUtilities.transfer(conn, payload);
        assertArrayEquals(payload, conn.getWrittenBytes());
    }

    /*** Tests for compressBytes(ByteArrayOutputStream, ByteArrayOutputStream) ***/

    @Test
    public void testCompressBytes_ByteArrayOutputStream() throws Exception {
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write("compress me".getBytes("UTF-8"));
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        // Decompress and verify content
        try (ByteArrayInputStream bais = new ByteArrayInputStream(compressed.toByteArray());
             java.util.zip.GZIPInputStream gis = new java.util.zip.GZIPInputStream(bais)) {
            byte[] out = IOUtilities.inputStreamToBytes(gis);
            assertArrayEquals(original.toByteArray(), out);
        }
    }

    /*** Tests for compressBytes(FastByteArrayOutputStream, FastByteArrayOutputStream) ***/

    @Test
    public void testCompressBytes_FastByteArrayOutputStream() throws Exception {
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write("fast compress".getBytes("UTF-8"));
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        try (ByteArrayInputStream bais = new ByteArrayInputStream(compressed.toByteArray());
             java.util.zip.GZIPInputStream gis = new java.util.zip.GZIPInputStream(bais)) {
            byte[] out = IOUtilities.inputStreamToBytes(gis);
            assertArrayEquals(original.toByteArray(), out);
        }
    }

    /*** Tests for compressBytes(byte[]) and overload ***/

    @Test
    public void testCompressBytes_ByteArray_Simple() {
        byte[] data = "simple bytes".getBytes();
        byte[] compressed = IOUtilities.compressBytes(data);
        assertNotNull(compressed);
        assertTrue(compressed.length < data.length); // compression should shrink
        // Decompress and verify
        byte[] decompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(data, decompressed);
    }

    @Test(expected = RuntimeException.class)
    public void testCompressBytes_NullArray_ThrowsRuntimeException() {
        IOUtilities.compressBytes((byte[]) null);
    }

    @Test
    public void testCompressBytes_WithOffsetAndLength() {
        byte[] source = "0123456789ABCDEF".getBytes();
        int offset = 4;
        int len = 8; // "456789AB"
        byte[] compressed = IOUtilities.compressBytes(source, offset, len);
        byte[] decompressed = IOUtilities.uncompressBytes(compressed);
        byte[] expected = java.util.Arrays.copyOfRange(source, offset, offset + len);
        assertArrayEquals(expected, decompressed);
    }

    /*** Tests for uncompressBytes ***/

    @Test
    public void testUncompressBytes_NonGzipped_ReturnsOriginal() {
        byte[] data = "plain".getBytes();
        byte[] result = IOUtilities.uncompressBytes(data);
        assertSame(data, result); // same reference because method returns original
    }

    @Test
    public void testUncompressBytes_Gzipped_ReturnsDecompressed() throws Exception {
        byte[] original = "gzip test data".getBytes("UTF-8");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(original);
        }
        byte[] gzipped = baos.toByteArray();
        byte[] result = IOUtilities.uncompressBytes(gzipped);
        assertArrayEquals(original, result);
    }

    @Test(expected = RuntimeException.class)
    public void testUncompressBytes_MalformedGzip_ThrowsRuntimeException() {
        byte[] malformed = "not a gzip".getBytes();
        IOUtilities.uncompressBytes(malformed);
    }
}
