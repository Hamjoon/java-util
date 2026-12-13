package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;
import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.zip.*;

import static org.junit.Assert.*;

public class IOUtilitiesTest {

    /*** Helper classes ***/

    /** Simple TransferCallback that records transferred bytes and can be set to cancel. */
    private static class RecordingCallback implements TransferCallback {
        private final ByteArrayOutputStream recorded = new ByteArrayOutputStream();
        private volatile boolean cancelled = false;
        private final int cancelAfter; // cancel after this many bytes, -1 = never

        RecordingCallback() { this(-1); }

        RecordingCallback(int cancelAfter) {
            this.cancelAfter = cancelAfter;
        }

        @Override
        public void bytesTransferred(byte[] bytes, int count) {
            recorded.write(bytes, 0, count);
            if (cancelAfter > 0 && recorded.size() >= cancelAfter) {
                cancelled = true;
            }
        }

        @Override
        public boolean isCancelled() {
            return cancelled;
        }

        public byte[] getRecordedBytes() {
            return recorded.toByteArray();
        }
    }

    /** Minimal XMLStreamReader that throws on close. */
    private static class BadXMLStreamReader implements XMLStreamReader {
        @Override public void close() throws XMLStreamException { throw new XMLStreamException("bad close"); }
        // all other methods can be no‑ops / return defaults
        @Override public Object getProperty(String name) { return null; }
        @Override public int next() { return 0; }
        @Override public void require(int type, String namespace, String localName) {}
        @Override public String getElementText() { return null; }
        @Override public int getAttributeCount() { return 0; }
        @Override public String getAttributeLocalName(int index) { return null; }
        @Override public String getAttributePrefix(int index) { return null; }
        @Override public String getAttributeNamespace(int index) { return null; }
        @Override public String getAttributeName(int index) { return null; }
        @Override public String getAttributeType(int index) { return null; }
        @Override public String getAttributeValue(int index) { return null; }
        @Override public String getAttributeValue(String namespaceURI, String localName) { return null; }
        @Override public boolean isWhiteSpace() { return false; }
        @Override public String getNamespaceURI(int index) { return null; }
        @Override public String getNamespacePrefix(int index) { return null; }
        @Override public String getNamespaceURI(String prefix) { return null; }
        @Override public int getNamespaceCount() { return 0; }
        @Override public int getEventType() { return 0; }
        @Override public String getText() { return null; }
        @Override public char[] getTextCharacters() { return new char[0]; }
        @Override public int getTextCharacters(int sourceStart, char[] target, int targetStart, int length) { return 0; }
        @Override public int getTextStart() { return 0; }
        @Override public int getTextLength() { return 0; }
        @Override public String getEncoding() { return null; }
        @Override public boolean hasNext() { return false; }
        @Override public void close() throws XMLStreamException {}
        @Override public boolean isStartElement() { return false; }
        @Override public boolean isEndElement() { return false; }
        @Override public boolean isCharacters() { return false; }
        @Override public boolean isWhiteSpace() { return false; }
        @Override public String getLocalName() { return null; }
        @Override public boolean hasName() { return false; }
        @Override public String getNamespaceURI() { return null; }
        @Override public String getPrefix() { return null; }
        @Override public String getVersion() { return null; }
        @Override public boolean isStandalone() { return false; }
        @Override public boolean standaloneSet() { return false; }
        @Override public String getCharacterEncodingScheme() { return null; }
        @Override public String getPITarget() { return null; }
        @Override public String getPIData() { return null; }
        @Override public Object getProperty(String name) { return null; }
        @Override public void require(int type, String namespaceURI, String localName) {}
        @Override public int next() throws XMLStreamException { return 0; }
        @Override public void close() throws XMLStreamException {}
        @Override public boolean hasNext() throws XMLStreamException { return false; }
    }

    /** Minimal XMLStreamWriter that throws on flush. */
    private static class BadXMLStreamWriter implements XMLStreamWriter {
        @Override public void flush() throws XMLStreamException { throw new XMLStreamException("bad flush"); }
        @Override public void close() throws XMLStreamException {}
        // all other methods are no‑ops
        @Override public void writeStartElement(String localName) {}
        @Override public void writeStartElement(String namespaceURI, String localName) {}
        @Override public void writeStartElement(String prefix, String localName, String namespaceURI) {}
        @Override public void writeEmptyElement(String namespaceURI, String localName) {}
        @Override public void writeEmptyElement(String prefix, String localName, String namespaceURI) {}
        @Override public void writeEmptyElement(String localName) {}
        @Override public void writeEndElement() {}
        @Override public void writeEndDocument() {}
        @Override public void close() {}
        @Override public void flush() {}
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

