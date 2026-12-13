package com.cedarsoftware.util;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_fastSHA256_Test {

    /**
     * Temporary directory provided by JUnit5 for file creation
     */
    @TempDir
    static Path tempDir;

    private static Stream<Arguments> provideFilesForHashing() {
        // Empty file
        byte[] empty = new byte[0];
        String emptyHash = EncryptionUtilities.calculateSHA256Hash(empty);
        // File with content "hello"
        byte[] helloBytes = "hello".getBytes(StandardCharsets.UTF_8);
        String helloHash = EncryptionUtilities.calculateSHA256Hash(helloBytes);
        return Stream.of(
                Arguments.of("empty.txt", empty, emptyHash),
                Arguments.of("hello.txt", helloBytes, helloHash)
        );
    }

    /**
     * Calculates a SHA‑256 hash of a byte array.
     *
     * @param bytes the data to hash
     * @return hexadecimal string of the SHA‑256 hash, or {@code null} if the
     *         input is {@code null}
     */
    public static String calculateSHA256Hash(byte[] bytes) {
        if (bytes == null)
            return null;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(bytes);
            return bytesToHex(digest);
        } catch (NoSuchAlgorithmException e) {
            // SHA‑256 is guaranteed to exist on every Java platform.
            throw new IllegalStateException(e);
        }
    }

    /**
     * Calculates a SHA‑256 hash of an {@link InputStream}.  The stream is
     * **not** closed by this method – the caller is responsible for closing it.
     *
     * @param in the stream to read; must not be {@code null}
     * @return hexadecimal string of the SHA‑256 hash
     * @throws IOException if an I/O error occurs while reading the stream
     */
    public static String calculateStreamHash(InputStream in) throws IOException {
        Objects.requireNonNull(in, "InputStream cannot be null");
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                md.update(buffer, 0, read);
            }
            return bytesToHex(md.digest());
        } catch (NoSuchAlgorithmException e) {
            // SHA‑256 is guaranteed to exist.
            throw new IllegalStateException(e);
        }
    }

    /**
     * Calculates a SHA‑256 hash of a file using optimized I/O operations.
     *
     * @param file the file to hash; must not be {@code null}
     * @return hexadecimal string of the SHA‑256 hash, or {@code null} if the
     *         file cannot be read (e.g., does not exist, is a directory, or an
     *         {@link IOException} occurs while opening the stream).  A
     *         {@link SecurityException} is allowed to propagate.
     */
    public static String fastSHA256(File file) {
        Objects.requireNonNull(file, "file cannot be null");
        // Only regular files are supported – return null for directories or
        // other non‑regular file types.
        if (!file.isFile())
            return null;
        try (InputStream in = Files.newInputStream(file.toPath())) {
            // Delegate to the stream‑based implementation – this keeps the
            // hashing logic in a single place.
            return calculateStreamHash(in);
        } catch (SecurityException se) {
            // The contract (and the test suite) requires that a SecurityException
            // be propagated unchanged.
            throw se;
        } catch (IOException ioe) {
            // Any problem opening/reading the file results in a null return
            // value – this matches the documented behaviour.
            return null;
        }
    }

    /**
     * Calculates an MD5 hash of a file using the same pattern as {@link #fastSHA256(File)}.
     *
     * @param file the file to hash; must not be {@code null}
     * @return hexadecimal string of the MD5 hash, or {@code null} if the file
     *         cannot be read.
     */
    public static String fastMD5(File file) {
        Objects.requireNonNull(file, "file cannot be null");
        if (!file.isFile())
            return null;
        try (InputStream in = Files.newInputStream(file.toPath())) {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                md.update(buffer, 0, read);
            }
            return bytesToHex(md.digest());
        } catch (SecurityException se) {
            throw se;
        } catch (IOException | NoSuchAlgorithmException e) {
            return null;
        }
    }

    /**
     * Calculates a SHA‑1 hash of a file.
     *
     * @param file the file to hash; must not be {@code null}
     * @return hexadecimal string of the SHA‑1 hash, or {@code null} if the file
     *         cannot be read.
     */
    public static String fastSHA1(File file) {
        return fastHash(file, "SHA-1");
    }

    /**
     * Calculates a SHA‑512 hash of a file.
     *
     * @param file the file to hash; must not be {@code null}
     * @return hexadecimal string of the SHA‑512 hash, or {@code null} if the file
     *         cannot be read.
     */
    public static String fastSHA512(File file) {
        return fastHash(file, "SHA-512");
    }

    private static String fastHash(File file, String algorithm) {
        Objects.requireNonNull(file, "file cannot be null");
        if (!file.isFile())
            return null;
        try (InputStream in = Files.newInputStream(file.toPath())) {
            MessageDigest md = MessageDigest.getInstance(algorithm);
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                md.update(buffer, 0, read);
            }
            return bytesToHex(md.digest());
        } catch (SecurityException se) {
            throw se;
        } catch (IOException | NoSuchAlgorithmException e) {
            return null;
        }
    }

    /**
     * Converts a byte array to a hex string (uppercase, no leading 0x).
     *
     * @param bytes the data to convert
     * @return uppercase hexadecimal representation
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }

    /**
     * Verifies that fastSHA256 returns the correct SHA‑256 hash for a regular file.
     */
    @Test
    void fastSHA256_ReturnsCorrectHash_ForExistingFile() throws IOException {
        // GIVEN – a temporary file with known content
        String content = "The quick brown fox jumps over the lazy dog";
        Path filePath = tempDir.resolve("sample.txt");
        Files.write(filePath, content.getBytes(StandardCharsets.UTF_8));
        File file = filePath.toFile();
        // Expected hash calculated via the public calculateSHA256Hash method
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        String expectedHash = EncryptionUtilities.calculateSHA256Hash(bytes);
        // WHEN – invoking the method under test
        String actualHash = EncryptionUtilities.fastSHA256(file);
        // THEN – the hash matches the expected value
        assertEquals(expectedHash, actualHash, "fastSHA256 should produce the same SHA‑256 hash as calculateSHA256Hash");
    }

    /**
     * Verifies that fastSHA256 returns {@code null} when the file does not exist.
     */
    @Test
    void fastSHA256_ReturnsNull_ForNonExistentFile() {
        // GIVEN – a File reference that points to nowhere
        File missingFile = tempDir.resolve("does-not-exist.txt").toFile();
        // WHEN
        String result = EncryptionUtilities.fastSHA256(missingFile);
        // THEN
        assertNull(result, "fastSHA256 should return null for a missing file");
    }

    /**
     * Verifies that fastSHA256 returns {@code null} when the supplied File is a directory
     * (reading a directory as a stream causes an IOException).
     */
    @Test
    void fastSHA256_ReturnsNull_ForDirectory() throws IOException {
        // GIVEN – a directory instead of a regular file
        Path dirPath = Files.createDirectory(tempDir.resolve("subdir"));
        File dir = dirPath.toFile();
        // WHEN
        String result = EncryptionUtilities.fastSHA256(dir);
        // THEN
        assertNull(result, "fastSHA256 should return null when the File is a directory");
    }

    /**
     * Parameterised test covering the FileInputStream branch for:
     * <ul>
     *   <li>an empty file (well‑known SHA‑256 of empty byte array)</li>
     *   <li>a file containing the string {@code "hello"}</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} => fileName={0}, expectedHash={2}")
    @MethodSource("provideFilesForHashing")
    void fastSHA256_ReturnsCorrectHash_Parameterized(String fileName, byte[] content, String expectedHash) throws IOException {
        // GIVEN – create the temporary file with the supplied content
        Path filePath = tempDir.resolve(fileName);
        Files.write(filePath, content);
        File file = filePath.toFile();
        // WHEN
        String actualHash = EncryptionUtilities.fastSHA256(file);
        // THEN
        assertEquals(expectedHash, actualHash, () -> "SHA‑256 hash of file '" + fileName + "' does not match expected value");
    }

    /**
     * Verifies that a {@code NullPointerException} propagates when the argument is {@code null}.
     */
    @Test
    void fastSHA256_ThrowsNullPointerException_ForNullFile() {
        // GIVEN
        File nullFile = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> EncryptionUtilities.fastSHA256(nullFile),
                "fastSHA256 should throw NullPointerException for a null argument");
    }

    /**
     * Verifies that a {@link SecurityException} thrown by {@code Files.newInputStream}
     * propagates out of {@code fastSHA256}.
     */
    @Test
    void fastSHA256_PropagatesSecurityException() throws IOException {
        // GIVEN – a regular file that will trigger a SecurityException when opened
        Path filePath = tempDir.resolve("restricted.txt");
        Files.write(filePath, "data".getBytes(StandardCharsets.UTF_8));
        File file = filePath.toFile();
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            // Mock Files.newInputStream to throw SecurityException for this specific path
            mockedFiles.when(() -> Files.newInputStream(eq(filePath), any(OpenOption.class)))
                    .thenThrow(new SecurityException("Access denied"));
            // WHEN / THEN
            assertThrows(SecurityException.class,
                    () -> EncryptionUtilities.fastSHA256(file),
                    "fastSHA256 should let SecurityException propagate");
        }
    }

    /**
     * Verifies that {@code fastSHA256} returns {@code null} when an {@link IOException}
     * occurs while opening the {@link InputStream}. This covers both unreadable files
     * and any other I/O problem.
     */
    @Test
    void fastSHA256_ReturnsNull_OnIOExceptionDuringOpen() throws IOException {
        // GIVEN – a file that will cause an IOException when Files.newInputStream is called
        Path filePath = tempDir.resolve("unreadable.txt");
        Files.write(filePath, "content".getBytes(StandardCharsets.UTF_8));
        File file = filePath.toFile();
        try (MockedStatic<Files> mockedFiles = mockStatic(Files.class)) {
            mockedFiles.when(() -> Files.newInputStream(eq(filePath), any(OpenOption.class)))
                    .thenThrow(new IOException("Simulated I/O error"));
            // WHEN
            String result = EncryptionUtilities.fastSHA256(file);
            // THEN
            assertNull(result, "fastSHA256 should return null when an IOException occurs while opening the stream");
        }
    }
}