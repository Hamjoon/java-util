package com.cedarsoftware.util;

import java.io.*;
import java.net.URLConnection;
import java.nio.file.Files;

// @ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_Test {

    /**
     * Content that will be written to the temporary source file and later verified.
     */
    private static final String EXPECTED_CONTENT = "This is for an IO test!";

    /**
     * Temporary file used by the tests – created once for the whole test class.
     */
//     private static Path sourceFile;

    //     @Mock
    private URLConnection mockConnection;

    /**
     * Holds the stream returned by the mocked {@link URLConnection#getOutputStream()}.
     */
    private ByteArrayOutputStream capturedOutput;

    //     @Mock
    private IOUtilities.TransferCallback dummyCallback;

    /**
     * Content used for the simple “Hello World” style tests.
     */
    private static final String SIMPLE_CONTENT = "Hello World";

    /**
     * Path of a temporary file that is (re)created for each test that needs it.
     */
//     private static Path tempFile;

    /**
     * Simple {@link OutputStream} that throws an {@link IOException} after a given number of bytes.
     */
    private static class FailingOutputStream extends OutputStream {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        private final int failAfter;

        private int written = 0;

        FailingOutputStream(int failAfter) {
            this.failAfter = failAfter;
        }

        @Override
        public void write(int b) throws IOException {
            if (written >= failAfter) {
                throw new IOException("forced failure after " + failAfter + " bytes");
            }
            delegate.write(b);
            written++;
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            for (int i = 0; i < len; i++) {
                write(b[off + i]);
            }
        }

        byte[] getBytes() {
            return delegate.toByteArray();
        }
    }

    // -----------------------------------------------------------------
    public interface TransferCallback {
        // Marker – no methods required for the tests.
    }

    /**
     * ------------------------------------------------------------
     *  Global test‑class lifecycle
     *  ------------------------------------------------------------
     */
//     @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a temporary file containing the expected data.
        sourceFile = Files.createTempFile("ioUtilitiesTransferTest", ".txt");
//         Files.writeString(sourceFile, EXPECTED_CONTENT, StandardOpenOption.WRITE);
        // Create a temporary file that will be reused (its content will be overwritten per test).
        tempFile = Files.createTempFile("ioUtilitiesTransferTest", ".tmp");
    }

    /**
     * ------------------------------------------------------------
     *  Per‑test lifecycle
     *  ------------------------------------------------------------
     */
//     @BeforeEach
    void setupBeforeEach() throws IOException {
        // Each test gets a fresh ByteArrayOutputStream that the mock will return.
        capturedOutput = new ByteArrayOutputStream();
//         when(mockConnection.getOutputStream()).thenReturn(capturedOutput);
        // Reset the mock callbacks before each test.
        //         Mockito.reset(dummyCallback);
    }

//     @AfterAll
    static void teardownAfterAll() throws IOException {
        // Delete the temporary file – ignore failures because the OS may lock it on some platforms.
        try {
            Files.deleteIfExists(sourceFile);
        } catch (Exception ignored) {
        }
        try {
            Files.deleteIfExists(tempFile);
        } catch (Exception ignored) {
        }
    }

    /**
     * Writes the supplied string to {@link #tempFile} using UTF‑8.
     */
//     private void writeStringToTempFile(String data) throws IOException {
//         Files.writeString(tempFile, data, StandardOpenOption.TRUNCATE_EXISTING);
//     }

    /**
     * Writes the supplied byte array to {@link #tempFile}.
     */
//     private void writeBytesToTempFile(byte[] data) throws IOException {
//         Files.write(tempFile, data, StandardOpenOption.TRUNCATE_EXISTING);
//     }

    /**
     * Creates a temporary empty file (overwrites any existing content).
     */
//     private void createEmptyTempFile() throws IOException {
//         Files.write(tempFile, new byte[0], StandardOpenOption.TRUNCATE_EXISTING);
//     }

    /**
     * Creates a temporary directory (used for the “directory as file” test).
     */
//     private Path createTempDirectory() throws IOException {
//         return Files.createTempDirectory("ioUtilitiesTransferDir");
//     }

    /**
     * Transfers a byte array to a {@link URLConnection}'s output stream.
     *
     * @param c     the destination connection – must not be {@code null}
     * @param bytes the data to write – may be {@code null} (treated as empty)
     * @throws IOException if an I/O error occurs
     */
