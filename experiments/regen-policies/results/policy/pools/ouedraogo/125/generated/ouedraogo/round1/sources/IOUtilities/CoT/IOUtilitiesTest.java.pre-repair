package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import org.xmlpull.v1.XmlPullParserException; // just to have an import for XMLStreamReader/Writer stubs
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;
import java.io.*;
import java.net.URLConnection;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;
import java.util.zip.InflaterInputStream;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class IOUtilitiesTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    /* ----------------------------------------------------------------------
     *  Public methods of IOUtilities (signatures)
     * ---------------------------------------------------------------------- */
    // 1. public static InputStream getInputStream(URLConnection c) throws IOException
    // 2. public static void transfer(File f, URLConnection c, TransferCallback cb) throws Exception
    // 3. public static void transfer(URLConnection c, File f, TransferCallback cb) throws Exception
    // 4. public static void transfer(InputStream s, File f, TransferCallback cb) throws Exception
    // 5. public static void transfer(InputStream in, OutputStream out, TransferCallback cb) throws IOException
    // 6. public static void transfer(InputStream in, byte[] bytes) throws IOException
    // 7. public static void transfer(InputStream in, OutputStream out) throws IOException
    // 8. public static void transfer(File file, OutputStream out) throws IOException
    // 9. public static void close(XMLStreamReader reader)
    // 10. public static void close(XMLStreamWriter writer)
    // 11. public static void close(Closeable c)
    // 12. public static void flush(Flushable f)
    // 13. public static void flush(XMLStreamWriter writer)
    // 14. public static byte[] inputStreamToBytes(InputStream in)
    // 15. public static void transfer(URLConnection c, byte[] bytes) throws IOException
    // 16. public static void compressBytes(ByteArrayOutputStream original, ByteArrayOutputStream compressed) throws IOException
    // 17. public static void compressBytes(FastByteArrayOutputStream original, FastByteArrayOutputStream compressed) throws IOException
    // 18. public static byte[] compressBytes(byte[] bytes)
    // 19. public static byte[] compressBytes(byte[] bytes, int offset, int len)
    // 20. public static byte[] uncompressBytes(byte[] bytes)
    // 21. public static byte[] uncompressBytes(byte[] bytes, int offset, int len)

    /* ----------------------------------------------------------------------
     *  Helper classes
     * ---------------------------------------------------------------------- */

    /** Minimal URLConnection implementation that allows us to control the streams
     *  and the content‑encoding header. */
    private static class DummyURLConnection extends URLConnection {
        private final InputStream in;
        private final OutputStream out;
        private final String encoding;

        protected DummyURLConnection(InputStream in, OutputStream out, String encoding) {
            super(null);
            this.in = in;
            this.out = out;
            this.encoding = encoding;
        }

        @Override
        public void connect() { /* no‑op */ }

        @Override
        public InputStream getInputStream() {
            return in;
        }

        @Override
        public OutputStream getOutputStream() {
            return out;
        }

        @Override
        public String getContentEncoding() {
            return encoding;
        }
    }

    /** Simple TransferCallback that records transferred bytes and can be
     *  configured to cancel after a given number of calls. */
    private static class RecordingCallback implements TransferCallback {
        private final ByteArrayOutputStream recorded = new ByteArrayOutputStream();
        private final int cancelAfter; // cancel after this many invocations, -1 = never cancel
        private int callCount = 0;

        RecordingCallback() {
            this(-1);
        }

        RecordingCallback(int cancelAfter) {
            this.cancelAfter = cancelAfter;
        }

        @Override
        public void bytesTransferred(byte[] bytes, int count) {
            try {
                recorded.write(bytes, 0, count);
            } catch (IOException ignored) { }
            callCount++;
        }

        @Override
        public boolean isCancelled() {
            return cancelAfter != -1 && callCount >= cancelAfter;
        }

        public byte[] getRecorded() {
            return recorded.toByteArray();
        }
    }

    /** Closeable that throws an IOException when close() is called – used to test
     *  the silent‑exception handling of IOUtilities.close(Closeable). */
    private static class BadCloseable implements Closeable {
        @Override
        public void close() throws IOException {
            throw new IOException("forced close failure");
        }
    }

    /** Flushable that throws an IOException when flush() is called – used to test
     *  the silent‑exception handling of IOUtilities.flush(Flushable). */
    private static class BadFlushable implements Flushable {
        @Override
        public void flush() throws IOException {
            throw new IOException("forced flush failure");
        }
    }

    /** Stub XMLStreamReader that throws on close(). */
    private static class BadXMLStreamReader implements XMLStreamReader {
        @Override public void close() throws XMLStreamException { throw new XMLStreamException("bad reader"); }
        // The rest of the methods are never called in our tests – provide empty bodies.
        @Override public Object getProperty(String name) { return null; }
        @Override public int next() { return 0; }
        @Override public void require(int type, String namespaceURI, String localName) {}
        @Override public String getElementText() { return null; }
        @Override public int nextTag() { return 0; }
        @Override public boolean hasNext() { return false; }
        @Override public void close() throws XMLStreamException {}
        @Override public String getNamespaceURI(String prefix) { return null; }
        @Override public boolean isStartElement() { return false; }
        @Override public boolean isEndElement() { return false; }
        @Override public boolean isCharacters() { return false; }
        @Override public boolean isWhiteSpace() { return false; }
        @Override public String getLocalName() { return null; }
        @Override public boolean hasName() { return false; }
        @Override public String getPrefix() { return null; }
        @Override public String getNamespaceURI() { return null; }
        @Override public java.util.Iterator getAttributeNames() { return null; }
        @Override public String getAttributeValue(String namespaceURI, String localName) { return null; }
        @Override public int getAttributeCount() { return 0; }
        @Override public javax.xml.namespace.QName getName() { return null; }
        @Override public String getNamespaceContext() { return null; }
        @Override public int getEventType() { return 0; }
        @Override public String getText() { return null; }
        @Override public char[] getTextCharacters() { return new char[0]; }
        @Override public int getTextStart() { return 0; }
        @Override public int getTextLength() { return 0; }
        @Override public String getEncoding() { return null; }
        @Override public boolean hasText() { return false; }
        @Override public java.io.Reader getCharacterStream() { return null; }
        @Override public void require(int type, String namespaceURI, String localName) throws XMLStreamException {}
        @Override public String getAttributeLocalName(int index) { return null; }
        @Override public String getAttributePrefix(int index) { return null; }
        @Override public String getAttributeNamespace(int index) { return null; }
        @Override public String getAttributeType(int index) { return null; }
        @Override public String getAttributeValue(int index) { return null; }
        @Override public javax.xml.namespace.QName getAttributeName(int index) { return null; }
        @Override public java.util.Iterator getNamespacePrefixes() { return null; }
        @Override public java.util.Iterator getNamespaceContext() { return null; }
        @Override public String getNamespaceURI(String prefix) { return null; }
        @Override public java.util.Iterator getNamespacePrefixes() { return null; }
        @Override public boolean isAttributeSpecified(int index) { return false; }
        @Override public int getNamespaceCount() { return 0; }
        @Override public String getNamespacePrefix(int index) { return null; }
        @Override public String getNamespaceURI(int index) { return null; }
        @Override public java.util.Iterator getNamespacePrefixes() { return null; }
        @Override public java.util.Iterator getNamespaceContext() { return null; }
        @Override public boolean isStandalone() { return false; }
        @Override public java.io.Reader getCharacterStream() { return null; }
        @Override public void setCharacterStream(java.io.Reader reader) {}
        @Override public java.io.InputStream getByteStream() { return null; }
        @Override public void setByteStream(java.io.InputStream input) {}
        @Override public String getSystemId() { return null; }
        @Override public void setSystemId(String systemId) {}
        @Override public String getPublicId() { return null; }
        @Override public void setPublicId(String publicId) {}
        @Override public String getBaseURI() { return null; }
        @Override public void setBaseURI(String baseURI) {}
        @Override public java.io.InputStream getByteStream() { return null; }
        @Override public void setByteStream(java.io.InputStream input) {}
        @Override public java.io.Reader getCharacterStream() { return null; }
        @Override public void setCharacterStream(java.io.Reader reader) {}
        @Override public String getEncoding() { return null; }
        @Override public void setEncoding(String encoding) {}
        @Override public boolean hasText() { return false; }
        @Override public java.util.Map getProperty(java.lang.String name) { return null; }
        @Override public java.lang.Object getProperty(java.lang.String name) { return null; }
        @Override public java.util.Iterator getNamespacePrefixes() { return null; }
    }

    /** Stub XMLStreamWriter that throws on flush(). */
    private static class BadXMLStreamWriter implements XMLStreamWriter {
        @Override public void flush() throws XMLStreamException { throw new XMLStreamException("bad writer"); }
        @Override public void close() throws XMLStreamException {}
        // All other methods are no‑ops for our test purposes.
        @Override public void writeStartElement(String localName) {}
        @Override public void writeStartElement(String namespaceURI, String localName) {}
        @Override public void writeStartElement(String prefix, String localName, String namespaceURI) {}
        @Override public void writeEmptyElement(String namespaceURI, String localName) {}
        @Override public void writeEmptyElement(String prefix, String localName, String namespaceURI) {}
        @Override public void writeEmptyElement(String localName) {}
        @Override public void writeEndElement() {}
        @Override public void writeEndDocument() {}
        @Override public void close() throws XMLStreamException {}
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
     *  Basic test cases
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetInputStream_NoEncoding() throws IOException {
        byte[] data = "plain data".getBytes("UTF-8");
        InputStream source = new ByteArrayInputStream(data);
        DummyURLConnection conn = new DummyURLConnection(source, new ByteArrayOutputStream(), null);

        InputStream result = IOUtilities.getInputStream(conn);
        byte[] read = IOUtilities.inputStreamToBytes(result);
        assertArrayEquals(data, read);
    }

    @Test
    public void testGetInputStream_GzipEncoding() throws IOException {
        byte[] original = "gzip compressed".getBytes("UTF-8");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(original);
        }
        InputStream gzipIn = new ByteArrayInputStream(baos.toByteArray());
        DummyURLConnection conn = new DummyURLConnection(gzipIn, new ByteArrayOutputStream(), "gzip");

        InputStream result = IOUtilities.getInputStream(conn);
        assertTrue(result instanceof GZIPInputStream);
        byte[] read = IOUtilities.inputStreamToBytes(result);
        assertArrayEquals(original, read);
    }

    @Test
    public void testGetInputStream_DeflateEncoding() throws IOException {
        byte[] original = "deflate compressed".getBytes("UTF-8");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DeflaterOutputStream dos = new DeflaterOutputStream(baos);
        dos.write(original);
        dos.close();

        InputStream deflateIn = new ByteArrayInputStream(baos.toByteArray());
        DummyURLConnection conn = new DummyURLConnection(deflateIn, new ByteArrayOutputStream(), "deflate");

        InputStream result = IOUtilities.getInputStream(conn);
        assertTrue(result instanceof InflaterInputStream);
        byte[] read = IOUtilities.inputStreamToBytes(result);
        assertArrayEquals(original, read);
    }

    @Test
    public void testTransfer_InputStream_To_OutputStream_WithCallback() throws IOException {
        byte[] payload = new byte[100_000];
        Arrays.fill(payload, (byte) 7);
        InputStream in = new ByteArrayInputStream(payload);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        RecordingCallback cb = new RecordingCallback();
        IOUtilities.transfer(in, out, cb);
        assertArrayEquals(payload, out.toByteArray());
        assertArrayEquals(payload, cb.getRecorded());
    }

    @Test
    public void testTransfer_InputStream_To_OutputStream_Cancelled() throws IOException {
        byte[] payload = new byte[50_000];
        Arrays.fill(payload, (byte) 1);
        InputStream in = new ByteArrayInputStream(payload);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Cancel after the first buffer (32 768 bytes)
        RecordingCallback cb = new RecordingCallback(1);
        IOUtilities.transfer(in, out, cb);

        // The output should contain at most TRANSFER_BUFFER bytes
        assertTrue(out.size() <= 32768);
        // The callback recorded exactly the same bytes that were written
        assertArrayEquals(out.toByteArray(), cb.getRecorded());
    }

    @Test
    public void testTransfer_InputStream_To_ByteArrayExact() throws IOException {
        byte[] source = {1, 2, 3, 4, 5};
        InputStream in = new ByteArrayInputStream(source);
        byte[] target = new byte[5];
        IOUtilities.transfer(in, target);
        assertArrayEquals(source, target);
    }

    @Test(expected = IOException.class)
    public void testTransfer_InputStream_To_ByteArray_TooShort() throws IOException {
        byte[] source = {9, 9, 9};
        InputStream in = new ByteArrayInputStream(source);
        byte[] target = new byte[5]; // longer than source
        IOUtilities.transfer(in, target); // should throw because not enough bytes
    }

    @Test
    public void testTransfer_File_To_OutputStream_Flushes() throws Exception {
        File tempFile = tempFolder.newFile("source.txt");
        byte[] content = "file content".getBytes("UTF-8");
        Files.write(tempFile.toPath(), content);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(tempFile, out);
        assertArrayEquals(content, out.toByteArray());
    }

    @Test
    public void testCloseAndFlush_SilentOnException() {
        // close(Closeable) with exception
        BadCloseable bad = new BadCloseable();
        // No exception should propagate
        IOUtilities.close(bad);

        // flush(Flushable) with exception
        BadFlushable badFlush = new BadFlushable();
        IOUtilities.flush(badFlush);

        // close(XMLStreamReader) with exception
        BadXMLStreamReader badReader = new BadXMLStreamReader();
        IOUtilities.close(badReader);

        // close(XMLStreamWriter) with exception
        BadXMLStreamWriter badWriter = new BadXMLStreamWriter();
        IOUtilities.close(badWriter);

        // flush(XMLStreamWriter) with exception
        IOUtilities.flush(badWriter);
    }

    @Test
    public void testInputStreamToBytes_ReturnsNullOnError() {
        InputStream throwing = new InputStream() {
            @Override public int read() throws IOException { throw new IOException("boom"); }
        };
        assertNull(IOUtilities.inputStreamToBytes(throwing));
    }

    @Test
    public void testCompressAndUncompress_ByteArray() {
        byte[] data = "some repetitive data some repetitive data".getBytes();
        byte[] compressed = IOUtilities.compressBytes(data);
        assertNotNull(compressed);
        assertTrue(compressed.length < data.length); // should be smaller

        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(data, uncompressed);
    }

    @Test
    public void testCompressBytes_ByteArrayWithOffset() {
        byte[] data = "ABCDEFGHIJ".getBytes();
        // compress only the middle 5 bytes ("FGHIJ")
        byte[] compressed = IOUtilities.compressBytes(data, 5, 5);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("FGHIJ".getBytes(), uncompressed);
    }

    @Test
    public void testUncompressBytes_NonGzippedReturnsOriginal() {
        byte[] plain = "plain text".getBytes();
        byte[] result = IOUtilities.uncompressBytes(plain);
        assertSame(plain, result);
    }

    @Test
    public void testTransfer_File_To_URLConnection() throws Exception {
        // Prepare source file
        File src = tempFolder.newFile("src.txt");
        byte[] data = "connection test".getBytes("UTF-8");
        Files.write(src.toPath(), data);

        // Destination: a DummyURLConnection that captures the output stream
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        DummyURLConnection conn = new DummyURLConnection(null, capturedOut, null);

        // Transfer without a callback (null)
        IOUtilities.transfer(src, conn, null);
        assertArrayEquals(data, capturedOut.toByteArray());
    }

    @Test
    public void testTransfer_URLConnection_To_File_WithGzip() throws Exception {
        // Create gzipped source data
        byte[] original = "gzip source".getBytes("UTF-8");
        ByteArrayOutputStream gzBaos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(gzBaos)) {
            gos.write(original);
        }
        InputStream gzIn = new ByteArrayInputStream(gzBaos.toByteArray());

        // Dummy connection with gzip encoding
        DummyURLConnection conn = new DummyURLConnection(gzIn, null, "gzip");

        File dest = tempFolder.newFile("dest.txt");
        IOUtilities.transfer(conn, dest, null);
        byte[] written = Files.readAllBytes(dest.toPath());
        assertArrayEquals(original, written);
    }

    @Test
    public void testTransfer_URLConnection_WithByteArray() throws Exception {
        byte[] payload = "byte array payload".getBytes("UTF-8");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        DummyURLConnection conn = new DummyURLConnection(null, out, null);

        IOUtilities.transfer(conn, payload);
        assertArrayEquals(payload, out.toByteArray());
    }

    @Test
    public void testCompressBytes_FastByteArrayOutputStream() throws IOException {
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write("fast stream".getBytes("UTF-8"));
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();

        IOUtilities.compressBytes(original, compressed);
        // Decompress and verify
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
        assertArrayEquals(original.toByteArray(), uncompressed);
    }

    @Test
    public void testCompressBytes_ByteArrayOutputStream() throws IOException {
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write("regular stream".getBytes("UTF-8"));
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();

        IOUtilities.compressBytes(original, compressed);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
        assertArrayEquals(original.toByteArray(), uncompressed);
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case / exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testTransfer_InputStream_To_OutputStream_NullCallback() throws IOException {
        byte[] data = "no callback".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Should not throw NPE
        IOUtilities.transfer(in, out, null);
        assertArrayEquals(data, out.toByteArray());
    }

    @Test
    public void testTransfer_EmptyFile_To_OutputStream() throws Exception {
        File empty = tempFolder.newFile("empty.txt");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(empty, out);
        assertEquals(0, out.size());
    }

    @Test
    public void testCompressBytes_NullArray_ThrowsRuntimeException() {
        try {
            IOUtilities.compressBytes((byte[]) null);
            fail("Expected RuntimeException");
        } catch (RuntimeException e) {
            assertThat(e.getCause(), instanceOf(NullPointerException.class));
        }
    }

    @Test
    public void testUncompressBytes_InvalidGzipThrowsRuntimeException() {
        byte[] notGzipped = "not gzipped".getBytes();
        // Force ByteUtilities.isGzipped to return true by using a valid gzip header but corrupt body
        byte[] corrupted = new byte[] { (byte)0x1f, (byte)0x8b, 0, 0, 0, 0, 0, 0, 0, 0 };
        // The utility checks the header via ByteUtilities.isGzipped (outside our control),
        // so we use the corrupted array directly.
        try {
            IOUtilities.uncompressBytes(corrupted);
            fail("Expected RuntimeException due to decompression failure");
        } catch (RuntimeException e) {
            assertThat(e.getMessage(), containsString("Error uncompressing bytes"));
        }
    }

    @Test
    public void testClose_NullArguments_NoException() {
        IOUtilities.close((Closeable) null);
        IOUtilities.close((XMLStreamReader) null);
        IOUtilities.close((XMLStreamWriter) null);
        IOUtilities.flush((Flushable) null);
        IOUtilities.flush((XMLStreamWriter) null);
        // If any of these threw, the test would fail.
    }
}
