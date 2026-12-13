package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.io.TempDir;

@ExtendWith(MockitoExtension.class)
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

    @Test
    void testFastSHA1ReturnsCorrectHash(@TempDir Path tempDir) throws IOException, NoSuchAlgorithmException {
        // Arrange: create a temporary file with known content.
        Path filePath = tempDir.resolve("sample.txt");
        byte[] content = "The quick brown fox jumps over the lazy dog".getBytes();
        Files.write(filePath, content);
        File file = filePath.toFile();
        // Expected SHA‑1 using the standard MessageDigest.
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        byte[] expectedBytes = md.digest(content);
        String expectedHash = toHex(expectedBytes);
        // Act
        String actualHash = EncryptionUtilities.fastSHA1(file);
        // Assert
        assertNotNull(actualHash, "Hash should not be null for an existing readable file");
        assertEquals(expectedHash, actualHash, "SHA‑1 hash does not match the expected value");
    }

    @Test
    void testFastSHA1FileNotFoundReturnsNull() {
        // Arrange: a File that does not exist.
        File nonExistent = new File("this_file_does_not_exist_12345.tmp");
        // Act
        String result = EncryptionUtilities.fastSHA1(nonExistent);
        // Assert
        assertNull(result, "fastSHA1 should return null when the file does not exist");
    }

    @Test
    void testFastSHA1DirectoryReturnsNull(@TempDir Path tempDir) {
        // Arrange: use a directory path (reading a directory as a stream causes IOException).
        File directory = tempDir.toFile();
        // Act
        String result = EncryptionUtilities.fastSHA1(directory);
        // Assert
        assertNull(result, "fastSHA1 should return null when an IOException occurs (e.g., reading a directory)");
    }

    /**
     * Verifies that passing a {@code null} argument results in a {@link NullPointerException}.
     * The method invokes {@code file.toPath()}, which throws NPE for a null reference.
     */
    @Test
    void testFastSHA1NullArgument() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.fastSHA1(null), "fastSHA1 should throw NullPointerException when the file argument is null");
    }
}