    /** Simple Closeable that throws on close. */
    private static class BadCloseable implements Closeable {
        @Override public void close() throws IOException { throw new IOException("bad close"); }
    }

    /** Simple Flushable that throws on flush. */
    private static class BadFlushable implements Flushable {
        @Override public void flush() throws IOException { throw new IOException("bad flush"); }
    }

    /** Simple URLConnection that uses in‑memory streams. */
    private static class MemoryURLConnection extends URLConnection {
        private final ByteArrayInputStream input;
        private final ByteArrayOutputStream output = new ByteArrayOutputStream();

        /** Build a connection that will serve the given byte array and optional content‑encoding header. */
        MemoryURLConnection(URL url, byte[] data, String encoding) {
            super(url);
            this.input = new ByteArrayInputStream(data);
            if (encoding != null) {
                setRequestProperty("Content-Encoding", encoding);
            }
        }

        @Override public void connect() {}

        @Override public InputStream getInputStream() {
            return input;
        }

        @Override public OutputStream getOutputStream() {
            return output;
        }

        public byte[] getWrittenBytes() {
            return output.toByteArray();
        }
    }

    private File tempFile;

    @Before
    public void setUp() throws IOException {
        tempFile = File.createTempFile("ioUtilTest", ".tmp");
        tempFile.deleteOnExit();
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /*** Tests for getInputStream ***/

    @Test
    public void testGetInputStream_NoEncoding() throws Exception {
        byte[] payload = "plain text".getBytes("UTF-8");
        MemoryURLConnection conn = new MemoryURLConnection(new URL("http://example.com"), payload, null);
        InputStream is = IOUtilities.getInputStream(conn);
        byte[] read = IOUtilities.inputStreamToBytes(is);
        assertArrayEquals(payload, read);
    }

    @Test
    public void testGetInputStream_GzipEncoding() throws Exception {
        byte[] original = "gzip compressed".getBytes("UTF-8");
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(bos)) {
            gz.write(original);
        }
        byte[] gzipped = bos.toByteArray();

        MemoryURLConnection conn = new MemoryURLConnection(new URL("http://example.com"), gzipped, "gzip");
        InputStream is = IOUtilities.getInputStream(conn);
        byte[] read = IOUtilities.inputStreamToBytes(is);
        assertArrayEquals(original, read);
    }

    @Test
    public void testGetInputStream_DeflateEncoding() throws Exception {
        byte[] original = "deflate compressed".getBytes("UTF-8");
        Deflater deflater = new Deflater();
        deflater.setInput(original);
        deflater.finish();
        byte[] buffer = new byte[256];
        int len = deflater.deflate(buffer);
        byte[] deflated = Arrays.copyOf(buffer, len);

        MemoryURLConnection conn = new MemoryURLConnection(new URL("http://example.com"), deflated, "deflate");
        InputStream is = IOUtilities.getInputStream(conn);
        byte[] read = IOUtilities.inputStreamToBytes(is);
        assertArrayEquals(original, read);
    }

    /*** Tests for transfer(File, URLConnection, TransferCallback) ***/

    @Test
    public void testTransferFileToURLConnection_WithCallback() throws Exception {
        // write known data to temp file
        byte[] data = "file to connection".getBytes("UTF-8");
        Files.write(tempFile.toPath(), data);

        MemoryURLConnection conn = new MemoryURLConnection(new URL("http://example.com"), new byte[0], null);
        RecordingCallback cb = new RecordingCallback();

        IOUtilities.transfer(tempFile, conn, cb);

        assertArrayEquals(data, conn.getWrittenBytes());
        assertArrayEquals(data, cb.getRecordedBytes());
    }

    /*** Tests for transfer(URLConnection, File, TransferCallback) ***/

