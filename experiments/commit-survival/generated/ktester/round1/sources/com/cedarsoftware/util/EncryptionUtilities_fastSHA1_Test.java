package com.cedarsoftware.util;

import java.io.File;
import java.io.IOException;
import java.security.MessageDigest;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.security.NoSuchAlgorithmException;
import java.nio.file.Path;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.Comparator;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

import org.mockito.MockedStatic;

/**
 * Test suite for {@link EncryptionUtilities#fastSHA1(File)} and related helpers.
 */
class EncryptionUtilities_fastSHA1_Test {

    /**
     * Temporary directory used for creating test files.
     */
    private static Path tempDir;

    /**
     * File created for the successful hash test.
     */
    private Path testFile;

    /**
     * Sample content written to {@link #testFile}.
     */
    private static final byte[] SAMPLE_CONTENT = "The quick brown fox jumps over the lazy dog".getBytes();

    /**
     * File that will contain the string "hello".
     */
    private Path helloFile;

    /**
     * Empty file.
     */
    private Path emptyFile;

    /**
     * File used to simulate a read‑permission problem.
     */
    private Path noReadPermissionFile;

    /**
     * File used to simulate an I/O error during the hash calculation.
     */
    private Path ioErrorFile;

    /**
     * Directory (not a regular file) used for the “directory” error case.
     */
    private Path directoryPath;

    /**
     * Sample content for the “hello” file.
     */
    private static final byte[] HELLO_BYTES = "hello".getBytes();

    /**
     * Expected SHA‑1 hash of the string "hello".
     */
    private static final String HELLO_SHA1 = "aaf4c61ddcc5e8a2dabede0f3b482cd9aea9434d";

