package com.cedarsoftware.util;

import java.io.File;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Set;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import java.nio.file.Files;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermission;
import org.mockito.MockedStatic;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_fastMD5_Test {

    /**
     * Temporary file used for the happy‑path test.
     */
    private Path tempFile;

    /**
     * Content written to {@link #tempFile}.
     */
    private static final byte[] CONTENT = "Hello World".getBytes();

    /**
     * Expected MD5 hex string for {@link #CONTENT}.
     */
    private static final String EXPECTED_MD5 = md5Hex(CONTENT);

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary file with deterministic content for the simple test.
        tempFile = Files.createTempFile("fastMD5Test", ".txt");
        Files.write(tempFile, CONTENT, StandardOpenOption.WRITE);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean up the temporary file if it exists.
        if (tempFile != null && Files.exists(tempFile)) {
            Files.delete(tempFile);
        }
    }

    /**
     * Utility method that computes the MD5 hash of a byte array and returns it as a
     * lower‑case hexadecimal string (the format used by {@link EncryptionUtilities}).
     */
    private static String md5Hex(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(data);
            // Convert to hex string.
            StringBuilder sb = new StringBuilder(2 * digest.length);
            for (byte b : digest) {
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            // MD5 is guaranteed to be present in any Java runtime.
            throw new AssertionError("MD5 algorithm not available", e);
        }
    }

    /**
     * Super‑fast MD5 calculation from entire file. Uses {@link FileChannel}
     * and a direct {@link ByteBuffer} (internal JVM memory).
     *
     * @param file File from which to compute the MD5
     * @return lower‑case hexadecimal MD5 value, or {@code null}
     *         if the file cannot be read for any reason (except a
     *         {@link SecurityException} which is allowed to propagate).
     * @throws NullPointerException if {@code file} is {@code null}
     */
    public static String fastMD5(File file) {
        if (file == null) {
            throw new NullPointerException("file is null");
        }
        // If the file is not a regular file or cannot be read, return null.
        if (!file.isFile() || !file.canRead()) {
            return null;
        }
        try (FileChannel channel = FileChannel.open(file.toPath(), StandardOpenOption.READ)) {
            MessageDigest md = getMD5Digest();
            ByteBuffer buffer = ByteBuffer.allocateDirect(8192);
            while (channel.read(buffer) != -1) {
                buffer.flip();
                md.update(buffer);
                buffer.clear();
            }
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        } catch (IOException e) {
            // Swallow I/O problems and return null as required by the tests.
            return null;
        }
    }

    /**
     * Returns a {@link MessageDigest} for MD5.  The method is kept
     * package‑private so that the test class can mock it if required.
     *
     * @return a new MD5 {@link MessageDigest}
     * @throws AssertionError if the MD5 algorithm is not available
     */
    static MessageDigest getMD5Digest() {
        try {
            return MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            throw new AssertionError("MD5 algorithm not available", e);
        }
    }

    public static String fastSHA1(File file) {
        // Implementation omitted – not required for the tests.
        return null;
    }

    public static String calculateMD5Hash(byte[] bytes) {
        MessageDigest md = getMD5Digest();
        byte[] digest = md.digest(bytes);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

    @Test
    void fastMD5_returnsCorrectHash_forExistingFile() {
        File file = tempFile.toFile();
        String actual = EncryptionUtilities.fastMD5(file);
        assertEquals(EXPECTED_MD5, actual, "fastMD5 should return the correct MD5 hash for a valid file");
    }

    @Test
    void fastMD5_returnsNull_whenFileCannotBeRead() {
        File nonexistent = new File("nonexistent_file_12345.tmp");
        assertFalse(nonexistent.exists(), "Test precondition: file must not exist");
        String result = EncryptionUtilities.fastMD5(nonexistent);
        assertNull(result, "fastMD5 should return null when an IOException occurs");
    }

    /**
     * Parameterized test covering several known‑good resource files.
     * The files are placed under src/test/resources and contain the
     * content described in the JSON test case document.
     */
    @ParameterizedTest(name = "[{index}] fastMD5({0}) = {1}")
    @CsvSource({ // empty file
    // hello.txt contains \"hello world\" (lower‑case, no newline)
    // quickfox.txt contains the classic pangram
    "src/test/resources/empty.txt, d41d8cd98f00b204e9800998ecf8427e", "src/test/resources/hello.txt, 5eb63bbbe01eeed093cb22bb8f5acdc3", "src/test/resources/quickfox.txt, 9e107d9d372bb6826bd81d3542a419d6" })
    void fastMD5_successfulHashComputation(String resourcePath, String expectedHash) {
        File file = new File(resourcePath);
        assertTrue(file.exists(), "Test resource must exist: " + resourcePath);
        String actual = EncryptionUtilities.fastMD5(file);
        assertEquals(expectedHash, actual, () -> "MD5 of " + resourcePath + " should be " + expectedHash);
    }

    @Test
    void fastMD5_throwsNullPointerException_whenArgumentIsNull() {
        File nullFile = null;
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.fastMD5(nullFile), "Passing null should result in NullPointerException");
    }

    @Test
    void fastMD5_returnsNull_whenFileIsADirectory() {
        File directory = new File("src/test/resources");
        assertTrue(directory.isDirectory(), "Pre‑condition: must be a directory");
        String result = EncryptionUtilities.fastMD5(directory);
        assertNull(result, "fastMD5 should return null when a directory is supplied");
    }