    @Test
    public void testTransferURLConnectionToFile_WithGzipAndCallback() throws Exception {
        byte[] original = "some data to decompress".getBytes("UTF-8");
        // compress with GZIP
        ByteArrayOutputStream gzBos = new ByteArrayOutputStream();
        try (GZIPOutputStream gz = new GZIPOutputStream(gzBos)) {
            gz.write(original);
        }
        byte[] gzipped = gzBos.toByteArray();

        MemoryURLConnection conn = new MemoryURLConnection(new URL("http://example.com"), gzipped, "gzip");
        RecordingCallback cb = new RecordingCallback();

        IOUtilities.transfer(conn, tempFile, cb);

        byte[] fileBytes = Files.readAllBytes(tempFile.toPath());
        assertArrayEquals(original, fileBytes);
        assertArrayEquals(original, cb.getRecordedBytes());
    }

    /*** Tests for transfer(InputStream, File, TransferCallback) ***/

    @Test
    public void testTransferInputStreamToFile() throws Exception {
        byte[] data = "stream to file".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        RecordingCallback cb = new RecordingCallback();

        IOUtilities.transfer(in, tempFile, cb);

        byte[] fromFile = Files.readAllBytes(tempFile.toPath());
        assertArrayEquals(data, fromFile);
        assertArrayEquals(data, cb.getRecordedBytes());
    }

    /*** Tests for transfer(InputStream, OutputStream, TransferCallback) ***/

    @Test
    public void testTransferInputToOutput_WithCancel() throws Exception {
        byte[] data = "1234567890".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // cancel after 5 bytes
        RecordingCallback cb = new RecordingCallback(5);
        IOUtilities.transfer(in, out, cb);

        byte[] written = out.toByteArray();
        assertEquals(5, written.length);
        assertArrayEquals(Arrays.copyOf(data, 5), written);
        assertTrue(cb.isCancelled());
    }

    @Test
    public void testTransferInputToOutput_NoCallback() throws Exception {
        byte[] data = "no callback".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        IOUtilities.transfer(in, out, null);

        assertArrayEquals(data, out.toByteArray());
    }

    /*** Tests for transfer(InputStream, byte[]) ***/

    @Test
    public void testTransferExactLengthSuccess() throws Exception {
        byte[] payload = "exact length".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(payload);
        byte[] target = new byte[payload.length];

        IOUtilities.transfer(in, target);

        assertArrayEquals(payload, target);
    }

    @Test(expected = IOException.class)
    public void testTransferExactLengthFailure() throws Exception {
        byte[] payload = "short".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(payload);
        byte[] target = new byte[payload.length + 5]; // larger than stream

        IOUtilities.transfer(in, target); // should throw IOException
    }

    /*** Tests for transfer(InputStream, OutputStream) ***/

    @Test
    public void testTransferInputToOutput_NoCallback_NoBufferIssues() throws Exception {
        byte[] data = new byte[IOUtilities.TRANSFER_BUFFER * 3 + 7];
        new java.util.Random().nextBytes(data);

        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        IOUtilities.transfer(in, out);

        assertArrayEquals(data, out.toByteArray());
    }

    /*** Tests for transfer(File, OutputStream) ***/

    @Test
    public void testTransferFileToOutputStream_FlushIsCalled() throws Exception {
        byte[] data = "file to out".getBytes("UTF-8");
        Files.write(tempFile.toPath(), data);
        ByteArrayOutputStream out = new ByteArrayOutputStream() {
            boolean flushed = false;
            @Override public void flush() throws IOException {
                flushed = true;
                super.flush();
            }
        };

        IOUtilities.transfer(tempFile, out);
        assertTrue(((ByteArrayOutputStream) out).toString().length() > 0); // content transferred
        // The overridden flush flag is not directly accessible, but we can rely on the fact that
        // no exception means flush succeeded. To assert flush, we re‑wrap:
        ByteArrayOutputStream out2 = new ByteArrayOutputStream() {
            boolean flushed = false;
            @Override public void flush() throws IOException {
                flushed = true;
                super.flush();
            }
            boolean wasFlushed() { return flushed; }
        };
        IOUtilities.transfer(tempFile, out2);
        assertTrue(out2.wasFlushed());
    }

    /*** Tests for close(XMLStreamReader) ***/

    @Test
    public void testCloseXMLStreamReader_SuppressesException() {
        BadXMLStreamReader badReader = new BadXMLStreamReader();
        // Should not propagate the XMLStreamException
        IOUtilities.close(badReader);
    }

