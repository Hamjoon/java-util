package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.*;
import java.net.URLConnection;
import java.util.Arrays;
import java.util.zip.GZIPOutputStream;
import java.util.zip.GZIPInputStream;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;

import static org.junit.Assert.*;

public class IOUtilitiesTest {

    /* -------------------------------------------------------------
     * Helper classes
     * ------------------------------------------------------------- */

    /**
     * Simple URLConnection implementation that allows us to control the
     * InputStream, OutputStream and the Content‑Encoding header.
     */
    private static class SimpleURLConnection extends URLConnection {
        private final ByteArrayInputStream input;
        private final ByteArrayOutputStream output = new ByteArrayOutputStream();
        private String encoding = null;

        protected SimpleURLConnection(ByteArrayInputStream input) {
            super(null);
            this.input = input;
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

        public void setContentEncoding(String enc) {
            this.encoding = enc;
        }

        public byte[] getWrittenBytes() {
            return output.toByteArray();
        }
    }

    /**
     * Simple TransferCallback that records the total number of bytes transferred
     * and can be configured to cancel the operation.
     */
    private static class SimpleTransferCallback implements IOUtilities.TransferCallback {
        private int total = 0;
        private boolean cancel = false;

        @Override
        public void bytesTransferred(byte[] bytes, int count) {
            total += count;
        }

        @Override
        public boolean isCancelled() {
            return cancel;
        }

        public void setCancelled(boolean cancel) {
            this.cancel = cancel;
        }

        public int getTotal() {
            return total;
        }
    }

    /**
     * Closeable that throws IOException on close – used to verify that
     * IOUtilities.close(Closeable) swallows the exception.
     */
    private static class BadCloseable implements Closeable {
        @Override
        public void close() throws IOException {
            throw new IOException("bad close");
        }
    }

    /**
     * Flushable that throws IOException on flush – used to verify that
     * IOUtilities.flush(Flushable) swallows the exception.
     */
    private static class BadFlushable implements Flushable {
        @Override
        public void flush() throws IOException {
            throw new IOException("bad flush");
        }
    }

    /* -------------------------------------------------------------
     * 1. getInputStream
     * ------------------------------------------------------------- */

    @Test
    public void testGetInputStream_NoEncoding() throws IOException {
        byte[] data = "plain text".getBytes("UTF-8");
        SimpleURLConnection conn = new SimpleURLConnection(new ByteArrayInputStream(data));
        InputStream is = IOUtilities.getInputStream(conn);
        byte[] read = IOUtilities.inputStreamToBytes(is);
        assertArrayEquals(data, read);
    }

    @Test
    public void testGetInputStream_GzipEncoding() throws IOException {
        byte[] original = "gzip compressed".getBytes("UTF-8");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (GZIPOutputStream gzip = new GZIPOutputStream(baos)) {
            gzip.write(original);
        }
        SimpleURLConnection conn = new SimpleURLConnection(new ByteArrayInputStream(baos.toByteArray()));
        conn.setContentEncoding("gzip");
        InputStream is = IOUtilities.getInputStream(conn);
        byte[] read = IOUtilities.inputStreamToBytes(is);
        assertArrayEquals(original, read);
    }

    @Test
    public void testGetInputStream_DeflateEncoding() throws IOException {
        byte[] original = "deflate compressed".getBytes("UTF-8");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (DeflaterOutputStream deflater = new DeflaterOutputStream(baos)) {
            deflater.write(original);
        }
        SimpleURLConnection conn = new SimpleURLConnection(new ByteArrayInputStream(baos.toByteArray()));
        conn.setContentEncoding("deflate");
        InputStream is = IOUtilities.getInputStream(conn);
        byte[] read = IOUtilities.inputStreamToBytes(is);
        assertArrayEquals(original, read);
    }

    /* -------------------------------------------------------------
     * 2. transfer(File, URLConnection, TransferCallback)
     * ------------------------------------------------------------- */

    @Test
    public void testTransferFileToURLConnection() throws Exception {
        File temp = File.createTempFile("ioUtilTest", ".txt");
        temp.deleteOnExit();
        byte[] content = "file content".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(temp)) {
            fos.write(content);
        }

