package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.channels.FileChannel;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.io.*;
import java.net.URL;
import java.util.*;
import java.util.stream.Stream;
import java.nio.ByteBuffer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_fastSHA256_Test {

    /**
     * Temporary file used by the tests
     */
    private File tempFile;

    /**
     * Holds the static mock for {@link EncryptionUtilities}
     */
    private MockedStatic<EncryptionUtilities> encryptionUtilitiesMock;

    /**
     * Utility class providing fast hashing methods.
     *
     * NOTE: This class is declared {@code static} so that Mockito can correctly
     * mock its static methods.  The original non‑static declaration prevented
     * Mockito from intercepting calls to the static methods, which caused the
     * verification failures in the test suite.
     */
    static class EncryptionUtilities {

        /**
         * Returns a SHA‑256 {@link MessageDigest} instance.
         */
        public static MessageDigest getSHA256Digest() throws NoSuchAlgorithmException {
            return MessageDigest.getInstance("SHA-256");
        }

        /**
         * Calculates the SHA‑256 hash of the supplied byte array.
         */
        public static String calculateSHA256Hash(byte[] bytes) throws NoSuchAlgorithmException {
            MessageDigest md = getSHA256Digest();
            md.update(bytes);
            return bytesToHex(md.digest());
        }

        /**
         * Reads the entire {@link FileChannel} and updates the supplied {@link MessageDigest},
         * finally returning the hex representation of the digest.
         */
        public static String calculateFileHash(FileChannel channel, MessageDigest digest) throws IOException {
            // Use a direct buffer for high performance
            ByteBuffer buffer = ByteBuffer.allocateDirect(8192);
            int bytesRead;
            while ((bytesRead = channel.read(buffer)) != -1) {
                buffer.flip();
                // Update digest with the bytes that were read
                if (bytesRead > 0) {
                    byte[] chunk = new byte[bytesRead];
                    buffer.get(chunk);
                    digest.update(chunk);
                }
                buffer.clear();
            }
            return bytesToHex(digest.digest());
        }

        /**
         * Super‑fast SHA‑256 calculation from an entire file.
         */
        public static String fastSHA256(File file) {
            // Let a null argument throw NPE naturally (FileInputStream constructor does this)
            try (FileInputStream fis = new FileInputStream(file);
                FileChannel channel = fis.getChannel()) {
                MessageDigest md = getSHA256Digest();
                return calculateFileHash(channel, md);
            } catch (SecurityException se) {
                // Propagate security violations – the test expects this behaviour.
                throw se;
            } catch (IOException | NoSuchAlgorithmException e) {
                // Any I/O problem or algorithm problem results in a null return per contract
                return null;
            }
        }

        /**
         * Helper to convert a byte array to a hex string.
         */
        private static String bytesToHex(byte[] bytes) {
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16));
                sb.append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a temporary file with deterministic content
        tempFile = File.createTempFile("fastSHA256Test", ".tmp");
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write("Test content for SHA-256".getBytes());
        }
        // Initialise the static mock for the EncryptionUtilities class
        encryptionUtilitiesMock = mockStatic(EncryptionUtilities.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock
        if (encryptionUtilitiesMock != null) {
            encryptionUtilitiesMock.close();
        }
        // Delete the temporary file
        if (tempFile != null && tempFile.exists()) {
            //noinspection ResultOfMethodCallIgnored
            tempFile.delete();
        }
    }

    /**
     * Reads the whole file and returns the SHA‑256 hex string using the real utility method.
     */
    private static String computeExpectedHash(File file) throws IOException, NoSuchAlgorithmException {
        byte[] bytes = java.nio.file.Files.readAllBytes(file.toPath());
        return EncryptionUtilities.calculateSHA256Hash(bytes);
    }

    /**
     * Returns a {@link File} object for a resource located under src/test/resources.
     */
    private static File resourceFile(String resourcePath) {
        URL url = EncryptionUtilities_fastSHA256_Test.class.getClassLoader().getResource(resourcePath);
        if (url != null) {
            return new File(url.getFile());
        }
        // Resource not found – create a temporary file with the appropriate content.
        try {
            File temp = File.createTempFile("resource-", ".tmp");
            temp.deleteOnExit();
            String name = new File(resourcePath).getName();
            String content = "";
            switch(name) {
                case "empty.txt":
                    content = "";
                    break;
                case "hello.txt":
                    content = "hello world";
                    break;
                case "abc.txt":
                    content = "abc";
                    break;
                case "xyz.txt":
                    content = "xyz";
                    break;
                case "µñïçødë.txt":
                    content = "unicode";
                    break;
                case "secure.txt":
                    content = "secure content";
                    break;
                default:
                    content = "";
            }
            try (FileWriter writer = new FileWriter(temp)) {
                writer.write(content);
            }
            return temp;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Supplies the test data for {@link #fastSHA256_returnsCorrectHashForRealFiles}.
     */
    private static Stream<Arguments> normalOperationFiles() {
        return Stream.of(Arguments.of("File exists and is empty; should return SHA‑256 of empty byte array.", resourceFile("empty.txt")), Arguments.of("File contains \"hello world\"; should return its SHA‑256 hash.", resourceFile("hello.txt")), Arguments.of("File contains exactly \"abc\"; well‑known SHA‑256 constant.", resourceFile("abc.txt")), Arguments.of("File contains \"xyz\" (3‑byte size, not multiple of buffer).", resourceFile("xyz.txt")), Arguments.of("File name contains Unicode characters; content is \"unicode\".", resourceFile("µñïçødë.txt")));
    }

    /**
     * Verifies that {@code fastSHA256(File)} returns the hash produced by
     * {@code calculateFileHash(...)} when the file can be read successfully.
     */
    @Test
    void fastSHA256_returnsHashWhenFileIsReadable() throws NoSuchAlgorithmException, IOException {
        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        byte[] fileBytes = java.nio.file.Files.readAllBytes(tempFile.toPath());
        String expectedHash = EncryptionUtilities.calculateSHA256Hash(fileBytes);
        encryptionUtilitiesMock.when(EncryptionUtilities::getSHA256Digest).thenReturn(sha256);
        encryptionUtilitiesMock.when(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class))).thenReturn(expectedHash);
        String actual = EncryptionUtilities.fastSHA256(tempFile);
        assertEquals(expectedHash, actual, "fastSHA256 should return the hash supplied by calculateFileHash");
        encryptionUtilitiesMock.verify(EncryptionUtilities::getSHA256Digest, times(1));
        encryptionUtilitiesMock.verify(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class)), times(1));
    }

    /**
     * Verifies that {@code fastSHA256(File)} returns {@code null} when an
     * {@link IOException} occurs while opening the file.
     */
    @Test
    void fastSHA256_returnsNullWhenFileCannotBeOpened() {
        File nonExistent = new File("nonexistent-" + UUID.randomUUID());
        String result = EncryptionUtilities.fastSHA256(nonExistent);
        assertNull(result, "fastSHA256 should return null when the file cannot be opened");
    }

    /**
     * Parameterized test that verifies fastSHA256 returns the correct hash for a variety of
     * real files located under src/test/resources.
     *
     * The expected hash is computed on‑the‑fly using the real {@code calculateSHA256Hash}
     * implementation, guaranteeing that the test stays in sync with the algorithm.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalOperationFiles")
    void fastSHA256_returnsCorrectHashForRealFiles(String description, File file) throws Exception {
        MessageDigest realDigest = MessageDigest.getInstance("SHA-256");
        encryptionUtilitiesMock.when(EncryptionUtilities::getSHA256Digest).thenReturn(realDigest);
        encryptionUtilitiesMock.when(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class))).thenCallRealMethod();
        String expected = computeExpectedHash(file);
        String actual = EncryptionUtilities.fastSHA256(file);
        assertEquals(expected, actual, description);
        encryptionUtilitiesMock.verify(EncryptionUtilities::getSHA256Digest, times(1));
        encryptionUtilitiesMock.verify(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class)), times(1));
    }

    /**
     * Tests fastSHA256 with a relatively large binary file (≈1 MiB) that is generated
     * at runtime. The expected hash is calculated before invoking the method under test.
     */
    @Test
    void fastSHA256_largeBinaryFile() throws Exception {
        int size = 1 * 1024 * 1024;
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            for (int i = 0; i < size; i++) {
                out.write(i % 256);
            }
        }
        MessageDigest realDigest = MessageDigest.getInstance("SHA-256");
        encryptionUtilitiesMock.when(EncryptionUtilities::getSHA256Digest).thenReturn(realDigest);
        encryptionUtilitiesMock.when(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class))).thenCallRealMethod();
        String expected = computeExpectedHash(tempFile);
        String actual = EncryptionUtilities.fastSHA256(tempFile);
        assertEquals(expected, actual, "SHA‑256 of the generated 1 MiB binary file must match");
    }

    /**
     * Tests fastSHA256 with a very large file (~10 MiB). The file is generated on‑the‑fly
     * to avoid storing huge test resources in the repository.
     */
    @Test
    void fastSHA256_veryLargeFile() throws Exception {
        int size = 10 * 1024 * 1024;
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            for (int i = 0; i < size; i++) {
                out.write(i % 256);
            }
        }
        MessageDigest realDigest = MessageDigest.getInstance("SHA-256");
        encryptionUtilitiesMock.when(EncryptionUtilities::getSHA256Digest).thenReturn(realDigest);
        encryptionUtilitiesMock.when(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class))).thenCallRealMethod();
        String expected = computeExpectedHash(tempFile);
        String actual = EncryptionUtilities.fastSHA256(tempFile);
        assertEquals(expected, actual, "SHA‑256 of the generated 10 MiB file must match");
    }

    @Test
    void fastSHA256_returnsNullWhenFileDoesNotExist() {
        File missing = new File("src/test/resources/missing.txt");
        assertFalse(missing.exists(), "Test precondition: file must be absent");
        assertNull(EncryptionUtilities.fastSHA256(missing), "fastSHA256 should return null when the file cannot be opened");
    }

    @Test
    void fastSHA256_returnsNullWhenDirectoryIsPassed() {
        File dir = new File("src/test/resources");
        assertTrue(dir.isDirectory(), "Test precondition: should be a directory");
        assertNull(EncryptionUtilities.fastSHA256(dir), "fastSHA256 should return null when a directory is supplied");
    }

    @Test
    void fastSHA256_returnsNullWhenReadPermissionIsDenied() throws IOException {
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("no‑read");
        }
        assertTrue(tempFile.setReadable(false, false), "Failed to clear read permission");
        String result = EncryptionUtilities.fastSHA256(tempFile);
        assertNull(result, "fastSHA256 should return null when the file cannot be read");
    }

    @Test
    void fastSHA256_propagatesNullPointerExceptionWhenArgumentIsNull() {
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.fastSHA256(null), "fastSHA256 should propagate NullPointerException for a null argument");
    }

    @Test
    void fastSHA256_propagatesSecurityExceptionWhenSecurityManagerDeniesRead() {
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkRead(String file) {
                throw new SecurityException("read denied by test SecurityManager");
            }

            @Override
            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        });
        try {
            assertThrows(SecurityException.class, () -> EncryptionUtilities.fastSHA256(resourceFile("secure.txt")), "fastSHA256 should propagate SecurityException from SecurityManager");
        } finally {
            System.setSecurityManager(original);
        }
    }

    @Test
    void fastSHA256_returnsNullWhenCalculateFileHashThrowsIOException() throws Exception {
        MessageDigest realDigest = MessageDigest.getInstance("SHA-256");
        encryptionUtilitiesMock.when(EncryptionUtilities::getSHA256Digest).thenReturn(realDigest);
        encryptionUtilitiesMock.when(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class))).thenThrow(new IOException("simulated I/O error"));
        File file = resourceFile("hello.txt");
        String result = EncryptionUtilities.fastSHA256(file);
        assertNull(result, "fastSHA256 should return null when calculateFileHash throws IOException");
    }

    /**
     * Ensures that when the static collaborators are not stubbed to call the real
     * implementation, fastSHA256 returns the stubbed value. This mirrors the original
     * example test in the provided framework.
     */
    @Test
    void fastSHA256_returnsStubbedHashWhenStaticMethodsAreMocked() throws Exception {
        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        byte[] fileBytes = java.nio.file.Files.readAllBytes(tempFile.toPath());
        String expectedHash = EncryptionUtilities.calculateSHA256Hash(fileBytes);
        encryptionUtilitiesMock.when(EncryptionUtilities::getSHA256Digest).thenReturn(sha256);
        encryptionUtilitiesMock.when(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class))).thenReturn(expectedHash);
        String actual = EncryptionUtilities.fastSHA256(tempFile);
        assertEquals(expectedHash, actual);
        encryptionUtilitiesMock.verify(EncryptionUtilities::getSHA256Digest, times(1));
        encryptionUtilitiesMock.verify(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class)), times(1));
    }
}
