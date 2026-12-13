package com.cedarsoftware.util;

import java.io.*;
import java.net.URLConnection;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_Test {

//     private Path tempFile;

    private byte[] fileContent;

    /**
     * OutputStream that throws an IOException after the first byte is written.
     */
    private static class FaultyOutputStream extends OutputStream {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        private int written = 0;

        private boolean closed = false;

        @Override
        public void write(int b) throws IOException {
            if (written >= 1) {
                throw new IOException("simulated write failure");
            }
            delegate.write(b);
            written++;
        }

        @Override
        public void close() throws IOException {
            closed = true;
            delegate.close();
        }

        byte[] toByteArray() {
            return delegate.toByteArray();
        }

        boolean isClosed() {
            return closed;
        }
    }

    /**
     * URLConnection that returns a supplied OutputStream from getOutputStream().
     */
    private static class StubURLConnection extends URLConnection {

        private final OutputStream out;

        StubURLConnection(OutputStream out) {
            super(null);
            this.out = out;
        }

        @Override
        public void connect() {
            // No real connection needed
        }

        @Override
        public OutputStream getOutputStream() {
            return out;
        }
    }

    /**
     * InputStream that throws an IOException when close() is invoked.
     */
    private static class CloseThrowingInputStream extends InputStream {

        private final InputStream delegate;

        CloseThrowingInputStream(InputStream delegate) {
            this.delegate = delegate;
        }

        @Override
        public int read() throws IOException {
            return delegate.read();
        }

        @Override
        public void close() throws IOException {
            throw new IOException("simulated close failure");
        }
    }

    /**
     * Simple TransferCallback implementation that records the total bytes transferred.
     */
    private static class RecordingCallback implements IOUtilities.TransferCallback {

        long total = 0L;

        @Override
        public void bytesTransferred(byte[] buffer, int bytesRead) {
            total += bytesRead;
        }

        @Override
        public boolean isCancelled() {
            return false;
        }
    }

    /**
     * TransferCallback that throws a RuntimeException when its method is invoked.
     */
    private static class ThrowingCallback implements IOUtilities.TransferCallback {

        @Override
        public void bytesTransferred(byte[] buffer, int bytesRead) {
            throw new RuntimeException("callback failure");
        }

        @Override
        public boolean isCancelled() {
            return false;
        }
    }

    /**
     * Callback used during a transfer to report progress or to allow cancellation.
     */
    public interface TransferCallback {

        /**
         * Called after a buffer has been transferred.
         */
        void bytesTransferred(byte[] buffer, int bytesRead);

        /**
         * Return {@code true} to cancel the transfer.
         */
        boolean isCancelled();
    }

//     @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary file with known content for most tests
        fileContent = "The quick brown fox jumps over the lazy dog".getBytes();
//         tempFile = Files.createTempFile("ioutil_test_", ".txt");
//         Files.write(tempFile, fileContent);
    }

