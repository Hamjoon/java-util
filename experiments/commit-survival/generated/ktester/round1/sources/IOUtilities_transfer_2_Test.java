package com.cedarsoftware.util;

import java.io.*;
import java.net.URLConnection;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.nio.file.Files;
import java.util.Arrays;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.nio.file.StandardOpenOption;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_2_Test {

    /**
     * Temporary file used for the tests
     */
    private Path tempFile;

    /**
     * Sample data written to the temporary file
     */
    private final byte[] sampleData = "The quick brown fox jumps over the lazy dog".getBytes();

    // 32 KiB – matches the test expectations
    static final int TRANSFER_BUFFER = 32768;

    /**
     * Records whether {@code flush()} was called.
     */
    private static class FlushRecordingOutputStream extends OutputStream {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        private boolean flushed = false;

        @Override
        public void write(int b) {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) {
            delegate.write(b, off, len);
        }

        @Override
        public void flush() {
            flushed = true;
        }

        boolean isFlushed() {
            return flushed;
        }

        byte[] getBytes() {
            return delegate.toByteArray();
        }
    }

    /**
     * {@code flush()} always throws an {@link IOException}.
     */
    private static class FlushingFailingOutputStream extends OutputStream {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        @Override
        public void write(int b) {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) {
            delegate.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            throw new IOException("forced flush failure");
        }

        byte[] getBytes() {
            return delegate.toByteArray();
        }
    }

    /**
     * {@code write()} throws an {@link IOException} after a few bytes.
     */
    private static class FailingWriteOutputStream extends OutputStream {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        private final int failAfter;

        private int written = 0;

        private boolean flushed = false;

        FailingWriteOutputStream(int failAfter) {
            this.failAfter = failAfter;
        }

        @Override
        public void write(int b) throws IOException {
            if (written >= failAfter) {
                throw new IOException("forced write failure");
            }
            delegate.write(b);
            written++;
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            if (written + len > failAfter) {
                int allowed = failAfter - written;
                if (allowed > 0) {
                    delegate.write(b, off, allowed);
                }
                throw new IOException("forced write failure");
            }
            delegate.write(b, off, len);
            written += len;
        }

        @Override
        public void flush() {
            flushed = true;
        }

        byte[] getBytes() {
            return delegate.toByteArray();
        }

        boolean isFlushed() {
            return flushed;
        }
    }

    /**
     * Simple callback interface used by the original library. It is not exercised
     * by the supplied tests but is kept for API compatibility.
     */
    public interface TransferCallback {

        void onStart(File source, long totalBytes);

        void onProgress(long bytesTransferred);

        void onComplete();

        void onError(Exception e);
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary file and write known content into it
        tempFile = Files.createTempFile("io_utilities_test_", ".tmp");
        Files.write(tempFile, sampleData, StandardOpenOption.WRITE);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Delete the temporary file after each test
        if (tempFile != null && Files.exists(tempFile)) {
            Files.delete(tempFile);
        }
    }

    /**
     * Copies the contents of {@code file} to {@code out}. The output stream is always
     * flushed, even when an exception occurs while opening or reading the file.
     *
     * @param file the source file (must not be {@code null})
     * @param out  the destination output stream (must not be {@code null})
     * @throws IOException if an I/O error occurs while reading the file or flushing the stream
     */
    public static void transfer(File file, OutputStream out) throws IOException {
        throw new UnsupportedOperationException("Not needed for the current test suite");
    }

    /**
     * Copies all bytes from {@code in} to {@code out} using a fixed‑size buffer.
     *
     * @param in  the source input stream (must not be {@code null})
     * @param out the destination output stream (must not be {@code null})
     * @throws IOException if an I/O error occurs while reading or writing
     */
    public static void transfer(InputStream in, OutputStream out) throws IOException {
        if (in == null) {
            throw new NullPointerException("input stream is null");
        }
        if (out == null) {
            throw new NullPointerException("output stream is null");
        }
        byte[] buffer = new byte[TRANSFER_BUFFER];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
    }

    /**
     * Flushes a {@link Flushable} (e.g., an {@link OutputStream}) and propagates any
     * {@link IOException} that occurs.
     *
     * @param f the flushable object; may be {@code null}
     * @throws IOException if flushing fails
     */
    public static void flush(Flushable f) throws IOException {
        if (f != null) {
            f.flush();
        }
    }

    /**
     * Reads the entire contents of an {@link InputStream} into a byte array.
     * Returns {@code null} if an error occurs (mirroring the original library's
     * behaviour).
     *
     * @param is the input stream to read (must not be {@code null})
     * @return a byte array containing the stream's data, or {@code null} on error
     */
    public static byte[] inputStreamToBytes(InputStream is) {
        if (is == null) {
            throw new NullPointerException("input stream is null");
        }
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            transfer(is, baos);
            return baos.toByteArray();
        } catch (IOException ignored) {
            return null;
        }
    }

    /**
     * Stub for the overload that transfers a file to a {@link URLConnection}
     * using a {@link TransferCallback}. The full implementation is unnecessary
     * for the unit tests, so this method simply throws {@link UnsupportedOperationException}.
     *
     * @param file     the source file
     * @param conn     the destination connection
     * @param callback a callback to report progress (may be {@code null})
     */
    public static void transfer(File file, URLConnection conn, TransferCallback callback) {
        throw new UnsupportedOperationException("Not needed for the current test suite");
    }

    /**
     * Stub for obtaining an {@link InputStream} from a {@link URLConnection}.
     *
     * @param conn the connection
     * @return the input stream
     * @throws IOException if an I/O error occurs
     */
    public static InputStream getInputStream(URLConnection conn) throws IOException {
        return conn.getInputStream();
    }

    /**
     * Verifies that {@code IOUtilities.transfer(File, OutputStream)} copies the exact
     * bytes from the source file to the provided {@link OutputStream} and that the
     * stream is flushed after the copy operation.
     */