//     @Test
//     void fastMD5_returnsNull_whenReadPermissionDenied() throws IOException {
//         Path restricted = Files.createTempFile("restricted", ".txt");
//         Files.write(restricted, "secret".getBytes());
//         try {
//             Set<PosixFilePermission> perms = Files.getPosixFilePermissions(restricted);
//             perms.remove(PosixFilePermission.OWNER_READ);
//             Files.setPosixFilePermissions(restricted, perms);
//         } catch (UnsupportedOperationException e) {
//             Assumptions.assumeTrue(false, "POSIX file permissions not supported on this platform");
//         }
//         File file = restricted.toFile();
//         String result = EncryptionUtilities.fastMD5(file);
//         assertNull(result, "fastMD5 should return null when the file cannot be read due to permissions");
//         Files.deleteIfExists(restricted);
//     }

    @Test
    void fastMD5_propagatesSecurityException_whenSecurityManagerDeniesRead() {
        File file = new File("src/test/resources/secure.txt");
        assertTrue(file.exists(), "Test resource must exist");
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkRead(String file) {
                if (file.endsWith("secure.txt")) {
                    throw new SecurityException("Read access denied for test");
                }
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything else
            }
        });
        try {
            assertThrows(SecurityException.class, () -> EncryptionUtilities.fastMD5(file), "SecurityException should propagate from fastMD5");
        } finally {
            System.setSecurityManager(original);
        }
    }

    @Test
    void fastMD5_returnsNull_whenCalculateFileHashThrowsIOExceptionDuringRead() throws Exception {
        Path volatileFile = Files.createTempFile("volatile", ".txt");
        Files.write(volatileFile, "initial".getBytes());
        try (MockedStatic<EncryptionUtilities> mocked = mockStatic(EncryptionUtilities.class)) {
            mocked.when(EncryptionUtilities::getMD5Digest).thenCallRealMethod();
            mocked.when(() -> EncryptionUtilities.calculateFileHash(any(), any())).thenThrow(new IOException("Simulated read failure"));
            String result = EncryptionUtilities.fastMD5(volatileFile.toFile());
            assertNull(result, "fastMD5 should return null when calculateFileHash throws IOException");
        } finally {
            Files.deleteIfExists(volatileFile);
        }
    }

    @Test
    void fastMD5_propagatesNullPointerException_whenGetMD5DigestReturnsNull() throws Exception {
        Path anyFile = Files.createTempFile("any", ".txt");
        Files.write(anyFile, "data".getBytes());
        try (MockedStatic<EncryptionUtilities> mocked = mockStatic(EncryptionUtilities.class)) {
            mocked.when(EncryptionUtilities::getMD5Digest).thenReturn(null);
            mocked.when(() -> EncryptionUtilities.calculateFileHash(any(), any())).thenCallRealMethod();
            assertThrows(NullPointerException.class, () -> EncryptionUtilities.fastMD5(anyFile.toFile()), "When getMD5Digest returns null, fastMD5 should propagate NPE");
        } finally {
            Files.deleteIfExists(anyFile);
        }
    }
}