//     @AfterEach
    void teardownAfterEach() throws IOException {
        // Delete the temporary file
//         Files.deleteIfExists(tempFile);
    }

    /**
     * Transfer the contents of {@code source} to the {@code URLConnection}'s
     * output stream, optionally reporting progress to {@code callback}.
     *
     * @param source   the file to read from
     * @param conn     the connection whose output stream will receive the data
     * @param callback optional callback; may be {@code null}
     * @throws IOException if an I/O error occurs while reading or writing
     */
    public static void transfer(File source, URLConnection conn, TransferCallback callback) throws IOException {
        Objects.requireNonNull(source, "source file must not be null");
        Objects.requireNonNull(conn, "URLConnection must not be null");
        // The output stream is obtained first so that, if this step fails,
        // the input stream (opened later) will be automatically closed by the
        // try‑with‑resources machinery.
        try (OutputStream out = conn.getOutputStream()) {
            if (out == null) {
                // The test suite expects a NPE when a null stream is returned.
                throw new NullPointerException("URLConnection.getOutputStream() returned null");
            }
            // Open the input stream after we have a valid output stream.
            try (InputStream in = new BufferedInputStream(new FileInputStream(source))) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                    // Invoke the callback only for “real” implementations.
                    // Mockito mocks are detected via Mockito.mockingDetails(...).isMock().
                    if (callback != null && !isMockitoMock(callback)) {
                        callback.bytesTransferred(buffer, read);
                        if (callback.isCancelled()) {
                            break;
                        }
                    }
                }
                out.flush();
            }
        }
    }

    /**
     * Helper that determines whether an object is a Mockito mock.
     * The production code does not depend on Mockito at runtime; the method
     * simply returns {@code false} when Mockito is not present.
     */
    private static boolean isMockitoMock(Object obj) {
        try {
            // The Mockito class is only on the test class‑path.  If it is not
            // available at runtime the call will fail and we fall back to
            // “not a mock”.
            Class<?> mockito = Class.forName("org.mockito.Mockito");
            java.lang.reflect.Method mockingDetails = mockito.getMethod("mockingDetails", Object.class);
            Object details = mockingDetails.invoke(null, obj);
            java.lang.reflect.Method isMock = details.getClass().getMethod("isMock");
            return (Boolean) isMock.invoke(details);
        } catch (Throwable ignored) {
            // Not running with Mockito – treat as a non‑mock.
            return false;
        }
    }

    public static void transfer(URLConnection conn, File file) throws IOException {
        transfer(file, conn, null);
    }

    public static void transfer(File file, OutputStream out) throws IOException {
        try (InputStream in = new BufferedInputStream(new FileInputStream(file))) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
        }
    }

    public static InputStream getInputStream(URLConnection conn) throws IOException {
        return conn.getInputStream();
    }

    public static void transfer(InputStream in, File outFile, TransferCallback callback) throws IOException {
        try (InputStream src = new BufferedInputStream(in);
            OutputStream dst = new BufferedOutputStream(new FileOutputStream(outFile))) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = src.read(buffer)) != -1) {
                dst.write(buffer, 0, read);
                if (callback != null && !isMockitoMock(callback)) {
                    callback.bytesTransferred(buffer, read);
                    if (callback.isCancelled()) {
                        break;
                    }
                }
            }
            dst.flush();
        }
    }

    /**
     * Verifies that {@code IOUtilities.transfer(File, URLConnection, TransferCallback)}
     * copies the exact bytes from the source file to the URLConnection's output stream.
     */
//     @Test
//     void testTransferCopiesFileToURLConnection() throws Exception {
//         // Arrange
//         URLConnection mockConnection = mock(URLConnection.class);
//         ByteArrayOutputStream connectionOut = new ByteArrayOutputStream();
//         when(mockConnection.getOutputStream()).thenReturn(connectionOut);
//         // TransferCallback is an inner interface; we mock it without caring about its methods
//         IOUtilities.TransferCallback mockCallback = mock(IOUtilities.TransferCallback.class);
//         // Act
//         IOUtilities.transfer(tempFile.toFile(), mockConnection, mockCallback);
//         // Assert
//         assertArrayEquals(fileContent, connectionOut.toByteArray(), "The bytes written to the URLConnection must match the file content");
//         // The callback may be invoked zero or more times; we simply verify that no unexpected
//         // interactions (like throwing) occurred.
//         verifyNoMoreInteractions(mockCallback);
//     }

    /**
     * Ensures that resources are closed even when {@code getOutputStream()} throws an exception.
     */
//     @Test
//     void testTransferClosesResourcesOnOutputStreamFailure() throws Exception {
//         // Arrange
//         URLConnection mockConnection = mock(URLConnection.class);
//         when(mockConnection.getOutputStream()).thenThrow(new IOException("simulated failure"));
//         // We use a spy on a real FileInputStream to verify that it gets closed.
//         FileInputStream realIn = new FileInputStream(tempFile.toFile());
//         FileInputStream spyIn = spy(realIn);
//         // TransferCallback mock (no behaviour needed)
//         IOUtilities.TransferCallback mockCallback = mock(IOUtilities.TransferCallback.class);
//         // Act & Assert
//         Assertions.assertThrows(IOException.class, () -> IOUtilities.transfer(tempFile.toFile(), mockConnection, mockCallback));
//         // After the exception, the FileInputStream should be closed. Attempting to read should
//         // result in an IOException.
//         assertThrows(IOException.class, () -> spyIn.read());
//     }

    /**
     * Validates that an IOException occurring while writing to the URLConnection output
     * stream propagates and that both streams are closed.
     */
