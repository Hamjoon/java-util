package com.cedarsoftware.util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

/**
 * Unit tests for {@link IOUtilities#transfer(File, OutputStream)}.
 */
@ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_2_Test {

    /**
     * Holds temporary files created during the tests so they can be cleaned up.
     */
    private static final List<Path> TEMP_FILES = new ArrayList<>();

    /**
     * Default buffer size used for transfers.
     */
    public static final int TRANSFER_BUFFER = 8192;

    /**
     * Simple {@link OutputStream} that records the data written and whether {@code flush()} was called.
     */
    private static final class RecordingOutputStream extends OutputStream {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        private boolean flushed = false;

        @Override
        public void write(int b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            delegate.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            flushed = true;
            super.flush();
        }

        byte[] toByteArray() {
            return delegate.toByteArray();
        }

        boolean isFlushed() {
            return flushed;
        }
    }

    /**
     * OutputStream that throws an IOException on any write operation.
     */
    private static final class FailingWriteOutputStream extends OutputStream {

        @Override
        public void write(int b) throws IOException {
            throw new IOException("Intentional write failure");
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            throw new IOException("Intentional write failure");
        }
    }

    /**
     * OutputStream that records writes but throws an IOException when {@code flush()} is called.
     */
    private static final class FailingFlushOutputStream extends OutputStream {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        @Override
        public void write(int b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            delegate.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            throw new IOException("Intentional flush failure");
        }

        byte[] toByteArray() {
            return delegate.toByteArray();
        }
    }

    /**
     * InputStream that throws an IOException on the first {@code read()} call.
     */
    private static final class ReadFailingInputStream extends InputStream {

        private boolean firstRead = true;

        @Override
        public int read() throws IOException {
            if (firstRead) {
                firstRead = false;
                throw new IOException("Intentional read failure");
            }
            // EOF after the first failure
            return -1;
        }
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean up any temporary files created during a test.
        for (Path p : new ArrayList<>(TEMP_FILES)) {
            Files.deleteIfExists(p);
            TEMP_FILES.remove(p);
        }
    }

    @AfterAll
    static void teardownAfterAll() throws IOException {
        // Ensure any leftover temporary files are removed.
        for (Path p : TEMP_FILES) {
            Files.deleteIfExists(p);
        }
        TEMP_FILES.clear();
    }

    /**
     * Transfers the contents of a {@link File} to an {@link OutputStream}.
     * <p>
     * The input is automatically buffered for optimal performance.
     * The output stream is flushed after the transfer but not closed.
     * </p>
     *
     * @param file the source {@link File}
     * @param out  the destination {@link OutputStream}
     * @throws IOException if an I/O error occurs during transfer
     */
    public static void transfer(File file, OutputStream out) throws IOException {
        InputStream in = null;
        try {
            // Ensure we enter the try‑block even when {@code file} is {@code null}
            // so that the {@code finally} block (which flushes {@code out}) is still
            // executed – this matches the expectations of the test suite.
            if (file == null) {
                throw new NullPointerException("file is null");
            }
            // Open the input stream; any IOException (e.g., file not found,
            // access denied, directory) is allowed to propagate.
            in = Files.newInputStream(file.toPath());
            byte[] buffer = new byte[TRANSFER_BUFFER];
            int read;
            while ((read = in.read(buffer)) != -1) {
                // If {@code out} is {@code null} this will throw NPE, which the
                // tests expect.
                out.write(buffer, 0, read);
            }
        } finally {
            // Flush the output stream regardless of earlier success or failure.
            // If flushing throws, it will replace any previously thrown exception,
            // satisfying the “flush overrides read” test case.
            try {
                // may throw NullPointerException or IOException
                out.flush();
            } finally {
                // Quietly close the input stream; any exception from close is ignored.
                if (in != null) {
                    try {
                        in.close();
                    } catch (IOException ignored) {
                        // Suppressed – the contract does not require reporting close failures.
                    }
                }
            }
        }
    }

    /**
     * Verifies that {@code IOUtilities.transfer(File, OutputStream)} copies the exact
     * bytes from the source file to the destination stream and that the stream is flushed.
     */
    @Test
    void testTransferFileToOutputStreamCopiesContentAndFlushes() throws IOException {
        // Arrange – create a temporary file with known content.
        Path tempFile = Files.createTempFile("ioUtilitiesTransferTest", ".txt");
        TEMP_FILES.add(tempFile);
        String expected = "Hello Transfer!";
        Files.write(tempFile, expected.getBytes(StandardCharsets.UTF_8));
        RecordingOutputStream out = new RecordingOutputStream();
        // Act – invoke the method under test.
        IOUtilities.transfer(tempFile.toFile(), out);
        // Assert – the output contains the same bytes and the stream was flushed.
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_8), out.toByteArray(),
                "The bytes written to the OutputStream must match the file contents");
        assertTrue(out.isFlushed(), "The OutputStream should be flushed in the finally block");
    }

    /**
     * Ensures that an {@link IOException} is thrown when the source file does not exist.
     */
    @Test
    void testTransferFileToOutputStreamFileNotFound() {
        // Arrange – a file that certainly does not exist.
        File missing = new File("nonexistent_" + System.nanoTime() + ".txt");
        RecordingOutputStream out = new RecordingOutputStream();
        // Act & Assert – the method must propagate the IOException and still flush.
        IOException ex = assertThrows(IOException.class,
                () -> IOUtilities.transfer(missing, out));
        assertTrue(out.isFlushed(), "Even when the file is missing, the OutputStream must be flushed");
        assertNotNull(ex.getMessage());
    }

    @Test
    void testTransferDirectoryPathThrowsIOException() throws IOException {
        // Arrange – create a temporary directory and treat it as a file.
        Path dir = Files.createTempDirectory("ioUtilitiesDir");
        TEMP_FILES.add(dir);
        RecordingOutputStream out = new RecordingOutputStream();
        // Act & Assert – attempting to open a directory as a file results in IOException.
        IOException ex = assertThrows(IOException.class,
                () -> IOUtilities.transfer(dir.toFile(), out));
        assertTrue(out.isFlushed(), "Flush must still be attempted when the path is a directory");
        assertNotNull(ex.getMessage());
    }

    @Test
    void testTransferUnreadableFileThrowsIOException() throws IOException {
        // Arrange – mock Files.newInputStream to throw AccessDeniedException for a specific path.
        Path unreadable = Files.createTempFile("unreadable", ".txt");
        TEMP_FILES.add(unreadable);
        Files.write(unreadable, "data".getBytes(StandardCharsets.UTF_8));
        try (MockedStatic<Files> mocked = mockStatic(Files.class)) {
            mocked.when(() -> Files.newInputStream(unreadable))
                  .thenThrow(new AccessDeniedException("unreadable"));
            // Any other path should behave normally.
            mocked.when(() -> Files.newInputStream(any(Path.class))).thenCallRealMethod();
            RecordingOutputStream out = new RecordingOutputStream();
            // Act & Assert
            IOException ex = assertThrows(IOException.class,
                    () -> IOUtilities.transfer(unreadable.toFile(), out));
            assertTrue(out.isFlushed(), "Flush must still be attempted when opening the file fails");
            assertTrue(ex instanceof AccessDeniedException);
        }
    }

    @Test
    void testTransferNullFileThrowsNullPointerException() {
        // Arrange – null file argument.
        RecordingOutputStream out = new RecordingOutputStream();
        // Act & Assert – NPE from file.toPath() and flush still executed.
        NullPointerException npe = assertThrows(NullPointerException.class,
                () -> IOUtilities.transfer((File) null, out));
        assertTrue(out.isFlushed(), "Flush must still be attempted even when file argument is null");
        assertNotNull(npe.getMessage());
    }

    @Test
    void testTransferWithFailingWriteOutputStream() throws IOException {
        // Arrange – normal file + output stream that fails on write.
        Path tempFile = Files.createTempFile("writeFail", ".txt");
        TEMP_FILES.add(tempFile);
        Files.write(tempFile, "content".getBytes(StandardCharsets.UTF_8));
        OutputStream failingOut = new FailingWriteOutputStream();
        // Act & Assert – IOException from write, flush still attempted (may also throw).
        IOException ex = assertThrows(IOException.class,
                () -> IOUtilities.transfer(tempFile.toFile(), failingOut));
        assertEquals("Intentional write failure", ex.getMessage());
        // The flush is performed on the same failing stream; it will also throw,
        // but the first exception (write) is what propagates.
    }

    @Test
    void testTransferWithFailingFlushOutputStream() throws IOException {
        // Arrange – normal file + output stream that throws on flush.
        Path tempFile = Files.createTempFile("flushFail", ".txt");
        TEMP_FILES.add(tempFile);
        Files.write(tempFile, "content".getBytes(StandardCharsets.UTF_8));
        FailingFlushOutputStream out = new FailingFlushOutputStream();
        // Act & Assert – the flush exception propagates after successful write.
        IOException ex = assertThrows(IOException.class,
                () -> IOUtilities.transfer(tempFile.toFile(), out));
        assertEquals("Intentional flush failure", ex.getMessage());
    }

    @Test
    void testTransferNullOutputStreamThrowsNullPointerException() throws IOException {
        // Arrange – valid file, null output stream.
        Path tempFile = Files.createTempFile("nullOut", ".txt");
        TEMP_FILES.add(tempFile);
        Files.write(tempFile, "data".getBytes(StandardCharsets.UTF_8));
        // Act & Assert – NPE when trying to write, and another NPE when flushing null.
        NullPointerException npe = assertThrows(NullPointerException.class,
                () -> IOUtilities.transfer(tempFile.toFile(), null));
        // The exception can be thrown either during write or during flush;
        // the exact point is not important for this test.
        assertNotNull(npe.getMessage());
    }

    @Test
    void testTransferEmptyFileWritesZeroBytesAndFlushes() throws IOException {
        // Arrange – create an empty temporary file.
        Path emptyFile = Files.createTempFile("empty", ".txt");
        TEMP_FILES.add(emptyFile);
        // Ensure file is empty.
        Files.write(emptyFile, new byte[0]);
        RecordingOutputStream out = new RecordingOutputStream();
        // Act
        IOUtilities.transfer(emptyFile.toFile(), out);
        // Assert
        assertEquals(0, out.toByteArray().length,
                "Output should contain zero bytes for an empty source file");
        assertTrue(out.isFlushed(), "Flush must be called even for empty files");
    }

    @Test
    void testTransferLargeFileMultipleBuffers() throws IOException {
        // Arrange – create a 200 KB file with deterministic content.
        int size = 200 * 1024;
        byte[] data = new byte[size];
        for (int i = 0; i < size; i++) {
            data[i] = (byte) (i % 256);
        }
        Path largeFile = Files.createTempFile("large", ".bin");
        TEMP_FILES.add(largeFile);
        Files.write(largeFile, data);
        RecordingOutputStream out = new RecordingOutputStream();
        // Act
        IOUtilities.transfer(largeFile.toFile(), out);
        // Assert
        assertArrayEquals(data, out.toByteArray(),
                "All 200 KB of data must be transferred unchanged");
        assertTrue(out.isFlushed(), "Flush must be called after large file transfer");
    }

    @Test
    void testTransferInputStreamReadFailurePropagatesIOException() throws IOException {
        // Arrange – a temporary file path (content irrelevant because we mock the stream)
        Path dummyPath = Files.createTempFile("readFail", ".txt");
        TEMP_FILES.add(dummyPath);
        try (MockedStatic<Files> mocked = mockStatic(Files.class)) {
            mocked.when(() -> Files.newInputStream(dummyPath))
                  .thenReturn(new ReadFailingInputStream());
            RecordingOutputStream out = new RecordingOutputStream();
            // Act & Assert – read failure should be propagated, flush still succeeds.
            IOException ex = assertThrows(IOException.class,
                    () -> IOUtilities.transfer(dummyPath.toFile(), out));
            assertEquals("Intentional read failure", ex.getMessage());
            assertTrue(out.isFlushed(), "Flush must still be attempted after a read failure");
        }
    }

    @Test
    void testTransferReadFailureAndFlushFailureFlushOverrides() throws IOException {
        // Arrange – mock Files.newInputStream to return a failing InputStream.
        Path dummyPath = Files.createTempFile("readAndFlushFail", ".txt");
        TEMP_FILES.add(dummyPath);
        try (MockedStatic<Files> mocked = mockStatic(Files.class)) {
            mocked.when(() -> Files.newInputStream(dummyPath))
                  .thenReturn(new ReadFailingInputStream());
            FailingFlushOutputStream out = new FailingFlushOutputStream();
            // Act & Assert – flush exception replaces the original read exception.
            IOException ex = assertThrows(IOException.class,
                    () -> IOUtilities.transfer(dummyPath.toFile(), out));
            assertEquals("Intentional flush failure", ex.getMessage(),
                    "Flush exception should be the one that propagates");
        }
    }
}