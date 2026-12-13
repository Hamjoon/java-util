package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;
import java.io.*;
import java.net.URLConnection;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.zip.*;

import static org.junit.Assert.*;

public class IOUtilitiesTest {

    /* ---------------------------------------------------------------------- */
    /* Helper classes                                                         */
    /* ---------------------------------------------------------------------- */

    /** Simple TransferCallback that records invocations and can be forced to cancel. */
    private static class RecordingCallback implements TransferCallback {
        private int totalBytes = 0;
        private boolean cancel = false;
        private int invokeCount = 0;

        void setCancel(boolean cancel) { this.cancel = cancel; }

        int getTotalBytes() { return totalBytes; }

        int getInvokeCount() { return invokeCount; }

        @Override
        public void bytesTransferred(byte[] bytes, int count) {
            totalBytes += count;
            invokeCount++;
        }

        @Override
        public boolean isCancelled() {
            return cancel;
        }
    }

    /** Minimal URLConnection that returns predefined streams and encoding. */
    private static class StubURLConnection extends URLConnection {
        private final InputStream input;
        private final OutputStream output;
        private final String encoding;

        StubURLConnection(InputStream input, OutputStream output, String encoding) {
            super(null);
            this.input = input;
            this.output = output;
            this.encoding = encoding;
        }

        @Override
        public void connect() throws IOException {
            // No network activity.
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
    }

    /** InputStream that throws IOException on read – used to test exception‑suppressed methods. */
    private static class FaultyInputStream extends InputStream {
        @Override
        public int read() throws IOException {
            throw new IOException("forced read error");
        }
    }

    /** Closeable that throws IOException on close – used to test close‑suppression. */
    private static class FaultyCloseable implements Closeable {
        @Override
        public void close() throws IOException {
            throw new IOException("forced close error");
        }
    }

    /** Flushable that throws IOException on flush – used to test flush‑suppression. */
    private static class FaultyFlushable implements Flushable {
        @Override
        public void flush() throws IOException {
            throw new IOException("forced flush error");
        }
    }

    /** XMLStreamReader that throws XMLStreamException on close. */
    private static class FaultyXMLReader implements XMLStreamReader {
        @Override public void close() throws XMLStreamException { throw new XMLStreamException("forced"); }
        // All other methods can be left empty / default because they are never called.
        @Override public Object getProperty(String name) { return null; }
        @Override public int next() { return 0; }
        @Override public void require(int type, String namespaceURI, String localName) {}
        @Override public String getElementText() { return null; }
        @Override public int nextTag() { return 0; }
        @Override public boolean hasNext() { return false; }
        @Override public void closeElement() {}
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
        @Override public int getTextLength() { return 0; }
        @Override public int getTextOffset() { return 0; }
        @Override public String getText() { return null; }
        @Override public char[] getTextCharacters() { return new char[0]; }
        @Override public int getTextCharacters(int sourceStart, char[] target, int targetStart, int length) { return 0; }
        @Override public java.io.Reader getElementTextReader() { return null; }
        @Override public java.util.Iterator getAttributeNames() { return null; }
        @Override public java.util.Iterator getNamespacePrefixes() { return null; }
        @Override public java.util.Iterator getElementNames() { return null; }
        @Override public java.io.Reader getElementTextReader(java.util.Iterator) { return null; }
    }

    /** XMLStreamWriter that throws XMLStreamException on close / flush. */
    private static class FaultyXMLWriter implements XMLStreamWriter {
        @Override public void close() throws XMLStreamException { throw new XMLStreamException("forced"); }
        @Override public void flush() throws XMLStreamException { throw new XMLStreamException("forced"); }
        // No‑op stubs for the rest of the API.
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