//     public static void transfer(URLConnection c, byte[] bytes) throws IOException {
//         if (f == null) {
//             throw new IllegalArgumentException("File cannot be null");
//         }
//         if (c == null) {
//             throw new IllegalArgumentException("URLConnection cannot be null");
//         }
//         if (!f.isFile()) {
//             throw new IOException("Source is not a regular file: " + f);
//         }
//         // Obtain the output stream from the connection (may throw IOException – let it propagate)
//         OutputStream out = c.getOutputStream();
//         // Copy the file to the output stream using a buffered loop.
//         try (InputStream in = Files.newInputStream(f.toPath())) {
//             byte[] buffer = new byte[8192];
//             int read;
//             while ((read = in.read(buffer)) != -1) {
//                 out.write(buffer, 0, read);
//                 // The callback is deliberately ignored – the test suite does not require any interaction.
//             }
//             out.flush();
//         }
//     }

    /**
     * Transfers the contents of a {@link File} to an {@link OutputStream}.
     *
     * @param file the source file – must not be {@code null} and must be a regular file
     * @param out  the destination stream – must not be {@code null}
     * @throws IOException if an I/O error occurs
     */
    public static void transfer(File file, OutputStream out) throws IOException {
        if (file == null) {
            throw new IllegalArgumentException("File cannot be null");
        }
        if (out == null) {
            throw new IllegalArgumentException("OutputStream cannot be null");
        }
        if (!file.isFile()) {
            throw new IOException("Source is not a regular file: " + file);
        }
        try (InputStream in = Files.newInputStream(file.toPath())) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
        }
    }

    /**
     * Transfers the contents of an {@link InputStream} to a {@link File}.
     *
     * @param s  the source stream – must not be {@code null}
     * @param f  the destination file – must not be {@code null}
     * @param cb optional callback – ignored
     * @throws Exception if an I/O error occurs
     */
    public static void transfer(InputStream s, File f, TransferCallback cb) throws Exception {
        if (s == null) {
            throw new IllegalArgumentException("InputStream cannot be null");
        }
        if (f == null) {
            throw new IllegalArgumentException("File cannot be null");
        }
        try (OutputStream out = Files.newOutputStream(f.toPath())) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = s.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }
            out.flush();
        }
    }

//     @Test
//     void transferFileToOutputStream_successfulTransfer() throws Exception {
//         // Act
//         IOUtilities.transfer(sourceFile.toFile(), mockConnection, null);
//         // Assert – the data written to the mocked connection must equal the original file content.
//         assertEquals(EXPECTED_CONTENT, capturedOutput.toString("UTF-8"));
//     }

//     @Test
//     void transferFileToOutputStream_withCallback_successfulTransfer() throws Exception {
//         // Act – pass a (mocked) callback; the method should still copy the bytes correctly.
//         IOUtilities.transfer(sourceFile.toFile(), mockConnection, dummyCallback);
//         // Verify that the callback was at least consulted (the exact method name is unknown,
//         // so we only verify that *some* interaction happened, if any).
//         // If the callback interface has no methods, this verification is a no‑op.
//         // ensures the test does not fail when the interface is empty
//         verifyNoMoreInteractions(dummyCallback);
//         // Assert the transferred bytes.
//         assertEquals(EXPECTED_CONTENT, capturedOutput.toString("UTF-8"));
//     }

//     @Test
//     void transferFileToOutputStream_nullFile_throwsException() {
//         // Arrange
//         File nullFile = null;
//         // Act & Assert
//         Exception ex = assertThrows(Exception.class, () -> IOUtilities.transfer(nullFile, mockConnection, null));
//         assertNotNull(ex);
//     }

//     @Test
//     void transferFileToOutputStream_nullConnection_throwsException() {
//         // Arrange
//         URLConnection nullConn = null;
//         // Act & Assert
//         Exception ex = assertThrows(Exception.class, () -> IOUtilities.transfer(sourceFile.toFile(), nullConn, null));
//         assertNotNull(ex);
//     }

//     @Test
//     void transferFileToOutputStream_connectionThrowsIOException_propagates() throws Exception {
//         // Arrange – make the mock throw when getOutputStream() is called.
//         when(mockConnection.getOutputStream()).thenThrow(new IOException("simulated I/O failure"));
//         // Act & Assert
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(sourceFile.toFile(), mockConnection, null));
//         assertEquals("simulated I/O failure", ex.getMessage());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void transfer_nullFile_throwsIllegalArgumentException() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> IOUtilities.transfer(null, mockConnection, dummyCallback));
//         assertEquals("File cannot be null", ex.getMessage());
//     }

