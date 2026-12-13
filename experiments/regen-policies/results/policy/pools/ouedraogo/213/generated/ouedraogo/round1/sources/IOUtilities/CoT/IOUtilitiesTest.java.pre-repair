package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;
import java.io.*;
import java.net.URLConnection;
import java.net.HttpURLConnection;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import static org.junit.Assert.*;

public class IOUtilitiesTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    /* ----------------------------------------------------------------------
     * Helper classes
     * ---------------------------------------------------------------------- */
    /**
     * Simple URLConnection implementation that works with in‑memory streams.
     */
    private static class InMemoryURLConnection extends URLConnection {
        private final ByteArrayInputStream input;
        private final ByteArrayOutputStream output = new ByteArrayOutputStream();
        private String contentEncoding;

        protected InMemoryURLConnection(ByteArrayInputStream in) {
            super(null);
            this.input = in;
        }

        @Override
        public void connect() {
            // no real connection needed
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
        public String getContentEncoding() {
            return contentEncoding;
        }

        public void setContentEncoding(String encoding) {
            this.contentEncoding = encoding;
        }

        public byte[] getWrittenBytes() {
            return output.toByteArray();
        }
    }

    /**
     * Closeable that throws IOException when close() is called.
     */
    private static class BadCloseable implements Closeable {
        @Override
        public void close() throws IOException {
            throw new IOException("forced close failure");
        }
    }

    /**
     * Flushable that throws IOException when flush() is called.
     */
    private static class BadFlushable implements Flushable {
        @Override
        public void flush() throws IOException {
            throw new IOException("forced flush failure");
        }
    }

    /**
     * Simple XMLStreamReader that throws XMLStreamException on close().
     */
    private static class BadXMLStreamReader implements XMLStreamReader {
        @Override public void close() throws XMLStreamException { throw new XMLStreamException("forced"); }
        // The rest of the methods are not used in the test – provide dummy implementations.
        @Override public Object getProperty(String name) { return null; }
        @Override public int next() { return 0; }
        @Override public void require(int type, String namespaceURI, String localName) {}
        @Override public String getElementText() { return null; }
        @Override public int nextTag() { return 0; }
        @Override public boolean hasNext() { return false; }
        @Override public void close(boolean closeUnderlyingReader) throws XMLStreamException {}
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
        @Override public String getPrefix() { return null; }
        @Override public String getNamespaceURI() { return null; }
        @Override public int getEventType() { return 0; }
        @Override public String getText() { return null; }
        @Override public char[] getTextCharacters() { return new char[0]; }
        @Override public int getTextStart() { return 0; }
        @Override public int getTextLength() { return 0; }
        @Override public String getEncoding() { return null; }
        @Override public boolean hasText() { return false; }
        @Override public java.io.Reader getCharacterEncodingScheme() { return null; }
        @Override public java.io.InputStream getInputStream() { return null; }
        @Override public java.util.Iterator getAttributeNames() { return null; }
        @Override public java.util.Iterator getNamespaceDeclarations() { return null; }
        @Override public java.util.Map getAttributes() { return null; }
        @Override public java.util.Map getNamespaces() { return null; }
    }

    /**
     * Simple XMLStreamWriter that throws XMLStreamException on flush().
     */
    private static class BadXMLStreamWriter implements XMLStreamWriter {
        @Override public void flush() throws XMLStreamException { throw new XMLStreamException("forced"); }
        @Override public void close() throws XMLStreamException {}
        // Dummy implementations for the rest of the interface
        @Override public void writeStartElement(String localName) {}
        @Override public void writeStartElement(String namespaceURI, String localName) {}
        @Override public void writeStartElement(String prefix, String localName, String namespaceURI) {}
        @Override public void writeEmptyElement(String namespaceURI, String localName) {}
        @Override public void writeEmptyElement(String prefix, String localName, String namespaceURI) {}
        @Override public void writeEmptyElement(String localName) {}
        @Override public void writeEndElement() {}
        @Override public void writeEndDocument() {}
        @Override public void closeScope() {}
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

    /* ----------------------------------------------------------------------
     * 1. getInputStream(URLConnection)
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetInputStreamWithoutEncoding() throws Exception {
        byte[] data = "plain data".getBytes("UTF-8");
        InMemoryURLConnection conn = new InMemoryURLConnection(new ByteArrayInputStream(data));
        InputStream result = IOUtilities.getInputStream(conn);
        byte[] read = IOUtilities.inputStreamToBytes(result);
        assertArrayEquals(data, read);
    }

    @Test
    public void testGetInputStreamWithGzipEncoding() throws Exception {
        byte[] original = "gzip compressed".getBytes("UTF-8");
        ByteArrayOutputStream gz = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(gz)) {
            gos.write(original);
        }
        InMemoryURLConnection conn = new InMemoryURLConnection(new ByteArrayInputStream(gz.toByteArray()));
        conn.setContentEncoding("gzip");
        InputStream is = IOUtilities.getInputStream(conn);
        byte[] read = IOUtilities.inputStreamToBytes(is);
        assertArrayEquals(original, read);
    }

    @Test(expected = NullPointerException.class)
    public void testGetInputStreamNullArgument() throws Exception {
        IOUtilities.getInputStream(null);
    }

    /* ----------------------------------------------------------------------
     * 2. transfer(File, URLConnection, TransferCallback)
     * ---------------------------------------------------------------------- */
    @Test
    public void testTransferFileToURLConnection() throws Exception {
        File src = tempFolder.newFile("src.txt");
        String content = "file content for transfer";
        try (FileWriter fw = new FileWriter(src)) {
            fw.write(content);
        }

        InMemoryURLConnection conn = new InMemoryURLConnection(new ByteArrayInputStream(new byte[0]));
        TransferCallback cb = (bytes, count) -> { /* no‑op */ };
        IOUtilities.transfer(src, conn, cb);

        assertArrayEquals(content.getBytes("UTF-8"), conn.getWrittenBytes());
    }

    @Test(expected = NullPointerException.class)
    public void testTransferFileToURLConnectionNullFile() throws Exception {
        InMemoryURLConnection conn = new InMemoryURLConnection(new ByteArrayInputStream(new byte[0]));
        IOUtilities.transfer(null, conn, null);
    }

    @Test(expected = NullPointerException.class)
    public void testTransferFileToURLConnectionNullConnection() throws Exception {
        File src = tempFolder.newFile("src.txt");
        IOUtilities.transfer(src, null, null);
    }

    /* ----------------------------------------------------------------------
     * 3. transfer(URLConnection, File, TransferCallback)
     * ---------------------------------------------------------------------- */
    @Test
    public void testTransferURLConnectionToFile() throws Exception {
        byte[] data = "data from connection".getBytes("UTF-8");
        InMemoryURLConnection conn = new InMemoryURLConnection(new ByteArrayInputStream(data));
        File dest = tempFolder.newFile("dest.txt");
        IOUtilities.transfer(conn, dest, null);
        byte[] read = java.nio.file.Files.readAllBytes(dest.toPath());
        assertArrayEquals(data, read);
    }

    @Test(expected = NullPointerException.class)
    public void testTransferURLConnectionToFileNullConnection() throws Exception {
        File dest = tempFolder.newFile("dest.txt");
        IOUtilities.transfer(null, dest, null);
    }

    @Test(expected = NullPointerException.class)
    public void testTransferURLConnectionToFileNullFile() throws Exception {
        InMemoryURLConnection conn = new InMemoryURLConnection(new ByteArrayInputStream(new byte[0]));
        IOUtilities.transfer(conn, null, null);
    }

    /* ----------------------------------------------------------------------
     * 4. transfer(InputStream, File, TransferCallback)
     * ---------------------------------------------------------------------- */
    @Test
    public void testTransferInputStreamToFile() throws Exception {
        byte[] data = "stream to file".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        File dest = tempFolder.newFile("streamdest.bin");
        TransferCallback cb = (bytes, count) -> { /* no‑op */ };
        IOUtilities.transfer(in, dest, cb);
        byte[] read = java.nio.file.Files.readAllBytes(dest.toPath());
        assertArrayEquals(data, read);
    }

    @Test(expected = NullPointerException.class)
    public void testTransferInputStreamToFileNullStream() throws Exception {
        File dest = tempFolder.newFile("dest.bin");
        IOUtilities.transfer(null, dest, null);
    }

    @Test(expected = NullPointerException.class)
    public void testTransferInputStreamToFileNullFile() throws Exception {
        InputStream in = new ByteArrayInputStream(new byte[0]);
        IOUtilities.transfer(in, null, null);
    }

    /* ----------------------------------------------------------------------
     * 5. transfer(InputStream, OutputStream, TransferCallback)
     * ---------------------------------------------------------------------- */
    @Test
    public void testTransferInputStreamToOutputStreamWithCallback() throws Exception {
        byte[] data = "callback test".getBytes("UTF-8");
        ByteArrayInputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        final int[] transferred = {0};
        TransferCallback cb = (bytes, count) -> transferred[0] += count;

        IOUtilities.transfer(in, out, cb);
        assertArrayEquals(data, out.toByteArray());
        assertEquals(data.length, transferred[0]);
    }

    @Test
    public void testTransferInputStreamToOutputStreamCancelled() throws Exception {
        byte[] data = "1234567890".getBytes("UTF-8");
        ByteArrayInputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        TransferCallback cb = new TransferCallback() {
            @Override
            public void bytesTransferred(byte[] bytes, int count) {
                // request cancellation after first chunk
            }

            @Override
            public boolean isCancelled() {
                return true; // cancel immediately
            }
        };

        IOUtilities.transfer(in, out, cb);
        // Since cancellation occurs before any write, output should be empty
        assertEquals(0, out.size());
    }

    @Test(expected = NullPointerException.class)
    public void testTransferInputStreamToOutputStreamNullInput() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(null, out, null);
    }

    @Test(expected = NullPointerException.class)
    public void testTransferInputStreamToOutputStreamNullOutput() throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(new byte[0]);
        IOUtilities.transfer(in, null, null);
    }

    /* ----------------------------------------------------------------------
     * 6. transfer(InputStream, byte[])
     * ---------------------------------------------------------------------- */
    @Test
    public void testTransferInputStreamToByteArray() throws Exception {
        byte[] src = "read fully".getBytes("UTF-8");
        ByteArrayInputStream in = new ByteArrayInputStream(src);
        byte[] dest = new byte[src.length];
        IOUtilities.transfer(in, dest);
        assertArrayEquals(src, dest);
    }

    @Test(expected = NullPointerException.class)
    public void testTransferInputStreamToByteArrayNullStream() throws Exception {
        byte[] dest = new byte[10];
        IOUtilities.transfer(null, dest);
    }

    @Test(expected = NullPointerException.class)
    public void testTransferInputStreamToByteArrayNullArray() throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(new byte[0]);
        IOUtilities.transfer(in, null);
    }

    /* ----------------------------------------------------------------------
     * 7. transfer(InputStream, OutputStream)
     * ---------------------------------------------------------------------- */
    @Test
    public void testTransferInputStreamToOutputStream() throws Exception {
        byte[] data = "simple copy".getBytes("UTF-8");
        ByteArrayInputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(in, out);
        assertArrayEquals(data, out.toByteArray());
    }

    @Test(expected = NullPointerException.class)
    public void testTransferInputStreamToOutputStreamNullIn() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(null, out);
    }

    @Test(expected = NullPointerException.class)
    public void testTransferInputStreamToOutputStreamNullOut() throws Exception {
        ByteArrayInputStream in = new ByteArrayInputStream(new byte[0]);
        IOUtilities.transfer(in, null);
    }

    /* ----------------------------------------------------------------------
     * 8. transfer(File, OutputStream)
     * ---------------------------------------------------------------------- */
    @Test
    public void testTransferFileToOutputStream() throws Exception {
        File src = tempFolder.newFile("srcfile.bin");
        byte[] data = "file to stream".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(src)) {
            fos.write(data);
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(src, out);
        assertArrayEquals(data, out.toByteArray());
    }

    @Test(expected = NullPointerException.class)
    public void testTransferFileToOutputStreamNullFile() throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(null, out);
    }

    @Test(expected = NullPointerException.class)
    public void testTransferFileToOutputStreamNullOut() throws Exception {
        File src = tempFolder.newFile("srcfile.bin");
        IOUtilities.transfer(src, null);
    }

    /* ----------------------------------------------------------------------
     * 9. close(XMLStreamReader)
     * ---------------------------------------------------------------------- */
    @Test
    public void testCloseXmlStreamReaderNull() {
        // Should not throw
        IOUtilities.close((XMLStreamReader) null);
    }

    @Test
    public void testCloseXmlStreamReaderExceptionSuppressed() {
        XMLStreamReader bad = new BadXMLStreamReader();
        // No exception should propagate
        IOUtilities.close(bad);
    }

    /* ----------------------------------------------------------------------
     * 10. close(XMLStreamWriter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testCloseXmlStreamWriterNull() {
        IOUtilities.close((XMLStreamWriter) null);
    }

    @Test
    public void testCloseXmlStreamWriterExceptionSuppressed() {
        XMLStreamWriter bad = new BadXMLStreamWriter();
        IOUtilities.close(bad);
    }

    /* ----------------------------------------------------------------------
     * 11. close(Closeable)
     * ---------------------------------------------------------------------- */
    @Test
    public void testCloseCloseableNull() {
        IOUtilities.close((Closeable) null);
    }

    @Test
    public void testCloseCloseableExceptionSuppressed() {
        Closeable bad = new BadCloseable();
        IOUtilities.close(bad);
    }

    /* ----------------------------------------------------------------------
     * 12. flush(Flushable)
     * ---------------------------------------------------------------------- */
    @Test
    public void testFlushFlushableNull() {
        IOUtilities.flush((Flushable) null);
    }

    @Test
    public void testFlushFlushableExceptionSuppressed() {
        Flushable bad = new BadFlushable();
        IOUtilities.flush(bad);
    }

    /* ----------------------------------------------------------------------
     * 13. flush(XMLStreamWriter)
     * ---------------------------------------------------------------------- */
    @Test
    public void testFlushXmlStreamWriterNull() {
        IOUtilities.flush((XMLStreamWriter) null);
    }

    @Test
    public void testFlushXmlStreamWriterExceptionSuppressed() {
        XMLStreamWriter bad = new BadXMLStreamWriter();
        IOUtilities.flush(bad);
    }

    /* ----------------------------------------------------------------------
     * 14. inputStreamToBytes(InputStream)
     * ---------------------------------------------------------------------- */
    @Test
    public void testInputStreamToBytes() {
        byte[] data = "byte array conversion".getBytes();
        InputStream in = new ByteArrayInputStream(data);
        byte[] result = IOUtilities.inputStreamToBytes(in);
        assertArrayEquals(data, result);
    }

    @Test(expected = NullPointerException.class)
    public void testInputStreamToBytesNull() {
        IOUtilities.inputStreamToBytes(null);
    }

    /* ----------------------------------------------------------------------
     * 15. transfer(URLConnection, byte[])
     * ---------------------------------------------------------------------- */
    @Test
    public void testTransferURLConnectionWithByteArray() throws Exception {
        byte[] payload = "payload".getBytes("UTF-8");
        InMemoryURLConnection conn = new InMemoryURLConnection(new ByteArrayInputStream(new byte[0]));
        IOUtilities.transfer(conn, payload);
        assertArrayEquals(payload, conn.getWrittenBytes());
    }

    @Test(expected = NullPointerException.class)
    public void testTransferURLConnectionWithByteArrayNullConn() throws Exception {
        IOUtilities.transfer(null, new byte[0]);
    }

    @Test(expected = NullPointerException.class)
    public void testTransferURLConnectionWithByteArrayNullBytes() throws Exception {
        InMemoryURLConnection conn = new InMemoryURLConnection(new ByteArrayInputStream(new byte[0]));
        IOUtilities.transfer(conn, null);
    }

    /* ----------------------------------------------------------------------
     * 16. compressBytes(ByteArrayOutputStream, ByteArrayOutputStream)
     * ---------------------------------------------------------------------- */
    @Test
    public void testCompressBytesByteArrayOutputStream() throws Exception {
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write("compress me".getBytes("UTF-8"));
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();

        IOUtilities.compressBytes(original, compressed);
        // Decompress to verify content
        byte[] decompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
        assertArrayEquals(original.toByteArray(), decompressed);
    }

    @Test(expected = NullPointerException.class)
    public void testCompressBytesByteArrayOutputStreamNullOriginal() throws Exception {
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        IOUtilities.compressBytes(null, compressed);
    }

    @Test(expected = NullPointerException.class)
    public void testCompressBytesByteArrayOutputStreamNullCompressed() throws Exception {
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        IOUtilities.compressBytes(original, null);
    }

    /* ----------------------------------------------------------------------
     * 17. compressBytes(FastByteArrayOutputStream, FastByteArrayOutputStream)
     * ---------------------------------------------------------------------- */
    @Test
    public void testCompressBytesFastByteArrayOutputStream() throws Exception {
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write("fast compress".getBytes("UTF-8"));
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();

        IOUtilities.compressBytes(original, compressed);
        byte[] decompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
        assertArrayEquals(original.toByteArray(), decompressed);
    }

    @Test(expected = NullPointerException.class)
    public void testCompressBytesFastByteArrayOutputStreamNullOriginal() throws Exception {
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
        IOUtilities.compressBytes(null, compressed);
    }

    @Test(expected = NullPointerException.class)
    public void testCompressBytesFastByteArrayOutputStreamNullCompressed() throws Exception {
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        IOUtilities.compressBytes(original, null);
    }

    /* ----------------------------------------------------------------------
     * 18. compressBytes(byte[])
     * ---------------------------------------------------------------------- */
    @Test
    public void testCompressBytesByteArray() {
        byte[] data = "some data to compress".getBytes();
        byte[] compressed = IOUtilities.compressBytes(data);
        assertNotNull(compressed);
        assertTrue(compressed.length > 0);
        // Verify round‑trip
        byte[] decompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(data, decompressed);
    }

    @Test(expected = NullPointerException.class)
    public void testCompressBytesByteArrayNull() {
        IOUtilities.compressBytes((byte[]) null);
    }

    /* ----------------------------------------------------------------------
     * 19. compressBytes(byte[], int, int)
     * ---------------------------------------------------------------------- */
    @Test
    public void testCompressBytesByteArrayWithOffsetAndLen() {
        byte[] data = "0123456789ABCDEF".getBytes();
        // compress only the middle 8 bytes ("456789AB")
        byte[] compressed = IOUtilities.compressBytes(data, 4, 8);
        byte[] expected = new byte[8];
        System.arraycopy(data, 4, expected, 0, 8);
        byte[] decompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(expected, decompressed);
    }

    @Test(expected = NullPointerException.class)
    public void testCompressBytesByteArrayWithOffsetAndLenNull() {
        IOUtilities.compressBytes(null, 0, 0);
    }

    /* ----------------------------------------------------------------------
     * 20. uncompressBytes(byte[])
     * ---------------------------------------------------------------------- */
    @Test
    public void testUncompressBytesGzipped() {
        byte[] original = "original".getBytes();
        byte[] compressed = IOUtilities.compressBytes(original);
        byte[] result = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(original, result);
    }

    @Test
    public void testUncompressBytesNotGzippedReturnsOriginal() {
        byte[] raw = "plain".getBytes();
        byte[] result = IOUtilities.uncompressBytes(raw);
        assertArrayEquals(raw, result);
    }

    @Test(expected = NullPointerException.class)
    public void testUncompressBytesNull() {
        IOUtilities.uncompressBytes(null);
    }

    /* ----------------------------------------------------------------------
     * 21. uncompressBytes(byte[], int, int)
     * ---------------------------------------------------------------------- */
    @Test
    public void testUncompressBytesWithOffsetAndLen() {
        byte[] original = "abcdefghij".getBytes();
        byte[] compressed = IOUtilities.compressBytes(original);
        // Use offset 0 and length full length - should still decompress correctly
        byte[] result = IOUtilities.uncompressBytes(compressed, 0, compressed.length);
        assertArrayEquals(original, result);
    }

    @Test(expected = NullPointerException.class)
    public void testUncompressBytesWithOffsetAndLenNull() {
        IOUtilities.uncompressBytes(null, 0, 0);
    }
}
