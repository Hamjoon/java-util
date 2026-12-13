package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.io.*;
import java.nio.channels.FileChannel;
import java.security.NoSuchAlgorithmException;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_fastSHA512_Test {

    /**
     * Temporary file used for the “happy‑path” test.
     */
    private Path tempFilePath;

    /**
     * Content written to the temporary file.
     */
    private byte[] fileContent;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a temporary file with deterministic content.
        fileContent = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        tempFilePath = Files.createTempFile("EncryptionUtilities_fastSHA512_Test", ".txt");
        Files.write(tempFilePath, fileContent, StandardOpenOption.TRUNCATE_EXISTING);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Delete the temporary file if it exists.
        if (tempFilePath != null && Files.exists(tempFilePath)) {
            Files.deleteIfExists(tempFilePath);
        }
    }

    /**
     * Verify that {@code fastSHA512(File)} returns the correct SHA‑512 hash
     * when the file exists and can be read as a {@code FileInputStream}.
     */
    @Test
    void fastSHA512_returnsCorrectHashForExistingFile() throws Exception {
        // Expected hash calculated via the public helper that we know uses SHA‑512.
        String expected = EncryptionUtilities.calculateSHA512Hash(fileContent);
        // Call the method under test.
        String actual = EncryptionUtilities.fastSHA512(tempFilePath.toFile());
        assertEquals(expected, actual, "fastSHA512 should return the exact SHA‑512 hex string of the file content");
    }

    /**
     * Verify that {@code fastSHA512(File)} returns {@code null} when the supplied
     * file does not exist (the method catches {@code NoSuchFileException}).
     */
    @Test
    void fastSHA512_returnsNullWhenFileNotFound() {
        File nonExistent = new File("nonexistent_" + System.nanoTime() + ".tmp");
        assertFalse(nonExistent.exists(), "Test pre‑condition: file must not exist");
        String result = EncryptionUtilities.fastSHA512(nonExistent);
        assertNull(result, "fastSHA512 should return null for a missing file");
    }

    /**
     * Verify the fallback path: when {@code Files.newInputStream} returns an
     * {@code InputStream} that is **not** a {@code FileInputStream}, the method
     * should delegate to {@code calculateStreamHash} using a SHA‑1 digest.
     *
     * This test uses Mockito to mock the static methods {@code Files.newInputStream},
     * {@code EncryptionUtilities.getSHA1Digest()} and
     * {@code EncryptionUtilities.calculateStreamHash(...)}.
     */
    @Test
    void fastSHA512_fallbackToStreamHashWhenInputStreamIsNotFileInputStream() throws Exception {
        // Arrange – a dummy file reference (its path will never be accessed because we mock the stream)
        File dummyFile = new File("dummy.txt");
        // Mock static Files.newInputStream to return a ByteArrayInputStream (not a FileInputStream)
        try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
            byte[] data = "fallback".getBytes(StandardCharsets.UTF_8);
            InputStream fakeStream = new ByteArrayInputStream(data);
            filesMock.when(() -> Files.newInputStream(eq(dummyFile.toPath()))).thenReturn(fakeStream);
            // Expected hash calculated via the public SHA‑1 helper
            String expected = EncryptionUtilities.calculateSHA1Hash(data);
            // Act
            String result = EncryptionUtilities.fastSHA512(dummyFile);
            // Assert
            assertEquals(expected, result, "When the InputStream is not a FileInputStream, fastSHA512 should use calculateStreamHash with SHA‑1");
        }
    }

    /**
     * Verify that an {@link IOException} thrown while opening the stream
     * results in a {@code null} return value.
     */
    @Test
    void fastSHA512_returnsNullWhenIOExceptionDuringRead() throws Exception {
        File dummyFile = new File("unreadable.tmp");
        try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
            filesMock.when(() -> Files.newInputStream(eq(dummyFile.toPath()))).thenThrow(new IOException("cannot read"));
            String result = EncryptionUtilities.fastSHA512(dummyFile);
            assertNull(result, "fastSHA512 should return null when Files.newInputStream throws IOException");
        }
    }

    /**
     * Verify that an empty file produces the well‑known SHA‑512 hash of the empty string.
     */
    @Test
    void fastSHA512_hashOfEmptyFile() throws Exception {
        // Create an empty temporary file.
        Path emptyPath = Files.createTempFile("emptyFile", ".txt");
        try {
            String expected = EncryptionUtilities.calculateSHA512Hash(new byte[0]);
            String actual = EncryptionUtilities.fastSHA512(emptyPath.toFile());
            assertEquals(expected, actual, "SHA‑512 of an empty file must match the known empty‑string hash");
        } finally {
            Files.deleteIfExists(emptyPath);
        }
    }

    /**
     * Passing {@code null} as the argument should result in a {@link NullPointerException}
     * because {@code file.toPath()} is dereferenced inside the method.
     */
    @Test
    void fastSHA512_nullArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.fastSHA512(null), "Calling fastSHA512 with null should throw NullPointerException");
    }

    /**
     * When a {@link SecurityException} is thrown by {@code Files.newInputStream},
     * the unchecked exception must propagate (the method does not catch it).
     */
    @Test
    void fastSHA512_propagatesSecurityException() throws Exception {
        File securedFile = new File("secure_denied_file.tmp");
        try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
            filesMock.when(() -> Files.newInputStream(eq(securedFile.toPath()))).thenThrow(new SecurityException("access denied"));
            assertThrows(SecurityException.class, () -> EncryptionUtilities.fastSHA512(securedFile), "SecurityException should propagate out of fastSHA512");
        }
    }

    /**
     * Simulate an {@link IOException} thrown from {@code calculateFileHash}.
     * The method catches the exception and returns {@code null}.
     */
    @Test
    void fastSHA512_returnsNullWhenCalculateFileHashThrowsIOException() throws Exception {
        // Create a real temporary file with some content.
        Path temp = Files.createTempFile("ioFailFile", ".txt");
        Files.write(temp, "content".getBytes(StandardCharsets.UTF_8), StandardOpenOption.TRUNCATE_EXISTING);
        File file = temp.toFile();
        try (MockedStatic<Files> filesMock = mockStatic(Files.class);
            MockedStatic<EncryptionUtilities> encMock = mockStatic(EncryptionUtilities.class)) {
            // Files.newInputStream returns a real FileInputStream (so the code takes the FileChannel path)
            FileInputStream fis = new FileInputStream(file);
            filesMock.when(() -> Files.newInputStream(eq(file.toPath()))).thenReturn(fis);
            // Mock calculateFileHash to throw IOException
            encMock.when(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class))).thenThrow(new IOException("channel failure"));
            String result = EncryptionUtilities.fastSHA512(file);
            assertNull(result, "fastSHA512 should return null when calculateFileHash throws IOException");
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    /**
     * Simulate an {@link IOException} thrown from {@code calculateStreamHash}
     * during the fallback path. The method catches the exception and returns {@code null}.
     */
    @Test
    void fastSHA512_returnsNullWhenCalculateStreamHashThrowsIOException() throws Exception {
        File dummyFile = new File("custom_stream_throwing_io.tmp");
        try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
            // InputStream that throws IOException on read
            InputStream explodingStream = new InputStream() {

                @Override
                public int read() throws IOException {
                    throw new IOException("stream read error");
                }
            };
            filesMock.when(() -> Files.newInputStream(eq(dummyFile.toPath()))).thenReturn(explodingStream);
            String result = EncryptionUtilities.fastSHA512(dummyFile);
            assertNull(result, "fastSHA512 should return null when calculateStreamHash throws IOException");
        }
    }
}
