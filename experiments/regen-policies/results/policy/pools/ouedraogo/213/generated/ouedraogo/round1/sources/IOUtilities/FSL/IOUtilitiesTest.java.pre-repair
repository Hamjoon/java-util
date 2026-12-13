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
import java.util.ArrayList;
import java.util.List;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPOutputStream;

import static org.junit.Assert.*;

public class IOUtilitiesTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /** -----------------------------------------------------------------------
     *  Helper classes
     *  ----------------------------------------------------------------------- */
    private static class StubURLConnection extends URLConnection {
        private final InputStream input;
        private final ByteArrayOutputStream output = new ByteArrayOutputStream();
        private final String encoding;

        protected StubURLConnection(InputStream input, String encoding) {
            super(null);
            this.input = input;
            this.encoding = encoding;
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
            return encoding;
        }

        public byte[] getWrittenBytes() {
            return output.toByteArray();
        }
    }

    private static class CancelAfterFirstChunkCallback implements TransferCallback {
        private final List<byte[]> chunks = new ArrayList<>();
        private boolean cancelled = false;

        @Override
        public void bytesTransferred(byte[] bytes, int count) {
            byte[] copy = new byte[count];
            System.arraycopy(bytes, 0, copy, 0, count);
            chunks.add(copy);
            cancelled = true; // request cancellation after first chunk
        }

        @Override
        public boolean isCancelled() {
            return cancelled;
        }

        public List<byte[]> getChunks() {
            return chunks;
        }
    }

    /** -----------------------------------------------------------------------
     *  getInputStream()
     *  ----------------------------------------------------------------------- */
    @Test
    public void testGetInputStreamGzip() throws Exception {
        byte[] original = "gzip test payload".getBytes("UTF-8");
        byte[] gzipped = IOUtilities.compressBytes(original);
        StubURLConnection conn = new StubURLConnection(new ByteArrayInputStream(gzipped), "gzip");

        InputStream is = IOUtilities.getInputStream(conn);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(is, out);
        assertArrayEquals(original, out.toByteArray());
    }

    @Test
    public void testGetInputStreamDeflate() throws Exception {
        byte[] original = "deflate test payload".getBytes("UTF-8");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (DeflaterOutputStream dos = new DeflaterOutputStream(baos)) {
            dos.write(original);
        }
        byte[] deflated = baos.toByteArray();

        StubURLConnection conn = new StubURLConnection(new ByteArrayInputStream(deflated), "deflate");
        InputStream is = IOUtilities.getInputStream(conn);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(is, out);
        assertArrayEquals(original, out.toByteArray());
    }

    @Test
    public void testGetInputStreamNoEncoding() throws Exception {
        byte[] original = "plain payload".getBytes("UTF-8");
        StubURLConnection conn = new StubURLConnection(new ByteArrayInputStream(original), null);
        InputStream is = IOUtilities.getInputStream(conn);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(is, out);
        assertArrayEquals(original, out.toByteArray());
    }

    /** -----------------------------------------------------------------------
     *  transfer(InputStream, OutputStream, TransferCallback)
     *  ----------------------------------------------------------------------- */
    @Test
    public void testTransferWithCallbackAndCancellation() throws Exception {
        byte[] data = new byte[IOUtilities.TRANSFER_BUFFER * 2]; // two buffers worth
        for (int i = 0; i < data.length; i++) data[i] = (byte) i;

        ByteArrayInputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        CancelAfterFirstChunkCallback cb = new CancelAfterFirstChunkCallback();
        IOUtilities.transfer(in, out, cb);

        // Only the first buffer should have been written because we cancelled
        assertEquals(IOUtilities.TRANSFER_BUFFER, out.size());
        // Verify that the callback saw exactly one chunk
        assertEquals(1, cb.getChunks().size());
        assertArrayEquals(
                java.util.Arrays.copyOfRange(data, 0, IOUtilities.TRANSFER_BUFFER),
                cb.getChunks().get(0));
    }

    @Test
    public void testTransferWithCallbackNoCancellation() throws Exception {
        byte[] data = "callback test".getBytes("UTF-8");
        ByteArrayInputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        final List<Integer> sizes = new ArrayList<>();
        TransferCallback cb = new TransferCallback() {
            @Override
            public void bytesTransferred(byte[] bytes, int count) {
                sizes.add(count);
            }
        };

        IOUtilities.transfer(in, out, cb);
        assertArrayEquals(data, out.toByteArray());
        // The whole payload fits in one buffer
        assertEquals(1, sizes.size());
        assertEquals(data.length, (int) sizes.get(0));
    }

    /** -----------------------------------------------------------------------
     *  transfer(InputStream, byte[])
     *  ----------------------------------------------------------------------- */
    @Test
    public void testTransferIntoByteArray() throws Exception {
        byte[] source = "exact size".getBytes("UTF-8");
        ByteArrayInputStream in = new ByteArrayInputStream(source);
        byte[] dest = new byte[source.length];
        IOUtilities.transfer(in, dest);
        assertArrayEquals(source, dest);
    }

    /** -----------------------------------------------------------------------
     *  transfer(InputStream, OutputStream)
     *  ----------------------------------------------------------------------- */
    @Test
    public void testTransferStreamToStream() throws Exception {
        byte[] payload = "stream to stream".getBytes("UTF-8");
        ByteArrayInputStream in = new ByteArrayInputStream(payload);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(in, out);
        assertArrayEquals(payload, out.toByteArray());
    }

    /** -----------------------------------------------------------------------
     *  transfer(File, OutputStream) and flush verification
     *  ----------------------------------------------------------------------- */
    @Test
    public void testTransferFileToOutputStream() throws Exception {
        File temp = folder.newFile("sample.txt");
        byte[] content = "file content".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(temp)) {
            fos.write(content);
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(temp, out);
        assertArrayEquals(content, out.toByteArray());
    }

    /** -----------------------------------------------------------------------
     *  close(Closeable) and close(Flushable) suppress exceptions
     *  ----------------------------------------------------------------------- */
    @Test
    public void testCloseCloseableSuppressesException() {
        Closeable bad = new Closeable() {
            @Override
            public void close() throws IOException {
                throw new IOException("boom");
            }
        };
        // Should not throw
        IOUtilities.close(bad);
    }

    @Test
    public void testCloseFlushableSuppressesException() {
        Flushable bad = new Flushable() {
            @Override
            public void flush() throws IOException {
                throw new IOException("boom");
            }
        };
        IOUtilities.flush(bad);
    }

    /** -----------------------------------------------------------------------
     *  close(XMLStreamReader) and close(XMLStreamWriter) suppress XMLStreamException
     *  ----------------------------------------------------------------------- */
    @Test
    public void testCloseXMLStreamReaderSuppressesException() {
        XMLStreamReader reader = new XMLStreamReader() {
            @Override public void close() throws XMLStreamException { throw new XMLStreamException("boom"); }
            // all other methods return defaults / null – they are never called in the test
            @Override public Object getProperty(String name) { return null; }
            @Override public int next() { return 0; }
            @Override public void require(int type, String namespaceURI, String localName) {}
            @Override public String getElementText() { return null; }
            @Override public int nextTag() { return 0; }
            @Override public boolean hasNext() { return false; }
            @Override public String getNamespaceURI(String prefix) { return null; }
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
            @Override public int getLocation() { return 0; }
            @Override public String getText() { return null; }
            @Override public char[] getTextCharacters() { return new char[0]; }
            @Override public int getTextCharacters(int sourceStart, char[] target, int targetStart, int length) { return 0; }
            @Override public int getTextStart() { return 0; }
            @Override public int getTextLength() { return 0; }
            @Override public String getEncoding() { return null; }
            @Override public boolean hasText() { return false; }
            @Override public java.io.Reader getCharacterStream() { return null; }
            @Override public java.io.InputStream getBinaryStream() { return null; }
            @Override public java.util.Iterator getAttributeNames() { return null; }
            @Override public String getAttributeValue(String namespaceURI, String localName) { return null; }
            @Override public int getAttributeCount() { return 0; }
            @Override public QName getAttributeName(int index) { return null; }
            @Override public String getAttributeNamespace(int index) { return null; }
            @Override public String getAttributeLocalName(int index) { return null; }
            @Override public String getAttributePrefix(int index) { return null; }
            @Override public String getAttributeType(int index) { return null; }
            @Override public String getAttributeValue(int index) { return null; }
            @Override public boolean isAttributeSpecified(int index) { return false; }
            @Override public int getNamespaceCount() { return 0; }
            @Override public String getNamespacePrefix(int index) { return null; }
            @Override public String getNamespaceURI(int index) { return null; }
            @Override public NamespaceContext getNamespaceContext() { return null; }
            @Override public int getEventType() { return 0; }
            @Override public String getTextCharacters(int sourceStart, char[] target, int targetStart, int length) { return null; }
        };
        // No exception should be propagated
        IOUtilities.close(reader);
    }

    @Test
    public void testCloseXMLStreamWriterSuppressesException() {
        XMLStreamWriter writer = new XMLStreamWriter() {
            @Override public void close() throws XMLStreamException { throw new XMLStreamException("boom"); }
            // other methods are no‑ops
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
            @Override public void setNamespaceContext(NamespaceContext context) {}
            @Override public NamespaceContext getNamespaceContext() { return null; }
            @Override public Object getProperty(String name) { return null; }
        };
        IOUtilities.close(writer);
    }

    /** -----------------------------------------------------------------------
     *  inputStreamToBytes()
     *  ----------------------------------------------------------------------- */
    @Test
    public void testInputStreamToBytesSuccess() throws Exception {
        byte[] data = "byte array".getBytes("UTF-8");
        ByteArrayInputStream in = new ByteArrayInputStream(data);
        byte[] result = IOUtilities.inputStreamToBytes(in);
        assertArrayEquals(data, result);
    }

    @Test
    public void testInputStreamToBytesWhenExceptionReturnsNull() throws Exception {
        InputStream bad = new InputStream() {
            @Override public int read() throws IOException { throw new IOException("boom"); }
        };
        assertNull(IOUtilities.inputStreamToBytes(bad));
    }

    /** -----------------------------------------------------------------------
     *  transfer(URLConnection, byte[])
     *  ----------------------------------------------------------------------- */
    @Test
    public void testTransferBytesToURLConnection() throws Exception {
        byte[] payload = "payload".getBytes("UTF-8");
        StubURLConnection conn = new StubURLConnection(null, null);
        IOUtilities.transfer(conn, payload);
        assertArrayEquals(payload, conn.getWrittenBytes());
    }

    /** -----------------------------------------------------------------------
     *  compressBytes / uncompressBytes (byte[])
     *  ----------------------------------------------------------------------- */
    @Test
    public void testCompressAndUncompressBytesRoundTrip() {
        byte[] original = "some data to compress".getBytes();
        byte[] compressed = IOUtilities.compressBytes(original);
        assertNotNull(compressed);
        assertTrue(compressed.length > 0);
        assertFalse(java.util.Arrays.equals(original, compressed));

        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(original, uncompressed);
    }

    @Test
    public void testUncompressBytesWhenNotGzippedReturnsOriginal() {
        byte[] plain = "plain data".getBytes();
        byte[] result = IOUtilities.uncompressBytes(plain);
        assertSame(plain, result);
    }

    /** -----------------------------------------------------------------------
     *  compressBytes(ByteArrayOutputStream, ByteArrayOutputStream)
     *  ----------------------------------------------------------------------- */
    @Test
    public void testCompressByteArrayOutputStream() throws Exception {
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write("output stream data".getBytes("UTF-8"));
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();

        IOUtilities.compressBytes(original, compressed);
        byte[] compressedBytes = compressed.toByteArray();
        assertTrue(compressedBytes.length > 0);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressedBytes);
        assertArrayEquals(original.toByteArray(), uncompressed);
    }

    /** -----------------------------------------------------------------------
     *  compressBytes(FastByteArrayOutputStream, FastByteArrayOutputStream)
     *  ----------------------------------------------------------------------- */
    @Test
    public void testCompressFastByteArrayOutputStream() throws Exception {
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write("fast stream data".getBytes("UTF-8"));
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();

        IOUtilities.compressBytes(original, compressed);
        byte[] compressedBytes = compressed.toByteArray();
        assertTrue(compressedBytes.length > 0);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressedBytes);
        assertArrayEquals(original.toByteArray(), uncompressed);
    }

    /** -----------------------------------------------------------------------
     *  TransferCallback default cancellation (should be false)
     *  ----------------------------------------------------------------------- */
    @Test
    public void testTransferCallbackDefaultIsCancelled() {
        TransferCallback cb = new TransferCallback() {
            @Override
            public void bytesTransferred(byte[] bytes, int count) {
                // no‑op
            }
        };
        assertFalse(cb.isCancelled());
    }
}
