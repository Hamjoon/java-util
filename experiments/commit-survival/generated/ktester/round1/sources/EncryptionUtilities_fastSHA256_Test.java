package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.channels.FileChannel;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_fastSHA256_Test {

    /**
     * Temporary file used by the tests
     */
    private File tempFile;

    /**
     * Holds the static mock for {@link EncryptionUtilities}
     */
    private MockedStatic<EncryptionUtilities> encryptionUtilitiesMock;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary file with deterministic content
        tempFile = File.createTempFile("fastSHA256Test", ".tmp");
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write("Test content for SHA-256".getBytes());
        }
        // Initialise the static mock for the EncryptionUtilities class
        encryptionUtilitiesMock = mockStatic(EncryptionUtilities.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock
        if (encryptionUtilitiesMock != null) {
            encryptionUtilitiesMock.close();
        }
        // Delete the temporary file
        if (tempFile != null && tempFile.exists()) {
            //noinspection ResultOfMethodCallIgnored
            tempFile.delete();
        }
    }

    /**
     * Reads the whole file and returns the SHA‑256 hex string using the real utility method.
     */
    private static String computeExpectedHash(File file) throws IOException, NoSuchAlgorithmException {
        byte[] bytes = Files.readAllBytes(file.toPath());
        return EncryptionUtilities.calculateSHA256Hash(bytes);
    }

    /**
     * Returns a {@link File} object for a resource located under src/test/resources.
     */
    private static File resourceFile(String resourcePath) {
        URL url = EncryptionUtilities_fastSHA256_Test.class.getClassLoader().getResource(resourcePath);
        assertNotNull(url, "Test resource not found: " + resourcePath);
        return new File(url.getFile());
    }

    /**
     * Supplies the test data for {@link #fastSHA256_returnsCorrectHashForRealFiles}.
     */
    private static Stream<Arguments> normalOperationFiles() {
        return Stream.of(Arguments.of("File exists and is empty; should return SHA‑256 of empty byte array.", resourceFile("empty.txt")), Arguments.of("File contains \"hello world\"; should return its SHA‑256 hash.", resourceFile("hello.txt")), Arguments.of("File contains exactly \"abc\"; well‑known SHA‑256 constant.", resourceFile("abc.txt")), Arguments.of("File contains \"xyz\" (3‑byte size, not multiple of buffer).", resourceFile("xyz.txt")), Arguments.of("File name contains Unicode characters; content is \"unicode\".", resourceFile("µñïçødë.txt")));
    }

    /**
     * Verifies that {@code fastSHA256(File)} returns the hash produced by
     * {@code calculateFileHash(...)} when the file can be read successfully.
     */
    @Test
    void fastSHA256_returnsHashWhenFileIsReadable() throws NoSuchAlgorithmException, IOException {
        // ----- GIVEN ---------------------------------------------------------
        // Expected hash – compute it directly so we have a reliable value
        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        byte[] fileBytes = java.nio.file.Files.readAllBytes(tempFile.toPath());
        String expectedHash = EncryptionUtilities.calculateSHA256Hash(fileBytes);
        // Mock static collaborators
        encryptionUtilitiesMock.when(EncryptionUtilities::getSHA256Digest).thenReturn(sha256);
        encryptionUtilitiesMock.when(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class))).thenReturn(expectedHash);
        // ----- WHEN ----------------------------------------------------------
        String actual = EncryptionUtilities.fastSHA256(tempFile);
        // ----- THEN ----------------------------------------------------------
        assertEquals(expectedHash, actual, "fastSHA256 should return the hash supplied by calculateFileHash");
        // Verify that the static helpers were invoked exactly once
        encryptionUtilitiesMock.verify(EncryptionUtilities::getSHA256Digest, times(1));
        encryptionUtilitiesMock.verify(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class)), times(1));
    }

    /**
     * Verifies that {@code fastSHA256(File)} returns {@code null} when an
     * {@link IOException} occurs while opening the file.
     */
    @Test
    void fastSHA256_returnsNullWhenFileCannotBeOpened() {
        // ----- GIVEN ---------------------------------------------------------
        // Use a path that is guaranteed not to exist
        File nonExistent = new File("nonexistent-" + UUID.randomUUID());
        // No need to mock static methods – the method will fail before they are called
        // ----- WHEN ----------------------------------------------------------
        String result = EncryptionUtilities.fastSHA256(nonExistent);
        // ----- THEN ----------------------------------------------------------
        assertNull(result, "fastSHA256 should return null when the file cannot be opened");
    }

    /**
     * Parameterized test that verifies fastSHA256 returns the correct hash for a variety of
     * real files located under src/test/resources.
     *
     * The expected hash is computed on‑the‑fly using the real {@code calculateSHA256Hash}
     * implementation, guaranteeing that the test stays in sync with the algorithm.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalOperationFiles")
    void fastSHA256_returnsCorrectHashForRealFiles(String description, File file) throws Exception {
        // ----- GIVEN ---------------------------------------------------------
        // Ensure the static helpers delegate to the real implementation
        MessageDigest realDigest = MessageDigest.getInstance("SHA-256");
        encryptionUtilitiesMock.when(EncryptionUtilities::getSHA256Digest).thenReturn(realDigest);
        encryptionUtilitiesMock.when(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class))).thenCallRealMethod();
        // Compute expected hash using the real utility (not the method under test)
        String expected = computeExpectedHash(file);
        // ----- WHEN ----------------------------------------------------------
        String actual = EncryptionUtilities.fastSHA256(file);
        // ----- THEN ----------------------------------------------------------
        assertEquals(expected, actual, description);
        // Verify that the collaborators were invoked exactly once
        encryptionUtilitiesMock.verify(EncryptionUtilities::getSHA256Digest, times(1));
        encryptionUtilitiesMock.verify(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class)), times(1));
    }

    /**
     * Tests fastSHA256 with a relatively large binary file (≈1 MiB) that is generated
     * at runtime. The expected hash is calculated before invoking the method under test.
     */
    @Test
    void fastSHA256_largeBinaryFile() throws Exception {
        // ----- GIVEN ---------------------------------------------------------
        // Generate a 1 MiB file with a deterministic pattern
        // 1 MiB
        int size = 1 * 1024 * 1024;
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            for (int i = 0; i < size; i++) {
                out.write(i % 256);
            }
        }
        // Mock static helpers to call the real implementations
        MessageDigest realDigest = MessageDigest.getInstance("SHA-256");
        encryptionUtilitiesMock.when(EncryptionUtilities::getSHA256Digest).thenReturn(realDigest);
        encryptionUtilitiesMock.when(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class))).thenCallRealMethod();
        String expected = computeExpectedHash(tempFile);
        // ----- WHEN ----------------------------------------------------------
        String actual = EncryptionUtilities.fastSHA256(tempFile);
        // ----- THEN ----------------------------------------------------------
        assertEquals(expected, actual, "SHA‑256 of the generated 1 MiB binary file must match");
    }

    /**
     * Tests fastSHA256 with a very large file (~10 MiB). The file is generated on‑the‑fly
     * to avoid storing huge test resources in the repository.
     */
    @Test
    void fastSHA256_veryLargeFile() throws Exception {
        // ----- GIVEN ---------------------------------------------------------
        // 10 MiB
        int size = 10 * 1024 * 1024;
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            // Fill with a repeating 0‑255 pattern
            for (int i = 0; i < size; i++) {
                out.write(i % 256);
            }
        }
        // Use real implementations for the collaborators
        MessageDigest realDigest = MessageDigest.getInstance("SHA-256");
        encryptionUtilitiesMock.when(EncryptionUtilities::getSHA256Digest).thenReturn(realDigest);
        encryptionUtilitiesMock.when(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class))).thenCallRealMethod();
        String expected = computeExpectedHash(tempFile);
        // ----- WHEN ----------------------------------------------------------
        String actual = EncryptionUtilities.fastSHA256(tempFile);
        // ----- THEN ----------------------------------------------------------
        assertEquals(expected, actual, "SHA‑256 of the generated 10 MiB file must match");
    }

    @Test
    void fastSHA256_returnsNullWhenFileDoesNotExist() {
        File missing = new File("src/test/resources/missing.txt");
        assertFalse(missing.exists(), "Test precondition: file must be absent");
        // No mocking needed – the method will fail before calling static helpers
        assertNull(EncryptionUtilities.fastSHA256(missing), "fastSHA256 should return null when the file cannot be opened");
    }

    @Test
    void fastSHA256_returnsNullWhenDirectoryIsPassed() {
        File dir = new File("src/test/resources");
        assertTrue(dir.isDirectory(), "Test precondition: should be a directory");
        assertNull(EncryptionUtilities.fastSHA256(dir), "fastSHA256 should return null when a directory is supplied");
    }

    @Test
    void fastSHA256_returnsNullWhenReadPermissionIsDenied() throws IOException {
        // ----- GIVEN ---------------------------------------------------------
        // Create a readable file then remove read permission
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("no‑read");
        }
        assertTrue(tempFile.setReadable(false, false), "Failed to clear read permission");
        // ----- WHEN ----------------------------------------------------------
        String result = EncryptionUtilities.fastSHA256(tempFile);
        // ----- THEN ----------------------------------------------------------
        assertNull(result, "fastSHA256 should return null when the file cannot be read");
    }

    @Test
    void fastSHA256_propagatesNullPointerExceptionWhenArgumentIsNull() {
        // The constructor of FileInputStream throws NPE for a null argument; the method does not catch it.
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.fastSHA256(null), "fastSHA256 should propagate NullPointerException for a null argument");
    }

    @Test
    void fastSHA256_propagatesSecurityExceptionWhenSecurityManagerDeniesRead() {
        // ----- GIVEN ---------------------------------------------------------
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkRead(String file) {
                throw new SecurityException("read denied by test SecurityManager");
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        });
        try {
            // The method does not catch SecurityException, so it should propagate
            assertThrows(SecurityException.class, () -> EncryptionUtilities.fastSHA256(resourceFile("secure.txt")), "fastSHA256 should propagate SecurityException from SecurityManager");
        } finally {
            System.setSecurityManager(original);
        }
    }

    @Test
    void fastSHA256_returnsNullWhenCalculateFileHashThrowsIOException() throws Exception {
        // ----- GIVEN ---------------------------------------------------------
        // Mock calculateFileHash to throw IOException for the specific file channel
        MessageDigest realDigest = MessageDigest.getInstance("SHA-256");
        encryptionUtilitiesMock.when(EncryptionUtilities::getSHA256Digest).thenReturn(realDigest);
        encryptionUtilitiesMock.when(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class))).thenThrow(new IOException("simulated I/O error"));
        // Use a real existing file – the content does not matter because hashing will fail
        File file = resourceFile("hello.txt");
        // ----- WHEN ----------------------------------------------------------
        String result = EncryptionUtilities.fastSHA256(file);
        // ----- THEN ----------------------------------------------------------
        assertNull(result, "fastSHA256 should return null when calculateFileHash throws IOException");
    }

    /**
     * Ensures that when the static collaborators are not stubbed to call the real
     * implementation, fastSHA256 returns the stubbed value. This mirrors the original
     * example test in the provided framework.
     */
    @Test
    void fastSHA256_returnsStubbedHashWhenStaticMethodsAreMocked() throws Exception {
        // ----- GIVEN ---------------------------------------------------------
        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        byte[] fileBytes = Files.readAllBytes(tempFile.toPath());
        String expectedHash = EncryptionUtilities.calculateSHA256Hash(fileBytes);
        encryptionUtilitiesMock.when(EncryptionUtilities::getSHA256Digest).thenReturn(sha256);
        encryptionUtilitiesMock.when(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class))).thenReturn(expectedHash);
        // ----- WHEN ----------------------------------------------------------
        String actual = EncryptionUtilities.fastSHA256(tempFile);
        // ----- THEN ----------------------------------------------------------
        assertEquals(expectedHash, actual);
        encryptionUtilitiesMock.verify(EncryptionUtilities::getSHA256Digest, times(1));
        encryptionUtilitiesMock.verify(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class)), times(1));
    }
}