        SimpleURLConnection conn = new SimpleURLConnection(new ByteArrayInputStream(new byte[0]));
        SimpleTransferCallback cb = new SimpleTransferCallback();

        IOUtilities.transfer(temp, conn, cb);

        assertArrayEquals(content, conn.getWrittenBytes());
        assertEquals(content.length, cb.getTotal());
    }

    @Test
    public void testTransferFileToURLConnection_WithCancellation() throws Exception {
        File temp = File.createTempFile("ioUtilCancel", ".txt");
        temp.deleteOnExit();
        byte[] content = new byte[10000]; // larger than buffer to guarantee multiple callbacks
        Arrays.fill(content, (byte) 'A');
        try (FileOutputStream fos = new FileOutputStream(temp)) {
            fos.write(content);
        }

        SimpleURLConnection conn = new SimpleURLConnection(new ByteArrayInputStream(new byte[0]));
        SimpleTransferCallback cb = new SimpleTransferCallback();
        cb.setCancelled(true); // cancel immediately

        IOUtilities.transfer(temp, conn, cb);

        // Since cancellation happens after the first callback, we expect less than full length
        assertTrue(cb.getTotal() < content.length);
    }

    /* -------------------------------------------------------------
     * 3. transfer(URLConnection, File, TransferCallback)
     * ------------------------------------------------------------- */

    @Test
    public void testTransferURLConnectionToFile() throws Exception {
        byte[] data = "data from connection".getBytes("UTF-8");
        SimpleURLConnection conn = new SimpleURLConnection(new ByteArrayInputStream(data));
        File outFile = File.createTempFile("ioUtilConnToFile", ".txt");
        outFile.deleteOnExit();

        SimpleTransferCallback cb = new SimpleTransferCallback();
        IOUtilities.transfer(conn, outFile, cb);

        byte[] read = readAllBytes(outFile);
        assertArrayEquals(data, read);
        assertEquals(data.length, cb.getTotal());
    }

    /* -------------------------------------------------------------
     * 4. transfer(InputStream, File, TransferCallback)
     * ------------------------------------------------------------- */

    @Test
    public void testTransferInputStreamToFile() throws Exception {
        byte[] data = "stream to file".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        File outFile = File.createTempFile("ioUtilStreamToFile", ".txt");
        outFile.deleteOnExit();

        SimpleTransferCallback cb = new SimpleTransferCallback();
        IOUtilities.transfer(in, outFile, cb);

        byte[] read = readAllBytes(outFile);
        assertArrayEquals(data, read);
        assertEquals(data.length, cb.getTotal());
    }

    /* -------------------------------------------------------------
     * 5. transfer(InputStream, OutputStream, TransferCallback)
     * ------------------------------------------------------------- */

    @Test
    public void testTransferInputStreamToOutputStream_WithCallback() throws IOException {
        byte[] data = "callback test".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        SimpleTransferCallback cb = new SimpleTransferCallback();

        IOUtilities.transfer(in, out, cb);

        assertArrayEquals(data, out.toByteArray());
        assertEquals(data.length, cb.getTotal());
    }

    @Test
    public void testTransferInputStreamToOutputStream_Cancelled() throws IOException {
        byte[] data = new byte[50000];
        Arrays.fill(data, (byte) 'B');
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        SimpleTransferCallback cb = new SimpleTransferCallback() {
            @Override
            public void bytesTransferred(byte[] bytes, int count) {
                super.bytesTransferred(bytes, count);
                // cancel after first chunk
                setCancelled(true);
            }
        };

        IOUtilities.transfer(in, out, cb);
        // Not all data should be transferred
        assertTrue(out.size() < data.length);
        assertTrue(cb.isCancelled());
    }

    /* -------------------------------------------------------------
     * 6. transfer(InputStream, byte[])
     * ------------------------------------------------------------- */

    @Test
    public void testTransferInputStreamToByteArray_Success() throws IOException {
        byte[] source = "exact size".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(source);
        byte[] target = new byte[source.length];
        IOUtilities.transfer(in, target);
        assertArrayEquals(source, target);
    }

    @Test(expected = IOException.class)
    public void testTransferInputStreamToByteArray_Incomplete() throws IOException {
        byte[] source = "short".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(source);
        byte[] target = new byte[source.length + 10]; // larger than stream
        IOUtilities.transfer(in, target); // should throw
    }