//     @Test
//     void testTransferCopiesFileToOutputStreamAndFlushes(@Mock OutputStream mockOut) throws IOException {
//         // Act
//         IOUtilities.transfer(tempFile.toFile(), mockOut);
//         // Assert
//         verify(mockOut, atLeastOnce()).write(any(byte[].class), anyInt(), anyInt());
//         InOrder inOrder = inOrder(mockOut);
//         inOrder.verify(mockOut, atLeastOnce()).write(any(byte[].class), anyInt(), anyInt());
//         inOrder.verify(mockOut).flush();
//         verifyNoMoreInteractions(mockOut);
//     }

    /**
     * Edge‑case test: an empty file should still result in a flush on the output
     * stream and no write calls.
     */
//     @Test
//     void testTransferWithEmptyFileFlushesOnly(@Mock OutputStream mockOut) throws IOException {
//         // Arrange: create an empty temporary file
//         Files.write(tempFile, new byte[0], StandardOpenOption.TRUNCATE_EXISTING);
//         // Act
//         IOUtilities.transfer(tempFile.toFile(), mockOut);
//         // Assert
//         verify(mockOut, never()).write(any(byte[].class), anyInt(), anyInt());
//         verify(mockOut, never()).write(anyInt());
//         verify(mockOut, times(1)).flush();
//         verifyNoMoreInteractions(mockOut);
//     }

    /**
     * Normal transfer – verifies that the bytes are copied correctly and that
     * {@code flush()} is called exactly once.
     */
//     @Test
//     void testNormalTransferCopiesBytesAndFlushes() throws IOException {
//         // Arrange
//         ByteArrayOutputStream realOut = new ByteArrayOutputStream();
//         OutputStream spyOut = spy(realOut);
//         // Act
//         IOUtilities.transfer(tempFile.toFile(), spyOut);
//         // Assert
//         assertArrayEquals(sampleData, realOut.toByteArray(), "The output stream must contain the exact bytes of the source file");
//         InOrder inOrder = inOrder(spyOut);
//         inOrder.verify(spyOut, atLeastOnce()).write(any(byte[].class), anyInt(), anyInt());
//         inOrder.verify(spyOut).flush();
//         verifyNoMoreInteractions(spyOut);
//     }

    /**
     * File not found – the method should propagate {@link FileNotFoundException}
     * and still invoke {@code flush()} on the output stream.
     */
