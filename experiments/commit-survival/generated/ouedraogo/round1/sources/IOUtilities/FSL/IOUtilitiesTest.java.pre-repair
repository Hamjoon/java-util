package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.*;
import java.net.URLConnection;
import java.util.Arrays;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.Inflater;
import java.util.zip.InflaterInputStream;

import static org.junit.Assert.*;

public class IOUtilitiesTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /* -------------------------------------------------------------
     * Helper classes
     * ------------------------------------------------------------- */

    /**
     * Simple URLConnection that can be configured with an InputStream,
     * an OutputStream and a content‑encoding string.
     */
    private static class DummyURLConnection extends URLConnection {
        private final InputStream in;
        private final ByteArrayOutputStream out = new ByteArrayOutputStream();
        private final String encoding;

        protected DummyURLConnection(InputStream in, String encoding) {
            super(null);
            this.in = in;
            this.encoding = encoding;
        }

        @Override
        public void connect() { /* no real connection */ }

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

        public byte[] getWrittenBytes() {
            return out.toByteArray();
        }
    }

    /**
     * Simple TransferCallback that records the total number of bytes
     * transferred and can be instructed to cancel after a given amount.
     */
    private static class RecordingCallback implements TransferCallback {
        private int total = 0;
        private final int cancelAfter; // cancel after this many bytes, -1 never cancel

        RecordingCallback(int cancelAfter) {
            this.cancelAfter = cancelAfter;
        }

        @Override
        public void bytesTransferred(byte[] bytes, int count) {
            total += count;
        }

        @Override
        public boolean isCancelled() {
            return cancelAfter >= 0 && total >= cancelAfter;
        }

        public int getTotal() {
            return total;
        }
    }

    /**
     * Closeable that throws IOException on close().
     */
    private static class BadCloseable implements Closeable {
        @Override
        public void close() throws IOException {
            throw new IOException("forced close failure");
        }
    }

    /**
     * Flushable that throws IOException on flush().
     */
    private static class BadFlushable implements Flushable {
        @Override
        public void flush() throws IOException {
            throw new IOException("forced flush failure");
        }
    }

    /* -------------------------------------------------------------
     * Tests for getInputStream()
     * ------------------------------------------------------------- */

    @Test
    public void testGetInputStream_NoEncoding() throws Exception {
        byte[] data = "plain".getBytes("UTF-8");
        DummyURLConnection conn = new DummyURLConnection(new ByteArrayInputStream(data), null);
        InputStream result = IOUtilities.getInputStream(conn);
        byte[] read = new byte[data.length];
        assertEquals(data.length, result.read(read));
        assertArrayEquals(data, read);
        result.close();
    }

    @Test
    public void testGetInputStream_GzipEncoding() throws Exception {
        byte[] original = "gzip content".getBytes("UTF-8");
        // compress with gzip via the utility itself
        byte[] gzipped = IOUtilities.compressBytes(original);
        DummyURLConnection conn = new DummyURLConnection(new ByteArrayInputStream(gzipped), "gzip");
        InputStream result = IOUtilities.getInputStream(conn);
        // result should be a GZIPInputStream that yields the original bytes
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        IOUtilities.transfer(result, baos);
        assertArrayEquals(original, baos.toByteArray());
    }

    @Test
    public void testGetInputStream_DeflateEncoding() throws Exception {
        byte[] original = "deflate content".getBytes("UTF-8");
        ByteArrayOutputStream deflateOut = new ByteArrayOutputStream();
        Deflater deflater = new Deflater();
        DeflaterOutputStream dos = new DeflaterOutputStream(deflateOut, deflater);
        dos.write(original);
        dos.close();
        byte[] deflated = deflateOut.toByteArray();

        DummyURLConnection conn = new DummyURLConnection(new ByteArrayInputStream(deflated), "deflate");
        InputStream result = IOUtilities.getInputStream(conn);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        IOUtilities.transfer(result, baos);
        assertArrayEquals(original, baos.toByteArray());
    }

    /* -------------------------------------------------------------
     * Tests for transfer(File, URLConnection, TransferCallback)
     * ------------------------------------------------------------- */

    @Test
    public void testTransferFileToURLConnection() throws Exception {
        File src = folder.newFile("source.txt");
        String content = "Hello Transfer!";
        try (FileWriter fw = new FileWriter(src)) {
            fw.write(content);
        }

        DummyURLConnection conn = new DummyURLConnection(null, null);
        RecordingCallback cb = new RecordingCallback(-1);
        IOUtilities.transfer(src, conn, cb);

        assertEquals(content.length(), cb.getTotal());
        assertArrayEquals(content.getBytes("UTF-8"), conn.getWrittenBytes());
    }

    @Test
    public void testTransferFileToURLConnection_WithCancel() throws Exception {
        File src = folder.newFile("source2.txt");
        byte[] data = new byte[1000];
        Arrays.fill(data, (byte) 'A');
        try (FileOutputStream fos = new FileOutputStream(src)) {
            fos.write(data);
        }

        DummyURLConnection conn = new DummyURLConnection(null, null);
        // Cancel after 300 bytes
        RecordingCallback cb = new RecordingCallback(300);
        IOUtilities.transfer(src, conn, cb);

        assertTrue(cb.getTotal() >= 300);
        assertTrue(cb.getTotal() < data.length); // should have stopped early
        assertArrayEquals(Arrays.copyOf(data, cb.getTotal()), conn.getWrittenBytes());
    }

    /* -------------------------------------------------------------
     * Tests for transfer(URLConnection, File, TransferCallback)
     * ------------------------------------------------------------- */

    @Test
    public void testTransferURLConnectionToFile() throws Exception {
        byte[] payload = "payload".getBytes("UTF-8");
        DummyURLConnection conn = new DummyURLConnection(new ByteArrayInputStream(payload), null);
        File dest = folder.newFile("dest.txt");
        RecordingCallback cb = new RecordingCallback(-1);
        IOUtilities.transfer(conn, dest, cb);

        assertEquals(payload.length, cb.getTotal());

        byte[] readBack = new byte[payload.length];
        try (FileInputStream fis = new FileInputStream(dest)) {
            assertEquals(payload.length, fis.read(readBack));
        }
        assertArrayEquals(payload, readBack);
    }

    @Test
    public void testTransferURLConnectionToFile_GzipEncoding() throws Exception {
        byte[] original = "gzip file transfer".getBytes("UTF-8");
        byte[] gzipped = IOUtilities.compressBytes(original);
        DummyURLConnection conn = new DummyURLConnection(new ByteArrayInputStream(gzipped), "gzip");
        File dest = folder.newFile("dest2.txt");
        IOUtilities.transfer(conn, dest, null);

        // Destination file should contain uncompressed data because getInputStream decompresses gzip
        byte[] readBack = new byte[original.length];
        try (FileInputStream fis = new FileInputStream(dest)) {
            assertEquals(original.length, fis.read(readBack));
        }
        assertArrayEquals(original, readBack);
    }

    /* -------------------------------------------------------------
     * Tests for transfer(InputStream, File, TransferCallback)
     * ------------------------------------------------------------- */

    @Test
    public void testTransferInputStreamToFile() throws Exception {
        byte[] data = "stream to file".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        File dest = folder.newFile("streamFile.txt");
        RecordingCallback cb = new RecordingCallback(-1);
        IOUtilities.transfer(in, dest, cb);

        assertEquals(data.length, cb.getTotal());

        byte[] readBack = new byte[data.length];
        try (FileInputStream fis = new FileInputStream(dest)) {
            assertEquals(data.length, fis.read(readBack));
        }
        assertArrayEquals(data, readBack);
    }

    /* -------------------------------------------------------------
     * Tests for transfer(InputStream, OutputStream, TransferCallback)
     * ------------------------------------------------------------- */

    @Test
    public void testTransferInputStreamToOutputStream_WithCallback() throws Exception {
        byte[] data = new byte[1024];
        for (int i = 0; i < data.length; i++) data[i] = (byte) i;
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        RecordingCallback cb = new RecordingCallback(-1);
        IOUtilities.transfer(in, out, cb);
        assertArrayEquals(data, out.toByteArray());
        assertEquals(data.length, cb.getTotal());
    }

    @Test
    public void testTransferInputStreamToOutputStream_CancelMidWay() throws Exception {
        byte[] data = new byte[500];
        Arrays.fill(data, (byte) 1);
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // Cancel after 200 bytes
        RecordingCallback cb = new RecordingCallback(200);
        IOUtilities.transfer(in, out, cb);
        assertTrue(cb.getTotal() >= 200);
        assertTrue(cb.getTotal() < data.length);
        assertEquals(cb.getTotal(), out.size());
    }

    /* -------------------------------------------------------------
     * Tests for transfer(InputStream, byte[])
     * ------------------------------------------------------------- */

    @Test
    public void testTransferInputStreamToByteArrayExact() throws Exception {
        byte[] src = "exact".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(src);
        byte[] dest = new byte[src.length];
        IOUtilities.transfer(in, dest);
        assertArrayEquals(src, dest);
    }

    @Test(expected = IOException.class)
    public void testTransferInputStreamToByteArrayShortRead() throws Exception {
        byte[] src = "short".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(src);
        byte[] dest = new byte[src.length + 5]; // larger than source
        IOUtilities.transfer(in, dest); // should throw
    }

    /* -------------------------------------------------------------
     * Tests for transfer(InputStream, OutputStream) without callback
     * ------------------------------------------------------------- */

    @Test
    public void testTransferInputStreamToOutputStream_NoCallback() throws Exception {
        byte[] data = "no callback".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(in, out);
        assertArrayEquals(data, out.toByteArray());
    }

    /* -------------------------------------------------------------
     * Tests for transfer(File, OutputStream)
     * ------------------------------------------------------------- */

    @Test
    public void testTransferFileToOutputStream() throws Exception {
        File src = folder.newFile("fileToOut.txt");
        byte[] content = "file content".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(src)) {
            fos.write(content);
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(src, out);
        assertArrayEquals(content, out.toByteArray());
    }

    /* -------------------------------------------------------------
     * Tests for close() helpers
     * ------------------------------------------------------------- */

    @Test
    public void testCloseCloseableSwallowsException() {
        BadCloseable bad = new BadCloseable();
        // Should not propagate exception
        IOUtilities.close(bad);
    }

    @Test
    public void testCloseNullDoesNothing() {
        // All close methods should accept null safely
        IOUtilities.close((Closeable) null);
        IOUtilities.close((XMLStreamReader) null);
        IOUtilities.close((XMLStreamWriter) null);
    }

    /* -------------------------------------------------------------
     * Tests for flush() helpers
     * ------------------------------------------------------------- */

    @Test
    public void testFlushFlushableSwallowsException() {
        BadFlushable bad = new BadFlushable();
        // Should not throw
        IOUtilities.flush(bad);
    }

    @Test
    public void testFlushNullDoesNothing() {
        IOUtilities.flush((Flushable) null);
        IOUtilities.flush((XMLStreamWriter) null);
    }

    /* -------------------------------------------------------------
     * Tests for inputStreamToBytes()
     * ------------------------------------------------------------- */

    @Test
    public void testInputStreamToBytesSuccess() throws Exception {
        byte[] data = "bytes conversion".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        byte[] result = IOUtilities.inputStreamToBytes(in);
        assertArrayEquals(data, result);
    }

    @Test
    public void testInputStreamToBytesOnErrorReturnsNull() throws Exception {
        // InputStream that throws on read()
        InputStream bad = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("forced read error");
            }
        };
        assertNull(IOUtilities.inputStreamToBytes(bad));
    }

    /* -------------------------------------------------------------
     * Tests for transfer(URLConnection, byte[])
     * ------------------------------------------------------------- */

    @Test
    public void testTransferURLConnectionWithBytes() throws Exception {
        DummyURLConnection conn = new DummyURLConnection(null, null);
        byte[] payload = "byte payload".getBytes("UTF-8");
        IOUtilities.transfer(conn, payload);
        assertArrayEquals(payload, conn.getWrittenBytes());
    }

    /* -------------------------------------------------------------
     * Tests for compressBytes / uncompressBytes
     * ------------------------------------------------------------- */

    @Test
    public void testCompressAndUncompressByteArray() {
        byte[] original = new byte[1024];
        for (int i = 0; i < original.length; i++) original[i] = (byte) (i % 256);
        byte[] compressed = IOUtilities.compressBytes(original);
        // Ensure compressed data is smaller (not guaranteed for random data but likely)
        assertTrue(compressed.length < original.length);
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
    public void testCompressBytesUsingFastByteArrayOutputStream() throws Exception {
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write("fast stream".getBytes("UTF-8"));
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        // Decompress to verify
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
        assertArrayEquals(original.toByteArray(), uncompressed);
    }

    @Test
    public void testCompressBytesUsingByteArrayOutputStream() throws Exception {
        ByteArrayOutputStream original = new ByteArrayOutputStream();
        original.write("baos stream".getBytes("UTF-8"));
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        IOUtilities.compressBytes(original, compressed);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed.toByteArray());
        assertArrayEquals(original.toByteArray(), uncompressed);
    }

    @Test
    public void testUncompressBytesWhenNotGzipped() {
        byte[] data = "plain data".getBytes();
        // ByteUtilities.isGzipped will return false, so method should return original array
        byte[] result = IOUtilities.uncompressBytes(data);
        assertSame(data, result);
    }
}