    @Test
    public void testCloseXMLStreamReader_NullIsNoOp() {
        IOUtilities.close((XMLStreamReader) null);
    }

    /*** Tests for close(XMLStreamWriter) ***/

    @Test
    public void testCloseXMLStreamWriter_SuppressesException() {
        BadXMLStreamWriter badWriter = new BadXMLStreamWriter();
        IOUtilities.close(badWriter);
    }

    @Test
    public void testCloseXMLStreamWriter_NullIsNoOp() {
        IOUtilities.close((XMLStreamWriter) null);
    }

    /*** Tests for close(Closeable) ***/

    @Test
    public void testCloseCloseable_SuppressesIOException() {
        BadCloseable bad = new BadCloseable();
        IOUtilities.close(bad);
    }

    @Test
    public void testCloseCloseable_NullIsNoOp() {
        IOUtilities.close((Closeable) null);
    }

    /*** Tests for flush(Flushable) ***/

    @Test
    public void testFlushFlushable_SuppressesIOException() {
        BadFlushable bad = new BadFlushable();
        IOUtilities.flush(bad);
    }

    @Test
    public void testFlushFlushable_NullIsNoOp() {
        IOUtilities.flush((Flushable) null);
    }

    /*** Tests for flush(XMLStreamWriter) ***/

    @Test
    public void testFlushXMLStreamWriter_SuppressesException() {
        BadXMLStreamWriter badWriter = new BadXMLStreamWriter();
        IOUtilities.flush(badWriter);
    }

    @Test
    public void testFlushXMLStreamWriter_NullIsNoOp() {
        IOUtilities.flush((XMLStreamWriter) null);
    }

    /*** Tests for inputStreamToBytes ***/

    @Test
    public void testInputStreamToBytes_Normal() throws Exception {
        byte[] data = "some bytes".getBytes("UTF-8");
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
    public void testTransferURLConnectionWithBytes() throws Exception {
        byte[] payload = "payload".getBytes("UTF-8");
        MemoryURLConnection conn = new MemoryURLConnection(new URL("http://example.com"), new byte[0], null);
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
        assertTrue(compressed.size() > 0);
        // Decompress to verify content
        byte[] decompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
        assertArrayEquals(original.toByteArray(), decompressed);
    }

    /*** Tests for compressBytes(FastByteArrayOutputStream, FastByteArrayOutputStream) ***/

    @Test
    public void testCompressBytes_FastByteArrayOutputStream() throws Exception {
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write("fast compress".getBytes("UTF-8"));
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();

        IOUtilities.compressBytes(original, compressed);
        assertTrue(compressed.size() > 0);
        byte[] decompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
        assertArrayEquals(original.toByteArray(), decompressed);
    }

    /*** Tests for compressBytes(byte[]) and related overloads ***/

    @Test
    public void testCompressAndUncompress_WholeArray() {
        byte[] data = "some data that will be compressed".getBytes();
        byte[] compressed = IOUtilities.compressBytes(data);
        assertNotNull(compressed);
        assertTrue(compressed.length < data.length); // generally smaller

        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(data, uncompressed);
    }

    @Test
    public void testCompressBytes_WithOffsetAndLength() {
        byte[] data = "ABCDEFGHIJ".getBytes(); // 10 bytes
        // compress only "CDE"
        byte[] compressed = IOUtilities.compressBytes(data, 2, 3);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("CDE".getBytes(), uncompressed);
    }

    /*** Tests for uncompressBytes when data is not gzipped ***/

    @Test
    public void testUncompressBytes_NotGzippedReturnsOriginal() {
        byte[] plain = "plain text".getBytes();
        byte[] result = IOUtilities.uncompressBytes(plain);
        assertSame(plain, result);
    }

    /*** Tests for uncompressBytes with offset/len ***/

    @Test
    public void testUncompressBytes_WithOffsetAndLength() {
        byte[] original = "offset test".getBytes();
        byte[] compressed = IOUtilities.compressBytes(original);
        // prepend some garbage bytes
        byte[] wrapper = new byte[5 + compressed.length];
        System.arraycopy(compressed, 0, wrapper, 5, compressed.length);

        byte[] result = IOUtilities.uncompressBytes(wrapper, 5, compressed.length);
        assertArrayEquals(original, result);
    }

}
