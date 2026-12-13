package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_fastSHA256_Test {

    /**
     * Temporary directory used for the test files
     */
    private static Path tempDir;

    /**
     * The file that will be created for each test
     */
    private Path testFile;

    /**
     * Sample content written to {@link #testFile}
     */
    private static final byte[] SAMPLE_CONTENT = "The quick brown fox jumps over the lazy dog".getBytes();

    /**
     * Holds the original SecurityManager so we can restore it after a security‑exception test
     */
    private static SecurityManager originalSecurityManager;

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a temporary directory that lives for the whole test‑class execution.
        tempDir = Files.createTempDirectory("EncryptionUtilitiesFastSHA256Test");
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh temporary file for each test (used by the original test only)
        testFile = Files.createTempFile(tempDir, "test", ".txt");
        Files.write(testFile, SAMPLE_CONTENT, StandardOpenOption.WRITE);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Delete the file created for the test (if it still exists)
        if (Files.exists(testFile)) {
            Files.delete(testFile);
        }
        // Ensure any custom SecurityManager is removed after each test
        System.setSecurityManager(originalSecurityManager);
    }

    @AfterAll
    static void teardownAfterAll() throws IOException {
        // Recursively delete the temporary directory and any leftover files.
        if (tempDir != null && Files.exists(tempDir)) {
            Files.walk(tempDir).sorted(// delete children before parents
            (a, b) -> b.compareTo(a)).forEach(p -> {
                try {
                    Files.delete(p);
                } catch (IOException ignored) {
                }
            });
        }
    }

    /**
     * Helper that computes the SHA‑256 digest of a byte array and returns it as a lower‑case
     * hexadecimal string – the format used by {@code EncryptionUtilities}.
     */
    private static String calculateSHA256Hex(byte[] data) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(data);
        StringBuilder sb = new StringBuilder(hash.length * 2);
        for (byte b : hash) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Provides file‑content pairs for the parameterized test.
     */
    private static Stream<Arguments> fileContentProvider() {
        return Stream.of(// hello world – matches the JSON “normal file” case
        Arguments.of("tmpFile_helloWorld.txt", "hello world".getBytes(), "b94d27b9934d3e08a52e52d7da7dabfac484efe37a5380ee9088f7ace2efcde9"), // empty file
        Arguments.of("tmpFile_empty.txt", new byte[0], "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"), // small text “abc”
        Arguments.of("tmpFile_abc.txt", "abc".getBytes(), "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"));
    }

    /**
     * Verifies that {@code EncryptionUtilities.fastSHA256(File)} returns the correct SHA‑256
     * hash for a normal, readable file.
     */
    @Test
    void testFastSHA256ReturnsCorrectHash() throws NoSuchAlgorithmException {
        // GIVEN – a file with known content (created in @BeforeEach)
        // WHEN – the method under test is invoked
        String actualHash = EncryptionUtilities.fastSHA256(testFile.toFile());
        // THEN – the hash must match the value produced by a direct MessageDigest calculation
        String expectedHash = calculateSHA256Hex(SAMPLE_CONTENT);
        assertNotNull(actualHash, "Hash should not be null for an existing file");
        assertEquals(expectedHash, actualHash, "SHA‑256 hash does not match the expected value");
    }

    /**
     * Verifies that {@code fastSHA256} returns {@code null} when the supplied file does not exist.
     */
    @Test
    void testFastSHA256FileNotFoundReturnsNull() {
        // GIVEN – a path that does not point to any file
        File nonExistent = tempDir.resolve("does-not-exist.txt").toFile();
        // WHEN – the method is called
        String result = EncryptionUtilities.fastSHA256(nonExistent);
        // THEN – the result must be null (the implementation catches NoSuchFileException)
        assertNull(result, "fastSHA256 should return null when the file cannot be found");
    }

    /**
     * Covers three JSON groups:
     * <ul>
     *   <li>normal file containing “hello world”</li>
     *   <li>empty file</li>
     *   <li>file containing “abc”</li>
     * </ul>
     * The test creates a temporary file with the supplied content, invokes
     * {@code fastSHA256} and checks the returned hash against the expected
     * value from the JSON specification.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("fileContentProvider")
    void testFastSHA256VariousFiles(String fileName, byte[] content, String expectedHash) throws Exception {
        // GIVEN – a temporary file with the required content
        Path path = Files.createTempFile(tempDir, fileName, ".txt");
        Files.write(path, content, StandardOpenOption.WRITE);
        try {
            // WHEN
            String actual = EncryptionUtilities.fastSHA256(path.toFile());
            // THEN
            assertNotNull(actual, "Hash should not be null for an existing readable file");
            assertEquals(expectedHash, actual, "SHA‑256 hash mismatch for file: " + fileName);
        } finally {
            // Clean up the file created for this iteration
            Files.deleteIfExists(path);
        }
    }

    /**
     * JSON group: “fastSHA256 - unreadable file (IOException)”.
     * A directory is passed as a {@code File}.  {@code Files.newInputStream}
     * throws an {@link IOException} for directories, which the method catches
     * and translates to a {@code null} result.
     */
    @Test
    void testFastSHA256UnreadableFileReturnsNull() throws IOException {
        // GIVEN – a directory (cannot be opened as a regular file)
        Path dir = Files.createTempDirectory(tempDir, "unreadableDir");
        File dirFile = dir.toFile();
        // WHEN
        String result = EncryptionUtilities.fastSHA256(dirFile);
        // THEN
        assertNull(result, "fastSHA256 should return null when an IOException occurs while opening the file");
    }

    /**
     * JSON group: “fastSHA256 - null argument”.
     * The method does not guard against a {@code null} argument, so a
     * {@link NullPointerException} is expected to propagate.
     */
    @Test
    void testFastSHA256NullArgumentThrowsNPE() {
        // GIVEN – a null File reference
        File nullFile = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.fastSHA256(nullFile), "Calling fastSHA256 with null should throw NullPointerException");
    }

    /**
     * JSON group: “fastSHA256 - security exception”.
     * A custom {@link SecurityManager} denies read access to the test file,
     * causing {@code Files.newInputStream} to throw a {@link SecurityException},
     * which is *not* caught by the implementation and therefore propagates.
     */
    @Test
    void testFastSHA256SecurityExceptionPropagates() throws IOException {
        // GIVEN – a file that exists
        Path secureFile = Files.createTempFile(tempDir, "secure", ".txt");
        Files.write(secureFile, "content".getBytes());
        // Install a SecurityManager that denies read access to the created file
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkRead(String file) {
                if (file != null && file.equals(secureFile.toAbsolutePath().toString())) {
                    throw new SecurityException("Read access denied by test SecurityManager");
                }
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        });
        // WHEN / THEN
        assertThrows(SecurityException.class, () -> EncryptionUtilities.fastSHA256(secureFile.toFile()), "SecurityException should propagate when read access is denied");
    }
}
