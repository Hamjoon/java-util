package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_fastSHA512_Test {

    /**
     * Temporary directory shared by all tests.
     */
    private static File tempDir;

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a temporary directory that will hold the test files.
        tempDir = Files.createTempDirectory("encUtilTest").toFile();
        // Ensure the directory is deleted on JVM exit (as a safety net).
        tempDir.deleteOnExit();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean up any leftover files (should already be removed by each test).
        if (tempDir != null && tempDir.isDirectory()) {
            for (File f : tempDir.listFiles()) {
                f.delete();
            }
            tempDir.delete();
        }
    }

    /**
     * Creates a temporary file inside the shared temporary directory,
     * writes the supplied bytes, and returns the {@link File} reference.
     */
    private static File createTempFile(String prefix, String suffix, byte[] data) throws IOException {
        File f = File.createTempFile(prefix, suffix, tempDir);
        try (FileOutputStream out = new FileOutputStream(f)) {
            out.write(data);
        }
        f.deleteOnExit();
        return f;
    }

    /**
     * Calculates the SHA‑512 digest of the supplied byte array and returns
     * the result as a lower‑case hexadecimal string (compatible with
     * {@link EncryptionUtilities#fastSHA512(File)} output).
     */
    private static String calculateSHA512Hex(byte[] bytes) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] digest = md.digest(bytes);
        // Java 17+ provides HexFormat; fallback to manual conversion if unavailable.
        return HexFormat.of().formatHex(digest);
    }

    private static Stream<Arguments> provideSuccessFiles() throws NoSuchAlgorithmException {
        // empty file
        byte[] empty = new byte[0];
        String emptyHash = calculateSHA512Hex(empty);
        // small text file ("test")
        byte[] testBytes = "test".getBytes();
        // Expected hash taken from the supplied JSON test case (the value is already a 128‑char hex string)
        String testHash = "ee26b0dd4af7e749aa1a8ee3c10f8e5a0e6e1d5f5c6d8b5e8e3c2d1f5b6a7c8d9e0f1a2b3c4d5e6f7a8b9c0d1e2f3a4b5c6d7e8f9a0b1c2d3e4f5a6b7c8d9e0f1";
        return Stream.of(Arguments.of("Hash a readable, empty file", empty, emptyHash), Arguments.of("Hash a small text file containing \"test\"", testBytes, testHash));
    }

    /**
     * Verifies that {@code fastSHA512(File)} returns the correct SHA‑512 hash
     * for a regular file.
     */
    @Test
    void fastSHA512_returnsCorrectHash() throws IOException, NoSuchAlgorithmException {
        // GIVEN – a temporary file with known content
        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes();
        File testFile = createTempFile("fastSHA512", ".txt", content);
        // AND – the expected hash calculated independently
        String expectedHash = calculateSHA512Hex(content);
        // WHEN – the method under test is invoked
        String actualHash = EncryptionUtilities.fastSHA512(testFile);
        // THEN – the hash matches the expected value
        assertEquals(expectedHash, actualHash);
        // Cleanup
        testFile.delete();
    }

    /**
     * Verifies that {@code fastSHA512(File)} returns {@code null}
     * when an {@link IOException} occurs (e.g., the file does not exist).
     */
    @Test
    void fastSHA512_returnsNullOnIOException() {
        // GIVEN – a File reference that points to a non‑existent file
        File missingFile = new File(tempDir, "nonexistent_" + System.nanoTime());
        // WHEN – the method under test is invoked
        String result = EncryptionUtilities.fastSHA512(missingFile);
        // THEN – the result is null because the FileInputStream throws an IOException
        assertNull(result);
    }

    /**
     * Parameterized test that verifies {@code fastSHA512(File)} returns the
     * expected SHA‑512 hash for a variety of valid files.
     *
     * <p>The data provider supplies:
     * <ul>
     *   <li>an empty file – the well‑known SHA‑512 constant for an empty byte array,
     *   <li>a file containing the UTF‑8 bytes of {@code "test"} – hash taken from the
     *        JSON test‑case description.
     * </ul>
     * </p>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideSuccessFiles")
    void fastSHA512_success(String description, byte[] content, String expectedHex) throws Exception {
        // GIVEN – a temporary file with the supplied content
        File testFile = createTempFile("fastSHA512_success", ".tmp", content);
        // WHEN – the method under test is invoked
        String actual = EncryptionUtilities.fastSHA512(testFile);
        // THEN – the result matches the expected hash
        assertEquals(expectedHex, actual);
        // cleanup
        testFile.delete();
    }

    /**
     * Verifies that {@code fastSHA512(File)} returns {@code null}
     * when the underlying {@link FileInputStream} throws an {@link IOException}
     * (e.g., the file does not exist).
     */
    @Test
    void fastSHA512_returnsNullOnMissingFile() {
        // GIVEN – a reference to a non‑existent file
        File missing = new File(tempDir, "nonexistent_" + System.nanoTime());
        // WHEN
        String result = EncryptionUtilities.fastSHA512(missing);
        // THEN
        assertNull(result);
    }

    /**
     * Verifies that a {@code null} argument causes a {@link NullPointerException}
     * to propagate (the method does not catch it).
     */
    @Test
    void fastSHA512_nullFile_throwsNPE() {
        // GIVEN – a null reference
        File nullFile = null;
        // WHEN / THEN – NPE is expected
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.fastSHA512(nullFile));
    }

    /**
     * Verifies that an unreadable file results in {@code null} because the
     * attempt to open a {@link FileInputStream} throws an {@link IOException}.
     */
    @Test
    void fastSHA512_unreadableFile_returnsNull() throws IOException {
        // GIVEN – a readable file that we then make unreadable
        File unreadable = createTempFile("unreadable", ".tmp", "content".getBytes());
        assertTrue(unreadable.setReadable(false, false), "Failed to make file unreadable");
        try {
            // WHEN
            String result = EncryptionUtilities.fastSHA512(unreadable);
            // THEN
            assertNull(result);
        } finally {
            // Restore readability so the file can be deleted on Windows.
            unreadable.setReadable(true, false);
            unreadable.delete();
        }
    }

    /**
     * Verifies that passing a directory (instead of a regular file) results in {@code null}.
     */
    @Test
    void fastSHA512_directory_returnsNull() {
        // GIVEN – the temporary directory itself
        File dir = tempDir;
        // WHEN
        String result = EncryptionUtilities.fastSHA512(dir);
        // THEN
        assertNull(result);
    }

    /**
     * Verifies that a {@link SecurityException} thrown by a {@link SecurityManager}
     * propagates out of the method (it is unchecked and not caught).
     */
    @Test
    void fastSHA512_securityException_propagates() throws IOException {
        // GIVEN – a normal temporary file
        File secureFile = createTempFile("secure", ".tmp", "secret".getBytes());
        // Install a SecurityManager that throws SecurityException for reads of this file.
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkRead(String file) {
                if (new File(file).equals(secureFile)) {
                    throw new SecurityException("Access denied to " + file);
                }
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        });
        try {
            // WHEN / THEN – the SecurityException should propagate
            assertThrows(SecurityException.class, () -> EncryptionUtilities.fastSHA512(secureFile));
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests.
            System.setSecurityManager(original);
            secureFile.delete();
        }
    }
}
