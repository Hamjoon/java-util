package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import com.cedarsoftware.util.FastByteArrayOutputStream;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;
import org.mockito.Mockito;

import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import javax.xml.stream.XMLStreamWriter;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URLConnection;
import java.util.Arrays;
import java.util.zip.GZIPInputStream;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class IOUtilitiesTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /*** Helper callback that records transferred bytes and can cancel after a limit ***/
    private static class RecordingCallback implements TransferCallback {
        private final ByteArrayOutputStream recorded = new ByteArrayOutputStream();
        private final int cancelAfterBytes;
        private int total = 0;

        RecordingCallback() {
            this.cancelAfterBytes = -1;
        }

        RecordingCallback(int cancelAfterBytes) {
            this.cancelAfterBytes = cancelAfterBytes;
        }

        @Override
        public void bytesTransferred(byte[] bytes, int count) {
            recorded.write(bytes, 0, count);
            total += count;
        }

        @Override
        public boolean isCancelled() {
            return cancelAfterBytes > 0 && total >= cancelAfterBytes;
        }

        public byte[] getRecorded() {
            return recorded.toByteArray();
        }
    }

    /*** 1. getInputStream – normal (no compression) ***/
    @Test
    public void testGetInputStream_NoCompression() throws Exception {
        URLConnection conn = Mockito.mock(URLConnection.class);
        byte[] data = "plain data".getBytes("UTF-8");
        Mockito.when(conn.getContentEncoding()).thenReturn(null);
        Mockito.when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(data));

        InputStream is = IOUtilities.getInputStream(conn);
        byte[] read = new byte[data.length];
        int len = is.read(read);
        assertEquals(data.length, len);
        assertArrayEquals(data, Arrays.copyOf(read, len));
        is.close();
    }

    /*** 2. getInputStream – gzip compression ***/
    @Test
    public void testGetInputStream_GzipCompression() throws Exception {
        // Prepare gzipped data
        byte[] original = "gzip compressed content".getBytes("UTF-8");
        byte[] gzipped = IOUtilities.compressBytes(original);

        URLConnection conn = Mockito.mock(URLConnection.class);
        Mockito.when(conn.getContentEncoding()).thenReturn("gzip");
        Mockito.when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(gzipped));

        InputStream is = IOUtilities.getInputStream(conn);
        // The returned stream should already be decompressed
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(is, out);
        assertArrayEquals(original, out.toByteArray());
    }

    /*** 3. getInputStream – null connection throws ***/
    @Test(expected = RuntimeException.class)
    public void testGetInputStream_NullConnection() throws Exception {
        IOUtilities.getInputStream(null);
    }

    /*** 4. getInputStream – HttpURLConnection optimizations ***/
    @Test
    public void testGetInputStream_HttpOptimizations() throws Exception {
        HttpURLConnection http = Mockito.mock(HttpURLConnection.class);
        byte[] data = "http data".getBytes("UTF-8");
        Mockito.when(http.getContentEncoding()).thenReturn(null);
        Mockito.when(http.getInputStream()).thenReturn(new ByteArrayInputStream(data));

        InputStream is = IOUtilities.getInputStream(http);
        // Verify optimizations
        Mockito.verify(http).setInstanceFollowRedirects(true);
        Mockito.verify(http).setUseCaches(false);
        Mockito.verify(http).setConnectTimeout(5000);
        Mockito.verify(http).setReadTimeout(30000);
        Mockito.verify(http).setRequestProperty("Accept-Encoding", "gzip, x-gzip, deflate");

        // Verify data read correctly
        byte[] read = new byte[data.length];
        int len = is.read(read);
        assertEquals(data.length, len);
        assertArrayEquals(data, Arrays.copyOf(read, len));
        is.close();
    }

    /*** 5. transfer(File, URLConnection, TransferCallback) ***/
    @Test
    public void testTransferFileToURLConnection() throws Exception {
        // Create a temp source file
        File src = temporaryFolder.newFile("source.txt");
        String content = "File content for transfer.";
        try (FileWriter fw = new FileWriter(src)) {
            fw.write(content);
        }

        // Mock URLConnection output stream
        URLConnection conn = Mockito.mock(URLConnection.class);
        ByteArrayOutputStream connOut = new ByteArrayOutputStream();
        Mockito.when(conn.getOutputStream()).thenReturn(connOut);
        Mockito.when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[0])); // not used

        RecordingCallback cb = new RecordingCallback();

        IOUtilities.transfer(src, conn, cb);

        // Verify that callback saw the same bytes
        assertArrayEquals(content.getBytes("UTF-8"), cb.getRecorded());
        // Verify data written to connection output stream
        assertArrayEquals(content.getBytes("UTF-8"), connOut.toByteArray());
    }

    /*** 6. transfer(URLConnection, File, TransferCallback) ***/
    @Test
    public void testTransferURLConnectionToFile() throws Exception {
        byte[] payload = "Payload from connection".getBytes("UTF-8");
        URLConnection conn = Mockito.mock(URLConnection.class);
        Mockito.when(conn.getContentEncoding()).thenReturn(null);
        Mockito.when(conn.getInputStream()).thenReturn(new ByteArrayInputStream(payload));

        File dest = temporaryFolder.newFile("dest.txt");
        RecordingCallback cb = new RecordingCallback();

        IOUtilities.transfer(conn, dest, cb);

        // Verify callback received data
        assertArrayEquals(payload, cb.getRecorded());

        // Verify file content
        byte[] fileBytes = java.nio.file.Files.readAllBytes(dest.toPath());
        assertArrayEquals(payload, fileBytes);
    }

    /*** 7. transfer(InputStream, OutputStream, TransferCallback) – cancellation ***/
    @Test
    public void testTransferWithCancellation() throws Exception {
        byte[] largeData = new byte[IOUtilitiesTestHelper.BUFFER_SIZE * 3];
        Arrays.fill(largeData, (byte) 'A');

        ByteArrayInputStream in = new ByteArrayInputStream(largeData);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Cancel after one buffer worth of data
        RecordingCallback cb = new RecordingCallback(IOUtilitiesTestHelper.BUFFER_SIZE);

        IOUtilities.transfer(in, out, cb);

        // Output should contain exactly one buffer
        assertEquals(IOUtilitiesTestHelper.BUFFER_SIZE, out.size());
        // Callback should have recorded the same amount
        assertEquals(IOUtilitiesTestHelper.BUFFER_SIZE, cb.getRecorded().length);
    }

    /*** 8. transfer(InputStream, byte[]) ***/
    @Test
    public void testTransferInputStreamToByteArray() throws Exception {
        byte[] data = "Exact size read".getBytes("UTF-8");
        ByteArrayInputStream in = new ByteArrayInputStream(data);
        byte[] target = new byte[data.length];
        IOUtilities.transfer(in, target);
        assertArrayEquals(data, target);
    }

    /*** 9. transfer(InputStream, OutputStream) without callback ***/
    @Test
    public void testTransferInputOutputNoCallback() throws Exception {
        byte[] src = "Simple stream copy".getBytes("UTF-8");
        ByteArrayInputStream in = new ByteArrayInputStream(src);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        IOUtilities.transfer(in, out);
        assertArrayEquals(src, out.toByteArray());
    }

    /*** 10. transfer(File, OutputStream) – ensures flush is called ***/
    @Test
    public void testTransferFileToOutputStreamFlushes() throws Exception {
        File src = temporaryFolder.newFile("src.txt");
        String txt = "Flush test content";
        java.nio.file.Files.write(src.toPath(), txt.getBytes("UTF-8"));

        // Use a FlushableOutputStream that records flush calls
        class FlushableOutputStream extends OutputStream implements Flushable {
            final ByteArrayOutputStream baos = new ByteArrayOutputStream();
            boolean flushed = false;
            @Override public void write(int b) { baos.write(b); }
            @Override public void flush() { flushed = true; }
            byte[] toByteArray() { return baos.toByteArray(); }
        }

        FlushableOutputStream fos = new FlushableOutputStream();
        IOUtilities.transfer(src, fos);
        assertTrue("OutputStream should have been flushed", fos.flushed);
        assertArrayEquals(txt.getBytes("UTF-8"), fos.toByteArray());
    }

    /*** 11. close XMLStreamReader – exception suppressed ***/
    @Test
    public void testCloseXMLStreamReaderSuppressesException() throws Exception {
        XMLStreamReader reader = Mockito.mock(XMLStreamReader.class);
        Mockito.doThrow(new XMLStreamException("boom")).when(reader).close();
        // Should not throw
        IOUtilities.close(reader);
    }

    /*** 12. close XMLStreamWriter – exception suppressed ***/
    @Test
    public void testCloseXMLStreamWriterSuppressesException() throws Exception {
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("boom")).when(writer).close();
        IOUtilities.close(writer);
    }

    /*** 13. close Closeable – exception suppressed ***/
    @Test
    public void testCloseCloseableSuppressesException() throws Exception {
        Closeable c = Mockito.mock(Closeable.class);
        Mockito.doThrow(new IOException("boom")).when(c).close();
        IOUtilities.close(c);
    }

    /*** 14. flush Flushable – exception suppressed ***/
    @Test
    public void testFlushFlushableSuppressesException() throws Exception {
        Flushable f = Mockito.mock(Flushable.class);
        Mockito.doThrow(new IOException("boom")).when(f).flush();
        IOUtilities.flush(f);
    }

    /*** 15. flush XMLStreamWriter – exception suppressed ***/
    @Test
    public void testFlushXMLStreamWriterSuppressesException() throws Exception {
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("boom")).when(writer).flush();
        IOUtilities.flush(writer);
    }

    /*** 16. inputStreamToBytes – normal case ***/
    @Test
    public void testInputStreamToBytesNormal() throws Exception {
        byte[] data = "Byte array conversion".getBytes("UTF-8");
        ByteArrayInputStream in = new ByteArrayInputStream(data);
        byte[] result = IOUtilities.inputStreamToBytes(in);
        assertArrayEquals(data, result);
    }

    /*** 17. inputStreamToBytes – error case returns null ***/
    @Test
    public void testInputStreamToBytesErrorReturnsNull() throws Exception {
        InputStream bad = new InputStream() {
            @Override public int read() throws IOException { throw new IOException("forced"); }
        };
        assertNull(IOUtilities.inputStreamToBytes(bad));
    }

    /*** 18. transfer(URLConnection, byte[]) ***/
    @Test
    public void testTransferURLConnectionWithByteArray() throws Exception {
        URLConnection conn = Mockito.mock(URLConnection.class);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Mockito.when(conn.getOutputStream()).thenReturn(out);
        byte[] payload = "Byte array payload".getBytes("UTF-8");
        IOUtilities.transfer(conn, payload);
        assertArrayEquals(payload, out.toByteArray());
    }

    /*** 19. compressBytes(ByteArrayOutputStream, ByteArrayOutputStream) ***/
    @Test
    public void testCompressBytesByteArrayOutputStream() throws Exception {
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write("Data to compress".getBytes("UTF-8"));
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();

        IOUtilities.compressBytes(original, compressed);

        // Decompress to verify
        try (ByteArrayInputStream bis = new ByteArrayInputStream(compressed.toByteArray());
             GZIPInputStream gis = new GZIPInputStream(bis)) {
            byte[] decompressed = IOUtilities.inputStreamToBytes(gis);
            assertArrayEquals(original.toByteArray(), decompressed);
        }
    }

    /*** 20. compressBytes(FastByteArrayOutputStream, FastByteArrayOutputStream) ***/
    @Test
    public void testCompressBytesFastByteArrayOutputStream() throws Exception {
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write("Fast stream data".getBytes("UTF-8"));
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();

        IOUtilities.compressBytes(original, compressed);

        // Decompress to verify
        try (ByteArrayInputStream bis = new ByteArrayInputStream(compressed.toByteArray());
             GZIPInputStream gis = new GZIPInputStream(bis)) {
            byte[] decompressed = IOUtilities.inputStreamToBytes(gis);
            assertArrayEquals(original.toByteArray(), decompressed);
        }
    }

    /*** 21. compressBytes(byte[]) and uncompressBytes(byte[]) ***/
    @Test
    public void testCompressAndUncompressByteArray() {
        byte[] data = "Byte array compression test".getBytes();
        byte[] compressed = IOUtilities.compressBytes(data);
        assertNotNull(compressed);
        assertThat(compressed.length, lessThan(data.length));

        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(data, uncompressed);
    }

    /*** 22. uncompressBytes returns original when data not gzipped ***/
    @Test
    public void testUncompressBytesNonGzippedReturnsOriginal() {
        byte[] raw = "plain not gzipped".getBytes();
        byte[] result = IOUtilities.uncompressBytes(raw);
        assertSame("Should return the same instance for non‑gzipped data", raw, result);
    }

    /*** 23. transfer(InputStream, OutputStream) without callback copies correctly ***/
    @Test
    public void testTransferInputToOutputNoCallbackCopiesAll() throws Exception {
        byte[] payload = "All bytes should be transferred".getBytes("UTF-8");
        ByteArrayInputStream in = new ByteArrayInputStream(payload);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        IOUtilities.transfer(in, out);
        assertArrayEquals(payload, out.toByteArray());
    }

    /*** Helper constants ***/
    private static class IOUtilitiesTestHelper {
        static final int BUFFER_SIZE = 32768;
    }
}
