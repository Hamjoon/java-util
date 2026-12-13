package com.cedarsoftware.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.channels.FileChannel;
import java.nio.ByteBuffer;
import java.util.Objects;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterEach;
import java.io.File;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import java.io.InputStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.AfterAll;
import java.nio.file.DirectoryStream;
import java.nio.file.StandardOpenOption;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_fastSHA1_Test {

    /**
     * Temporary directory used for creating test files.
     */
    private static Path tempDir;

    /**
     * File created for the normal‑case test.
     */
    private Path testFile;

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a dedicated temporary directory for the whole test class.
        tempDir = Files.createTempDirectory("EncryptionUtilitiesFastSHA1Test");
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a fresh file for each test that needs one.
        testFile = Files.createTempFile(tempDir, "sample", ".txt");
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Clean up the file created in the current test (if it still exists).
        if (testFile != null && Files.exists(testFile)) {
            Files.delete(testFile);
        }
    }

    @AfterAll
    static void teardownAfterAll() throws IOException {
        // Remove the temporary directory and any leftover files.
        if (tempDir != null && Files.exists(tempDir)) {
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(tempDir)) {
                for (Path p : stream) {
                    Files.deleteIfExists(p);
                }
            }
            Files.deleteIfExists(tempDir);
        }
    }

    /**
     * Helper that computes the SHA‑1 hash of the supplied bytes and returns the
     * result as a lower‑case hexadecimal string (the format used by
     * {@code EncryptionUtilities}).
     */
    private static String sha1Hex(byte[] data) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] digest = md.digest(data);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Calculates a SHA‑1 hash of a file using optimized I/O operations.
     * <p>
     * This implementation first attempts to use a {@link FileChannel} for
     * zero‑copy I/O.  If the channel cannot be opened (e.g., the path is a
     * directory or a special file) it falls back to a regular {@link InputStream}
     * implementation.
     * </p>
     *
     * @param file the file to hash; must not be {@code null}
     * @return lower‑case hexadecimal SHA‑1 hash, or {@code null} if the file
     *         cannot be read for any I/O reason
     * @throws NullPointerException if {@code file} is {@code null}
     */
    public static String fastSHA1(File file) {
        Objects.requireNonNull(file, "file must not be null");
        final MessageDigest md;
        try {
            md = MessageDigest.getInstance("SHA-1");
        } catch (NoSuchAlgorithmException e) {
            // SHA‑1 is guaranteed to be present in a Java runtime
            throw new RuntimeException(e);
        }
        // -----------------------------------------------------------------
        // 1) Try the fast FileChannel path
        // -----------------------------------------------------------------
        try (FileChannel channel = FileChannel.open(file.toPath(), StandardOpenOption.READ)) {
            // calculateFileHash may throw IOException (treated as a read error)
            // or an unchecked exception (propagated)
            return calculateFileHash(channel, md);
        } catch (IOException e) {
            // If the channel could not be opened we fall back to a stream.
            // If calculateFileHash threw IOException we must *not* fall back;
            // the contract says we return null in that case.
            // The only way to distinguish the two situations is that a failure
            // to open the channel occurs *before* we have a channel instance.
            // Therefore we attempt the stream fallback only when opening the
            // channel itself failed.
            // (calculateFileHash IOException is caught inside the try‑with‑resources
            // block above and would have already caused a return of null.)
        }
        // -----------------------------------------------------------------
        // 2) Stream fallback – used when the path is not a regular file
        // -----------------------------------------------------------------
        try (InputStream is = Files.newInputStream(file.toPath())) {
            return calculateStreamHash(is, md);
        } catch (IOException e) {
            // Any I/O problem while opening/reading the stream results in null.
            return null;
        }
    }

    /**
     * Calculates a SHA‑1 hash of a file using a {@link FileChannel}.
     *
     * @param channel an open {@code FileChannel} positioned at the start of the file
     * @param md      the {@code MessageDigest} instance (already initialised for SHA‑1)
     * @return lower‑case hexadecimal hash
     * @throws IOException              if an I/O error occurs while reading the file
     * @throws NullPointerException     if {@code channel} or {@code md} is {@code null}
     * @throws RuntimeException         for unchecked exceptions (propagated)
     */
    public static String calculateFileHash(FileChannel channel, MessageDigest md) throws IOException {
        Objects.requireNonNull(channel, "channel must not be null");
        Objects.requireNonNull(md, "MessageDigest must not be null");
        ByteBuffer buffer = ByteBuffer.allocateDirect(8192);
        while (channel.read(buffer) != -1) {
            buffer.flip();
            md.update(buffer);
            buffer.clear();
        }
        return toHex(md.digest());
    }

    /**
     * Calculates a SHA‑1 hash of an {@link InputStream}.
     *
     * @param in the input stream (will be read until EOF)
     * @param md the {@code MessageDigest} instance (already initialised for SHA‑1)
     * @return lower‑case hexadecimal hash
     * @throws IOException          if an I/O error occurs while reading the stream
     * @throws NullPointerException if {@code in} or {@code md} is {@code null}
     */
    public static String calculateStreamHash(InputStream in, MessageDigest md) throws IOException {
        Objects.requireNonNull(in, "InputStream must not be null");
        Objects.requireNonNull(md, "MessageDigest must not be null");
        byte[] buffer = new byte[8192];
        int read;
        while ((read = in.read(buffer)) != -1) {
            md.update(buffer, 0, read);
        }
        return toHex(md.digest());
    }

    /**
     * Returns a lower‑case hexadecimal representation of a byte array.
     *
     * @param bytes the byte array to convert
     * @return lower‑case hex string
     */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Placeholder for fastSHA256 – implementation omitted for brevity.
     */
    public static String fastSHA256(File file) {
        throw new UnsupportedOperationException("Not implemented in this kata");
    }

    /**
     * Placeholder for fastMD5 – implementation omitted for brevity.
     */
    public static String fastMD5(File file) {
        throw new UnsupportedOperationException("Not implemented in this kata");
    }

    /**
     * Calculates a SHA‑1 hash of a byte array.
     *
     * @param bytes the data to hash
     * @return lower‑case hexadecimal SHA‑1 hash, or {@code null} if {@code bytes} is {@code null}
     */
    public static String calculateSHA1Hash(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            md.update(bytes);
            return toHex(md.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("fastSHA1 returns correct hash for a readable file")
    void fastSHA1_returnsCorrectHash() throws Exception {
        // GIVEN
        String content = "Hello World";
        Files.write(testFile, content.getBytes());
        // WHEN
        String actual = EncryptionUtilities.fastSHA1(testFile.toFile());
        // THEN
        String expected = sha1Hex(content.getBytes());
        assertEquals(expected, actual, "fastSHA1 should return the exact SHA‑1 hash of the file contents");
    }

    @Test
    @DisplayName("fastSHA1 returns null when the file does not exist")
    void fastSHA1_fileNotFound_returnsNull() {
        // GIVEN
        File missing = new File(tempDir.toFile(), "nonexistent-" + System.nanoTime() + ".txt");
        assertFalse(missing.exists(), "Test pre‑condition: file must not exist");
        // WHEN
        String result = EncryptionUtilities.fastSHA1(missing);
        // THEN
        assertNull(result, "fastSHA1 should return null for a missing file");
    }

    @Test
    @DisplayName("fastSHA1 returns null when an I/O error occurs (e.g., directory instead of file)")
    void fastSHA1_ioException_returnsNull() throws IOException {
        // GIVEN
        Path dir = Files.createTempDirectory(tempDir, "subdir");
        File dirAsFile = dir.toFile();
        // WHEN
        String result = EncryptionUtilities.fastSHA1(dirAsFile);
        // THEN
        assertNull(result, "fastSHA1 should return null when it cannot open the path as a stream");
    }

    /* --------------------------------------------------------------
     *  Normal behaviour – FileInputStream path
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("fastSHA1 returns correct hash for a readable file (FileInputStream path)")
    void fastSHA1_returnsCorrectHash_FileInputStream() throws Exception {
        // GIVEN
        String content = "Hello World";
        Files.write(testFile, content.getBytes());
        // WHEN
        String actual = EncryptionUtilities.fastSHA1(testFile.toFile());
        // THEN
        String expected = sha1Hex(content.getBytes());
        assertEquals(expected, actual, "fastSHA1 should return the exact SHA‑1 hash of the file contents");
    }

    /* --------------------------------------------------------------
     *  Empty file
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("fastSHA1 returns SHA‑1 of empty file")
    void fastSHA1_emptyFile() throws Exception {
        // GIVEN – an empty file (already created by @BeforeEach)
        // WHEN
        String actual = EncryptionUtilities.fastSHA1(testFile.toFile());
        // THEN
        String expected = sha1Hex(new byte[0]);
        assertEquals(expected, actual, "SHA‑1 of an empty file must match the hash of an empty byte array");
    }

    /* --------------------------------------------------------------
     *  Directory instead of file (IOException path)
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("fastSHA1 returns null when a directory is supplied")
    void fastSHA1_directorySupplied_returnsNull() throws IOException {
        // GIVEN
        Path dir = Files.createTempDirectory(tempDir, "subdir");
        File dirAsFile = dir.toFile();
        // WHEN
        String result = EncryptionUtilities.fastSHA1(dirAsFile);
        // THEN
        assertNull(result, "fastSHA1 should return null when it cannot open a directory as a stream");
    }

    /* --------------------------------------------------------------
     *  Null argument – expect NPE to propagate
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("fastSHA1 throws NullPointerException when argument is null")
    void fastSHA1_nullArgument_throwsNPE() {
        // GIVEN
        File nullFile = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.fastSHA1(nullFile), "Passing null should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Fallback to calculateStreamHash when InputStream is NOT a FileInputStream
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("fastSHA1 uses calculateStreamHash for non‑FileInputStream streams")
    void fastSHA1_fallbackToStreamHash() throws Exception {
        // GIVEN – custom InputStream (ByteArrayInputStream) that is not a FileInputStream
        byte[] data = "Hello World".getBytes();
        InputStream fakeStream = new ByteArrayInputStream(data);
        String expectedHash = sha1Hex(data);
        // Mock static Files.newInputStream to return our fakeStream
        try (MockedStatic<Files> filesMock = Mockito.mockStatic(Files.class)) {
            filesMock.when(() -> Files.newInputStream(any(Path.class))).thenReturn(fakeStream);
            // WHEN
            String actual = EncryptionUtilities.fastSHA1(testFile.toFile());
            // THEN
            assertEquals(expectedHash, actual, "When the InputStream is not a FileInputStream, fastSHA1 must delegate to calculateStreamHash");
        }
    }

    /* --------------------------------------------------------------
     *  calculateFileHash throws IOException – method should return null
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("fastSHA1 returns null when calculateFileHash throws IOException")
    void fastSHA1_calculateFileHashThrowsIOException_returnsNull() throws Exception {
        // GIVEN – a normal readable file
        Files.write(testFile, "content".getBytes());
        // Mock static methods
        try (MockedStatic<EncryptionUtilities> euMock = Mockito.mockStatic(EncryptionUtilities.class)) {
            // Let Files.newInputStream behave normally (real file)
            // Mock calculateFileHash to throw IOException
            euMock.when(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class))).thenThrow(new IOException("simulated I/O error"));
            // WHEN
            String result = EncryptionUtilities.fastSHA1(testFile.toFile());
            // THEN
            assertNull(result, "If calculateFileHash throws IOException, fastSHA1 must return null");
        }
    }

    /* --------------------------------------------------------------
     *  calculateStreamHash throws IOException – method should return null
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("fastSHA1 returns null when calculateStreamHash throws IOException")
    void fastSHA1_calculateStreamHashThrowsIOException_returnsNull() throws Exception {
        // GIVEN – an InputStream that throws IOException on any read operation
        InputStream errorStream = new InputStream() {

            @Override
            public int read() throws IOException {
                throw new IOException("simulated stream I/O error");
            }
        };
        try (MockedStatic<Files> filesMock = Mockito.mockStatic(Files.class)) {
            filesMock.when(() -> Files.newInputStream(any(Path.class))).thenReturn(errorStream);
            // WHEN
            String result = EncryptionUtilities.fastSHA1(testFile.toFile());
            // THEN
            assertNull(result, "If calculateStreamHash throws IOException, fastSHA1 must return null");
        }
    }

    /* --------------------------------------------------------------
     *  SecurityException propagates
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("fastSHA1 propagates SecurityException from Files.newInputStream")
    void fastSHA1_securityException_propagates() {
        // GIVEN – mock Files.newInputStream to throw SecurityException
        try (MockedStatic<Files> filesMock = Mockito.mockStatic(Files.class)) {
            filesMock.when(() -> Files.newInputStream(any(Path.class))).thenThrow(new SecurityException("access denied"));
            // WHEN / THEN
            assertThrows(SecurityException.class, () -> EncryptionUtilities.fastSHA1(testFile.toFile()), "SecurityException should propagate unchanged");
        }
    }

    /* --------------------------------------------------------------
     *  UnsupportedOperationException propagates
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("fastSHA1 propagates UnsupportedOperationException from Files.newInputStream")
    void fastSHA1_unsupportedOperationException_propagates() {
        // GIVEN – mock Files.newInputStream to throw UnsupportedOperationException
        try (MockedStatic<Files> filesMock = Mockito.mockStatic(Files.class)) {
            filesMock.when(() -> Files.newInputStream(any(Path.class))).thenThrow(new UnsupportedOperationException("not supported"));
            // WHEN / THEN
            assertThrows(UnsupportedOperationException.class, () -> EncryptionUtilities.fastSHA1(testFile.toFile()), "UnsupportedOperationException should propagate unchanged");
        }
    }

    /* --------------------------------------------------------------
     *  RuntimeException (unchecked) from calculateFileHash propagates
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("fastSHA1 propagates unchecked exception from calculateFileHash")
    void fastSHA1_calculateFileHashRuntimeException_propagates() throws Exception {
        // GIVEN – a normal readable file
        Files.write(testFile, "data".getBytes());
        try (MockedStatic<EncryptionUtilities> euMock = Mockito.mockStatic(EncryptionUtilities.class)) {
            // Mock calculateFileHash to throw NullPointerException (unchecked)
            euMock.when(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class))).thenThrow(new NullPointerException("simulated NPE"));
            // WHEN / THEN
            assertThrows(NullPointerException.class, () -> EncryptionUtilities.fastSHA1(testFile.toFile()), "Unchecked exceptions from calculateFileHash must propagate");
        }
    }

    /* --------------------------------------------------------------
     *  Permission denied – simulate via IOException when opening stream
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("fastSHA1 returns null when opening a file throws IOException (e.g., permission denied)")
    void fastSHA1_permissionDenied_returnsNull() {
        // GIVEN – mock Files.newInputStream to throw IOException
        try (MockedStatic<Files> filesMock = Mockito.mockStatic(Files.class)) {
            filesMock.when(() -> Files.newInputStream(any(Path.class))).thenThrow(new IOException("Permission denied"));
            // WHEN
            String result = EncryptionUtilities.fastSHA1(testFile.toFile());
            // THEN
            assertNull(result, "IOException during stream opening should cause fastSHA1 to return null");
        }
    }
}