    /* -------------------------------------------------------------
     * 7. transfer(InputStream, OutputStream)
     * ------------------------------------------------------------- */

    @Test
    public void testTransferInputStreamToOutputStream_NoCallback() throws IOException {
        byte[] data = "simple copy".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        IOUtilities.transfer(in, out);
        assertArrayEquals(data, out.toByteArray());
    }

    /* -------------------------------------------------------------
     * 8. transfer(File, OutputStream)
     * ------------------------------------------------------------- */

    @Test
    public void testTransferFileToOutputStream() throws IOException {
        File temp = File.createTempFile("ioUtilFileToOut", ".txt");
        temp.deleteOnExit();
        byte[] content = "file to out".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(temp)) {
            fos.write(content);
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.transfer(temp, out);
        assertArrayEquals(content, out.toByteArray());
    }

    /* -------------------------------------------------------------
     * 9. close(Closeable) – ensure exception is swallowed
     * ------------------------------------------------------------- */

    @Test
    public void testCloseCloseable_SwallowsException() {
        BadCloseable bad = new BadCloseable();
        // should not throw
        IOUtilities.close(bad);
    }

    @Test
    public void testCloseCloseable_Null() {
        IOUtilities.close((Closeable) null); // nothing should happen
    }

    /* -------------------------------------------------------------
     * 10. flush(Flushable) – ensure exception is swallowed
     * ------------------------------------------------------------- */

    @Test
    public void testFlushFlushable_SwallowsException() {
        BadFlushable bad = new BadFlushable();
        IOUtilities.flush(bad); // no exception expected
    }

    @Test
    public void testFlushFlushable_Null() {
        IOUtilities.flush((Flushable) null);
    }

    /* -------------------------------------------------------------
     * 11. inputStreamToBytes – normal and error cases
     * ------------------------------------------------------------- */

    @Test
    public void testInputStreamToBytes_Normal() {
        byte[] data = "byte array".getBytes();
        InputStream in = new ByteArrayInputStream(data);
        byte[] result = IOUtilities.inputStreamToBytes(in);
        assertArrayEquals(data, result);
    }

    @Test
    public void testInputStreamToBytes_OnErrorReturnsNull() {
        InputStream bad = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("forced");
            }
        };
        byte[] result = IOUtilities.inputStreamToBytes(bad);
        assertNull(result);
    }

    /* -------------------------------------------------------------
     * 12. transfer(URLConnection, byte[])
     * ------------------------------------------------------------- */

    @Test
    public void testTransferURLConnectionWithBytes() throws IOException {
        SimpleURLConnection conn = new SimpleURLConnection(new ByteArrayInputStream(new byte[0]));
        byte[] payload = "payload".getBytes("UTF-8");
        IOUtilities.transfer(conn, payload);
        assertArrayEquals(payload, conn.getWrittenBytes());
    }

    /* -------------------------------------------------------------
     * 13. compressBytes / uncompressBytes round‑trip
     * ------------------------------------------------------------- */

    @Test
    public void testCompressAndUncompressBytes_RoundTrip() {
        byte[] original = new byte[1024];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) (i % 256);
        }

        byte[] compressed = IOUtilities.compressBytes(original);
        assertNotNull(compressed);
        assertTrue(compressed.length < original.length); // should be smaller for repetitive data

        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(original, uncompressed);
    }

    @Test
    public void testCompressBytes_WithOffsetAndLength() {
        byte[] source = "0123456789ABCDEF".getBytes();
        // compress only the middle 8 bytes ("456789AB")
        byte[] compressed = IOUtilities.compressBytes(source, 4, 8);
        byte[] expected = Arrays.copyOfRange(source, 4, 12);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(expected, uncompressed);
    }

    @Test
    public void testUncompressBytes_NonGzippedReturnsOriginal() {
        byte[] data = "plain".getBytes();
        byte[] result = IOUtilities.uncompressBytes(data);
        assertArrayEquals(data, result);
    }

    /* -------------------------------------------------------------
     * Helper method to read a whole file into a byte[]
     * ------------------------------------------------------------- */
    private static byte[] readAllBytes(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = fis.read(buf)) != -1) {
                baos.write(buf, 0, n);
            }
            return baos.toByteArray();
        }
    }
}
