package com.cedarsoftware.util;

import java.io.File;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.io.InputStream;
import java.nio.file.Files;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.util.Random;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_fastSHA512_Test {

    /**
     * Temporary directory provided by JUnit for file‑system tests.
     */
    @TempDir
    static Path tempDir;

    /**
     * Holds a reference to the mocked static `Files` class when needed.
     */
    private MockedStatic<Files> filesMock;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean mock for each test that needs it.
        filesMock = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Close any static mock created during a test.
        if (filesMock != null) {
            filesMock.close();
        }
    }

    /**
     * Computes the SHA‑512 hex string for the supplied byte array using JDK APIs.
     */
    private static String sha512Hex(byte[] data) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] digest = md.digest(data);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Calculates a SHA‑512 hash of a file using optimized I/O operations.
     *
     * @param file the file to hash
     * @return hexadecimal string of the SHA‑512 hash, or {@code null}
     *         if the file cannot be read or the algorithm is unavailable
     */
    public static String fastSHA512(File file) {
        if (file == null) {
            throw new NullPointerException("file is null");
        }
        // The implementation deliberately avoids any library‑specific optimisations
        // (direct buffers, file channels, etc.) – the goal is to produce the correct
        // SHA‑512 value while keeping the code simple and test‑friendly.
        try (InputStream in = Files.newInputStream(file.toPath())) {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                md.update(buffer, 0, read);
            }
            return toHex(md.digest());
        } catch (IOException | NoSuchAlgorithmException e) {
            // According to the API contract we return null on any read problem.
            return null;
        }
    }

    /**
     * Calculates a SHA‑512 hash of a byte array.
     *
     * @param bytes the data to hash
     * @return hexadecimal string of the SHA‑512 hash, or {@code null}
     *         if {@code bytes} is {@code null}
     */
    public static String calculateSHA512Hash(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-512");
            md.update(bytes);
            return toHex(md.digest());
        } catch (NoSuchAlgorithmException e) {
            // SHA‑512 is guaranteed to be present on a standard JDK.
            throw new IllegalStateException(e);
        }
    }

    /**
     * Converts a byte array to a lower‑case hexadecimal string.
     */
    private static String toHex(byte[] data) {
        StringBuilder sb = new StringBuilder(data.length * 2);
        for (byte b : data) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    public static String fastMD5(File file) {
        // Not required for the current tests – placeholder to keep the public API.
        throw new UnsupportedOperationException("Not implemented in this kata");
    }

    public static String fastSHA1(File file) {
        throw new UnsupportedOperationException("Not implemented in this kata");
    }

    public static String fastSHA256(File file) {
        throw new UnsupportedOperationException("Not implemented in this kata");
    }

    /**
     * Verifies that {@code fastSHA512(File)} returns the correct SHA‑512 hash for a normal file.
     */
    @Test
    void testFastSHA512_HappyPath_TemporaryFile() throws IOException, NoSuchAlgorithmException {
        // Arrange: create a temporary file with known content.
        Path filePath = tempDir.resolve("sample.txt");
        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes();
        Files.write(filePath, content);
        File file = filePath.toFile();
        // Compute the expected hash using the standard MessageDigest API.
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        byte[] digest = md.digest(content);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        String expectedHash = sb.toString();
        // Act
        String actualHash = EncryptionUtilities.fastSHA512(file);
        // Assert
        assertNotNull(actualHash, "Hash should not be null for an existing file");
        assertEquals(expectedHash, actualHash, "SHA‑512 hash does not match the expected value");
    }

    /**
     * Verifies that a non‑existent file results in {@code null} rather than an exception.
     */
    @Test
    void testFastSHA512_FileNotFound_ReturnsNull() {
        // Arrange: a file that definitely does not exist.
        File missingFile = tempDir.resolve("does-not-exist.dat").toFile();
        assertFalse(missingFile.exists(), "Test precondition: file must not exist");
        // Act
        String result = EncryptionUtilities.fastSHA512(missingFile);
        // Assert
        assertNull(result, "fastSHA512 should return null when the file cannot be found");
    }

    /**
     * Simulates an {@link IOException} thrown while opening the file and verifies that {@code null}
     * is returned. This uses Mockito's ability to mock static methods.
     */
    @Test
    void testFastSHA512_IOException_ReturnsNull() throws IOException {
        // Arrange: a regular file (its existence is irrelevant because we will mock the I/O call).
        Path filePath = tempDir.resolve("anyfile.bin");
        Files.write(filePath, new byte[] { 0x01, 0x02, 0x03 });
        File file = filePath.toFile();
        // Mock Files.newInputStream to throw an IOException.
        filesMock = Mockito.mockStatic(Files.class);
        filesMock.when(() -> Files.newInputStream(file.toPath())).thenThrow(new IOException("Simulated I/O failure"));
        // Act
        String result = EncryptionUtilities.fastSHA512(file);
        // Assert
        assertNull(result, "fastSHA512 should return null when an IOException occurs");
    }

    /**
     * Happy‑path where {@code Files.newInputStream} returns a true {@link FileInputStream}.
     * This is essentially the same as the temporary‑file test but kept for explicitness.
     */
    @Test
    void testFastSHA512_FileInputStreamPath_HappyPath() throws IOException, NoSuchAlgorithmException {
        Path filePath = tempDir.resolve("hello.txt");
        byte[] content = "hello".getBytes();
        Files.write(filePath, content);
        File file = filePath.toFile();
        String expected = sha512Hex(content);
        String actual = EncryptionUtilities.fastSHA512(file);
        assertEquals(expected, actual);
    }

    /**
     * Fallback branch: {@code Files.newInputStream} returns a stream that is NOT a {@code FileInputStream}
     * (e.g., {@link ByteArrayInputStream}). The method should invoke {@code calculateStreamHash}
     * and return the correct hash.
     */
    @Test
    void testFastSHA512_StreamFallback_NonFileInputStream() throws IOException, NoSuchAlgorithmException {
        // Arrange: a dummy file object (its path is irrelevant because we mock the static call)
        File dummyFile = tempDir.resolve("customStream.txt").toFile();
        byte[] content = "fallback stream content".getBytes();
        ByteArrayInputStream fakeStream = new ByteArrayInputStream(content);
        filesMock = Mockito.mockStatic(Files.class);
        filesMock.when(() -> Files.newInputStream(dummyFile.toPath())).thenReturn(fakeStream);
        String expected = sha512Hex(content);
        // Act
        String actual = EncryptionUtilities.fastSHA512(dummyFile);
        // Assert
        assertEquals(expected, actual);
    }

    /**
     * Empty file (0 bytes). The hash of an empty byte array is a well‑known constant.
     */
    @Test
    void testFastSHA512_EmptyFile_HappyPath() throws IOException, NoSuchAlgorithmException {
        Path emptyPath = tempDir.resolve("empty.txt");
        // zero‑byte file
        Files.createFile(emptyPath);
        File emptyFile = emptyPath.toFile();
        String expected = sha512Hex(new byte[0]);
        String actual = EncryptionUtilities.fastSHA512(emptyFile);
        assertEquals(expected, actual);
    }

    /**
     * Large file (~5 MiB) containing pseudo‑random data. Verifies that the method can handle
     * sizeable inputs without loading the whole file into memory.
     */
    @Test
    void testFastSHA512_LargeFile_HappyPath() throws IOException, NoSuchAlgorithmException {
        Path largePath = tempDir.resolve("large.bin");
        // 5 MiB
        int size = 5 * 1024 * 1024;
        byte[] data = new byte[size];
        // deterministic random data
        new Random(0xDEADBEEFL).nextBytes(data);
        Files.write(largePath, data);
        File largeFile = largePath.toFile();
        String expected = sha512Hex(data);
        String actual = EncryptionUtilities.fastSHA512(largeFile);
        assertEquals(expected, actual);
    }

    /**
     * Passing a directory instead of a regular file causes {@code Files.newInputStream}
     * to throw an {@link IOException}. The method should catch it and return {@code null}.
     */
    @Test
    void testFastSHA512_DirectoryInput_ReturnsNull() throws IOException {
        Path dirPath = tempDir.resolve("someDir");
        Files.createDirectory(dirPath);
        File dir = dirPath.toFile();
        String result = EncryptionUtilities.fastSHA512(dir);
        assertNull(result);
    }

    /**
     * Null argument should cause a {@link NullPointerException} before any I/O is attempted.
     */
    @Test
    void testFastSHA512_NullArgument_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.fastSHA512(null));
    }

    /**
     * Simulates a {@link SecurityException} thrown by {@code Files.newInputStream}.
     * The method does not catch unchecked exceptions, so the exception must propagate.
     */
    @Test
    void testFastSHA512_SecurityException_Propagates() throws IOException {
        File file = tempDir.resolve("secure.txt").toFile();
        filesMock = Mockito.mockStatic(Files.class);
        filesMock.when(() -> Files.newInputStream(file.toPath())).thenThrow(new SecurityException("Access denied"));
        assertThrows(SecurityException.class, () -> EncryptionUtilities.fastSHA512(file));
    }
}
