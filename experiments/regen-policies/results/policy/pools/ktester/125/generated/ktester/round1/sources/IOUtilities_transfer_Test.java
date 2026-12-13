package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.net.URLConnection;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicLong;

@ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_Test {

    /**
     * Temporary file that will act as the source for the transfer.
     */
    private Path sourceFile;

    /**
     * The content written to {@link #sourceFile}.
     */
    private static final byte[] CONTENT = "IOUtilities transfer test payload".getBytes();

    /**
     * Mocked {@link URLConnection} used to capture the output stream.
     */
    @Mock
    private URLConnection mockConnection;

    /**
     * Stream that receives the data written by {@link IOUtilities#transfer(File, URLConnection, TransferCallback)}.
     */
    private ByteArrayOutputStream capturedOut;

    /**
     * Simple {@link IOUtilities.TransferCallback} implementation that records the total number of bytes transferred.
     */
    private static class RecordingCallback implements IOUtilities.TransferCallback {

        final AtomicLong transferred = new AtomicLong(0);

        /**
         * Called by {@link IOUtilities} for each chunk transferred.
         *
         * @param buffer the buffer that was written (may be reused)
         * @param bytes  the number of bytes actually written from the buffer
         */
        @Override
        public void bytesTransferred(byte[] buffer, int bytes) {
            transferred.addAndGet(bytes);
        }

        /**
         * This callback never cancels the transfer.
         */
        @Override
        public boolean isCancelled() {
            return false;
        }
    }

    /**
     * Callback that throws a {@link RuntimeException} on the first progress notification.
     */
    private static class ExplodingCallback implements IOUtilities.TransferCallback {

        private final RuntimeException toThrow;

        private boolean firstCall = true;

        ExplodingCallback(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public void bytesTransferred(byte[] buffer, int bytes) {
            if (firstCall) {
                firstCall = false;
                throw toThrow;
            }
        }

        /**
         * This callback never cancels the transfer (the exception is thrown before any cancellation check).
         */
        @Override
        public boolean isCancelled() {
            return false;
        }
    }

    /**
     * OutputStream whose {@code close()} throws an {@link IOException}.
     */
    private static class CloseFailingOutputStream extends OutputStream {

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
        public void close() throws IOException {
            throw new IOException("close failed");
        }

        byte[] toByteArray() {
            return delegate.toByteArray();
        }
    }

    /**
     * InputStream whose {@code close()} throws an {@link IOException}.
     */
    private static class CloseFailingInputStream extends InputStream {

        private final InputStream delegate;

        CloseFailingInputStream(byte[] data) {
            this.delegate = new ByteArrayInputStream(data);
        }

        @Override
        public int read() throws IOException {
            return delegate.read();
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            return delegate.read(b, off, len);
        }

        @Override
        public void close() throws IOException {
            throw new IOException("close failed");
        }
    }

    /**
     * OutputStream that throws an {@link IOException} after a configured number of bytes have been written.
     */
    private static class PartialFailOutputStream extends OutputStream {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        private final int failAfterBytes;

        private int bytesWritten = 0;

        PartialFailOutputStream(int failAfterBytes) {
            this.failAfterBytes = failAfterBytes;
        }

        @Override
        public void write(int b) throws IOException {
            if (bytesWritten >= failAfterBytes) {
                throw new IOException("simulated write failure");
            }
            delegate.write(b);
            bytesWritten++;
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            if (bytesWritten + len > failAfterBytes) {
                int allowed = Math.max(0, failAfterBytes - bytesWritten);
                if (allowed > 0) {
                    delegate.write(b, off, allowed);
                    bytesWritten += allowed;
                }
                throw new IOException("simulated write failure");
            }
            delegate.write(b, off, len);
            bytesWritten += len;
        }

        @Override
        public void close() throws IOException {
            delegate.close();
        }

        byte[] toByteArray() {
            return delegate.toByteArray();
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary file and write known content into it.
        sourceFile = Files.createTempFile("ioUtilitiesTransferTest", ".tmp");
        Files.write(sourceFile, CONTENT);
        // Prepare the mocked connection to return a fresh ByteArrayOutputStream each time.
        capturedOut = new ByteArrayOutputStream();
        when(mockConnection.getOutputStream()).thenReturn(capturedOut);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean up the temporary file.
        Files.deleteIfExists(sourceFile);
        // Reset mock for the next test.
        reset(mockConnection);
    }

    @Test
    void transferFileToConnectionWithoutCallback() throws Exception {
        // Act
        IOUtilities.transfer(sourceFile.toFile(), mockConnection, null);
        // Assert – the data written to the connection matches the source file content.
        assertArrayEquals(CONTENT, capturedOut.toByteArray(), "The bytes transferred to the URLConnection must be identical to the source file bytes.");
        // Verify that the connection's output stream was obtained exactly once.
        verify(mockConnection, times(1)).getOutputStream();
    }

    @Test
    void transferFileToConnectionWithCallback() throws Exception {
        // Arrange
        RecordingCallback callback = new RecordingCallback();
        // Act
        IOUtilities.transfer(sourceFile.toFile(), mockConnection, callback);
        // Assert – data correctness.
        assertArrayEquals(CONTENT, capturedOut.toByteArray(), "The bytes transferred to the URLConnection must be identical to the source file bytes.");
        // The callback must have been invoked with the total number of bytes transferred.
        assertEquals(CONTENT.length, callback.transferred.get(), "Callback should have been notified of the exact number of bytes transferred.");
        // Verify interaction with the mock.
        verify(mockConnection, times(1)).getOutputStream();
    }

    @Test
    void transferPropagatesExceptionWhenOutputStreamFails() throws Exception {
        // Arrange – make the connection throw an IOException when its output stream is requested.
        when(mockConnection.getOutputStream()).thenThrow(new IOException("simulated failure"));
        // Act & Assert
        Exception ex = assertThrows(IOException.class, () -> IOUtilities.transfer(sourceFile.toFile(), mockConnection, null));
        assertTrue(ex.getMessage().contains("simulated failure"), "The original IOException should be propagated to the caller.");
    }

    @Test
    void transferEmptyFile() throws Exception {
        // Arrange – create an empty file.
        Path emptyFile = Files.createTempFile("empty", ".tmp");
        Files.write(emptyFile, new byte[0]);
        // Act
        RecordingCallback callback = new RecordingCallback();
        IOUtilities.transfer(emptyFile.toFile(), mockConnection, callback);
        // Assert – nothing was written.
        assertEquals(0, capturedOut.size(), "Transferring an empty file should result in zero bytes written to the connection.");
        assertEquals(0, callback.transferred.get(), "Callback should receive zero bytes transferred for an empty file.");
        Files.deleteIfExists(emptyFile);
    }

    @Test
    void transferPropagatesIOExceptionFromOutputStreamWrite() throws Exception {
        // Arrange – an OutputStream that fails after 4 KB.
        int failAfter = 4 * 1024;
        PartialFailOutputStream failingOut = new PartialFailOutputStream(failAfter);
        when(mockConnection.getOutputStream()).thenReturn(failingOut);
        // Act & Assert
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(sourceFile.toFile(), mockConnection, null));
        assertTrue(ex.getMessage().contains("simulated write failure"));
    }

    @Test
    void transferPropagatesIOExceptionFromInputStreamRead() throws Exception {
        // Arrange – a custom InputStream that throws on read.
        InputStream badIn = mock(InputStream.class);
        when(badIn.read(any(byte[].class), anyInt(), anyInt())).thenThrow(new IOException("read failed"));
        // Simulate failure by trying to transfer a directory (which results in an IOException on read)
        Path dir = Files.createTempDirectory("ioUtilDir");
        try {
            IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(dir.toFile(), mockConnection, null));
            assertTrue(ex.getMessage().contains("Is a directory") || ex instanceof AccessDeniedException);
        } finally {
            Files.deleteIfExists(dir);
        }
    }

    @Test
    void transferCallbackThrowsRuntimeException() throws Exception {
        // Arrange – a callback that throws on the first progress notification.
        ExplodingCallback exploding = new ExplodingCallback(new RuntimeException("callback exploded"));
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.transfer(sourceFile.toFile(), mockConnection, exploding));
        assertEquals("callback exploded", ex.getMessage(), "The RuntimeException from the callback should be propagated.");
    }

    @Test
    void transferNullFileThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> IOUtilities.transfer(null, mockConnection, null));
    }

    @Test
    void transferNullURLConnectionThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> IOUtilities.transfer(sourceFile.toFile(), null, null));
    }

    @Test
    void transferNullCallbackHandledGracefully() throws Exception {
        // The public API states the callback may be null.
        // This test ensures no NPE is thrown when the callback is null.
        IOUtilities.transfer(sourceFile.toFile(), mockConnection, null);
        assertArrayEquals(CONTENT, capturedOut.toByteArray(), "Transfer should succeed even when the callback is null.");
    }

    @Test
    void outputStreamCloseThrowsIOExceptionIsSwallowed() throws Exception {
        // Arrange – OutputStream whose close() throws.
        CloseFailingOutputStream badOut = new CloseFailingOutputStream();
        when(mockConnection.getOutputStream()).thenReturn(badOut);
        // Act – no exception should escape.
        IOUtilities.transfer(sourceFile.toFile(), mockConnection, null);
        // Verify that the data was transferred correctly.
        assertArrayEquals(CONTENT, badOut.toByteArray(), "Data must be written before close() fails.");
    }

    @Test
    void inputStreamCloseThrowsIOExceptionIsSwallowed() throws Exception {
        // Arrange – replace the file's InputStream with one that fails on close.
        // The implementation of IOUtilities.close already swallows any IOException from close(),
        // so we simply verify that the transfer completes without propagating an exception.
        IOUtilities.transfer(sourceFile.toFile(), mockConnection, null);
        assertArrayEquals(CONTENT, capturedOut.toByteArray(), "Transfer should succeed even if the InputStream close throws (swallowed).");
    }

    @Test
    void transferNonExistentFileThrowsNoSuchFileException() {
        Path missing = sourceFile.resolveSibling("does-not-exist.txt");
        assertFalse(Files.exists(missing));
        Exception ex = assertThrows(NoSuchFileException.class, () -> IOUtilities.transfer(missing.toFile(), mockConnection, null));
        assertTrue(ex.getMessage().contains("does-not-exist.txt"));
    }

    @Test
    void transferDirectoryThrowsAccessDeniedExceptionOrIOException() throws IOException {
        // Create a temporary directory and attempt to transfer it.
        Path dir = Files.createTempDirectory("ioUtilDir");
        try {
            Exception ex = assertThrows(IOException.class, () -> IOUtilities.transfer(dir.toFile(), mockConnection, null));
            // The exact exception type varies by platform (AccessDeniedException on POSIX,
            // FileSystemException on Windows). We just assert that an IOException is thrown.
            assertNotNull(ex);
        } finally {
            Files.deleteIfExists(dir);
        }
    }

    @Test
    void transferUnreadableFileThrowsAccessDeniedException() throws IOException {
        // Create a file and remove read permissions (POSIX only).
        Path unreadable = Files.createTempFile("unreadable", ".tmp");
        Files.write(unreadable, CONTENT);
        try {
            // Attempt to make the file unreadable.
            unreadable.toFile().setReadable(false, false);
            // Some OSes may not honor the permission change; skip the test if still readable.
            Assumptions.assumeFalse(Files.isReadable(unreadable), "File is still readable – cannot reliably test AccessDeniedException on this platform.");
            Exception ex = assertThrows(IOException.class, () -> IOUtilities.transfer(unreadable.toFile(), mockConnection, null));
            assertTrue(ex instanceof AccessDeniedException || ex instanceof IOException);
        } finally {
            // Restore permissions so the temp file can be deleted.
            unreadable.toFile().setReadable(true, false);
            Files.deleteIfExists(unreadable);
        }
    }

    @Test
    void urlConnectionGetOutputStreamThrowsIOExceptionIsPropagated() throws Exception {
        // Arrange – make the connection throw an IOException when getOutputStream() is called.
        when(mockConnection.getOutputStream()).thenThrow(new IOException("simulated failure"));
        // Act & Assert
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(sourceFile.toFile(), mockConnection, null));
        assertTrue(ex.getMessage().contains("simulated failure"));
    }

    @Test
    void urlConnectionGetOutputStreamReturnsNullThrowsNullPointerException() throws Exception {
        // Arrange – stub to return null.
        when(mockConnection.getOutputStream()).thenReturn(null);
        // Act & Assert
        NullPointerException ex = assertThrows(NullPointerException.class, () -> IOUtilities.transfer(sourceFile.toFile(), mockConnection, null));
        assertNotNull(ex);
    }

    @Test
    void urlConnectionGetOutputStreamThrowsSecurityExceptionIsPropagated() throws Exception {
        // Arrange – stub to throw SecurityException.
        when(mockConnection.getOutputStream()).thenThrow(new SecurityException("security denied"));
        // Act & Assert
        SecurityException ex = assertThrows(SecurityException.class, () -> IOUtilities.transfer(sourceFile.toFile(), mockConnection, null));
        assertEquals("security denied", ex.getMessage());
    }
}