    /* ---------------------------------------------------------------------- */
    /* getInputStream tests                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetInputStream_NoCompression() throws Exception {
        byte[] data = "plain text".getBytes("UTF-8");
        StubURLConnection conn = new StubURLConnection(new ByteArrayInputStream(data), null, null);
        InputStream is = IOUtilities.getInputStream(conn);
        byte[] read = IOUtilities.inputStreamToBytes(is);
        assertArrayEquals(data, read);
    }

    @Test
    public void testGetInputStream_GzipCompression() throws Exception {
        byte[] original = "gzip compressed".getBytes("UTF-8");
        byte[] gzipped = IOUtilities.compressBytes(original);
        StubURLConnection conn = new StubURLConnection(new ByteArrayInputStream(gzipped), null, "gzip");
        InputStream is = IOUtilities.getInputStream(conn);
        byte[] read = IOUtilities.inputStreamToBytes(is);
        assertArrayEquals(original, read);
    }

    @Test
    public void testGetInputStream_DeflateCompression() throws Exception {
        byte[] original = "deflate compressed".getBytes("UTF-8");
        // Produce raw deflate data (no zlib header)
        Deflater deflater = new Deflater();
        deflater.setInput(original);
        deflater.finish();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[256];
        while (!deflater.finished()) {
            int cnt = deflater.deflate(buf);
            baos.write(buf, 0, cnt);
        }
        byte[] deflated = baos.toByteArray();

        StubURLConnection conn = new StubURLConnection(new ByteArrayInputStream(deflated), null, "deflate");
        InputStream is = IOUtilities.getInputStream(conn);
        byte[] read = IOUtilities.inputStreamToBytes(is);
        assertArrayEquals(original, read);
    }

    /* ---------------------------------------------------------------------- */
    /* transfer(File, URLConnection, TransferCallback)                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTransferFileToURLConnection_WithCallback() throws Exception {
        // Prepare source file
        File src = Files.createTempFile("ioUtilSrc", ".txt").toFile();
        src.deleteOnExit();
        byte[] content = "Hello Transfer".getBytes("UTF-8");
        Files.write(src.toPath(), content);

        // Destination stub that captures written bytes
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        StubURLConnection conn = new StubURLConnection(null, captured, null);

        RecordingCallback cb = new RecordingCallback();
        IOUtilities.transfer(src, conn, cb);

        assertArrayEquals(content, captured.toByteArray());
        assertEquals(content.length, cb.getTotalBytes());
        assertTrue(cb.getInvokeCount() > 0);
    }

    @Test
    public void testTransferFileToURLConnection_CancelledEarly() throws Exception {
        File src = Files.createTempFile("ioUtilSrcCancel", ".txt").toFile();
        src.deleteOnExit();
        byte[] content = new byte[20000]; // larger than buffer to ensure multiple reads
        Arrays.fill(content, (byte) 'A');
        Files.write(src.toPath(), content);

        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        StubURLConnection conn = new StubURLConnection(null, captured, null);

        RecordingCallback cb = new RecordingCallback();
        // Cancel after first callback invocation
        cb.setCancel(true);
        IOUtilities.transfer(src, conn, cb);

        // The captured output should be smaller than the full content (because we cancelled)
        assertTrue(captured.size() < content.length);
        // At least one callback should have been invoked
        assertTrue(cb.getInvokeCount() >= 1);
    }

    /* ---------------------------------------------------------------------- */
    /* transfer(URLConnection, File, TransferCallback)                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTransferURLConnectionToFile_WithGzip() throws Exception {
        byte[] original = "Data for download".getBytes("UTF-8");
        byte[] gzipped = IOUtilities.compressBytes(original);
        StubURLConnection conn = new StubURLConnection(new ByteArrayInputStream(gzipped), null, "gzip");

        File dest = Files.createTempFile("ioUtilDest", ".txt").toFile();
        dest.deleteOnExit();

        RecordingCallback cb = new RecordingCallback();
        IOUtilities.transfer(conn, dest, cb);

        byte[] readBack = Files.readAllBytes(dest.toPath());
        assertArrayEquals(original, readBack);
        assertEquals(original.length, cb.getTotalBytes());
    }

    /* ---------------------------------------------------------------------- */
    /* transfer(InputStream, File, TransferCallback)                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTransferInputStreamToFile() throws Exception {
        byte[] data = "Stream to file".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        File outFile = Files.createTempFile("ioUtilStreamFile", ".bin").toFile();
        outFile.deleteOnExit();

        RecordingCallback cb = new RecordingCallback();
        IOUtilities.transfer(in, outFile, cb);

        byte[] fromFile = Files.readAllBytes(outFile.toPath());
        assertArrayEquals(data, fromFile);
        assertEquals(data.length, cb.getTotalBytes());
    }

    /* ---------------------------------------------------------------------- */
    /* transfer(InputStream, OutputStream, TransferCallback)                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTransferInputStreamToOutputStream_NoCallback() throws Exception {
        byte[] payload = "No callback test".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(payload);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        IOUtilities.transfer(in, out, null);
        assertArrayEquals(payload, out.toByteArray());
    }

    @Test
    public void testTransferInputStreamToOutputStream_WithCallback() throws Exception {
        byte[] payload = new byte[50000];
        Arrays.fill(payload, (byte) 'X');
        InputStream in = new ByteArrayInputStream(payload);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        RecordingCallback cb = new RecordingCallback();
        IOUtilities.transfer(in, out, cb);

        assertArrayEquals(payload, out.toByteArray());
        assertEquals(payload.length, cb.getTotalBytes());
        assertTrue(cb.getInvokeCount() > 0);
    }

    /* ---------------------------------------------------------------------- */
    /* transfer(InputStream, byte[]) – exact length & error case               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTransferInputStreamIntoExactArray_Succeeds() throws Exception {
        byte[] source = "Exact length".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(source);
        byte[] target = new byte[source.length];

        IOUtilities.transfer(in, target);
        assertArrayEquals(source, target);
    }

    @Test(expected = IOException.class)
    public void testTransferInputStreamIntoExactArray_ThrowsWhenShort() throws Exception {
        byte[] source = "short".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(source);
        byte[] target = new byte[source.length + 5]; // larger than stream

        IOUtilities.transfer(in, target); // should throw IOException
    }

    /* ---------------------------------------------------------------------- */
    /* transfer(InputStream, OutputStream) – simple copy                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTransferInputStreamToOutputStream_SimpleCopy() throws Exception {
        byte[] data = "Simple copy".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        IOUtilities.transfer(in, out);
        assertArrayEquals(data, out.toByteArray());
    }

    /* ---------------------------------------------------------------------- */
    /* transfer(File, OutputStream) – flush verification                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTransferFileToOutputStream_Flushes() throws Exception {
        byte[] data = "Flush test".getBytes("UTF-8");
        File src = Files.createTempFile("ioUtilFlushSrc", ".txt").toFile();
        src.deleteOnExit();
        Files.write(src.toPath(), data);

        // A Flushable that records whether flush() was called
        class FlushRecordingOutputStream extends OutputStream implements Flushable {
            private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
            boolean flushed = false;

            @Override public void write(int b) { baos.write(b); }

            @Override public void flush() { flushed = true; }

            byte[] toByteArray() { return baos.toByteArray(); }
        }

        FlushRecordingOutputStream out = new FlushRecordingOutputStream();
        IOUtilities.transfer(src, out);
        assertArrayEquals(data, out.toByteArray());
        assertTrue("OutputStream should have been flushed", out.flushed);
    }

    /* ---------------------------------------------------------------------- */
    /* close(Closeable) – null & exception suppression                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCloseCloseable_NullDoesNothing() {
        // Should not throw
        IOUtilities.close((Closeable) null);
    }

    @Test
    public void testCloseCloseable_WithExceptionIsSuppressed() {
        // Should not propagate exception
        IOUtilities.close(new FaultyCloseable());
    }

    /* ---------------------------------------------------------------------- */
    /* close(XMLStreamReader) – null & exception suppression                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCloseXMLStreamReader_NullDoesNothing() {
        IOUtilities.close((XMLStreamReader) null);
    }

    @Test
    public void testCloseXMLStreamReader_WithExceptionIsSuppressed() {
        IOUtilities.close(new FaultyXMLReader());
    }

    /* ---------------------------------------------------------------------- */
    /* close(XMLStreamWriter) – null & exception suppression                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCloseXMLStreamWriter_NullDoesNothing() {
        IOUtilities.close((XMLStreamWriter) null);
    }

    @Test
    public void testCloseXMLStreamWriter_WithExceptionIsSuppressed() {
        IOUtilities.close(new FaultyXMLWriter());
    }

    /* ---------------------------------------------------------------------- */
    /* flush(Flushable) – null & exception suppression                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFlushFlushable_NullDoesNothing() {
        IOUtilities.flush((Flushable) null);
    }

    @Test
    public void testFlushFlushable_WithExceptionIsSuppressed() {
        IOUtilities.flush(new FaultyFlushable());
    }

    /* ---------------------------------------------------------------------- */
    /* flush(XMLStreamWriter) – null & exception suppression                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFlushXMLStreamWriter_NullDoesNothing() {
        IOUtilities.flush((XMLStreamWriter) null);
    }

    @Test
    public void testFlushXMLStreamWriter_WithExceptionIsSuppressed() {
        IOUtilities.flush(new FaultyXMLWriter());
    }

    /* ---------------------------------------------------------------------- */
    /* inputStreamToBytes – normal and error path                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testInputStreamToBytes_Normal() throws Exception {
        byte[] data = "Stream to bytes".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        byte[] result = IOUtilities.inputStreamToBytes(in);
        assertArrayEquals(data, result);
    }

    @Test
    public void testInputStreamToBytes_OnExceptionReturnsNull() {
        InputStream faulty = new FaultyInputStream();
        assertNull(IOUtilities.inputStreamToBytes(faulty));
    }

    /* ---------------------------------------------------------------------- */
    /* transfer(URLConnection, byte[]) – writes correctly                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTransferURLConnectionWithBytes() throws Exception {
        byte[] payload = "Byte array payload".getBytes("UTF-8");
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        StubURLConnection conn = new StubURLConnection(null, captured, null);
        IOUtilities.transfer(conn, payload);
        assertArrayEquals(payload, captured.toByteArray());
    }

    /* ---------------------------------------------------------------------- */
    /* compressBytes / uncompressBytes – round‑trip tests                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCompressAndUncompressByteArray_RoundTrip() {
        byte[] original = "RoundTripData1234567890".getBytes();
        byte[] compressed = IOUtilities.compressBytes(original);
        assertNotNull(compressed);
        assertTrue("Compressed data should be smaller than original", compressed.length < original.length);

        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(original, uncompressed);
    }

    @Test
    public void testCompressBytes_WithOffsetAndLength() {
        byte[] source = "ABCDEFGHIJ".getBytes(); // 10 bytes
        byte[] compressed = IOUtilities.compressBytes(source, 2, 5); // "CDEFG"
        byte[] expected = "CDEFG".getBytes();
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(expected, uncompressed);
    }

    @Test
    public void testUncompressBytes_NonGzippedReturnsOriginal() {
        byte[] plain = "NotCompressed".getBytes();
        byte[] result = IOUtilities.uncompressBytes(plain);
        assertSame("Should return the same instance when not gzipped", plain, result);
    }

    @Test
    public void testCompressBytes_FastByteArrayOutputStream() throws Exception {
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write("FastStreamData".getBytes());

        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);

        // Decompress and verify
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
        assertArrayEquals(original.toByteArray(), uncompressed);
    }

    @Test
    public void testCompressBytes_ByteArrayOutputStream() throws Exception {
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write("ByteArrayOutput".getBytes());

        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);

        // Decompress and verify
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
        assertArrayEquals(original.toByteArray(), uncompressed);
    }

    /* ---------------------------------------------------------------------- */
    /* Additional edge cases: transfer(File, OutputStream) null handling       */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testTransferFileToOutputStream_NullFileThrows() throws Exception {
        IOUtilities.transfer((File) null, new ByteArrayOutputStream());
    }

    @Test(expected = NullPointerException.class)
    public void testTransferFileToOutputStream_NullOutputThrows() throws Exception {
        File src = Files.createTempFile("ioUtilNullOut", ".txt").toFile();
        src.deleteOnExit();
        IOUtilities.transfer(src, (OutputStream) null);
    }
}
