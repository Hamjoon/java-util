package com.cedarsoftware.util;

import java.io.*;

// @ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_2_Test {

    private static final String CONTENT = "This is a test file for IOUtilities.transfer(File, OutputStream).";

    /**
     * Temporary directory provided by JUnit 5.
     */
//     @TempDir
//     static Path tempDir;

//     private Path testFile;

    private ByteArrayOutputStream outputStream;

    private static final String TEXT_CONTENT = "This is a test file for IOUtilities.transfer(File, OutputStream).";

    // simple OutputStream for positive tests
    private ByteArrayOutputStream baos;

    /**
     * Default buffer size used for all transfer operations.
     */
    private static final int TRANSFER_BUFFER = 8192;

    /**
     * Records whether {@link #flush()} was called; optionally throws on flush.
     */
    private static class MockFlushableOutputStream extends OutputStream implements Flushable {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        private boolean flushCalled = false;

        private final boolean throwOnFlush;

        MockFlushableOutputStream() {
            this(false);
        }

        MockFlushableOutputStream(boolean throwOnFlush) {
            this.throwOnFlush = throwOnFlush;
        }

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
            flushCalled = true;
            if (throwOnFlush) {
                throw new IOException("flush failure");
            }
        }

        byte[] toByteArray() {
            return delegate.toByteArray();
        }
    }

    /**
     * Throws an {@link IOException} after a configurable number of bytes have been written.
     */
    private static class MockFaultyOutputStream extends OutputStream implements Flushable {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        // number of bytes after which write throws
        private final int failAfter;

        private int written = 0;

        private boolean flushCalled = false;

        MockFaultyOutputStream(int failAfter) {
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
            for (int i = 0; i < len; i++) {
                // delegate to single‑byte write to honour failAfter logic
                write(b[off + i]);
            }
        }

        @Override
        public void flush() {
            flushCalled = true;
        }

        byte[] toByteArray() {
            return delegate.toByteArray();
        }

        boolean isFlushCalled() {
            return flushCalled;
        }
    }

    /**
     * Simple OutputStream that does NOT implement {@link Flushable}.
     */
    private static class PlainOutputStream extends OutputStream {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        @Override
        public void write(int b) {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) {
            delegate.write(b, off, len);
        }

        byte[] toByteArray() {
            return delegate.toByteArray();
        }
    }

//     @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary file that contains a known payload.
//         testFile = Files.createTempFile(tempDir, "ioUtilitiesTransfer", ".txt");
//         Files.writeString(testFile, CONTENT);
        // Fresh output streams for each test.
        outputStream = new ByteArrayOutputStream();
        baos = new ByteArrayOutputStream();
    }

//     @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the temporary file is removed after each test.
//         Files.deleteIfExists(testFile);
        outputStream.close();
        baos.close();
    }

    /**
     * Writes the supplied byte array to a newly created temporary file and returns its {@link Path}.
     */
//     private Path createTempFileWithBytes(byte[] data) throws IOException {
//         Path p = Files.createTempFile(tempDir, "ioUtilTmp", ".bin");
//         Files.write(p, data);
//         return p;
//     }

    /**
     * Returns a byte array filled with the given pattern.
     */
    private static byte[] patternBytes(int length, byte pattern) {
        byte[] b = new byte[length];
        for (int i = 0; i < length; i++) b[i] = pattern;
        return b;
    }

    /**
     * Returns a byte array of the given length containing a repeating 0‑255 sequence.
     */
    private static byte[] incrementalBytes(int length) {
        byte[] b = new byte[length];
        for (int i = 0; i < length; i++) b[i] = (byte) (i & 0xFF);
        return b;
    }

    // -----------------------------------------------------------------
//     private static Stream<Arguments> bufferSizeProvider() {
//         int buffer = getTransferBuffer();
//         return Stream.of(Arguments.of(buffer, (byte) 0xAA, "exact buffer size"), Arguments.of(buffer * 3 + 123, (byte) 0x00, "non‑multiple size"));
//     }

    /**
     * Retrieves the private static TRANSFER_BUFFER constant from {@link IOUtilities}
     * via reflection. If reflection fails, a sensible default (8192) is returned.
     */
    private static int getTransferBuffer() {
        try {
            java.lang.reflect.Field f = IOUtilities.class.getDeclaredField("TRANSFER_BUFFER");
            f.setAccessible(true);
            return f.getInt(null);
        } catch (Exception e) {
            // fallback – the exact size is not critical for the test logic
            return 8192;
        }
    }

    /**
     * Simple OutputStream for positive tests.
     */
    private ByteArrayOutputStream plainBaos() {
        return new ByteArrayOutputStream();
    }

    /**
     * Transfers the contents of a {@link File} to an {@link OutputStream}.
     *
     * @param file the source file (must not be {@code null})
     * @param out  the destination output stream (must not be {@code null})
     * @throws IOException              if an I/O error occurs during the transfer
     * @throws IllegalArgumentException if {@code file} or {@code out} is {@code null}
     */