    /**
     * Expected SHA‑1 hash of an empty byte array.
     */
    private static final String EMPTY_SHA1 = "da39a3ee5e6b4b0d3255bfef95601890afd80709";

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a temporary directory that will hold all test files.
        tempDir = Files.createTempDirectory("EncryptionUtilitiesTest");
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // ------------------- success files -------------------
        helloFile = Files.createTempFile(tempDir, "fastSHA1_hello", ".txt");
        Files.write(helloFile, HELLO_BYTES, StandardOpenOption.WRITE);
        emptyFile = Files.createTempFile(tempDir, "fastSHA1_empty", ".txt");
        Files.write(emptyFile, new byte[0], StandardOpenOption.WRITE);
        // File used for the generic successful hash test.
        testFile = Files.createTempFile(tempDir, "fastSHA1_test", ".txt");
        Files.write(testFile, SAMPLE_CONTENT, StandardOpenOption.WRITE);
        // ------------------- error files -------------------
        // Directory (not a regular file)
        directoryPath = Files.createTempDirectory(tempDir, "fastSHA1_dir");
        // File that will be unreadable – we simply create it; the test will mock the
        // static method to throw an IOException, because changing file permissions is
        // platform‑dependent.
        noReadPermissionFile = Files.createTempFile(tempDir, "fastSHA1_noRead", ".txt");
        Files.write(noReadPermissionFile, HELLO_BYTES, StandardOpenOption.WRITE);
        // File that will cause an I/O error inside calculateFileHash – also mocked.
        ioErrorFile = Files.createTempFile(tempDir, "fastSHA1_ioError", ".txt");
        Files.write(ioErrorFile, HELLO_BYTES, StandardOpenOption.WRITE);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Delete the files created in @BeforeEach (directories are removed in @AfterAll).
        Files.deleteIfExists(helloFile);
        Files.deleteIfExists(emptyFile);
        Files.deleteIfExists(testFile);
        Files.deleteIfExists(noReadPermissionFile);
        Files.deleteIfExists(ioErrorFile);
    }

    @AfterAll
    static void teardownAfterAll() throws IOException {
        // Recursively delete the temporary directory and its contents.
        if (tempDir != null && Files.exists(tempDir)) {
            Files.walk(tempDir)
                 .sorted(Comparator.reverseOrder())
                 .forEach(p -> {
                     try {
                         Files.deleteIfExists(p);
                     } catch (IOException ignored) {
                     }
                 });
        }
    }

    /**
     * Helper to convert a byte array to a lower‑case hexadecimal string.
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16))
              .append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }

    /* -------------------------------------------------------------
     *  SUCCESS CASES – parameterised test
     * ------------------------------------------------------------- */
    private static Stream<Arguments> successCasesProvider() {
        return Stream.of(
                Arguments.of("hello file", "fastSHA1_hello", HELLO_SHA1),
                Arguments.of("empty file", "fastSHA1_empty", EMPTY_SHA1)
        );
    }

    /**
     * Verify that {@code fastSHA1(File)} returns the correct SHA‑1 hash
     * for a readable file.
     */
    @Test
    void testFastSHA1ValidFile() throws Exception {
        // Expected hash using the standard MessageDigest implementation.
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] digest = md.digest(SAMPLE_CONTENT);
        String expectedHash = bytesToHex(digest);
        // Call the method under test.
        String actualHash = EncryptionUtilities.fastSHA1(testFile.toFile());
        assertNotNull(actualHash, "Hash should not be null for a valid file");
        assertEquals(expectedHash, actualHash, "SHA‑1 hash does not match expected value");
    }

    /**
     * Verify that {@code fastSHA1(File)} returns {@code null}
     * when an {@link IOException} occurs (e.g., file does not exist).
     */
    @Test
    void testFastSHA1FileNotFoundReturnsNull() {
        // Create a File reference that does not exist.
        File missing = new File(tempDir.toFile(), "nonexistent_12345.tmp");
        assertFalse(missing.exists(), "Test pre‑condition: file must not exist");
        String result = EncryptionUtilities.fastSHA1(missing);
        assertNull(result, "Method should return null when an IOException is thrown");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successCasesProvider")
    void testFastSHA1Success(String description, String filePrefix, String expectedHash) throws Exception {
        // Resolve the file created in @BeforeEach based on the prefix.
        Path filePath = Files.list(tempDir)
                .filter(p -> p.getFileName().toString().startsWith(filePrefix))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Test file not found: " + filePrefix));
        // Compute the expected hash using the JDK directly (sanity check).
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] expected = md.digest(Files.readAllBytes(filePath));
        assertEquals(expectedHash, bytesToHex(expected), "Pre‑condition check failed");
        // Call the method under test.
        String actual = EncryptionUtilities.fastSHA1(filePath.toFile());
        assertNotNull(actual, "Hash should not be null for a valid file");
        assertEquals(expectedHash, actual, "SHA‑1 hash does not match expected value");
    }

    @Test
    void testFastSHA1DirectoryReturnsNull() {
        File dir = directoryPath.toFile();
        assertTrue(dir.isDirectory(), "Pre‑condition: should be a directory");
        assertNull(EncryptionUtilities.fastSHA1(dir),
                "Method should return null when opening a FileChannel on a directory throws IOException");
    }

    /* -------------------------------------------------------------
     *  EXCEPTION CASE – null argument
     * ------------------------------------------------------------- */
    @Test
    void testFastSHA1NullArgumentThrowsNPE() {
        assertThrows(NullPointerException.class,
                () -> EncryptionUtilities.fastSHA1(null),
                "Method should propagate NullPointerException when the argument is null");
    }

    /* -------------------------------------------------------------
     *  MOCKED ERROR CASES – unreadable file & I/O error during read
     * ------------------------------------------------------------- */
    @Test
    void testFastSHA1UnreadableFileReturnsNull() {
        // Mock calculateFileHash to throw IOException for the specific file.
        try (MockedStatic<EncryptionUtilities> mocked = mockStatic(EncryptionUtilities.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> EncryptionUtilities.calculateFileHash(any(), any()))
                  .thenAnswer(invocation -> {
                      FileChannel ch = invocation.getArgument(0);
                      // The channel's toString() contains the path; use it to detect the file.
                      if (ch != null && ch.isOpen()
                              && ch.toString().contains(noReadPermissionFile.getFileName().toString())) {
                          throw new IOException("Simulated read‑permission failure");
                      }
                      // Delegate to the real method for all other cases.
                      return invocation.callRealMethod();
                  });
            String result = EncryptionUtilities.fastSHA1(noReadPermissionFile.toFile());
            assertNull(result, "Method should return null when an IOException occurs while reading");
        }
    }

    @Test
    void testFastSHA1IoErrorDuringReadReturnsNull() {
        // Mock calculateFileHash to throw IOException for the ioErrorFile.
        try (MockedStatic<EncryptionUtilities> mocked = mockStatic(EncryptionUtilities.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> EncryptionUtilities.calculateFileHash(any(), any()))
                  .thenAnswer(invocation -> {
                      FileChannel ch = invocation.getArgument(0);
                      if (ch != null && ch.isOpen()
                              && ch.toString().contains(ioErrorFile.getFileName().toString())) {
                          throw new IOException("Simulated I/O error during hash calculation");
                      }
                      return invocation.callRealMethod();
                  });
            String result = EncryptionUtilities.fastSHA1(ioErrorFile.toFile());
            assertNull(result, "Method should return null when calculateFileHash throws IOException");
        }
    }
}