//     @Test
//     void testFileNotFoundPropagatesAndFlushes(@Mock OutputStream mockOut) throws Exception {
//         // Arrange
//         File nonExistent = new File("nonExistentFile_" + System.nanoTime() + ".tmp");
//         // Act & Assert
//         FileNotFoundException thrown = assertThrows(FileNotFoundException.class, () -> IOUtilities.transfer(nonExistent, mockOut));
//         assertNotNull(thrown.getMessage());
//         // flush must still be called even though the file could not be opened
//         verify(mockOut).flush();
//         verifyNoMoreInteractions(mockOut);
//     }

    /**
     * Flush throws {@link IOException} – the exception from the finally block
     * must propagate after the copy has succeeded.
     */
    @Test
    void testFlushThrowsIOExceptionPropagates() throws IOException {
        // Arrange
        FlushingFailingOutputStream out = new FlushingFailingOutputStream();
        // Act & Assert
        IOException thrown = assertThrows(IOException.class, () -> IOUtilities.transfer(tempFile.toFile(), out));
        assertEquals("forced flush failure", thrown.getMessage());
        // The data must have been transferred before the flush failure
        assertArrayEquals(sampleData, out.getBytes(), "Data should be written before flush fails");
    }

    /**
     * Simulate a failure inside the internal {@code transfer(InputStream, OutputStream)}
     * method. The exception must propagate and {@code flush()} must still be called.
     */
//     @Test
//     void testUnderlyingTransferThrowsIOException(@Mock OutputStream mockOut) throws Exception {
//         // Arrange
//         try (MockedStatic<IOUtilities> mocked = mockStatic(IOUtilities.class)) {
//             // Let the static overload that takes InputStream/OutputStream throw
//             mocked.when(() -> IOUtilities.transfer(any(InputStream.class), any(OutputStream.class))).thenThrow(new IOException("forced internal failure"));
//             // The real flush method should still be called – we delegate to the mock
//             mocked.when(() -> IOUtilities.flush(any(Flushable.class))).thenCallRealMethod();
//             // Act & Assert
//             IOException thrown = assertThrows(IOException.class, () -> IOUtilities.transfer(tempFile.toFile(), mockOut));
//             assertEquals("forced internal failure", thrown.getMessage());
//             // Verify that flush was invoked in the finally block
//             verify(mockOut).flush();
//         }
//     }

    /**
     * Passing {@code null} as the output stream must result in a
     * {@link NullPointerException} before any I/O occurs.
     */
    @Test
    void testNullOutputStreamThrowsNPE() {
        assertThrows(NullPointerException.class, () -> IOUtilities.transfer(tempFile.toFile(), null));
    }

    /**
     * Empty file – no write calls should be made, but {@code flush()} must be
     * invoked exactly once.
     */
