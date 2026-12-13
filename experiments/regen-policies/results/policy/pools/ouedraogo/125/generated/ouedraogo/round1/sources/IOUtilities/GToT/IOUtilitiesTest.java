package com.cedarsoftware.util;
import org.mockito.invocation.Location;


import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;
import java.io.*;
import java.net.URLConnection;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class IOUtilitiesTest {

    /* ----------------------------------------------------------------------
     * Helper classes
     * ---------------------------------------------------------------------- */

    /** Simple URLConnection implementation used for tests. */
    private static class SimpleURLConnection extends URLConnection {
        private final InputStream input;
        private final OutputStream output;
        private String contentEncoding;

        protected SimpleURLConnection(InputStream input, OutputStream output) {
            super(null);
            this.input = input;
            this.output = output;
        }

        public void setContentEncoding(String enc) {
            this.contentEncoding = enc;
        }

        @Override
        public String getContentEncoding() {
            return contentEncoding;
        }

        @Override
        public InputStream getInputStream() {
            return input;
        }

        @Override
        public OutputStream getOutputStream() {
            return output;
        }

        @Override
        public void connect() {
            // no‑op
        }
    }

    /** TransferCallback that records bytes transferred and can be cancelled. */
    private static class RecordingCallback implements TransferCallback {
        private final ByteArrayOutputStream recorded = new ByteArrayOutputStream();
        private final int cancelAfter; // cancel after this many bytes, -1 never cancels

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

    /** Closeable that throws IOException when close() is called. */
    private static class BadCloseable implements Closeable {
        @Override
        public void close() throws IOException {
            throw new IOException("bad close");
        }
    }

    /** Flushable that throws IOException when flush() is called. */
    private static class BadFlushable implements Flushable {
        @Override
        public void flush() throws IOException {
            throw new IOException("bad flush");
        }
    }

    /** InputStream that throws IOException on read(). */
    private static class BadInputStream extends InputStream {
        @Override
        public int read() throws IOException {
            throw new IOException("bad read");
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for getInputStream
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetInputStream_NoEncoding() throws Exception {
        byte[] data = "plain".getBytes("UTF-8");
        SimpleURLConnection conn = new SimpleURLConnection(new ByteArrayInputStream(data), null);
        InputStream is = IOUtilities.getInputStream(conn);
        assertTrue(is instanceof BufferedInputStream);
        byte[] read = IOUtilities.inputStreamToBytes(is);
        assertArrayEquals(data, read);
    }

    @Test
    public void testGetInputStream_GzipEncoding() throws Exception {
        byte[] original = "gzip test".getBytes("UTF-8");
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(compressed)) {
            gos.write(original);
        }
        SimpleURLConnection conn = new SimpleURLConnection(new ByteArrayInputStream(compressed.toByteArray()), null);
        conn.setContentEncoding("gzip");
        InputStream is = IOUtilities.getInputStream(conn);
        assertTrue(is instanceof BufferedInputStream);
        // The returned stream should decompress automatically
        byte[] result = IOUtilities.inputStreamToBytes(is);
        assertArrayEquals(original, result);
    }

    @Test
    public void testGetInputStream_DeflateEncoding() throws Exception {
        // Deflate a small payload
        byte[] original = "deflate test".getBytes("UTF-8");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (java.util.zip.DeflaterOutputStream dos = new java.util.zip.DeflaterOutputStream(baos)) {
            dos.write(original);
        }
        SimpleURLConnection conn = new SimpleURLConnection(new ByteArrayInputStream(baos.toByteArray()), null);
        conn.setContentEncoding("deflate");
        InputStream is = IOUtilities.getInputStream(conn);
        byte[] result = IOUtilities.inputStreamToBytes(is);
        assertArrayEquals(original, result);
    }

    /* ----------------------------------------------------------------------
     * Tests for transfer(InputStream, OutputStream, TransferCallback)
     * ---------------------------------------------------------------------- */

    @Test
    public void testTransfer_InputStreamToOutputStream_WithCallback() throws Exception {
        byte[] data = "callback test data".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        RecordingCallback cb = new RecordingCallback();

        IOUtilities.transfer(in, out, cb);
        assertArrayEquals(data, out.toByteArray());
        assertArrayEquals(data, cb.getRecordedBytes());
    }

    @Test
    public void testTransfer_InputStreamToOutputStream_Cancelled() throws Exception {
        byte[] data = "1234567890".getBytes("UTF-8"); // 10 bytes
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // Cancel after 5 bytes
        RecordingCallback cb = new RecordingCallback(5);

        IOUtilities.transfer(in, out, cb);
        assertEquals(5, out.size());
        assertEquals(5, cb.getRecordedBytes().length);
        assertArrayEquals(Arrays.copyOf(data,5), out.toByteArray());
    }

    @Test
    public void testTransfer_InputStreamToOutputStream_NoCallback() throws Exception {
        byte[] data = "no callback".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        IOUtilities.transfer(in, out, null);
        assertArrayEquals(data, out.toByteArray());
    }

    /* ----------------------------------------------------------------------
     * Tests for transfer(InputStream, byte[])
     * ---------------------------------------------------------------------- */

    @Test
    public void testTransfer_InputStreamToByteArray_Success() throws Exception {
        byte[] payload = "exact length".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(payload);
        byte[] buffer = new byte[payload.length];
        IOUtilities.transfer(in, buffer);
        assertArrayEquals(payload, buffer);
    }

    @Test(expected = IOException.class)
    public void testTransfer_InputStreamToByteArray_InsufficientData() throws Exception {
        byte[] payload = "short".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(payload);
        byte[] buffer = new byte[payload.length + 5]; // expect more bytes than available
        IOUtilities.transfer(in, buffer); // should throw IOException
    }

    /* ----------------------------------------------------------------------
     * Tests for transfer(File, OutputStream) and flush handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testTransfer_FileToOutputStream_Flushes() throws Exception {
        File tempFile = File.createTempFile("ioUtilTest", ".txt");
        tempFile.deleteOnExit();
        byte[] data = "file content".getBytes("UTF-8");
        Files.write(tempFile.toPath(), data);

        ByteArrayOutputStream out = new ByteArrayOutputStream() {
            private boolean flushed = false;
            @Override
            public void flush() throws IOException {
                super.flush();
                flushed = true;
            }
            public boolean isFlushed() { return flushed; }
        };

        IOUtilities.transfer(tempFile, out);
        assertArrayEquals(data, out.toByteArray());
        assertTrue(((ByteArrayOutputStream) out).isFlushed());
    }

    /* ----------------------------------------------------------------------
     * Tests for close() overloads
     * ---------------------------------------------------------------------- */

    @Test
    public void testClose_Closeable_NullAndBad() {
        // null should be ignored
        IOUtilities.close((Closeable) null);

        // BadCloseable throws IOException – should be suppressed
        IOUtilities.close(new BadCloseable());
    }

    @Test
    public void testClose_XMLStreamReader_NullAndException() throws Exception {
        IOUtilities.close((XMLStreamReader) null);

        XMLStreamReader badReader = new XMLStreamReader() {
            @Override public void close() throws XMLStreamException { throw new XMLStreamException("bad"); }
            // stub out the rest with default implementations that throw UnsupportedOperationException
            @Override public Object getProperty(String name) { throw new UnsupportedOperationException(); }
            @Override public int next() { throw new UnsupportedOperationException(); }
            @Override public void require(int type, String namespace, String name) {}
            @Override public String getElementText() { throw new UnsupportedOperationException(); }
            @Override public int nextTag() { throw new UnsupportedOperationException(); }
            @Override public boolean hasNext() { throw new UnsupportedOperationException(); }
            @Override public String getNamespaceURI(String prefix) { throw new UnsupportedOperationException(); }
            @Override public boolean isStartElement() { throw new UnsupportedOperationException(); }
            @Override public boolean isEndElement() { throw new UnsupportedOperationException(); }
            @Override public boolean isCharacters() { throw new UnsupportedOperationException(); }
            @Override public boolean isWhiteSpace() { throw new UnsupportedOperationException(); }
            @Override public String getLocalName() { throw new UnsupportedOperationException(); }
            @Override public boolean hasName() { throw new UnsupportedOperationException(); }
            @Override public String getPrefix() { throw new UnsupportedOperationException(); }
            @Override public String getNamespaceContext() { throw new UnsupportedOperationException(); }
            @Override public int getEventType() { throw new UnsupportedOperationException(); }
            @Override public String getText() { throw new UnsupportedOperationException(); }
            @Override public char[] getTextCharacters() { throw new UnsupportedOperationException(); }
            @Override public int getTextStart() { throw new UnsupportedOperationException(); }
            @Override public int getTextLength() { throw new UnsupportedOperationException(); }
            @Override public String getEncoding() { throw new UnsupportedOperationException(); }
            @Override public boolean hasText() { throw new UnsupportedOperationException(); }
            @Override public Location getLocation() { throw new UnsupportedOperationException(); }
            @Override public QName getName() { throw new UnsupportedOperationException(); }
            @Override public String getNamespaceURI() { throw new UnsupportedOperationException(); }
            @Override public String getPrefix(String uri) { throw new UnsupportedOperationException(); }
            @Override public int getAttributeCount() { throw new UnsupportedOperationException(); }
            @Override public QName getAttributeName(int index) { throw new UnsupportedOperationException(); }
            @Override public String getAttributeNamespace(int index) { throw new UnsupportedOperationException(); }
            @Override public String getAttributeLocalName(int index) { throw new UnsupportedOperationException(); }
            @Override public String getAttributePrefix(int index) { throw new UnsupportedOperationException(); }
            @Override public String getAttributeType(int index) { throw new UnsupportedOperationException(); }
            @Override public String getAttributeValue(int index) { throw new UnsupportedOperationException(); }
            @Override public String getAttributeValue(String namespaceURI, String localName) { throw new UnsupportedOperationException(); }
            @Override public boolean isAttributeSpecified(int index) { throw new UnsupportedOperationException(); }
            @Override public int getNamespaceCount() { throw new UnsupportedOperationException(); }
            @Override public String getNamespacePrefix(int index) { throw new UnsupportedOperationException(); }
            @Override public String getNamespaceURI(int index) { throw new UnsupportedOperationException(); }
            @Override public NamespaceContext getNamespaceContext() { throw new UnsupportedOperationException(); }
            @Override public int getEventType() { throw new UnsupportedOperationException(); }
            @Override public String getText() { throw new UnsupportedOperationException(); }
            @Override public char[] getTextCharacters() { throw new UnsupportedOperationException(); }
            @Override public int getTextStart() { throw new UnsupportedOperationException(); }
            @Override public int getTextLength() { throw new UnsupportedOperationException(); }
            @Override public String getEncoding() { throw new UnsupportedOperationException(); }
            @Override public boolean hasText() { throw new UnsupportedOperationException(); }
            @Override public Location getLocation() { throw new UnsupportedOperationException(); }
            @Override public QName getName() { throw new UnsupportedOperationException(); }
            @Override public String getNamespaceURI() { throw new UnsupportedOperationException(); }
            @Override public String getPrefix() { throw new UnsupportedOperationException(); }
            @Override public String getLocalName() { throw new UnsupportedOperationException(); }
            @Override public boolean hasNext() { throw new UnsupportedOperationException(); }
            @Override public void close() throws XMLStreamException {}
        };

        // No exception should propagate
        IOUtilities.close(badReader);
    }

    @Test
    public void testClose_XMLStreamWriter_NullAndException() throws Exception {
        IOUtilities.close((XMLStreamWriter) null);

        XMLStreamWriter badWriter = new XMLStreamWriter() {
            @Override public void close() throws XMLStreamException { throw new XMLStreamException("bad"); }
            // stub other methods
            @Override public void writeStartElement(String localName) {}
            @Override public void writeStartElement(String namespaceURI, String localName) {}
            @Override public void writeStartElement(String prefix, String localName, String namespaceURI) {}
            @Override public void writeEndElement() {}
            @Override public void writeEndDocument() {}
            @Override public void close() throws XMLStreamException {}
            @Override public void flush() throws XMLStreamException {}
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
        };
        IOUtilities.close(badWriter);
    }

    /* ----------------------------------------------------------------------
     * Tests for flush() overloads
     * ---------------------------------------------------------------------- */

    @Test
    public void testFlush_Flushable_NullAndException() throws Exception {
        IOUtilities.flush((Flushable) null);
        IOUtilities.flush(new BadFlushable()); // should suppress exception
    }

    @Test
    public void testFlush_XMLStreamWriter_NullAndException() throws Exception {
        IOUtilities.flush((XMLStreamWriter) null);
        XMLStreamWriter badWriter = new XMLStreamWriter() {
            @Override public void flush() throws XMLStreamException { throw new XMLStreamException("bad flush"); }
            // other methods are no‑ops / stubs
            @Override public void close() {}
            @Override public void writeStartElement(String localName) {}
            @Override public void writeStartElement(String namespaceURI, String localName) {}
            @Override public void writeStartElement(String prefix, String localName, String namespaceURI) {}
            @Override public void writeEndElement() {}
            @Override public void writeEndDocument() {}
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
        };
        IOUtilities.flush(badWriter); // should suppress exception
    }

    /* ----------------------------------------------------------------------
     * Tests for inputStreamToBytes
     * ---------------------------------------------------------------------- */

    @Test
    public void testInputStreamToBytes_Normal() throws Exception {
        byte[] data = "hello world".getBytes("UTF-8");
        ByteArrayInputStream in = new ByteArrayInputStream(data);
        byte[] result = IOUtilities.inputStreamToBytes(in);
        assertArrayEquals(data, result);
    }

    @Test
    public void testInputStreamToBytes_ExceptionReturnsNull() {
        InputStream bad = new BadInputStream();
        assertNull(IOUtilities.inputStreamToBytes(bad));
    }

    /* ----------------------------------------------------------------------
     * Tests for transfer(URLConnection, byte[])
     * ---------------------------------------------------------------------- */

    @Test
    public void testTransfer_URLConnection_ByteArray() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        SimpleURLConnection conn = new SimpleURLConnection(null, out);
        byte[] payload = "bytes to conn".getBytes("UTF-8");
        IOUtilities.transfer(conn, payload);
        assertArrayEquals(payload, out.toByteArray());
    }

    /* ----------------------------------------------------------------------
     * Tests for compressBytes / uncompressBytes (byte[])
     * ---------------------------------------------------------------------- */

    @Test
    public void testCompressAndUncompress_ByteArray() {
        byte[] original = "some data that will be compressed".getBytes();
        byte[] compressed = IOUtilities.compressBytes(original);
        assertNotNull(compressed);
        assertThat(compressed.length, greaterThan(0));
        assertThat(compressed.length, lessThan(original.length * 2)); // just a sanity check

        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(original, uncompressed);
    }

    @Test
    public void testUncompressBytes_NotGzipped_ReturnsSameArray() {
        byte[] data = "plain data".getBytes();
        byte[] result = IOUtilities.uncompressBytes(data);
        assertSame(data, result);
    }

    @Test
    public void testCompressBytes_WithOffsetAndLength() {
        byte[] source = "0123456789ABCDEF".getBytes();
        // compress only the middle 8 bytes "456789AB"
        byte[] compressed = IOUtilities.compressBytes(source, 4, 8);
        byte[] expected = Arrays.copyOfRange(source, 4, 12);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(expected, uncompressed);
    }

    /* ----------------------------------------------------------------------
     * Tests for compressBytes(FastByteArrayOutputStream, FastByteArrayOutputStream)
     * ---------------------------------------------------------------------- */

    @Test
    public void testCompressBytes_FastByteArrayOutputStream() throws Exception {
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write("fast stream data".getBytes());

        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);

        // Decompress and verify
        byte[] decompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
        assertArrayEquals(original.toByteArray(), decompressed);
    }

    /* ----------------------------------------------------------------------
     * Tests for compressBytes(ByteArrayOutputStream, ByteArrayOutputStream)
     * ---------------------------------------------------------------------- */

    @Test
    public void testCompressBytes_ByteArrayOutputStream() throws Exception {
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write("byte array output stream".getBytes());

        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);

        byte[] decompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
        assertArrayEquals(original.toByteArray(), decompressed);
    }

    /* ----------------------------------------------------------------------
     * Tests for transfer(File, URLConnection, TransferCallback)
     * ---------------------------------------------------------------------- */

    @Test
    public void testTransfer_FileToURLConnection_WithCallback() throws Exception {
        // create temp source file
        File src = File.createTempFile("src", ".txt");
        src.deleteOnExit();
        byte[] content = "file to url".getBytes("UTF-8");
        Files.write(src.toPath(), content);

        // destination connection collects written bytes
        ByteArrayOutputStream destOut = new ByteArrayOutputStream();
        SimpleURLConnection conn = new SimpleURLConnection(null, destOut);
        RecordingCallback cb = new RecordingCallback();

        IOUtilities.transfer(src, conn, cb);
        assertArrayEquals(content, destOut.toByteArray());
        assertArrayEquals(content, cb.getRecordedBytes());
    }

    /* ----------------------------------------------------------------------
     * Tests for transfer(URLConnection, File, TransferCallback)
     * ---------------------------------------------------------------------- */

    @Test
    public void testTransfer_URLConnectionToFile_WithCallback() throws Exception {
        byte[] payload = "url to file".getBytes("UTF-8");
        ByteArrayInputStream in = new ByteArrayInputStream(payload);
        SimpleURLConnection conn = new SimpleURLConnection(in, null);
        conn.setContentEncoding(null); // plain

        File dest = File.createTempFile("dest", ".txt");
        dest.deleteOnExit();
        RecordingCallback cb = new RecordingCallback();

        IOUtilities.transfer(conn, dest, cb);
        byte[] readBack = Files.readAllBytes(dest.toPath());
        assertArrayEquals(payload, readBack);
        assertArrayEquals(payload, cb.getRecordedBytes());
    }

    /* ----------------------------------------------------------------------
     * Tests for transfer(InputStream, File)
     * ---------------------------------------------------------------------- */

    @Test
    public void testTransfer_InputStreamToFile() throws Exception {
        byte[] data = "stream to file".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        File dest = File.createTempFile("streamFile", ".txt");
        dest.deleteOnExit();

        IOUtilities.transfer(in, dest, null);
        byte[] read = Files.readAllBytes(dest.toPath());
        assertArrayEquals(data, read);
    }

    /* ----------------------------------------------------------------------
     * Tests for transfer(InputStream, OutputStream) without callback
     * ---------------------------------------------------------------------- */

    @Test
    public void testTransfer_InputStreamToOutputStream_NoCallback() throws Exception {
        byte[] data = "simple transfer".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        IOUtilities.transfer(in, out);
        assertArrayEquals(data, out.toByteArray());
    }
}
