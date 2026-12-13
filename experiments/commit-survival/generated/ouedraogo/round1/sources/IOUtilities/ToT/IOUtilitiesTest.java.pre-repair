package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import org.mockito.Mockito;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;
import java.io.*;
import java.net.URLConnection;
import java.util.Arrays;
import java.util.zip.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IOUtilitiesTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /*** Helper classes ***/

    /** Simple TransferCallback that records the total number of bytes transferred
     *  and can be configured to cancel after a given number of bytes. */
    private static class RecordingCallback implements IOUtilities.TransferCallback {
        private final int cancelAfter; // -1 = never cancel
        private int total = 0;
        private boolean cancelled = false;

        RecordingCallback(int cancelAfter) {
            this.cancelAfter = cancelAfter;
        }

        @Override
        public void bytesTransferred(byte[] bytes, int count) {
            total += count;
            if (cancelAfter >= 0 && total >= cancelAfter) {
                cancelled = true;
            }
        }

        @Override
        public boolean isCancelled() {
            return cancelled;
        }

        int getTotal() {
            return total;
        }
    }

    /** InputStream that throws IOException on read – used to verify that
     *  inputStreamToBytes returns null on error. */
    private static class BrokenInputStream extends InputStream {
        @Override
        public int read() throws IOException {
            throw new IOException("forced failure");
        }
    }

    /** OutputStream that records whether flush() was called. */
    private static class FlushAwareOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private boolean flushed = false;

        @Override
        public void write(int b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void flush() throws IOException {
            flushed = true;
            super.flush();
        }

        boolean wasFlushed() {
            return flushed;
        }

        byte[] toByteArray() {
            return delegate.toByteArray();
        }
    }

    /*** 1. getInputStream tests ***/

    @Test
    public void testGetInputStreamGzipEncoding() throws Exception {
        // Prepare gzipped content
        byte[] original = "gzip test data".getBytes("UTF-8");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(original);
        }
        byte[] gzipped = baos.toByteArray();

        // Mock URLConnection
        URLConnection conn = Mockito.mock(URLConnection.class);
        Mockito.when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(gzipped));
        Mockito.when(conn.getContentEncoding()).thenReturn("gzip");

        InputStream is = IOUtilities.getInputStream(conn);
        byte[] readBack = readAllBytes(is);
        assertArrayEquals(original, readBack);
    }

    @Test
    public void testGetInputStreamDeflateEncoding() throws Exception {
        // Prepare deflate content
        byte[] original = "deflate test data".getBytes("UTF-8");
        Deflater deflater = new Deflater();
        deflater.setInput(original);
        deflater.finish();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[1024];
        while (!deflater.finished()) {
            int cnt = deflater.deflate(buf);
            baos.write(buf, 0, cnt);
        }
        byte[] deflated = baos.toByteArray();

        // Mock URLConnection
        URLConnection conn = Mockito.mock(URLConnection.class);
        Mockito.when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(deflated));
        Mockito.when(conn.getContentEncoding()).thenReturn("deflate");

        InputStream is = IOUtilities.getInputStream(conn);
        byte[] readBack = readAllBytes(is);
        assertArrayEquals(original, readBack);
    }

    @Test
    public void testGetInputStreamNoEncoding() throws Exception {
        byte[] data = "plain data".getBytes("UTF-8");
        URLConnection conn = Mockito.mock(URLConnection.class);
        Mockito.when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(data));
        Mockito.when(conn.getContentEncoding()).thenReturn(null);

        InputStream is = IOUtilities.getInputStream(conn);
        byte[] readBack = readAllBytes(is);
        assertArrayEquals(data, readBack);
    }

    /*** 2. transfer(InputStream, OutputStream, TransferCallback) tests ***/

    @Test
    public void testTransferWithCallbackAndNoCancel() throws Exception {
        byte[] source = new byte[50000];
        new Random().nextBytes(source);
        InputStream in = new ByteArrayInputStream(source);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        RecordingCallback cb = new RecordingCallback(-1);
        IOUtilities.transfer(in, out, cb);

        assertArrayEquals(source, out.toByteArray());
        assertEquals(source.length, cb.getTotal());
    }

    @Test
    public void testTransferWithCallbackAndCancel() throws Exception {
        byte[] source = new byte[20000];
        new Random().nextBytes(source);
        InputStream in = new ByteArrayInputStream(source);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Cancel after 8000 bytes
        RecordingCallback cb = new RecordingCallback(8000);
        IOUtilities.transfer(in, out, cb);

        assertTrue(cb.isCancelled());
        assertTrue(out.size() <= source.length);
        assertTrue(cb.getTotal() >= 8000);
    }

    /*** 3. transfer(InputStream, byte[]) tests ***/

    @Test
    public void testTransferInputStreamToExactByteArray() throws Exception {
        byte[] data = "exact length".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        byte[] target = new byte[data.length];
        IOUtilities.transfer(in, target);
        assertArrayEquals(data, target);
    }

    @Test(expected = IOException.class)
    public void testTransferInputStreamToByteArrayInsufficientData() throws Exception {
        byte[] data = "short".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        byte[] target = new byte[data.length + 10]; // longer than source
        IOUtilities.transfer(in, target); // should throw
    }

    /*** 4. transfer(File, OutputStream) and flush behavior ***/

    @Test
    public void testTransferFileToOutputStreamFlushes() throws Exception {
        File src = folder.newFile("src.txt");
        byte[] payload = "file content".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(src)) {
            fos.write(payload);
        }

        FlushAwareOutputStream out = new FlushAwareOutputStream();
        IOUtilities.transfer(src, out);
        assertTrue(out.wasFlushed());
        assertArrayEquals(payload, out.toByteArray());
    }

    /*** 5. transfer(URLConnection, File) ***/

    @Test
    public void testTransferURLConnectionToFile() throws Exception {
        byte[] payload = "urlconnection to file".getBytes("UTF-8");
        URLConnection conn = Mockito.mock(URLConnection.class);
        Mockito.when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(payload));
        Mockito.when(conn.getContentEncoding()).thenReturn(null);

        File dest = folder.newFile("dest.txt");
        IOUtilities.transfer(conn, dest, null);

        byte[] readBack = readAllBytes(new FileInputStream(dest));
        assertArrayEquals(payload, readBack);
    }

    /*** 6. transfer(File, URLConnection) ***/

    @Test
    public void testTransferFileToURLConnection() throws Exception {
        byte[] payload = "file to urlconnection".getBytes("UTF-8");
        File src = folder.newFile("src2.txt");
        try (FileOutputStream fos = new FileOutputStream(src)) {
            fos.write(payload);
        }

        // Mock URLConnection output stream
        ByteArrayOutputStream connOut = new ByteArrayOutputStream();
        URLConnection conn = Mockito.mock(URLConnection.class);
        Mockito.when(conn.getOutputStream()).thenReturn(connOut);

        IOUtilities.transfer(src, conn, null);
        assertArrayEquals(payload, connOut.toByteArray());
    }

    /*** 7. inputStreamToBytes success and failure ***/

    @Test
    public void testInputStreamToBytesSuccess() throws Exception {
        byte[] data = "some data".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        byte[] result = IOUtilities.inputStreamToBytes(in);
        assertArrayEquals(data, result);
    }

    @Test
    public void testInputStreamToBytesFailureReturnsNull() {
        InputStream broken = new BrokenInputStream();
        byte[] result = IOUtilities.inputStreamToBytes(broken);
        assertNull(result);
    }

    /*** 8. transfer(URLConnection, byte[]) ***/

    @Test
    public void testTransferURLConnectionWithByteArray() throws Exception {
        byte[] payload = "byte array to conn".getBytes("UTF-8");
        ByteArrayOutputStream connOut = new ByteArrayOutputStream();
        URLConnection conn = Mockito.mock(URLConnection.class);
        Mockito.when(conn.getOutputStream()).thenReturn(connOut);

        IOUtilities.transfer(conn, payload);
        assertArrayEquals(payload, connOut.toByteArray());
    }

    /*** 9. compressBytes / uncompressBytes ***/

    @Test
    public void testCompressAndUncompressByteArray() {
        byte[] original = new byte[1024];
        new Random().nextBytes(original);

        byte[] compressed = IOUtilities.compressBytes(original);
        assertTrue(compressed.length < original.length); // compressed should be smaller for random data

        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(original, uncompressed);
    }

    @Test
    public void testCompressBytesWithOffsetAndLength() {
        byte[] source = "ABCDEFGHIJ".getBytes();
        // compress only "CDEFG"
        byte[] compressed = IOUtilities.compressBytes(source, 2, 5);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("CDEFG".getBytes(), uncompressed);
    }

    @Test
    public void testUncompressBytesNonGzippedReturnsSameArray() {
        byte[] data = "plain not gzipped".getBytes();
        byte[] result = IOUtilities.uncompressBytes(data);
        assertSame(data, result);
    }

    /*** 10. compressBytes overloads using FastByteArrayOutputStream ***/

    @Test
    public void testCompressFastByteArrayOutputStream() throws Exception {
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write("fast stream data".getBytes("UTF-8"));
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();

        IOUtilities.compressBytes(original, compressed);
        byte[] compressedBytes = compressed.toByteArray();
        assertTrue(compressedBytes.length > 0);

        // Verify that uncompressing yields the original data
        byte[] uncompressed = IOUtilities.uncompressBytes(compressedBytes);
        assertArrayEquals(original.toByteArray(), uncompressed);
    }

    /*** 11. close and flush utilities – normal and exceptional paths ***/

    @Test
    public void testCloseXmlStreamReaderIgnoresException() throws XMLStreamException {
        XMLStreamReader reader = Mockito.mock(XMLStreamReader.class);
        Mockito.doThrow(new XMLStreamException("boom")).when(reader).close();
        // should not propagate
        IOUtilities.close(reader);
    }

    @Test
    public void testCloseXmlStreamWriterIgnoresException() throws XMLStreamException {
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("boom")).when(writer).close();
        IOUtilities.close(writer);
    }

    @Test
    public void testCloseCloseableIgnoresException() throws IOException {
        Closeable c = Mockito.mock(Closeable.class);
        Mockito.doThrow(new IOException("boom")).when(c).close();
        IOUtilities.close(c);
    }

    @Test
    public void testCloseCloseableWithNullDoesNothing() {
        IOUtilities.close((Closeable) null);
        // no exception expected
    }

    @Test
    public void testFlushFlushableIgnoresException() throws IOException {
        Flushable f = Mockito.mock(Flushable.class);
        Mockito.doThrow(new IOException("boom")).when(f).flush();
        IOUtilities.flush(f);
    }

    @Test
    public void testFlushXmlStreamWriterIgnoresException() throws XMLStreamException {
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("boom")).when(writer).flush();
        IOUtilities.flush(writer);
    }

    /*** Helper method to read all bytes from an InputStream ***/
    private static byte[] readAllBytes(InputStream is) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = is.read(buf)) != -1) {
            baos.write(buf, 0, n);
        }
        return baos.toByteArray();
    }
}
