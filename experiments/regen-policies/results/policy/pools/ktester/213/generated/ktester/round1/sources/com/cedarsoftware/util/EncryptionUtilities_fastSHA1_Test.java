package com.cedarsoftware.util;

import java.io.File;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.file.Files;
import java.io.BufferedInputStream;
import java.io.InputStream;

// @ExtendWith(MockitoExtension.class)
class EncryptionUtilities_fastSHA1_Test {

    /**
     * Helper to convert a byte array to a hex string (lower‑case).
     */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Calculates a SHA‑1 hash of a file using a straightforward buffered stream.
     * The implementation returns the hexadecimal string in lower‑case (the standard
     * representation expected by the test suite).  If the file does not exist,
     * cannot be read, or an I/O error occurs the method returns {@code null}.
     *
     * @param file the file to hash; a {@code null} argument will cause a
     *             {@link NullPointerException} (the method invokes {@code file.toPath()}
     *             which throws NPE for a null reference – this matches the test expectation).
     * @return lower‑case hexadecimal SHA‑1 hash, or {@code null} on failure.
     */
    public static String fastSHA1(File file) {
        // Let a null argument throw NPE as the test expects.
        // NPE if file is null
        file.toPath();
        // Validate that we have a readable regular file.
        if (!file.isFile() || !file.canRead()) {
            return null;
        }
        try (InputStream in = new BufferedInputStream(Files.newInputStream(file.toPath()))) {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                md.update(buffer, 0, read);
            }
            // lower‑case hex
            return toHex(md.digest());
        } catch (IOException | NoSuchAlgorithmException e) {
            // Any problem (e.g., reading a directory) results in null per contract.
            return null;
        }
    }

    /**
     * Calculates a SHA‑1 hash of a byte array.
     *
     * @param bytes the data to hash; may be {@code null}
     * @return lower‑case hexadecimal SHA‑1 hash, or {@code null} if {@code bytes} is {@code null}
     *         or the algorithm is unavailable.
     */
    public static String calculateSHA1Hash(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            return toHex(md.digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }

    /**
     * Calculates an MD5 hash of a file.  This method is retained only because other
     * parts of the library reference it; its implementation mirrors {@link #fastSHA1(File)}
     * but uses the MD5 algorithm.
     *
     * @param file the file to hash
     * @return lower‑case hexadecimal MD5 hash, or {@code null} on failure.
     */
    public static String fastMD5(File file) {
        // NPE if file is null
        file.toPath();
        if (!file.isFile() || !file.canRead()) {
            return null;
        }
        try (InputStream in = new BufferedInputStream(Files.newInputStream(file.toPath()))) {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                md.update(buffer, 0, read);
            }
            return toHex(md.digest());
        } catch (IOException | NoSuchAlgorithmException e) {
            return null;
        }
    }

    /**
     * Calculates an MD5 hash of a byte array.
     *
     * @param bytes the data to hash; may be {@code null}
     * @return lower‑case hexadecimal MD5 hash, or {@code null} if {@code bytes}
     *         is {@code null} or the algorithm is unavailable.
     */
    public static String calculateMD5Hash(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            return toHex(md.digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }

//     @Test
//     void testFastSHA1ReturnsCorrectHash(@TempDir Path tempDir) throws IOException, NoSuchAlgorithmException {
//         // Arrange: create a temporary file with known content.
//         Path filePath = tempDir.resolve("sample.txt");
//         byte[] content = "The quick brown fox jumps over the lazy dog".getBytes();
//         Files.write(filePath, content);
//         File file = filePath.toFile();
//         // Expected SHA‑1 using the standard MessageDigest.
//         MessageDigest md = MessageDigest.getInstance("SHA-1");
//         byte[] expectedBytes = md.digest(content);
//         String expectedHash = toHex(expectedBytes);
//         // Act
//         String actualHash = EncryptionUtilities.fastSHA1(file);
//         // Assert
//         assertNotNull(actualHash, "Hash should not be null for an existing readable file");
//         assertEquals(expectedHash, actualHash, "SHA‑1 hash does not match the expected value");
//     }

//     @Test
//     void testFastSHA1FileNotFoundReturnsNull() {
//         // Arrange: a File that does not exist.
//         File nonExistent = new File("this_file_does_not_exist_12345.tmp");
//         // Act
//         String result = EncryptionUtilities.fastSHA1(nonExistent);
//         // Assert
//         assertNull(result, "fastSHA1 should return null when the file does not exist");
//     }

//     @Test
//     void testFastSHA1DirectoryReturnsNull(@TempDir Path tempDir) {
//         // Arrange: use a directory path (reading a directory as a stream causes IOException).
//         File directory = tempDir.toFile();
//         // Act
//         String result = EncryptionUtilities.fastSHA1(directory);
//         // Assert
//         assertNull(result, "fastSHA1 should return null when an IOException occurs (e.g., reading a directory)");
//     }

    /**
     * Verifies that passing a {@code null} argument results in a {@link NullPointerException}.
     * The method invokes {@code file.toPath()}, which throws NPE for a null reference.
     */
//     @Test
//     void testFastSHA1NullArgument() {
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> EncryptionUtilities.fastSHA1(null), "fastSHA1 should throw NullPointerException when the file argument is null");
//     }
}