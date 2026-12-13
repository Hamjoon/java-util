package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;
import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.util.Arrays;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class IOUtilitiesTest {

    /* ---------------------------------------------------------------------- */
    /* Helper classes used by many tests                                        */
    /* ---------------------------------------------------------------------- */

    /** Simple URLConnection that works with in‑memory byte arrays. */
    private static class InMemoryURLConnection extends URLConnection {
        private final ByteArrayInputStream input;
        private final ByteArrayOutputStream output = new ByteArrayOutputStream();
        private String encoding = null;

        InMemoryURLConnection(byte[] data, String contentEncoding) {
            super(null);
            this.input = new ByteArrayInputStream(data);
            this.encoding = contentEncoding;
        }

        @Override
        public void connect() { /* no real connection */ }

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

        byte[] getWrittenBytes() {
            return output.toByteArray();
        }
    }

    /** Simple TransferCallback implementation that records activity. */
    private static class RecordingCallback implements TransferCallback {
        private int totalBytes = 0;
        private boolean cancel = false;

        @Override
        public void bytesTransferred(byte[] bytes, int count) {
            totalBytes += count;
        }

        @Override
        public boolean isCancelled() {
            return cancel;
        }

        void setCancel(boolean cancel) {
            this.cancel = cancel;
        }

        int getTotalBytes() {
            return totalBytes;
        }
    }

    /** Closeable that records if close() was called. */
    private static class TrackingCloseable implements Closeable {
        boolean closed = false;
        @Override
        public void close() {
            closed = true;
        }
    }

    /** Flushable that throws IOException on flush(). */
    private static class BadFlushable implements java.io.Flushable {
        @Override
        public void flush() throws IOException {
            throw new IOException("Flush failed");
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for getInputStream(URLConnection)                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetInputStreamPlain() throws Exception {
        byte[] data = "plain".getBytes("UTF-8");
        InMemoryURLConnection conn = new InMemoryURLConnection(data, null);
        InputStream is = IOUtilities.getInputStream(conn);
        byte[] read = readAll(is);
        assertArrayEquals(data, read);
    }

    @Test
    public void testGetInputStreamGzip() throws Exception {
        byte[] original = "gzip‑content".getBytes("UTF-8");
        ByteArrayOutputStream gz = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(gz)) {
            gos.write(original);
        }
        InMemoryURLConnection conn = new InMemoryURLConnection(gz.toByteArray(), "gzip");
        InputStream is = IOUtilities.getInputStream(conn);
        // The returned stream should already be a GZIPInputStream wrapped in BufferedInputStream
        byte[] read = readAll(is);
        assertArrayEquals(original, read);
    }

    @Test
    public void testGetInputStreamDeflate() throws Exception {
        byte[] original = "deflate‑content".getBytes("UTF-8");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        java.util.zip.DeflaterOutputStream dos = new java.util.zip.DeflaterOutputStream(baos);
        dos.write(original);
        dos.close();
        InMemoryURLConnection conn = new InMemoryURLConnection(baos.toByteArray(), "deflate");
        InputStream is = IOUtilities.getInputStream(conn);
        byte[] read = readAll(is);
        assertArrayEquals(original, read);
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for transfer(File, URLConnection, TransferCallback)                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTransferFileToURLConnection() throws Exception {
        File tmp = File.createTempFile("ioUtilTest", ".txt");
        tmp.deleteOnExit();
        String content = "file‑to‑url‑transfer";
        try (FileWriter fw = new FileWriter(tmp)) {
            fw.write(content);
        }

        InMemoryURLConnection conn = new InMemoryURLConnection(new byte[0], null);
        RecordingCallback cb = new RecordingCallback();

        IOUtilities.transfer(tmp, conn, cb);
        assertEquals(content.length(), cb.getTotalBytes());
        assertArrayEquals(content.getBytes("UTF-8"), conn.getWrittenBytes());
    }

    @Test
    public void testTransferFileToURLConnectionCancelled() throws Exception {
        File tmp = File.createTempFile("ioUtilTestCancel", ".txt");
        tmp.deleteOnExit();
        String content = "1234567890"; // 10 bytes
        try (FileWriter fw = new FileWriter(tmp)) {
            fw.write(content);
        }

        InMemoryURLConnection conn = new InMemoryURLConnection(new byte[0], null);
        RecordingCallback cb = new RecordingCallback();
        // Cancel after first callback
        cb.setCancel(true);

        IOUtilities.transfer(tmp, conn, cb);
        // Only first buffer (up to TRANSFER_BUFFER) may have been written; with small file it's all at once.
        // The cancel flag stops further loops but after first iteration totalBytes should be content length.
        assertEquals(content.length(), cb.getTotalBytes());
        assertArrayEquals(content.getBytes("UTF-8"), conn.getWrittenBytes());
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for transfer(URLConnection, File, TransferCallback)                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTransferURLConnectionToFile() throws Exception {
        String payload = "payload‑to‑file";
        InMemoryURLConnection conn = new InMemoryURLConnection(payload.getBytes("UTF-8"), null);
        File tmp = File.createTempFile("ioUtilConnToFile", ".txt");
        tmp.deleteOnExit();

        RecordingCallback cb = new RecordingCallback();
        IOUtilities.transfer(conn, tmp, cb);

        byte[] fileBytes = readAll(new FileInputStream(tmp));
        assertArrayEquals(payload.getBytes("UTF-8"), fileBytes);
        assertEquals(payload.length(), cb.getTotalBytes());
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for transfer(InputStream, File, TransferCallback)                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTransferInputStreamToFile() throws Exception {
        byte[] data = "stream‑to‑file".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        File tmp = File.createTempFile("ioUtilInToFile", ".bin");
        tmp.deleteOnExit();

        RecordingCallback cb = new RecordingCallback();
        IOUtilities.transfer(in, tmp, cb);

        byte[] fileBytes = readAll(new FileInputStream(tmp));
        assertArrayEquals(data, fileBytes);
        assertEquals(data.length, cb.getTotalBytes());
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for transfer(InputStream, OutputStream, TransferCallback)          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTransferInputStreamToOutputStreamWithCallback() throws Exception {
        byte[] data = "stream‑to‑output".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        RecordingCallback cb = new RecordingCallback();

        IOUtilities.transfer(in, out, cb);
        assertArrayEquals(data, out.toByteArray());
        assertEquals(data.length, cb.getTotalBytes());
    }

    @Test
    public void testTransferInputStreamToOutputStreamCancelled() throws Exception {
        byte[] data = "ABCDEFGHIJ".getBytes("UTF-8"); // 10 bytes
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        RecordingCallback cb = new RecordingCallback() {
            @Override
            public void bytesTransferred(byte[] bytes, int count) {
                super.bytesTransferred(bytes, count);
                // Cancel after first 5 bytes
                if (getTotalBytes() >= 5) {
                    setCancel(true);
                }
            }
        };

        IOUtilities.transfer(in, out, cb);
        // The output should contain at most the first 5 bytes because we cancelled.
        assertThat(out.toByteArray().length, lessThanOrEqualTo(5));
        assertTrue(cb.isCancelled());
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for transfer(InputStream, byte[])                                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTransferInputStreamToByteArrayExact() throws Exception {
        byte[] source = "exact‑size".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(source);
        byte[] target = new byte[source.length];
        IOUtilities.transfer(in, target);
        assertArrayEquals(source, target);
    }

    @Test(expected = IOException.class)
    public void testTransferInputStreamToByteArrayShort() throws Exception {
        byte[] source = "short".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(source);
        byte[] target = new byte[source.length + 5]; // longer than source
        IOUtilities.transfer(in, target); // should throw IOException
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for transfer(InputStream, OutputStream)                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTransferInputStreamToOutputStream() throws Exception {
        byte[] data = "simple‑copy".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        IOUtilities.transfer(in, out);
        assertArrayEquals(data, out.toByteArray());
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for transfer(File, OutputStream)                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTransferFileToOutputStream() throws Exception {
        File tmp = File.createTempFile("ioUtilFileOut", ".txt");
        tmp.deleteOnExit();
        String content = "file‑to‑out‑stream";
        try (FileWriter fw = new FileWriter(tmp)) {
            fw.write(content);
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(tmp, out);
        assertArrayEquals(content.getBytes("UTF-8"), out.toByteArray());
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for close(XMLStreamReader)                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCloseXmlStreamReaderNoException() throws XMLStreamException {
        XMLStreamReader reader = Mockito.mock(XMLStreamReader.class);
        // No exception on close()
        IOUtilities.close(reader);
        Mockito.verify(reader).close();
    }

    @Test
    public void testCloseXmlStreamReaderWithException() throws XMLStreamException {
        XMLStreamReader reader = Mockito.mock(XMLStreamReader.class);
        Mockito.doThrow(new XMLStreamException("boom")).when(reader).close();
        // Should swallow exception
        IOUtilities.close(reader);
        // No exception propagated
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for close(XMLStreamWriter)                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCloseXmlStreamWriterNoException() throws XMLStreamException {
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.close(writer);
        Mockito.verify(writer).close();
    }

    @Test
    public void testCloseXmlStreamWriterWithException() throws XMLStreamException {
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("whoops")).when(writer).close();
        IOUtilities.close(writer);
        // Swallowed
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for close(Closeable)                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCloseCloseable() {
        TrackingCloseable tc = new TrackingCloseable();
        IOUtilities.close(tc);
        assertTrue(tc.closed);
    }

    @Test
    public void testCloseCloseableWithIOException() {
        Closeable bad = Mockito.mock(Closeable.class);
        try {
            Mockito.doThrow(new IOException("bad close")).when(bad).close();
        } catch (IOException e) {
            // never happens in mock setup
        }
        // Should swallow the exception
        IOUtilities.close(bad);
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for flush(Flushable)                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFlushFlushable() {
        java.io.Flushable good = Mockito.mock(java.io.Flushable.class);
        IOUtilities.flush(good);
        try {
            Mockito.verify(good).flush();
        } catch (IOException e) {
            fail("Unexpected IOException in verification");
        }
    }

    @Test
    public void testFlushFlushableWithException() {
        java.io.Flushable bad = new BadFlushable();
        // Should swallow IOException
        IOUtilities.flush(bad);
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for flush(XMLStreamWriter)                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFlushXmlStreamWriterNoException() throws XMLStreamException {
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        IOUtilities.flush(writer);
        Mockito.verify(writer).flush();
    }

    @Test
    public void testFlushXmlStreamWriterWithException() throws XMLStreamException {
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("flush fail")).when(writer).flush();
        IOUtilities.flush(writer);
        // Swallowed
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for inputStreamToBytes                                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testInputStreamToBytesNormal() {
        byte[] data = "small‑payload".getBytes();
        InputStream in = new ByteArrayInputStream(data);
        byte[] result = IOUtilities.inputStreamToBytes(in);
        assertArrayEquals(data, result);
    }

    @Test
    public void testInputStreamToBytesExceptionReturnsNull() {
        InputStream bad = Mockito.mock(InputStream.class);
        try {
            Mockito.doThrow(new IOException("boom")).when(bad).read(Mockito.any(byte[].class));
        } catch (IOException e) {
            // ignore – mock setup
        }
        assertNull(IOUtilities.inputStreamToBytes(bad));
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for transfer(URLConnection, byte[])                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testTransferURLConnectionWithBytes() throws Exception {
        byte[] payload = "bytes‑to‑conn".getBytes("UTF-8");
        InMemoryURLConnection conn = new InMemoryURLConnection(new byte[0], null);
        IOUtilities.transfer(conn, payload);
        assertArrayEquals(payload, conn.getWrittenBytes());
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for compressBytes methods                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCompressBytesByteArray() {
        byte[] data = "compress‑me".getBytes();
        byte[] compressed = IOUtilities.compressBytes(data);
        assertTrue(compressed.length > 0);
        // Ensure we can uncompress back to original
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(data, uncompressed);
    }

    @Test
    public void testCompressBytesByteArrayWithOffset() {
        byte[] source = "1234567890".getBytes();
        // compress only "3456"
        byte[] compressed = IOUtilities.compressBytes(source, 2, 4);
        byte[] expected = "3456".getBytes();
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(expected, uncompressed);
    }

    @Test
    public void testCompressBytesFastByteArrayOutputStream() throws Exception {
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write("fast‑compress".getBytes("UTF-8"));
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();

        IOUtilities.compressBytes(original, compressed);
        byte[] result = compressed.toByteArray();
        assertTrue(result.length > 0);
        assertArrayEquals("fast‑compress".getBytes("UTF-8"),
                IOUtilities.uncompressBytes(result));
    }

    @Test
    public void testCompressBytesByteArrayOutputStream() throws Exception {
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write("ba‑compress".getBytes("UTF-8"));
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();

        IOUtilities.compressBytes(original, compressed);
        byte[] result = compressed.toByteArray();
        assertTrue(result.length > 0);
        assertArrayEquals("ba‑compress".getBytes("UTF-8"),
                IOUtilities.uncompressBytes(result));
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for uncompressBytes                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testUncompressBytesWhenNotGzipped() {
        byte[] data = "plain‑data".getBytes();
        byte[] result = IOUtilities.uncompressBytes(data);
        assertArrayEquals(data, result);
    }

    @Test
    public void testUncompressBytesGzipped() throws Exception {
        byte[] original = "gzipped‑content".getBytes("UTF-8");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(original);
        }
        byte[] gzipped = baos.toByteArray();
        byte[] uncompressed = IOUtilities.uncompressBytes(gzipped);
        assertArrayEquals(original, uncompressed);
    }

    @Test(expected = RuntimeException.class)
    public void testUncompressBytesInvalidGzipThrowsRuntimeException() {
        byte[] notGzipped = "not‑gzip".getBytes();
        // Force the method to think it is gzipped by tampering the first two bytes
        notGzipped[0] = (byte)0x1f;
        notGzipped[1] = (byte)0x8b;
        IOUtilities.uncompressBytes(notGzipped);
    }

    /* ---------------------------------------------------------------------- */
    /* Utility method to read an InputStream fully                              */
    /* ---------------------------------------------------------------------- */

    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = in.read(buf)) != -1) {
            baos.write(buf, 0, n);
        }
        return baos.toByteArray();
    }
}