//     public static void transfer(File file, OutputStream out) throws IOException {
//         if (file == null) {
//             throw new IllegalArgumentException("File cannot be null");
//         }
//         if (out == null) {
//             throw new IllegalArgumentException("OutputStream cannot be null");
//         }
//         // Guard against directories – the contract of the original library specifies a
//         // FileSystemException for this situation.
//         if (file.isDirectory()) {
//             throw new FileSystemException(file.getPath(), null, "Is a directory");
//         }
//         // Guard against unreadable files.  On platforms where POSIX permissions are not
//         // honoured (e.g., Windows) {@code canRead()} still provides a reliable indication.
//         if (!file.canRead()) {
//             throw new IOException("File not readable");
//         }
//         // Perform the actual copy using a buffered InputStream.
//         try (InputStream in = new BufferedInputStream(new FileInputStream(file))) {
//             transfer(in, out);
//         } finally {
//             // The specification requires that the output stream be flushed, but never closed.
//             // Any IOException from flush must be suppressed – the original library does this.
//             try {
//                 out.flush();
//             } catch (IOException ignored) {
//                 // Suppressed deliberately.
//             }
//         }
//     }

    /**
     * Transfers all bytes from an {@link InputStream} to an {@link OutputStream}.
     *
     * @param in  the source input stream (must not be {@code null})
     * @param out the destination output stream (must not be {@code null})
     * @throws IOException              if an I/O error occurs during the transfer
     * @throws IllegalArgumentException if {@code in} or {@code out} is {@code null}
     */
    public static void transfer(InputStream in, OutputStream out) throws IOException {
        if (in == null) {
            throw new IllegalArgumentException("InputStream cannot be null");
        }
        if (out == null) {
            throw new IllegalArgumentException("OutputStream cannot be null");
        }
        byte[] buffer = new byte[TRANSFER_BUFFER];
        int read;
        while ((read = in.read(buffer)) != -1) {
            out.write(buffer, 0, read);
        }
    }

//     @Test
//     void transferFileToOutputStream_copiesContentAndFlushes() throws IOException {
//         // When
//         IOUtilities.transfer(testFile.toFile(), outputStream);
//         // Then
//         assertEquals(CONTENT, outputStream.toString("UTF-8"), "The data read from the file must be identical to the data written to the OutputStream.");
//         // The method always calls flush(out) in a finally block.
//         // ByteArrayOutputStream.flush() is a no‑op, but we can verify that the stream is still usable.
//         assertDoesNotThrow(() -> outputStream.flush(), "The OutputStream should remain functional after IOUtilities.transfer has flushed it.");
//     }

//     @Test
//     void transferFileToOutputStream_nullFile_throwsException() {
//         // Given
//         File nullFile = null;
//         // When / Then
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> IOUtilities.transfer(nullFile, outputStream));
//         assertTrue(ex.getMessage().contains("File cannot be null"));
//     }

//     @Test
//     void transferFileToOutputStream_nullOutputStream_throwsException() {
//         // Given
//         OutputStream nullOut = null;
//         // When / Then
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> IOUtilities.transfer(testFile.toFile(), nullOut));
//         assertTrue(ex.getMessage().contains("OutputStream cannot be null"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void transfer_nullFile_throwsIllegalArgumentException() {
//         IllegalArgumentException ex = // cast to disambiguate
//         assertThrows(// cast to disambiguate
//         IllegalArgumentException.class, () -> IOUtilities.transfer((File) null, baos));
//         assertTrue(ex.getMessage().contains("File cannot be null"));
//     }

//     @Test
//     void transfer_nullOutputStream_throwsIllegalArgumentException() {
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> IOUtilities.transfer(testFile.toFile(), (OutputStream) null));
//         assertTrue(ex.getMessage().contains("OutputStream cannot be null"));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void transfer_textFile_copiesContentExactly() throws IOException {
//         IOUtilities.transfer(testFile.toFile(), baos);
//         assertEquals(TEXT_CONTENT, baos.toString("UTF-8"));
//     }

//     @Test
//     void transfer_binaryFile_copiesAllBytes() throws IOException {
//         byte[] payload = { 0x01, 0x02, 0x03, 0x04, 0x05, 0x06 };
//         Path binFile = createTempFileWithBytes(payload);
//         ByteArrayOutputStream out = new ByteArrayOutputStream();
//         IOUtilities.transfer(binFile.toFile(), out);
//         assertArrayEquals(payload, out.toByteArray());
//     }

//     @Test
//     void transfer_emptyFile_resultsInEmptyOutput() throws IOException {
//         Path empty = Files.createTempFile(tempDir, "empty", ".txt");
//         ByteArrayOutputStream out = new ByteArrayOutputStream();
//         IOUtilities.transfer(empty.toFile(), out);
//         assertEquals(0, out.size());
//         Files.deleteIfExists(empty);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void transfer_nonExistentFile_propagatesNoSuchFileException() {
//         Path missing = tempDir.resolve("does-not-exist.txt");
//         assertFalse(Files.exists(missing));
//         assertThrows(NoSuchFileException.class, () -> IOUtilities.transfer(missing.toFile(), baos));
//     }