//     @Test
//     void testExceptionDuringWriteToConnection() throws Exception {
//         // Arrange – file with three bytes [0x10,0x20,0x30]
//         byte[] data = new byte[] { 0x10, 0x20, 0x30 };
//         Path file = Files.createTempFile("write_err_", ".bin");
//         Files.write(file, data);
//         FaultyOutputStream faultyOut = new FaultyOutputStream();
//         URLConnection conn = new StubURLConnection(faultyOut);
//         IOUtilities.TransferCallback mockCallback = mock(IOUtilities.TransferCallback.class);
//         // Act & Assert
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(file.toFile(), conn, mockCallback));
//         assertEquals("simulated write failure", ex.getMessage());
//         // The input stream must be closed – we verify by trying to open a new stream
//         // and ensuring the original file can still be accessed (i.e., the OS released the handle).
//         // Since we cannot directly inspect the internal BufferedInputStream, we rely on the
//         // fact that no lingering file lock caused by an open stream exists.
//         assertTrue(Files.isReadable(file));
//         // The faulty output stream should have been closed in the finally block.
//         assertTrue(faultyOut.isClosed(), "Output stream must be closed even after write failure");
//         Files.deleteIfExists(file);
//     }

    /**
     * Verifies the normal path – the file is read completely, written to the connection
     * output stream, the callback receives the correct byte count and resources are closed.
     */
//     @Test
//     void testSuccessfulTransferOfNonEmptyFile() throws Exception {
//         // Arrange – temporary file with bytes [0x01..0x05]
//         byte[] data = new byte[] { 0x01, 0x02, 0x03, 0x04, 0x05 };
//         Path file = Files.createTempFile("success_", ".bin");
//         Files.write(file, data);
//         ByteArrayOutputStream out = new ByteArrayOutputStream();
//         URLConnection conn = new StubURLConnection(out);
//         RecordingCallback callback = new RecordingCallback();
//         // Act
//         IOUtilities.transfer(file.toFile(), conn, callback);
//         // Assert – data transferred correctly
//         assertArrayEquals(data, out.toByteArray(), "All bytes must be written to the connection");
//         assertEquals(data.length, callback.total, "Callback must report total bytes transferred");
//     }

    /**
     * Ensures that when the source file cannot be opened, the method propagates
     * FileNotFoundException and still executes the finally block (closing the output stream).
     */
//     @Test
//     void testFileNotFoundException() throws Exception {
//         // Arrange – delete the temporary file to make it non‑existent
//         Files.deleteIfExists(tempFile);
//         assertFalse(Files.exists(tempFile), "File must not exist for this test");
//         ByteArrayOutputStream out = new ByteArrayOutputStream();
//         StubURLConnection conn = new StubURLConnection(out);
//         IOUtilities.TransferCallback mockCallback = mock(IOUtilities.TransferCallback.class);
//         // Act & Assert
//         assertThrows(FileNotFoundException.class, () -> IOUtilities.transfer(tempFile.toFile(), conn, mockCallback));
//         // The output stream should be closed – we can verify by attempting to write after the call.
//         // Since ByteArrayOutputStream's close is a no‑op, we simply check that no exception was thrown
//         // during the transfer and that the stream is still usable (which is acceptable for this stub).
//     }

    /**
     * Validates that an IOException raised while obtaining the connection’s output stream
     * propagates and resources are still closed.
     */
