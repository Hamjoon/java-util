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
import java.net.URLConnection;
import java.util.Arrays;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class IOUtilitiesTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /*** Helper to create a mocked URLConnection ***/
    private URLConnection mockConnection(InputStream is, String encoding, OutputStream os) throws IOException {
        URLConnection c = Mockito.mock(URLConnection.class);
        Mockito.when(c.getInputStream()).thenReturn(is);
        Mockito.when(c.getContentEncoding()).thenReturn(encoding);
        Mockito.when(c.getOutputStream()).thenReturn(os);
        return c;
    }

    /*** 1. getInputStream – no encoding ***/
    @Test
    public void testGetInputStreamNoEncoding() throws Exception {
        byte[] data = "plain data".getBytes("UTF-8");
        InputStream raw = new ByteArrayInputStream(data);
        URLConnection c = mockConnection(raw, null, new ByteArrayOutputStream());

        InputStream result = IOUtilities.getInputStream(c);
        assertTrue(result instanceof BufferedInputStream);
        byte[] read = IOUtilities.inputStreamToBytes(result);
        assertArrayEquals(data, read);
    }

    /*** 2. getInputStream – gzip encoding ***/
    @Test
    public void testGetInputStreamGzipEncoding() throws Exception {
        byte[] original = "gzip data".getBytes("UTF-8");
        byte[] gzipped = IOUtilities.compressBytes(original);
        InputStream raw = new ByteArrayInputStream(gzipped);
        URLConnection c = mockConnection(raw, "gzip", new ByteArrayOutputStream());

        InputStream result = IOUtilities.getInputStream(c);
        // Should be a BufferedInputStream wrapping a GZIPInputStream
        assertTrue(result instanceof BufferedInputStream);
        // Verify that decompressing works
        byte[] read = IOUtilities.inputStreamToBytes(result);
        assertArrayEquals(original, read);
    }

    /*** 3. getInputStream – deflate encoding ***/
    @Test
    public void testGetInputStreamDeflateEncoding() throws Exception {
        // Create deflated data manually
        byte[] original = "deflate data".getBytes("UTF-8");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (java.util.zip.DeflaterOutputStream dos = new java.util.zip.DeflaterOutputStream(baos)) {
            dos.write(original);
        }
        byte[] deflated = baos.toByteArray();

        InputStream raw = new ByteArrayInputStream(deflated);
        URLConnection c = mockConnection(raw, "deflate", new ByteArrayOutputStream());

        InputStream result = IOUtilities.getInputStream(c);
        assertTrue(result instanceof BufferedInputStream);
        // Read through InflaterInputStream
        byte[] read = IOUtilities.inputStreamToBytes(result);
        assertArrayEquals(original, read);
    }

    /*** 4. transfer(File, URLConnection, callback) – normal flow ***/
    @Test
    public void testTransferFileToConnection() throws Exception {
        // Prepare source file
        File src = folder.newFile("source.txt");
        byte[] content = "file content for transfer".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(src)) {
            fos.write(content);
        }

        ByteArrayOutputStream connectionOut = new ByteArrayOutputStream();
        URLConnection c = mockConnection(null, null, connectionOut);

        TransferCallback cb = new TransferCallback() {
            @Override
            public void bytesTransferred(byte[] bytes, int count) {
                // no-op
            }
            @Override
            public boolean isCancelled() {
                return false;
            }
        };

        IOUtilities.transfer(src, c, cb);
        assertArrayEquals(content, connectionOut.toByteArray());
    }

    /*** 5. transfer(URLConnection, File, callback) – with gzip input ***/
    @Test
    public void testTransferConnectionToFileWithGzip() throws Exception {
        byte[] original = "some data to compress".getBytes("UTF-8");
        byte[] gzipped = IOUtilities.compressBytes(original);
        InputStream is = new ByteArrayInputStream(gzipped);
        URLConnection c = mockConnection(is, "gzip", null);

        File dest = folder.newFile("dest.txt");
        TransferCallback cb = new TransferCallback() {
            @Override
            public void bytesTransferred(byte[] bytes, int count) { }
            @Override
            public boolean isCancelled() { return false; }
        };
        IOUtilities.transfer(c, dest, cb);
        byte[] read = Files.readAllBytes(dest.toPath());
        assertArrayEquals(original, read);
    }

    /*** 6. transfer(InputStream, OutputStream, callback) – cancellation ***/
    @Test
    public void testTransferWithCancellation() throws Exception {
        byte[] data = new byte[1000];
        Arrays.fill(data, (byte) 1);
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        TransferCallback cb = new TransferCallback() {
            private int calls = 0;
            @Override
            public void bytesTransferred(byte[] bytes, int count) {
                calls++;
            }
            @Override
            public boolean isCancelled() {
                // Cancel after first callback
                return calls > 0;
            }
        };
        IOUtilities.transfer(in, out, cb);
        // Expect that less than full data was written due to cancellation
        assertTrue(out.size() < data.length);
    }

    /*** 7. transfer(InputStream, byte[]) – exact length ***/
    @Test
    public void testTransferExactByteArray() throws Exception {
        byte[] source = "exact length".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(source);
        byte[] target = new byte[source.length];
        IOUtilities.transfer(in, target);
        assertArrayEquals(source, target);
    }

    /*** 8. transfer(InputStream, byte[]) – insufficient data throws ***/
    @Test(expected = IOException.class)
    public void testTransferInsufficientBytesThrows() throws Exception {
        byte[] source = "short".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(source);
        byte[] target = new byte[source.length + 10];
        IOUtilities.transfer(in, target); // should throw
    }

    /*** 9. transfer(InputStream, OutputStream) – simple copy ***/
    @Test
    public void testTransferStreamCopy() throws Exception {
        byte[] data = "copy this".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(in, out);
        assertArrayEquals(data, out.toByteArray());
    }

    /*** 10. transfer(File, OutputStream) – flush verification ***/
    @Test
    public void testTransferFileToOutputStreamFlush() throws Exception {
        File src = folder.newFile("src.txt");
        byte[] content = "flush test".getBytes("UTF-8");
        Files.write(src.toPath(), content);

        // Use a custom Flushable that records flush calls
        class FlushableOutputStream extends OutputStream implements Flushable {
            private final ByteArrayOutputStream baos = new ByteArrayOutputStream();
            boolean flushed = false;
            @Override public void write(int b) throws IOException { baos.write(b); }
            @Override public void flush() { flushed = true; }
            public byte[] toByteArray() { return baos.toByteArray(); }
        }

        FlushableOutputStream fos = new FlushableOutputStream();
        IOUtilities.transfer(src, fos);
        assertTrue("OutputStream should be flushed", fos.flushed);
        assertArrayEquals(content, fos.toByteArray());
    }

    /*** 11. close(XMLStreamReader) – suppress exception ***/
    @Test
    public void testCloseXMLStreamReaderSuppresses() throws Exception {
        XMLStreamReader reader = Mockito.mock(XMLStreamReader.class);
        Mockito.doThrow(new XMLStreamException("boom")).when(reader).close();
        // Should not propagate
        IOUtilities.close(reader);
    }

    /*** 12. close(XMLStreamWriter) – suppress exception ***/
    @Test
    public void testCloseXMLStreamWriterSuppresses() throws Exception {
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("boom")).when(writer).close();
        IOUtilities.close(writer);
    }

    /*** 13. close(Closeable) – null and exception ***/
    @Test
    public void testCloseCloseable() throws Exception {
        // null should be ignored
        IOUtilities.close((Closeable) null);
        // exception should be suppressed
        Closeable bad = Mockito.mock(Closeable.class);
        Mockito.doThrow(new IOException("bad")).when(bad).close();
        IOUtilities.close(bad);
    }

    /*** 14. flush(Flushable) – null and exception ***/
    @Test
    public void testFlushFlushable() throws Exception {
        IOUtilities.flush((Flushable) null);
        Flushable bad = Mockito.mock(Flushable.class);
        Mockito.doThrow(new IOException("boom")).when(bad).flush();
        IOUtilities.flush(bad);
    }

    /*** 15. flush(XMLStreamWriter) – suppress exception ***/
    @Test
    public void testFlushXMLStreamWriter() throws Exception {
        XMLStreamWriter writer = Mockito.mock(XMLStreamWriter.class);
        Mockito.doThrow(new XMLStreamException("boom")).when(writer).flush();
        IOUtilities.flush(writer);
    }

    /*** 16. inputStreamToBytes – normal case ***/
    @Test
    public void testInputStreamToBytesNormal() throws Exception {
        byte[] data = "some bytes".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        byte[] result = IOUtilities.inputStreamToBytes(in);
        assertArrayEquals(data, result);
    }

    /*** 17. inputStreamToBytes – exception returns null ***/
    @Test
    public void testInputStreamToBytesExceptionReturnsNull() throws Exception {
        InputStream bad = Mockito.mock(InputStream.class);
        Mockito.when(bad.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
                .thenThrow(new IOException("read error"));
        byte[] result = IOUtilities.inputStreamToBytes(bad);
        assertNull(result);
    }

    /*** 18. transfer(URLConnection, byte[]) – writes correctly ***/
    @Test
    public void testTransferURLConnectionByteArray() throws Exception {
        byte[] payload = "payload".getBytes("UTF-8");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        URLConnection c = mockConnection(null, null, out);
        IOUtilities.transfer(c, payload);
        assertArrayEquals(payload, out.toByteArray());
    }

    /*** 19. compressBytes(byte[]) and uncompressBytes round‑trip ***/
    @Test
    public void testCompressUncompressRoundTrip() {
        byte[] original = "roundtrip data".getBytes();
        byte[] compressed = IOUtilities.compressBytes(original);
        assertNotNull(compressed);
        assertTrue(compressed.length < original.length); // compression should shrink

        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(original, uncompressed);
    }

    /*** 20. compressBytes(ByteArrayOutputStream) ***/
    @Test
    public void testCompressBytesByteArrayOutputStream() throws Exception {
        ByteArrayOutputStream src = new ByteArrayOutputStream();
        src.write("stream data".getBytes("UTF-8"));
        ByteArrayOutputStream dst = new ByteArrayOutputStream();

        IOUtilities.compressBytes(src, dst);
        // Decompress and compare
        byte[] result = IOUtilities.uncompressBytes(dst.toByteArray());
        assertArrayEquals(src.toByteArray(), result);
    }

    /*** 21. compressBytes(FastByteArrayOutputStream) ***/
    @Test
    public void testCompressBytesFastByteArrayOutputStream() throws Exception {
        FastByteArrayOutputStream src = new FastByteArrayOutputStream();
        src.write("fast stream".getBytes("UTF-8"));
        FastByteArrayOutputStream dst = new FastByteArrayOutputStream();

        IOUtilities.compressBytes(src, dst);
        byte[] result = IOUtilities.uncompressBytes(dst.toByteArray());
        assertArrayEquals(src.toByteArray(), result);
    }

    /*** 22. uncompressBytes on non‑gzipped data returns original ***/
    @Test
    public void testUncompressBytesNonGzippedReturnsOriginal() {
        byte[] data = "plain".getBytes();
        byte[] result = IOUtilities.uncompressBytes(data);
        assertSame("Should return same reference for non‑gzipped data", data, result);
    }
}
