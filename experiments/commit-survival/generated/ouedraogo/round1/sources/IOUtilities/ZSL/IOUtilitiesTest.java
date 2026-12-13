package com.cedarsoftware.util;
import org.mockito.invocation.Location;


import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.junit.Rule;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;
import java.io.*;
import java.net.URLConnection;
import java.util.Arrays;
import java.util.zip.*;

import static org.junit.Assert.*;

public class IOUtilitiesTest
{
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /* ----------------------------------------------------------------------
       Helper classes
       ---------------------------------------------------------------------- */

    /** Simple URLConnection that allows us to control the input, output and
        content‑encoding for the tests. */
    private static class TestURLConnection extends URLConnection
    {
        private final ByteArrayInputStream input;
        private final ByteArrayOutputStream output = new ByteArrayOutputStream();
        private final String encoding;

        TestURLConnection(InputStream in, String encoding)
        {
            super(null);
            this.input = new ByteArrayInputStream(readAll(in));
            this.encoding = encoding;
        }

        private static byte[] readAll(InputStream in)
        {
            try (ByteArrayOutputStream baos = new ByteArrayOutputStream())
            {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) != -1) baos.write(buf, 0, n);
                return baos.toByteArray();
            }
            catch (IOException e)
            {
                return new byte[0];
            }
        }

        @Override
        public void connect() { /* no real connection */ }

        @Override
        public InputStream getInputStream()
        {
            return input;
        }

        @Override
        public OutputStream getOutputStream()
        {
            return output;
        }

        @Override
        public String getContentEncoding()
        {
            return encoding;
        }

        byte[] getCapturedOutput()
        {
            return output.toByteArray();
        }
    }

    private static class RecordingCallback implements TransferCallback
    {
        private final ByteArrayOutputStream recorded = new ByteArrayOutputStream();
        private final int cancelAfterBytes;
        private int total = 0;

        RecordingCallback()
        {
            this(-1);
        }

        RecordingCallback(int cancelAfterBytes)
        {
            this.cancelAfterBytes = cancelAfterBytes;
        }

        @Override
        public void bytesTransferred(byte[] bytes, int count)
        {
            recorded.write(bytes, 0, count);
            total += count;
        }

        @Override
        public boolean isCancelled()
        {
            return cancelAfterBytes >= 0 && total >= cancelAfterBytes;
        }

        byte[] getRecorded()
        {
            return recorded.toByteArray();
        }
    }

    /* ----------------------------------------------------------------------
       Tests for getInputStream
       ---------------------------------------------------------------------- */

    @Test
    public void testGetInputStreamGzip() throws Exception
    {
        byte[] original = "gzip‑test‑payload".getBytes("UTF-8");
        ByteArrayOutputStream gzipped = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(gzipped))
        {
            gos.write(original);
        }

        TestURLConnection conn = new TestURLConnection(
                new ByteArrayInputStream(gzipped.toByteArray()), "gzip");

        InputStream in = IOUtilities.getInputStream(conn);
        byte[] read = in.readAllBytes();
        assertArrayEquals("Decompressed bytes must match original", original, read);
    }

    @Test
    public void testGetInputStreamDeflate() throws Exception
    {
        byte[] original = "deflate‑test‑payload".getBytes("UTF-8");
        ByteArrayOutputStream deflated = new ByteArrayOutputStream();
        try (DeflaterOutputStream dos = new DeflaterOutputStream(deflated))
        {
            dos.write(original);
        }

        TestURLConnection conn = new TestURLConnection(
                new ByteArrayInputStream(deflated.toByteArray()), "deflate");

        InputStream in = IOUtilities.getInputStream(conn);
        byte[] read = in.readAllBytes();
        assertArrayEquals("Decompressed bytes must match original", original, read);
    }

    @Test
    public void testGetInputStreamNoEncoding() throws Exception
    {
        byte[] payload = "plain‑payload".getBytes("UTF-8");
        TestURLConnection conn = new TestURLConnection(
                new ByteArrayInputStream(payload), null);

        InputStream in = IOUtilities.getInputStream(conn);
        byte[] read = in.readAllBytes();
        assertArrayEquals("Bytes must be unchanged when no encoding", payload, read);
    }

    /* ----------------------------------------------------------------------
       Tests for transfer(File, URLConnection, TransferCallback)
       ---------------------------------------------------------------------- */

    @Test
    public void testTransferFileToURLConnection() throws Exception
    {
        File src = folder.newFile("src.txt");
        byte[] data = "file‑to‑url".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(src))
        {
            fos.write(data);
        }

        TestURLConnection conn = new TestURLConnection(new ByteArrayInputStream(new byte[0]), null);
        RecordingCallback cb = new RecordingCallback();

        IOUtilities.transfer(src, conn, cb);

        assertArrayEquals("Callback must receive same data", data, cb.getRecorded());
        assertArrayEquals("URLConnection must receive same data", data, conn.getCapturedOutput());
    }

    @Test
    public void testTransferFileToURLConnectionCancelled() throws Exception
    {
        File src = folder.newFile("src2.txt");
        byte[] data = new byte[100_000]; // larger than internal buffer to get multiple reads
        Arrays.fill(data, (byte) 7);
        try (FileOutputStream fos = new FileOutputStream(src))
        {
            fos.write(data);
        }

        TestURLConnection conn = new TestURLConnection(new ByteArrayInputStream(new byte[0]), null);
        // Cancel after first 32 768 bytes (the internal buffer size)
        RecordingCallback cb = new RecordingCallback(IOUtilities.TRANSFER_BUFFER);

        IOUtilities.transfer(src, conn, cb);

        assertEquals("Callback should stop after cancel threshold",
                IOUtilities.TRANSFER_BUFFER, cb.getRecorded().length);
        assertEquals("URLConnection should stop after cancel threshold",
                IOUtilities.TRANSFER_BUFFER, conn.getCapturedOutput().length);
    }

    /* ----------------------------------------------------------------------
       Tests for transfer(URLConnection, File, TransferCallback)
       ---------------------------------------------------------------------- */

    @Test
    public void testTransferURLConnectionToFile() throws Exception
    {
        byte[] payload = "url‑to‑file".getBytes("UTF-8");
        TestURLConnection conn = new TestURLConnection(new ByteArrayInputStream(payload), null);
        File dest = folder.newFile("dest.txt");
        RecordingCallback cb = new RecordingCallback();

        IOUtilities.transfer(conn, dest, cb);

        byte[] fileBytes = java.nio.file.Files.readAllBytes(dest.toPath());
        assertArrayEquals("File must contain data from connection", payload, fileBytes);
        assertArrayEquals("Callback must receive same data", payload, cb.getRecorded());
    }

    /* ----------------------------------------------------------------------
       Tests for transfer(InputStream, File, TransferCallback)
       ---------------------------------------------------------------------- */

    @Test
    public void testTransferInputStreamToFile() throws Exception
    {
        byte[] payload = "stream‑to‑file".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(payload);
        File dest = folder.newFile("streamDest.txt");
        RecordingCallback cb = new RecordingCallback();

        IOUtilities.transfer(in, dest, cb);

        byte[] fileBytes = java.nio.file.Files.readAllBytes(dest.toPath());
        assertArrayEquals("File must contain data from InputStream", payload, fileBytes);
        assertArrayEquals("Callback must receive same data", payload, cb.getRecorded());
    }

    /* ----------------------------------------------------------------------
       Tests for transfer(InputStream, OutputStream, TransferCallback)
       ---------------------------------------------------------------------- */

    @Test
    public void testTransferInputStreamToOutputStreamWithCallback() throws Exception
    {
        byte[] payload = "in‑out‑callback".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(payload);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        RecordingCallback cb = new RecordingCallback();

        IOUtilities.transfer(in, out, cb);

        assertArrayEquals("Output stream must receive data", payload, out.toByteArray());
        assertArrayEquals("Callback must receive data", payload, cb.getRecorded());
    }

    @Test
    public void testTransferInputStreamToOutputStreamWithoutCallback() throws Exception
    {
        byte[] payload = "in‑out‑no‑cb".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(payload);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        IOUtilities.transfer(in, out);

        assertArrayEquals("Output stream must receive data", payload, out.toByteArray());
    }

    /* ----------------------------------------------------------------------
       Tests for transfer(InputStream, byte[])
       ---------------------------------------------------------------------- */

    @Test
    public void testTransferInputStreamToExactByteArray() throws Exception
    {
        byte[] payload = "exact‑size".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(payload);
        byte[] target = new byte[payload.length];

        IOUtilities.transfer(in, target);
        assertArrayEquals("Byte array must be filled completely", payload, target);
    }

    @Test(expected = IOException.class)
    public void testTransferInputStreamToUndersizedByteArrayThrows() throws Exception
    {
        byte[] payload = "too‑big".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(payload);
        byte[] target = new byte[payload.length - 2]; // intentionally too small

        IOUtilities.transfer(in, target);
    }

    /* ----------------------------------------------------------------------
       Tests for transfer(File, OutputStream)
       ---------------------------------------------------------------------- */

    @Test
    public void testTransferFileToOutputStream() throws Exception
    {
        File src = folder.newFile("src3.txt");
        byte[] data = "file‑to‑out".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(src))
        {
            fos.write(data);
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(src, out);
        assertArrayEquals("Output stream must receive file data", data, out.toByteArray());
    }

    /* ----------------------------------------------------------------------
       Tests for close and flush helpers
       ---------------------------------------------------------------------- */

    @Test
    public void testCloseHelpersDoNotThrowOnNull()
    {
        // All should be no‑ops, just ensure they don't throw
        IOUtilities.close((XMLStreamReader) null);
        IOUtilities.close((XMLStreamWriter) null);
        IOUtilities.close((Closeable) null);
        IOUtilities.flush((Flushable) null);
        IOUtilities.flush((XMLStreamWriter) null);
    }

    @Test
    public void testCloseXMLStreamReaderAndWriterQuietly()
    {
        // Create dummy implementations that throw on close/flush to verify suppression
        XMLStreamReader reader = new XMLStreamReader()
        {
            @Override public void close() throws XMLStreamException { throw new XMLStreamException("reader‑close"); }
            // Remaining methods are irrelevant for this test – provide empty bodies
            @Override public Object getProperty(String name) { return null; }
            @Override public int next() { return 0; }
            @Override public void require(int type, String namespaceURI, String localName) {}
            @Override public String getElementText() { return null; }
            @Override public int nextTag() { return 0; }
            @Override public boolean hasNext() { return false; }
            @Override public void closeElement() {}
            @Override public boolean isStartElement() { return false; }
            @Override public boolean isEndElement() { return false; }
            @Override public boolean isCharacters() { return false; }
            @Override public boolean isWhiteSpace() { return false; }
            @Override public String getLocalName() { return null; }
            @Override public boolean hasName() { return false; }
            @Override public String getNamespaceURI() { return null; }
            @Override public String getPrefix() { return null; }
            @Override public String getVersion() { return null; }
            @Override public String getCharacterEncodingScheme() { return null; }
            @Override public String getPITarget() { return null; }
            @Override public String getPIData() { return null; }
            @Override public int getAttributeCount() { return 0; }
            @Override public String getAttributeLocalName(int index) { return null; }
            @Override public String getAttributeNamespace(int index) { return null; }
            @Override public String getAttributePrefix(int index) { return null; }
            @Override public String getAttributeType(int index) { return null; }
            @Override public String getAttributeValue(int index) { return null; }
            @Override public String getAttributeValue(String namespaceURI, String localName) { return null; }
            @Override public boolean isAttributeSpecified(int index) { return false; }
            @Override public int getNamespaceCount() { return 0; }
            @Override public String getNamespacePrefix(int index) { return null; }
            @Override public String getNamespaceURI(int index) { return null; }
            @Override public String getNamespaceURI(String prefix) { return null; }
            @Override public int getEventType() { return 0; }
            @Override public String getText() { return null; }
            @Override public char[] getTextCharacters() { return new char[0]; }
            @Override public int getTextCharacters(int sourceStart, char[] target, int targetStart, int length) { return 0; }
            @Override public int getTextStart() { return 0; }
            @Override public int getTextLength() { return 0; }
            @Override public String getEncoding() { return null; }
            @Override public boolean hasText() { return false; }
            @Override public Location getLocation() { return null; }
            @Override public QName getName() { return null; }
            @Override public String getLocalName(int index) { return null; }
            @Override public boolean hasName(int index) { return false; }
            @Override public String getNamespaceURI(int index) { return null; }
            @Override public String getPrefix(int index) { return null; }
            @Override public String getNamespaceURI() { return null; }
            @Override public String getPrefix() { return null; }
            @Override public String getNamespaceContext() { return null; }
            @Override public int getNamespaceCount(int index) { return 0; }
            @Override public boolean isStandalone() { return false; }
            @Override public boolean standaloneSet() { return false; }
            @Override public String getVersion() { return null; }
            @Override public boolean isProcessingInstruction() { return false; }
            @Override public boolean isEntityReference() { return false; }
            @Override public boolean isStartDocument() { return false; }
            @Override public boolean isEndDocument() { return false; }
            @Override public boolean isAttribute() { return false; }
            @Override public boolean isNamespace() { return false; }
            @Override public boolean isComment() { return false; }
            @Override public boolean isDTD() { return false; }
            @Override public boolean isCDATA() { return false; }
            @Override public boolean isEntityReferenceDeclaration() { return false; }
            @Override public boolean isNotationDeclaration() { return false; }
            @Override public boolean isElementDeclaration() { return false; }
            @Override public boolean isAttributeDeclaration() { return false; }
            @Override public boolean isNamespaceDeclaration() { return false; }
            @Override public boolean isProcessingInstructionDeclaration() { return false; }
            @Override public boolean isEntityDeclaration() { return false; }
        };

        XMLStreamWriter writer = new XMLStreamWriter()
        {
            @Override public void close() throws XMLStreamException { throw new XMLStreamException("writer‑close"); }
            @Override public void flush() throws XMLStreamException { throw new XMLStreamException("writer‑flush"); }
            // Remaining methods are no‑ops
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
        };

        // Should not throw despite the exceptions inside
        IOUtilities.close(reader);
        IOUtilities.close(writer);
        IOUtilities.flush(writer);
    }

    @Test
    public void testFlushHelperDoesNotThrowOnIOException()
    {
        Flushable badFlush = new Flushable()
        {
            @Override public void flush() throws IOException { throw new IOException("flush‑fail"); }
        };
        // No exception should propagate
        IOUtilities.flush(badFlush);
    }

    /* ----------------------------------------------------------------------
       Tests for inputStreamToBytes
       ---------------------------------------------------------------------- */

    @Test
    public void testInputStreamToBytesSuccess()
    {
        byte[] payload = "to‑bytes".getBytes();
        InputStream in = new ByteArrayInputStream(payload);
        byte[] result = IOUtilities.inputStreamToBytes(in);
        assertArrayEquals("Result must equal original payload", payload, result);
    }

    @Test
    public void testInputStreamToBytesReturnsNullOnError()
    {
        InputStream bad = new InputStream()
        {
            @Override public int read() throws IOException { throw new IOException("forced"); }
        };
        assertNull("Should return null when an exception occurs", IOUtilities.inputStreamToBytes(bad));
    }

    /* ----------------------------------------------------------------------
       Tests for transfer(URLConnection, byte[])
       ---------------------------------------------------------------------- */

    @Test
    public void testTransferURLConnectionByteArray() throws Exception
    {
        byte[] payload = "conn‑bytes".getBytes("UTF-8");
        TestURLConnection conn = new TestURLConnection(new ByteArrayInputStream(new byte[0]), null);
        IOUtilities.transfer(conn, payload);
        assertArrayEquals("URLConnection must receive exact payload", payload, conn.getCapturedOutput());
    }

    /* ----------------------------------------------------------------------
       Tests for compressBytes / uncompressBytes round‑trip
       ---------------------------------------------------------------------- */

    @Test
    public void testCompressAndUncompressByteArrayRoundTrip()
    {
        byte[] original = "compress‑round‑trip‑payload".getBytes();
        byte[] compressed = IOUtilities.compressBytes(original);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("Uncompressed data must equal original", original, uncompressed);
    }

    @Test
    public void testCompressBytesWithOffsetAndLength()
    {
        byte[] data = "0123456789ABCDEF".getBytes();
        int offset = 4;
        int len = 8; // "456789AB"
        byte[] expected = Arrays.copyOfRange(data, offset, offset + len);
        byte[] compressed = IOUtilities.compressBytes(data, offset, len);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("Only the selected slice should survive round‑trip", expected, uncompressed);
    }

    @Test
    public void testCompressBytesWithFastByteArrayOutputStream()
    {
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write("fast‑byte‑array".getBytes());
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();

        IOUtilities.compressBytes(original, compressed);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
        assertArrayEquals("Compressed‑then‑uncompressed data must equal original", original.toByteArray(), uncompressed);
    }

    @Test
    public void testCompressBytesWithByteArrayOutputStream()
    {
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write("byte‑array‑output".getBytes());
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();

        IOUtilities.compressBytes(original, compressed);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
        assertArrayEquals("Compressed‑then‑uncompressed data must equal original", original.toByteArray(), uncompressed);
    }

    @Test
    public void testUncompressBytesReturnsSameWhenNotGzipped()
    {
        byte[] plain = "plain‑not‑gzipped".getBytes();
        assertArrayEquals("Should return the same array when not gzipped", plain,
                IOUtilities.uncompressBytes(plain));
    }
}