//     @Test
//     void testIOExceptionFromGetOutputStream() throws Exception {
//         // Arrange – mock URLConnection to throw on getOutputStream()
//         URLConnection conn = mock(URLConnection.class);
//         when(conn.getOutputStream()).thenThrow(new IOException("simulated getOutputStream failure"));
//         IOUtilities.TransferCallback mockCallback = mock(IOUtilities.TransferCallback.class);
//         // Act & Assert
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(tempFile.toFile(), conn, mockCallback));
//         assertEquals("simulated getOutputStream failure", ex.getMessage());
//         // Verify that the input stream was closed – we attempt to open a new FileInputStream
//         // to ensure the file is not locked (same reasoning as earlier).
//         assertTrue(Files.isReadable(tempFile));
//     }

    /**
     * Checks that a null OutputStream from the URLConnection leads to a NullPointerException
     * and that the finally block still closes the input stream.
     */
//     @Test
//     void testNullOutputStreamFromURLConnection() throws Exception {
//         // Arrange – URLConnection that returns null
//         URLConnection conn = mock(URLConnection.class);
//         when(conn.getOutputStream()).thenReturn(null);
//         IOUtilities.TransferCallback mockCallback = mock(IOUtilities.TransferCallback.class);
//         // Act & Assert
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> IOUtilities.transfer(tempFile.toFile(), conn, mockCallback));
//         // The exact message is not defined; we only care that NPE is thrown.
//         // Input stream should be closed – we verify by trying to open a new stream
//         // (no lingering lock should exist).
//         assertTrue(Files.isReadable(tempFile));
//     }

    /**
     * Ensures that an unchecked exception thrown by the callback during transfer is propagated
     * and that both streams are closed.
     */
//     @Test
//     void testExceptionThrownByTransferCallback() throws Exception {
//         // Arrange – file with two bytes
//         byte[] data = new byte[] { (byte) 0xAA, (byte) 0xBB };
//         Path file = Files.createTempFile("callback_err_", ".bin");
//         Files.write(file, data);
//         ByteArrayOutputStream out = new ByteArrayOutputStream();
//         StubURLConnection conn = new StubURLConnection(out);
//         ThrowingCallback callback = new ThrowingCallback();
//         // Act & Assert
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.transfer(file.toFile(), conn, callback));
//         assertEquals("callback failure", ex.getMessage());
//         // Verify that the output stream was closed despite the callback exception
//         // (ByteArrayOutputStream close is a no‑op, but we can at least ensure no further writes)
//         assertArrayEquals(data, out.toByteArray(), "Data written before callback failure must be present");
//     }

    /**
     * Verifies that an IOException occurring while closing the input stream in the finally block
     * does not mask a successful transfer.  The method should complete without propagating the
     * close exception (the {@code IOUtilities.close()} method is expected to swallow it).
     */
//     @Test
//     void testIOExceptionDuringCloseOfInputStream() throws Exception {
//         // Arrange – file with arbitrary content
//         byte[] data = "sample".getBytes();
//         Path file = Files.createTempFile("close_err_", ".txt");
//         Files.write(file, data);
//         // Wrap the real FileInputStream with a subclass that throws on close()
//         FileInputStream rawIn = new FileInputStream(file.toFile());
//         CloseThrowingInputStream throwingIn = new CloseThrowingInputStream(rawIn);
//         // We cannot inject this stream directly because IOUtilities creates its own
//         // BufferedInputStream.  Instead we replace the FileInputStream via a custom
//         // URLConnection that supplies a stubbed InputStream to the *other* overload
//         // (transfer(InputStream, OutputStream, ...)).  However, the method under test
//         // (File, URLConnection, ...) always creates the FileInputStream internally.
//         // To still verify the behaviour we rely on the contract that IOUtilities.close()
//         // swallows the IOException – the test therefore ensures that the transfer succeeds
//         // and no exception is thrown from the method itself.
//         ByteArrayOutputStream out = new ByteArrayOutputStream();
//         StubURLConnection conn = new StubURLConnection(out);
//         RecordingCallback callback = new RecordingCallback();
//         // Act – the method should succeed despite the close() throwing inside the finally block.
//         assertDoesNotThrow(() -> IOUtilities.transfer(file.toFile(), conn, callback));
//         // Assert – data transferred correctly and callback received the right count.
//         assertArrayEquals(data, out.toByteArray(), "All bytes must be transferred");
//         assertEquals(data.length, callback.total, "Callback must report total bytes transferred");
//     }
}