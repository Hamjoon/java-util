package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.io.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_3_Test {

    /**
     * InputStream that always throws IOException on any read.
     */
    private static class ThrowingInputStream extends InputStream {

        @Override
        public int read() throws IOException {
            throw new IOException("forced read failure");
        }

        @Override
        public int read(byte[] b) throws IOException {
            throw new IOException("forced read failure");
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            throw new IOException("forced read failure");
        }
    }

    /**
     * OutputStream that always throws IOException on any write.
     */
    private static class ThrowingOutputStream extends OutputStream {

        @Override
        public void write(int b) throws IOException {
            throw new IOException("forced write failure");
        }

        @Override
        public void write(byte[] b) throws IOException {
            throw new IOException("forced write failure");
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            throw new IOException("forced write failure");
        }
    }

    /**
     * InputStream that returns a few bytes successfully and then throws IOException.
     * The constructor receives the full data; after {@code failAfter} bytes it fails.
     */
    private static class PartialIOExceptionInputStream extends InputStream {

        private final byte[] data;

        private int pos = 0;

        // fail after two successful reads (i.e., after two bytes have been read)
        private final int failAfter = 2;

        PartialIOExceptionInputStream(byte[] data) {
            this.data = data.clone();
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            if (pos >= failAfter) {
                throw new IOException("partial read failure after " + failAfter + " bytes");
            }
            // Only allow reading up to the remaining allowed bytes before failure
            int allowed = Math.min(failAfter - pos, data.length - pos);
            int toCopy = Math.min(len, allowed);
            System.arraycopy(data, pos, b, off, toCopy);
            pos += toCopy;
            return toCopy;
        }

        @Override
        public int read() throws IOException {
            if (pos >= failAfter) {
                throw new IOException("partial read failure after " + failAfter + " bytes");
            }
            return data[pos++] & 0xFF;
        }
    }

    /**
     * OutputStream that writes to an internal {@link ByteArrayOutputStream}
     * and throws IOException after a configurable number of bytes.
     */
    private static class PartialIOExceptionOutputStream extends OutputStream {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        private int written = 0;

        // fail after three successful bytes
        private final int failAfter = 3;

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            if (written + len > failAfter) {
                int allowed = failAfter - written;
                if (allowed > 0) {
                    delegate.write(b, off, allowed);
                    written += allowed;
                }
                throw new IOException("partial write failure after " + failAfter + " bytes");
            }
            delegate.write(b, off, len);
            written += len;
        }

        @Override
        public void write(int b) throws IOException {
            write(new byte[] { (byte) b }, 0, 1);
        }

        public byte[] getBytes() {
            return delegate.toByteArray();
        }
    }

    /**
     * InputStream that throws an unchecked IllegalStateException.
     */
    private static class UncheckedExceptionInputStream extends InputStream {

        @Override
        public int read() {
            throw new IllegalStateException("unchecked read failure");
        }
    }

    /**
     * OutputStream that throws an unchecked IllegalArgumentException.
     */
    private static class UncheckedExceptionOutputStream extends OutputStream {

        @Override
        public void write(int b) {
            throw new IllegalArgumentException("unchecked write failure");
        }
    }

    /**
     * Creates a deterministic byte pattern of the requested length.
     * The pattern repeats 0‑255.
     */
    private static byte[] createPatternBytes(int length) {
        byte[] bytes = new byte[length];
        for (int i = 0; i < length; i++) {
            bytes[i] = (byte) (i & 0xFF);
        }
        return bytes;
    }

    /**
     * Retrieves the private static TRANSFER_BUFFER constant via reflection.
     */
    private static int getTransferBufferSize() {
        try {
            Field f = IOUtilities.class.getDeclaredField("TRANSFER_BUFFER");
            f.setAccessible(true);
            return (int) f.get(null);
        } catch (Exception e) {
            // Fallback to the known default if reflection fails
            return 32768;
        }
    }

    /**
     * Supplies the normal (non‑exceptional) test cases.
     */
    private static Stream<Arguments> normalTransferProvider() {
        int buffer = getTransferBufferSize();
        return Stream.of(// Small array "abc"
        Arguments.of("Copies a small byte array (\"abc\")", new ByteArrayInputStream(new byte[] { 97, 98, 99 }), new byte[] { 97, 98, 99 }), // Exactly one buffer's worth of data
        Arguments.of("Copies exactly one buffer (" + buffer + " bytes)", new ByteArrayInputStream(createPatternBytes(buffer)), createPatternBytes(buffer)), // Larger than internal buffer (100 000 bytes)
        Arguments.of("Copies data larger than the internal buffer (100 000 bytes)", new ByteArrayInputStream(createPatternBytes(100_000)), createPatternBytes(100_000)), // Empty input
        Arguments.of("Handles an empty InputStream", new ByteArrayInputStream(new byte[0]), new byte[0]));
    }

    @Test
    void testTransferCopiesData() throws IOException {
        // GIVEN
        byte[] inputData = "The quick brown fox jumps over the lazy dog".getBytes();
        InputStream in = new ByteArrayInputStream(inputData);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // WHEN
        IOUtilities.transfer(in, out);
        // THEN
        assertArrayEquals(inputData, out.toByteArray(), "The output stream should contain exactly the bytes read from the input stream");
    }

    @Test
    void testTransferHandlesEmptyStream() throws IOException {
        // GIVEN
        byte[] empty = new byte[0];
        InputStream in = new ByteArrayInputStream(empty);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // WHEN
        IOUtilities.transfer(in, out);
        // THEN
        assertEquals(0, out.size(), "Output stream should be empty when input stream has no data");
    }

    @Test
    void testTransferUsesBufferAndWritesInChunks() throws IOException {
        // GIVEN
        int bufferSize = getTransferBufferSize();
        byte[] largeData = new byte[bufferSize * 3 + 123];
        for (int i = 0; i < largeData.length; i++) {
            largeData[i] = (byte) (i % 256);
        }
        InputStream in = new ByteArrayInputStream(largeData);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // WHEN
        IOUtilities.transfer(in, out);
        // THEN
        assertArrayEquals(largeData, out.toByteArray(), "All bytes should be transferred even when data exceeds the internal buffer size");
    }

    @Test
    void testTransferPropagatesIOExceptionFromInput() throws IOException {
        // GIVEN
        InputStream in = mock(InputStream.class);
        // use a mock so verification works
        OutputStream out = mock(OutputStream.class);
        // Simulate an IOException on the first read()
        when(in.read(any(byte[].class))).thenThrow(new IOException("simulated read failure"));
        // WHEN / THEN
        IOException thrown = assertThrows(IOException.class, () -> IOUtilities.transfer(in, out), "IOUtilities.transfer should re‑throw IOException from the input stream");
        assertEquals("simulated read failure", thrown.getMessage());
        // Verify that no write was attempted on the output stream
        verifyNoInteractions(out);
    }

    @Test
    void testTransferPropagatesIOExceptionFromOutput() throws IOException {
        // GIVEN
        InputStream in = new ByteArrayInputStream("data".getBytes());
        OutputStream out = mock(OutputStream.class);
        // Simulate an IOException on the first write()
        doThrow(new IOException("simulated write failure")).when(out).write(any(byte[].class), anyInt(), anyInt());
        // WHEN / THEN
        IOException thrown = assertThrows(IOException.class, () -> IOUtilities.transfer(in, out), "IOUtilities.transfer should re‑throw IOException from the output stream");
        assertEquals("simulated write failure", thrown.getMessage());
    }

    @Test
    void testTransferPropagatesPartialIOExceptionFromInput() {
        // GIVEN
        InputStream in = new PartialIOExceptionInputStream(new byte[] { 10, 20, 30, 40 });
        OutputStream out = new ByteArrayOutputStream();
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(in, out), "Partial read failure should be propagated");
        assertEquals("partial read failure after 2 bytes", ex.getMessage());
        // The first two bytes should have been written before the exception.
        assertArrayEquals(new byte[] { 10, 20 }, ((ByteArrayOutputStream) out).toByteArray(), "Bytes successfully read before the failure must be present in the output");
    }

    @Test
    void testTransferPropagatesPartialIOExceptionFromOutput() {
        // GIVEN
        InputStream in = new ByteArrayInputStream(new byte[] { 1, 2, 3, 4, 5, 6 });
        OutputStream out = new PartialIOExceptionOutputStream();
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(in, out), "Partial write failure should be propagated");
        assertEquals("partial write failure after 3 bytes", ex.getMessage());
        // The first three bytes should have been written before the exception.
        assertArrayEquals(new byte[] { 1, 2, 3 }, ((PartialIOExceptionOutputStream) out).getBytes(), "Bytes successfully written before the failure must be present in the output");
    }

    @Test
    void testTransferPropagatesUncheckedExceptionFromInput() {
        // GIVEN
        InputStream in = new UncheckedExceptionInputStream();
        OutputStream out = new ByteArrayOutputStream();
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> IOUtilities.transfer(in, out), "Unchecked exception from input must propagate unchanged");
        assertEquals("unchecked read failure", ex.getMessage());
    }

    @Test
    void testTransferPropagatesUncheckedExceptionFromOutput() {
        // GIVEN
        InputStream in = new ByteArrayInputStream(new byte[] { 7, 8, 9 });
        OutputStream out = new UncheckedExceptionOutputStream();
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> IOUtilities.transfer(in, out), "Unchecked exception from output must propagate unchanged");
        assertEquals("unchecked write failure", ex.getMessage());
    }

    @Test
    void testTransferNullInputStream() {
        // GIVEN
        InputStream in = null;
        OutputStream out = new ByteArrayOutputStream();
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> IOUtilities.transfer(in, out), "Null InputStream should cause NullPointerException");
        // Message is JVM‑generated; we only assert the type.
    }

    @Test
    void testTransferNullOutputStream() {
        // GIVEN
        InputStream in = new ByteArrayInputStream(new byte[] { 5, 6, 7 });
        OutputStream out = null;
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> IOUtilities.transfer(in, out), "Null OutputStream should cause NullPointerException");
    }
}
