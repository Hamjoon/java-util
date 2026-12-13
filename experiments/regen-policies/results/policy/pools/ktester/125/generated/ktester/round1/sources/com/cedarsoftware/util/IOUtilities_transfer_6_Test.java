package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.Permission;
import java.util.Comparator;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.provider.Arguments;
import java.nio.file.attribute.PosixFilePermissions;

@ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_6_Test {

    /**
     * Temporary directory that holds the files created by the tests.
     */
    private static Path tempDir;

    /**
     * File used by each test – created in {@code @BeforeEach} and deleted in {@code @AfterEach}.
     */
    private Path tempFile;

    /**
     * Mocked callback that allows verification of interaction without needing a concrete implementation.
     */
    @Mock
//     private TransferCallback callback;

    /**
     * Original security manager – restored after the security‑exception test.
     */
    private SecurityManager originalSecurityManager;

    /**
     * Simple no‑op implementation of {@link IOUtilities.TransferCallback}.
     */
    private static class NoOpCallback implements IOUtilities.TransferCallback {

        @Override
        public void bytesTransferred(byte[] buffer, int bytesRead) {
            // No‑op – just continue the transfer.
        }

        @Override
        public boolean isCancelled() {
            return false;
        }
    }

    /**
     * InputStream that throws an {@link IOException} on every read.
     */
    private static class FailingInputStream extends InputStream {

        @Override
        public int read() throws IOException {
            throw new IOException("forced read error");
        }
    }

    // -----------------------------------------------------------------
    private static class ExplodingCallback implements IOUtilities.TransferCallback {

        @Override
        public void bytesTransferred(byte[] buffer, int bytesRead) {
            throw new RuntimeException("callback failure");
        }

        @Override
        public boolean isCancelled() {
            return false;
        }
    }

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a dedicated temporary directory for the whole test class.
        tempDir = Files.createTempDirectory("IOUtilities_transfer_6_Test");
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh temporary file for each test method.
        tempFile = Files.createTempFile(tempDir, "transfer-", ".tmp");
        // Reset the mock to a clean state before each test.
        reset(callback);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the temporary file is removed after each test.
        if (tempFile != null && Files.exists(tempFile)) {
            Files.delete(tempFile);
        }
        // Restore any security manager we may have installed.
        if (originalSecurityManager != null) {
            System.setSecurityManager(originalSecurityManager);
            originalSecurityManager = null;
        }
    }

    @AfterAll
    static void teardownAfterAll() throws IOException {
        // Recursively delete the temporary directory created in {@code @BeforeAll}.
        if (tempDir != null && Files.exists(tempDir)) {
            Files.walk(tempDir).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        }
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> successfulTransferProvider() {
        return Stream.of(// non‑empty payload with a real callback
        Arguments.of("Hello World".getBytes(StandardCharsets.UTF_8), new NoOpCallback()), // empty payload with a real callback
        Arguments.of(new byte[0], new NoOpCallback()));
    }

    @Test
    void testTransferInputStreamToFile_WithCallback() throws Exception {
        // GIVEN – an InputStream containing known data and a mocked callback
        byte[] expectedBytes = "This is a test payload for IOUtilities.transfer".getBytes(StandardCharsets.UTF_8);
        InputStream source = new ByteArrayInputStream(expectedBytes);
        // Stub the mock to do nothing (the method returns void)
        doNothing().when(callback).bytesTransferred(any(byte[].class), anyInt());
        // WHEN – the focal method is invoked
        IOUtilities.transfer(source, tempFile.toFile(), callback);
        // THEN – the file must contain exactly the bytes we supplied
        byte[] actualBytes = Files.readAllBytes(tempFile);
        assertArrayEquals(expectedBytes, actualBytes, "File content differs from the source InputStream");
        // AND – the callback should have been called at least once.
        verify(callback, atLeastOnce()).bytesTransferred(any(byte[].class), anyInt());
    }

    @Test
    void testTransferInputStreamToFile_NoCallback() throws Exception {
        // GIVEN – an InputStream and a null callback
        byte[] payload = "Payload without a callback".getBytes(StandardCharsets.UTF_8);
        InputStream source = new ByteArrayInputStream(payload);
        // WHEN – the focal method is called with a null callback
        IOUtilities.transfer(source, tempFile.toFile(), null);
        // THEN – the file must contain the exact payload
        byte[] actual = Files.readAllBytes(tempFile);
        assertArrayEquals(payload, actual);
    }

    @Test
    void testTransferInputStreamToFile_EmptyStream() throws Exception {
        // GIVEN – an empty InputStream
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        // WHEN – transfer is performed
        IOUtilities.transfer(empty, tempFile.toFile(), callback);
        // THEN – the resulting file should be empty (size 0)
        assertEquals(0L, Files.size(tempFile));
        // The callback may or may not be invoked for an empty stream,
        // but the test must not fail regardless of that behaviour.
    }

    @ParameterizedTest(name = "transfer non‑empty/empty stream with real callback")
    @MethodSource("successfulTransferProvider")
    void testTransferSuccessful(byte[] payload, IOUtilities.TransferCallback cb) throws Exception {
        // GIVEN
        InputStream source = new ByteArrayInputStream(payload);
        // WHEN
        IOUtilities.transfer(source, tempFile.toFile(), cb);
        // THEN
        byte[] actual = Files.readAllBytes(tempFile);
        assertArrayEquals(payload, actual, "File content must match the source stream");
    }

    // -----------------------------------------------------------------
    @Test
    void testTransfer_NullInputStream_ShouldThrowNPE() {
        // GIVEN
        InputStream nullStream = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> IOUtilities.transfer(nullStream, tempFile.toFile(), new NoOpCallback()));
    }

    @Test
    void testTransfer_NullFile_ShouldThrowNPE() {
        // GIVEN
        InputStream source = new ByteArrayInputStream("data".getBytes(StandardCharsets.UTF_8));
        File nullFile = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> IOUtilities.transfer(source, nullFile, new NoOpCallback()));
    }

    @Test
    void testTransfer_NullCallback_ShouldThrowNPE() {
        // GIVEN
        InputStream source = new ByteArrayInputStream("data".getBytes(StandardCharsets.UTF_8));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> IOUtilities.transfer(source, tempFile.toFile(), null));
    }

    // -----------------------------------------------------------------
    @Test
    void testTransfer_NonExistentDirectory_ShouldThrowIOException() throws IOException {
        // GIVEN – a directory that does not exist
        Path nonExistentDir = tempDir.resolve("noSuchDir");
        File target = nonExistentDir.resolve("file.txt").toFile();
        InputStream source = new ByteArrayInputStream("data".getBytes(StandardCharsets.UTF_8));
        // WHEN / THEN
        assertThrows(IOException.class, () -> IOUtilities.transfer(source, target, new NoOpCallback()));
    }

    @Test
    void testTransfer_TargetIsDirectory_ShouldThrowIOException() throws IOException {
        // GIVEN – a path that points to an existing directory
        Path dir = Files.createTempDirectory(tempDir, "dirTarget");
        InputStream source = new ByteArrayInputStream("data".getBytes(StandardCharsets.UTF_8));
        // WHEN / THEN
        assertThrows(IOException.class, () -> IOUtilities.transfer(source, dir.toFile(), new NoOpCallback()));
    }

    @Test
    void testTransfer_NoWritePermission_ShouldThrowIOException() throws IOException {
        // This test only runs on POSIX compliant file systems.
        Assumptions.assumeTrue(Files.getFileStore(tempDir).supportsFileAttributeView("posix"), "POSIX file permissions required for this test");
        // GIVEN – a file with no write permission
        Path unwritable = Files.createTempFile(tempDir, "noWrite", ".txt");
        Files.setPosixFilePermissions(unwritable, PosixFilePermissions.fromString("r--r--r--"));
        InputStream source = new ByteArrayInputStream("data".getBytes(StandardCharsets.UTF_8));
        // WHEN / THEN
        assertThrows(IOException.class, () -> IOUtilities.transfer(source, unwritable.toFile(), new NoOpCallback()));
        // Clean up permissions so the file can be deleted in @AfterEach
        Files.setPosixFilePermissions(unwritable, PosixFilePermissions.fromString("rw-rw-rw-"));
    }

    // -----------------------------------------------------------------
    @Test
    void testTransfer_InputStreamThrowsIOException_ShouldPropagate() throws IOException {
        // GIVEN
        InputStream failing = new FailingInputStream();
        // WHEN / THEN
        assertThrows(IOException.class, () -> IOUtilities.transfer(failing, tempFile.toFile(), new NoOpCallback()));
    }

    @Test
    void testTransfer_CallbackThrowsRuntimeException_ShouldPropagate() {
        // GIVEN
        InputStream source = new ByteArrayInputStream("callback".getBytes(StandardCharsets.UTF_8));
        IOUtilities.TransferCallback exploding = new ExplodingCallback();
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.transfer(source, tempFile.toFile(), exploding));
        assertEquals("callback failure", ex.getMessage());
    }

    // -----------------------------------------------------------------
    @Test
    void testTransfer_SecurityManagerDeniesWrite_ShouldThrowSecurityException() throws IOException {
        // GIVEN – a path that would normally be writable
        Path securePath = tempDir.resolve("secure.txt");
        InputStream source = new ByteArrayInputStream("secure".getBytes(StandardCharsets.UTF_8));
        // Install a SecurityManager that denies write access to the target file.
        originalSecurityManager = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkWrite(String file) {
                if (file.equals(securePath.toAbsolutePath().toString())) {
                    throw new SecurityException("write denied by test security manager");
                }
            }

            @Override
            public void checkPermission(Permission perm) {
                // Allow everything else.
            }
        });
        // WHEN / THEN
        SecurityException se = assertThrows(SecurityException.class, () -> IOUtilities.transfer(source, securePath.toFile(), new NoOpCallback()));
        assertTrue(se.getMessage().contains("write denied"));
    }
}