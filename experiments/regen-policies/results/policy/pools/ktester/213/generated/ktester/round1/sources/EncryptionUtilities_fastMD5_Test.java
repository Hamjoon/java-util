package com.cedarsoftware.util;

import java.security.MessageDigest;
import java.io.*;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.security.DigestInputStream;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Files;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_fastMD5_Test {

    /**
     * Temporary directory supplied by JUnit 5
     */
    @TempDir
    static Path tempDir;

    /**
     * File that will contain known data for the happy‑path test
     */
    private Path testFile;

    /**
     * Expected MD5 hash of the data written to {@link #testFile}
     */
    private String expectedHash;

    private static final char[] HEX = "0123456789abcdef".toCharArray();

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a file with deterministic content.
        testFile = tempDir.resolve("sample.txt");
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes();
        Files.write(testFile, data);
        // Compute the expected MD5 using the public utility method that works on byte arrays.
        expectedHash = EncryptionUtilities.calculateMD5Hash(data);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean up the file created for the test (if it still exists).
        Files.deleteIfExists(testFile);
    }

    /**
     * Calculates an MD5 hash of a byte array.
     *
     * @param bytes the data to hash
     * @return hexadecimal string of the MD5 hash, or {@code null} if {@code bytes} is {@code null}
     */
    public static String calculateMD5Hash(byte[] bytes) {
        if (bytes == null)
            return null;
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(bytes);
            return toHex(md.digest());
        } catch (NoSuchAlgorithmException e) {
            // MD5 is guaranteed to be present on any Java platform; this should never happen.
            throw new IllegalStateException(e);
        }
    }

    /**
     * Calculates an MD5 hash of a file using optimized I/O operations.
     *
     * @param file the file to hash
     * @return hexadecimal string of the MD5 hash, or {@code null} if the file cannot be read
     */
    public static String fastMD5(File file) {
        // Let the NPE surface if file is null – the test expects that.
        Path path = file.toPath();
        // Fast path: use a FileChannel when we can obtain a FileInputStream.
        try (InputStream in = Files.newInputStream(path)) {
            MessageDigest md = MessageDigest.getInstance("MD5");
            if (in instanceof FileInputStream) {
                // Zero‑copy: map the file via its channel.
                try (FileChannel channel = ((FileInputStream) in).getChannel()) {
                    // Process the file in reasonably sized chunks.
                    ByteBuffer buffer = ByteBuffer.allocateDirect(64 * 1024);
                    int read;
                    while ((read = channel.read(buffer)) != -1) {
                        if (read == 0)
                            continue;
                        buffer.flip();
                        md.update(buffer);
                        buffer.clear();
                    }
                }
            } else {
                // Fallback: read the stream normally.
                try (DigestInputStream dis = new DigestInputStream(in, md)) {
                    byte[] tmp = new byte[8192];
                    //noinspection StatementWithEmptyBody
                    while (dis.read(tmp) != -1) {
                        /* consume */
                    }
                }
            }
            return toHex(md.digest());
        } catch (NoSuchFileException e) {
            // File does not exist – contract says return null.
            return null;
        } catch (IOException | NoSuchAlgorithmException e) {
            // Any other I/O problem (including trying to read a directory) also yields null.
            return null;
        }
    }

    public static Cipher createAesCipher(Key key, int mode) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        // The IV is derived deterministically from the key via MD5 (as described in the Javadoc).
        byte[] iv = calculateMD5Hash(key.getEncoded()).getBytes("UTF-8");
        cipher.init(mode, key, new javax.crypto.spec.IvParameterSpec(iv));
        return cipher;
    }

    /**
     * --------------------------------------------------------------------- *
     *  Helper to convert a byte[] to a lower‑case hex string.
     *  ---------------------------------------------------------------------
     */
    private static String toHex(byte[] bytes) {
        char[] chars = new char[bytes.length * 2];
        int i = 0;
        for (byte b : bytes) {
            chars[i++] = HEX[(b >>> 4) & 0xF];
            chars[i++] = HEX[b & 0xF];
        }
        return new String(chars);
    }

    @Test
    void fastMD5_returnsCorrectHash_forExistingFile() {
        // GIVEN – a real file on disk (created in @BeforeEach)
        // WHEN
        String actualHash = EncryptionUtilities.fastMD5(testFile.toFile());
        // THEN
        assertNotNull(actualHash, "Hash should not be null for an existing file");
        assertEquals(expectedHash, actualHash, "MD5 hash of the file does not match the expected value");
    }

    @Test
    void fastMD5_returnsNull_forMissingFile() {
        // GIVEN – a path that does not exist
        Path missing = tempDir.resolve("does-not-exist.txt");
        // WHEN
        String result = EncryptionUtilities.fastMD5(missing.toFile());
        // THEN
        assertNull(result, "fastMD5 should return null when the file cannot be found");
    }

    /**
     * fastMD5_success_fileInputStream
     * Verify that when Files.newInputStream returns a real {@code FileInputStream},
     * the method uses the optimized FileChannel path.
     */
    @Test
    void fastMD5_success_fileInputStream() throws Exception {
        // Arrange – create a file containing the string "hello"
        Path helloPath = tempDir.resolve("hello.txt");
        Files.write(helloPath, "hello".getBytes());
        // Expected MD5 for "hello"
        String expected = "5d41402abc4b2a76b9719d911017c592";
        // Act
        String actual = EncryptionUtilities.fastMD5(helloPath.toFile());
        // Assert
        assertEquals(expected, actual, "MD5 hash for file containing \"hello\" is incorrect");
    }

    /**
     * fastMD5_success_streamFallback
     * Simulate a custom filesystem where Files.newInputStream returns a
     * non‑FileInputStream (e.g., ByteArrayInputStream). The fallback
     * branch should be taken and the hash computed correctly.
     */
    @Test
    void fastMD5_success_streamFallback() throws Exception {
        // Arrange – a temporary file path (content will be supplied by the mocked stream)
        Path customPath = tempDir.resolve("customStreamFile.txt");
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes();
        // Expected MD5 for the above data
        String expected = "9e107d9d372bb6826bd81d3542a419d6";
        // Mock static Files.newInputStream to return a ByteArrayInputStream
        try (MockedStatic<Files> mocked = Mockito.mockStatic(Files.class)) {
            mocked.when(() -> Files.newInputStream(any(Path.class))).thenAnswer(invocation -> new ByteArrayInputStream(data));
            // Act
            String actual = EncryptionUtilities.fastMD5(customPath.toFile());
            // Assert
            assertEquals(expected, actual, "Fallback stream hashing produced an unexpected MD5");
        }
    }

    /**
     * fastMD5_noSuchFileException
     * When Files.newInputStream throws {@code NoSuchFileException},
     * fastMD5 should catch it and return {@code null}.
     */
    @Test
    void fastMD5_noSuchFileException() throws Exception {
        Path missing = tempDir.resolve("nonexistent/file.txt");
        try (MockedStatic<Files> mocked = Mockito.mockStatic(Files.class)) {
            mocked.when(() -> Files.newInputStream(any(Path.class))).thenThrow(new NoSuchFileException("does not exist"));
            String result = EncryptionUtilities.fastMD5(missing.toFile());
            assertNull(result, "fastMD5 should return null when NoSuchFileException is thrown");
        }
    }

    /**
     * fastMD5_ioException
     * Simulate a generic {@code IOException} (e.g., permission problem).
     * The method should return {@code null}.
     */
    @Test
    void fastMD5_ioException() throws Exception {
        Path problematic = tempDir.resolve("ioErrorFile.txt");
        try (MockedStatic<Files> mocked = Mockito.mockStatic(Files.class)) {
            mocked.when(() -> Files.newInputStream(any(Path.class))).thenThrow(new IOException("simulated I/O error"));
            String result = EncryptionUtilities.fastMD5(problematic.toFile());
            assertNull(result, "fastMD5 should return null when a generic IOException occurs");
        }
    }

    /**
     * fastMD5_emptyFile
     * An empty file should produce the well‑known MD5 hash of zero bytes.
     */
    @Test
    void fastMD5_emptyFile() throws Exception {
        Path emptyPath = tempDir.resolve("empty.txt");
        // zero‑length file
        Files.createFile(emptyPath);
        String expected = "d41d8cd98f00b204e9800998ecf8427e";
        String actual = EncryptionUtilities.fastMD5(emptyPath.toFile());
        assertEquals(expected, actual, "MD5 hash of an empty file is incorrect");
    }

    /**
     * fastMD5_binaryFile
     * Verify that binary data (0x00 … 0xFF) is hashed correctly.
     */
    @Test
    void fastMD5_binaryFile() throws Exception {
        Path binPath = tempDir.resolve("binary0to255.bin");
        byte[] binary = new byte[256];
        for (int i = 0; i < 256; i++) {
            binary[i] = (byte) i;
        }
        Files.write(binPath, binary);
        String expected = "e2c865db4162bed963bfaa9ef6ac18f0";
        String actual = EncryptionUtilities.fastMD5(binPath.toFile());
        assertEquals(expected, actual, "MD5 hash of binary 0..255 file is incorrect");
    }

    /**
     * fastMD5_directoryInput
     * Supplying a directory should cause Files.newInputStream to throw an IOException,
     * which fastMD5 must handle by returning {@code null}.
     */
    @Test
    void fastMD5_directoryInput() throws Exception {
        Path dir = tempDir.resolve("someDirectory");
        Files.createDirectory(dir);
        // No mocking required – Files.newInputStream on a directory throws IOException.
        String result = EncryptionUtilities.fastMD5(dir.toFile());
        assertNull(result, "fastMD5 should return null when the supplied File is a directory");
    }

    /**
     * fastMD5_nullFileArgument
     * Passing {@code null} should trigger a NullPointerException from file.toPath().
     */
    @Test
    void fastMD5_nullFileArgument() {
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.fastMD5(null), "Calling fastMD5 with null should throw NullPointerException");
    }

    /**
     * fastMD5_pathWithSpaces
     * Ensure that file paths containing spaces are handled correctly.
     */
    @Test
    void fastMD5_pathWithSpaces() throws Exception {
        Path spacedPath = tempDir.resolve("file with spaces.txt");
        Files.write(spacedPath, "hello".getBytes());
        String expected = "5d41402abc4b2a76b9719d911017c592";
        String actual = EncryptionUtilities.fastMD5(spacedPath.toFile());
        assertEquals(expected, actual, "MD5 hash for file with spaces in its name is incorrect");
    }
}