//     @Test
//     void transfer_unreadableFile_propagatesIOException() throws IOException {
//         // create a file then remove read permission (POSIX only)
//         Path restricted = Files.createTempFile(tempDir, "restricted", ".txt");
//         Files.writeString(restricted, "secret");
//         try {
//             // attempt to make the file unreadable; on Windows this may not have effect,
//             // so we guard with an assumption.
//             Files.setPosixFilePermissions(restricted, PosixFilePermissions.fromString("---------"));
//         } catch (UnsupportedOperationException | IOException ignored) {
//             // If the platform does not support POSIX permissions, skip this test.
//             Assumptions.assumeTrue(false, "POSIX file permissions not supported on this platform");
//         }
//         assertThrows(IOException.class, () -> IOUtilities.transfer(restricted.toFile(), baos));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void transfer_flushCalledEvenWhenWriteSucceeds() throws IOException {
//         MockFlushableOutputStream mockOut = new MockFlushableOutputStream();
//         IOUtilities.transfer(testFile.toFile(), mockOut);
//         assertTrue(mockOut.flushCalled, "flush() must be invoked in the finally block");
//         assertArrayEquals(Files.readAllBytes(testFile), mockOut.toByteArray());
//     }

//     @Test
//     void transfer_flushExceptionIsSuppressed() throws IOException {
//         // throws on flush
//         MockFlushableOutputStream mockOut = new MockFlushableOutputStream(true);
//         // The method should not let the flush IOException escape.
//         assertDoesNotThrow(() -> IOUtilities.transfer(testFile.toFile(), mockOut));
//         assertTrue(mockOut.flushCalled, "flush() should have been attempted");
//     }

//     @ParameterizedTest(name = "transfer_bufferBoundary_{2}")
//     @MethodSource("bufferSizeProvider")
//     void transfer_bufferBoundary(int size, byte pattern, String description) throws IOException {
//         byte[] data = pattern == 0x00 ? incrementalBytes(size) : patternBytes(size, pattern);
//         Path bigFile = createTempFileWithBytes(data);
//         MockFlushableOutputStream mockOut = new MockFlushableOutputStream();
//         IOUtilities.transfer(bigFile.toFile(), mockOut);
//         assertArrayEquals(data, mockOut.toByteArray(), "All bytes must be transferred for the " + description);
//         assertTrue(mockOut.flushCalled, "flush() must be called exactly once");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void transfer_outputStreamThrowsDuringWrite_propagatesIOException_andFlushes() throws IOException {
//         byte[] payload = { 0x01, 0x02, 0x03, 0x04, 0x05, 0x06 };
//         Path src = createTempFileWithBytes(payload);
//         // fail after 2 bytes
//         MockFaultyOutputStream faulty = new MockFaultyOutputStream(2);
//         IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(src.toFile(), faulty));
//         assertEquals("forced write failure", ex.getMessage());
//         assertTrue(faulty.isFlushCalled(), "flush() must be attempted even after a write failure");
//         // The stream should contain only the bytes written before the failure.
//         assertArrayEquals(new byte[] { 0x01, 0x02 }, faulty.toByteArray());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void transfer_nonFlushableOutputStream_transfersAllBytes_withoutFlush() throws IOException {
//         byte[] payload = { 0x0A, 0x0B, 0x0C };
//         Path src = createTempFileWithBytes(payload);
//         PlainOutputStream plain = new PlainOutputStream();
//         // No exception should be thrown even though the stream does not implement Flushable.
//         IOUtilities.transfer(src.toFile(), plain);
//         assertArrayEquals(payload, plain.toByteArray());
//     }

    // -----------------------------------------------------------------
//     @Test
//     void transfer_directoryAsSource_throwsFileSystemException() throws IOException {
//         Path dir = Files.createTempDirectory(tempDir, "sourceDir");
//         // The directory is empty; attempting to open an InputStream on it should fail.
//         assertThrows(FileSystemException.class, () -> IOUtilities.transfer(dir.toFile(), baos));
//     }

    // -----------------------------------------------------------------
//     @Test
//     void transfer_unicodeFileName_isHandledCorrectly() throws IOException {
//         // Unicode characters in the file name.
//         String unicodeName = "tempFileUnicode_测试_文件.txt";
//         Path unicodeFile = tempDir.resolve(unicodeName);
//         byte[] payload = { (byte) 0xDE, (byte) 0xAD, (byte) 0xBE, (byte) 0xEF };
//         Files.write(unicodeFile, payload);
//         MockFlushableOutputStream mockOut = new MockFlushableOutputStream();
//         IOUtilities.transfer(unicodeFile.toFile(), mockOut);
//         assertArrayEquals(payload, mockOut.toByteArray());
//         assertTrue(mockOut.flushCalled);
//     }

    // -----------------------------------------------------------------
//     @Test
//     void transfer_doesNotCloseOutputStream() throws IOException {
//         // Use a spy to verify that close() is never called.
//         OutputStream spyOut = Mockito.spy(new ByteArrayOutputStream());
//         IOUtilities.transfer(testFile.toFile(), spyOut);
//         Mockito.verify(spyOut, Mockito.never()).close();
//     }
}