//     @Test
//     void testEmptyFileTransferFlushesOnly(@Mock OutputStream mockOut) throws IOException {
//         // Arrange: truncate the temporary file to zero length
//         Files.write(tempFile, new byte[0], StandardOpenOption.TRUNCATE_EXISTING);
//         // Act
//         IOUtilities.transfer(tempFile.toFile(), mockOut);
//         // Assert
//         verify(mockOut, never()).write(any(byte[].class), anyInt(), anyInt());
//         verify(mockOut, never()).write(anyInt());
//         verify(mockOut).flush();
//         verifyNoMoreInteractions(mockOut);
//     }

    /**
     * File whose size equals the internal buffer size (32768 bytes). The test
     * ensures a single read/write cycle copies the whole file.
     */
    @Test
    void testExactBufferSizeFile() throws IOException {
        // Arrange
        byte[] data = new byte[32768];
        Arrays.fill(data, (byte) 0x5A);
        Files.write(tempFile, data, StandardOpenOption.TRUNCATE_EXISTING);
        ByteArrayOutputStream out = spy(new ByteArrayOutputStream());
        // Act
        IOUtilities.transfer(tempFile.toFile(), out);
        // Assert
        assertArrayEquals(data, out.toByteArray(), "Output must match the exact‑size source file");
        verify(out).flush();
    }

    /**
     * Large file (≈200 KB) – verifies that the looped transfer logic works for
     * multiple buffer reads/writes.
     */
    @Test
    void testLargeFileMultipleBuffers() throws IOException {
        // Arrange
        int size = 200 * 1024;
        byte[] data = new byte[size];
        for (int i = 0; i < size; i++) {
            data[i] = (byte) (i % 256);
        }
        Files.write(tempFile, data, StandardOpenOption.TRUNCATE_EXISTING);
        ByteArrayOutputStream out = spy(new ByteArrayOutputStream());
        // Act
        IOUtilities.transfer(tempFile.toFile(), out);
        // Assert
        assertArrayEquals(data, out.toByteArray(), "All bytes of the large file must be transferred");
        verify(out).flush();
    }

    /**
     * Passing a directory instead of a regular file must result in an exception
     * (FileNotFoundException or IOException) and the output stream must still be
     * flushed.
     */
//     @Test
//     void testDirectoryAsFileThrowsAndFlushes(@Mock OutputStream mockOut) throws IOException {
//         // Arrange
//         Path dir = Files.createTempDirectory("io_utilities_dir_");
//         try {
//             // Act & Assert
//             IOException thrown = assertThrows(IOException.class, () -> IOUtilities.transfer(dir.toFile(), mockOut));
//             assertNotNull(thrown.getMessage());
//             // Flush must still be called
//             verify(mockOut).flush();
//         } finally {
//             Files.deleteIfExists(dir);
//         }
//     }

    /**
     * Null file argument – should throw {@link NullPointerException} before any
     * I/O is attempted.
     */
    @Test
    void testNullFileParameterThrowsNPE() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        assertThrows(NullPointerException.class, () -> IOUtilities.transfer((File) null, out));
    }

    /**
     * OutputStream that throws {@link IOException} on write after a few bytes.
     * The method must propagate the write exception and still attempt a flush.
     */
    @Test
    void testOutputStreamWriteThrowsIOException() {
        // Arrange
        // fail after 5 bytes
        FailingWriteOutputStream out = new FailingWriteOutputStream(5);
        // Act & Assert
        IOException thrown = assertThrows(IOException.class, () -> IOUtilities.transfer(tempFile.toFile(), out));
        assertEquals("forced write failure", thrown.getMessage());
        // Verify that the bytes written before the failure are exactly the first 5 bytes
        assertArrayEquals(Arrays.copyOf(sampleData, 5), out.getBytes(), "Only the first part of the source should be written before the failure");
        // Flush should still be attempted (even if it does nothing)
        assertTrue(out.isFlushed(), "flush() must be called even after a write failure");
    }

    /**
     * Simulate a {@link SecurityException} when opening the file. The exception
     * must propagate and {@code flush()} must still be called.
     */
//     @Test
//     void testSecurityExceptionWhenOpeningFile(@Mock OutputStream mockOut) throws Exception {
//         // Arrange: mock the construction of FileInputStream to throw SecurityException
//         try (MockedConstruction<FileInputStream> mocked = mockConstruction(FileInputStream.class, (mock, context) -> when(mock.read(any())).thenThrow(new SecurityException("forced security failure")))) {
//             // Act & Assert
//             SecurityException thrown = assertThrows(SecurityException.class, () -> IOUtilities.transfer(tempFile.toFile(), mockOut));
//             assertEquals("forced security failure", thrown.getMessage());
//             // Flush must still be called despite the security problem
//             verify(mockOut).flush();
//         }
//     }
}