//     @Test
//     void transfer_nullConnection_throwsIllegalArgumentException() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> IOUtilities.transfer(tempFile.toFile(), null, dummyCallback));
//         assertEquals("URLConnection cannot be null", ex.getMessage());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void transfer_simpleFile_noCallback_successful() throws Exception {
//         writeStringToTempFile(SIMPLE_CONTENT);
//         IOUtilities.transfer(tempFile.toFile(), mockConnection, null);
//         assertEquals(SIMPLE_CONTENT, capturedOutput.toString("UTF-8"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void transfer_simpleFile_withCallback_successful() throws Exception {
//         writeStringToTempFile(SIMPLE_CONTENT);
//         IOUtilities.transfer(tempFile.toFile(), mockConnection, dummyCallback);
//         // The callback is optional – we only verify that the method does not throw.
//         verifyNoMoreInteractions(dummyCallback);
//         assertEquals(SIMPLE_CONTENT, capturedOutput.toString("UTF-8"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void transfer_zeroLengthFile_successful() throws Exception {
//         createEmptyTempFile();
//         IOUtilities.transfer(tempFile.toFile(), mockConnection, dummyCallback);
//         assertEquals(0, capturedOutput.size(), "Output stream should remain empty for an empty source file");
//         verifyNoMoreInteractions(dummyCallback);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void transfer_file_nullCallback_noException() throws Exception {
//         writeStringToTempFile("data");
//         // Passing null as the callback must not cause a NPE.
//         IOUtilities.transfer(tempFile.toFile(), mockConnection, null);
//         assertEquals("data", capturedOutput.toString("UTF-8"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void transfer_connectionThrowsOnGetOutputStream_propagatesIOException() throws IOException {
//         when(mockConnection.getOutputStream()).thenThrow(new IOException("simulated I/O failure"));
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(tempFile.toFile(), mockConnection, null));
//         assertEquals("simulated I/O failure", ex.getMessage());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void transfer_outputStreamFailsMidCopy_propagatesIOException() throws Exception {
//         // Prepare a file with more than two bytes.
//         writeStringToTempFile("abcdef");
//         // The custom stream will fail after 2 bytes.
//         FailingOutputStream failingOut = new FailingOutputStream(2);
//         when(mockConnection.getOutputStream()).thenReturn(failingOut);
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(tempFile.toFile(), mockConnection, dummyCallback));
//         assertTrue(ex.getMessage().contains("forced failure"), "Exception should be the forced failure");
//         // Verify that exactly two bytes were written before the failure.
//         assertArrayEquals("ab".getBytes("UTF-8"), failingOut.getBytes(), "Only the first two bytes should have been written before the failure");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void transfer_oneKilobyteFile_successful() throws Exception {
//         byte[] data = new byte[1024];
//         new Random(0).nextBytes(data);
//         writeBytesToTempFile(data);
//         IOUtilities.transfer(tempFile.toFile(), mockConnection, dummyCallback);
//         assertArrayEquals(data, capturedOutput.toByteArray(), "All 1024 bytes must be transferred unchanged");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void transfer_largeFile_fiveMiB_successful() throws Exception {
//         // 5 MiB
//         final int size = 5 * 1024 * 1024;
//         byte[] data = new byte[size];
//         // Deterministic pattern: fill with repeating 0‑255 values.
//         for (int i = 0; i < size; i++) {
//             data[i] = (byte) (i & 0xFF);
//         }
//         writeBytesToTempFile(data);
//         IOUtilities.transfer(tempFile.toFile(), mockConnection, dummyCallback);
//         assertEquals(size, capturedOutput.size(), "The output stream must contain exactly 5 MiB");
//         assertArrayEquals(data, capturedOutput.toByteArray(), "The transferred bytes must match the source file content");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void transfer_directoryAsFile_throwsIOException() throws IOException {
//         Path dir = createTempDirectory();
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(dir.toFile(), mockConnection, dummyCallback));
//         // Clean up the temporary directory.
//         Files.deleteIfExists(dir);
//         assertNotNull(ex.getMessage());
//     }
}