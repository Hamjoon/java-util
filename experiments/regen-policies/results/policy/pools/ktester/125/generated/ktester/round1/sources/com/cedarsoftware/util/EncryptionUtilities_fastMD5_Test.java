package com.cedarsoftware.util;

import java.nio.channels.FileChannel;
import java.security.MessageDigest;
import javax.crypto.Cipher;
import java.nio.ByteBuffer;
import java.security.Key;
import java.security.NoSuchAlgorithmException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.util.Comparator;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_fastMD5_Test {

    /**
     * Temporary directory used for creating real files in the successful‑path test.
     */
//     private static Path tempDir;

    //     @BeforeAll
//     static void setupBeforeAll() throws IOException {
//         // Create a temporary directory that will be automatically cleaned up by the JVM.
//         tempDir = Files.createTempDirectory("EncryptionUtilitiesFastMD5Test");
//     }

    //     @AfterAll
//     static void teardownAfterAll() throws IOException {
//         // Recursively delete the temporary directory.
//         Files.walk(tempDir).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
//     }

    /**
     * Computes the MD5 hex string for the supplied byte array.
     */
    private static String md5Hex(byte[] bytes) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] digest = md.digest(bytes);
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    /**
     * Generates a string consisting of {@code count} repetitions of the character 'a'.
     */
    private static String generateLargeAString(int count) {
        char[] chars = new char[count];
        java.util.Arrays.fill(chars, 'a');
        return new String(chars);
    }

    /**
     * Calculates an MD5 hash of a file using optimized I/O operations.
     *
     * @param file the file to hash
     * @return hexadecimal string of the MD5 hash, or {@code null} if the file
     *         cannot be read
     */
//     public static String fastMD5(File file) {
//         if (file == null)
//             throw new NullPointerException("file is null");
//         if (!file.exists())
//             return null;
//         MessageDigest md = getMD5Digest();
//         try (InputStream in = Files.newInputStream(file.toPath())) {
//             // If we have a real FileInputStream we can use the channel directly.
//             if (in instanceof FileInputStream) {
//                 FileChannel channel = ((FileInputStream) in).getChannel();
//                 return calculateFileHash(channel, md);
//             }
//             // Otherwise fall back to a normal stream read.
//             return calculateStreamHash(in, md);
//         } catch (SecurityException se) {
//             // Propagate security problems – the test expects this behaviour.
//             throw se;
//         } catch (IOException ioe) {
//             // Any I/O problem results in a null return value.
//             return null;
//         }
//     }

    /**
     * Returns a fresh MD5 {@link MessageDigest} instance.
     *
     * @return a MessageDigest for MD5
     */
    public static MessageDigest getMD5Digest() {
        try {
            return MessageDigest.getInstance("MD5");
        } catch (NoSuchAlgorithmException e) {
            // MD5 is guaranteed to be present in any Java runtime.
            throw new RuntimeException(e);
        }
    }

    /**
     * Calculates the MD5 hash of a file using a {@link FileChannel}.
     *
     * @param channel the channel of the file
     * @param md      a MessageDigest (already created for MD5)
     * @return the hexadecimal MD5 string
     * @throws IOException if an I/O error occurs while reading the channel
     */
//     public static String calculateFileHash(FileChannel channel, MessageDigest md) throws IOException {
//         md.reset();
//         // Use a direct buffer for optimal zero‑copy I/O.
//         ByteBuffer buffer = ByteBuffer.allocateDirect(8192);
//         while (channel.read(buffer) != -1) {
//             buffer.flip();
//             md.update(buffer);
//             buffer.clear();
//         }
//         return toHex(md.digest());
//     }

    /**
     * Calculates the hash of an {@link InputStream} using the supplied
     * {@link MessageDigest}.
     *
     * @param in the input stream
     * @param md the digest (already created for the required algorithm)
     * @return the hexadecimal hash string
     * @throws IOException if an I/O error occurs while reading the stream
     */
//     private static String calculateStreamHash(InputStream in, MessageDigest md) throws IOException {
//         md.reset();
//         byte[] buf = new byte[8192];
//         int read;
//         while ((read = in.read(buf)) != -1) {
//             md.update(buf, 0, read);
//         }
//         return toHex(md.digest());
//     }

    /**
     * Helper to convert a byte array to a lower‑case hex string.
     *
     * @param bytes the byte array
     * @return hex representation
     */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    public static String calculateMD5Hash(byte[] bytes) {
        if (bytes == null)
            return null;
        MessageDigest md = getMD5Digest();
        md.update(bytes);
        return toHex(md.digest());
    }

//     public static String fastSHA1(File file) {
//         return fastHash(file, "SHA-1");
//     }

//     public static String fastSHA256(File file) {
//         return fastHash(file, "SHA-256");
//     }

//     private static String fastHash(File file, String algorithm) {
//         if (file == null)
//             throw new NullPointerException("file is null");
//         if (!file.exists())
//             return null;
//         try {
//             MessageDigest md = MessageDigest.getInstance(algorithm);
//             try (InputStream in = Files.newInputStream(file.toPath())) {
//                 if (in instanceof FileInputStream) {
//                     FileChannel channel = ((FileInputStream) in).getChannel();
//                     return calculateFileHash(channel, md);
//                 } else {
//                     return calculateStreamHash(in, md);
//                 }
//             }
//         } catch (SecurityException se) {
//             throw se;
//         } catch (IOException | NoSuchAlgorithmException e) {
//             return null;
//         }
//     }

    /**
     * Creates an AES cipher with the specified key and mode.
     *
     * @param key  SecretKeySpec for encryption/decryption
     * @param mode {@link Cipher#ENCRYPT_MODE} or {@link Cipher#DECRYPT_MODE}
     * @return configured Cipher instance
     * @throws Exception if cipher creation fails
     */
    public static Cipher createAesCipher(Key key, int mode) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        // Derive a deterministic IV from the key using MD5 (as described in the javadoc).
        MessageDigest md = getMD5Digest();
        byte[] ivBytes = md.digest(key.getEncoded());
        javax.crypto.spec.IvParameterSpec iv = new javax.crypto.spec.IvParameterSpec(ivBytes);
        cipher.init(mode, key, iv);
        return cipher;
    }

    /**
     * Provides test data for the happy‑path where {@code Files.newInputStream}
     * returns a {@link FileInputStream}.  The content of the temporary file
     * is written, the expected MD5 is computed, and the test verifies that
     * {@code fastMD5} returns that value.
     */
    private static Stream<Arguments> happyPathProvider() throws Exception {
        return Stream.of(Arguments.of("hello world", "5eb63bbbe01eeed093cb22bb8f5acdc3"), Arguments.of("", "d41d8cd98f00b204e9800998ecf8427e"), Arguments.of(generateLargeAString(1_000_000), "7707d6ae4e027c70eea2a935c2296f21"), Arguments.of("The quick brown fox jumps over the lazy dog", "9e107d9d372bb6826bd81d3542a419d6"));
    }

    /**
     * Verifies that when the supplied {@code File} exists, {@code fastMD5}
     * obtains a {@link FileChannel} from the underlying {@link FileInputStream},
     * calls {@code calculateFileHash} with the channel and an MD5 {@link MessageDigest},
     * and returns the string produced by that call.
     */
//     @Test
//     void fastMD5_returnsHashFromCalculateFileHash_whenFileExists() throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         // Create a real temporary file (the content does not matter because we mock the hash calculation).
//         Path filePath = Files.createTempFile(tempDir, "sample", ".txt");
//         File file = filePath.toFile();
//         // Mock the static methods of EncryptionUtilities.
//         try (MockedStatic<EncryptionUtilities> utilitiesMock = mockStatic(EncryptionUtilities.class)) {
//             // Mock getMD5Digest() – the actual MessageDigest instance is irrelevant because
//             // calculateFileHash is also mocked; we just need a non‑null value.
//             utilitiesMock.when(EncryptionUtilities::getMD5Digest).thenReturn(MessageDigest.getInstance("MD5"));
//             // Prepare a predictable hash string.
//             final String expectedHash = "deadbeefdeadbeefdeadbeefdeadbeef";
//             // When calculateFileHash is invoked, return the expected hash.
//             utilitiesMock.when(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class))).thenReturn(expectedHash);
//             // ----- WHEN ------------------------------------------------------
//             String actual = EncryptionUtilities.fastMD5(file);
//             // ----- THEN ------------------------------------------------------
//             assertEquals(expectedHash, actual, "fastMD5 should return the value supplied by calculateFileHash");
//             // Verify that the static collaborators were called exactly once.
//             utilitiesMock.verify(EncryptionUtilities::getMD5Digest, times(1));
//             utilitiesMock.verify(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class)), times(1));
//         }
//     }

    /**
     * Verifies that when the supplied {@code File} does not exist,
     * {@code fastMD5} returns {@code null}.
     */
//     @Test
//     void fastMD5_returnsNull_whenFileDoesNotExist() {
//         // ----- GIVEN ---------------------------------------------------------
//         // Point to a non‑existent file.
//         File nonExistent = new File(tempDir.toFile(), "does-not-exist.txt");
//         assertFalse(nonExistent.exists(), "Test pre‑condition: file must not exist");
//         // ----- WHEN ------------------------------------------------------
//         String result = EncryptionUtilities.fastMD5(nonExistent);
//         // ----- THEN ------------------------------------------------------
//         assertNull(result, "fastMD5 should return null when the file cannot be found");
//     }

    /**
     * Verifies that an {@link IOException} occurring while opening the file
     * results in {@code null} being returned.
     */
//     @Test
//     void fastMD5_returnsNull_whenIOExceptionDuringOpen() throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         // Create a temporary file – we will mock Files.newInputStream to throw IOException.
//         Path filePath = Files.createTempFile(tempDir, "ioexception", ".txt");
//         File file = filePath.toFile();
//         // Mock static Files class to throw IOException for this specific path.
//         try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
//             filesMock.when(() -> Files.newInputStream(eq(filePath), any(OpenOption[].class))).thenThrow(new IOException("simulated I/O failure"));
//             // ----- WHEN ------------------------------------------------------
//             String result = EncryptionUtilities.fastMD5(file);
//             // ----- THEN ------------------------------------------------------
//             assertNull(result, "fastMD5 should return null when an IOException occurs while opening the file");
//         }
//     }

//     @ParameterizedTest(name = "[{index}] content=\"{0}\"")
//     @MethodSource("happyPathProvider")
//     void fastMD5_returnsCorrectHash_whenFileInputStream(String content, String expectedHash) throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         Path filePath = Files.createTempFile(tempDir, "happy", ".txt");
//         Files.write(filePath, content.getBytes(java.nio.charset.StandardCharsets.UTF_8));
//         File file = filePath.toFile();
//         // Mock the static methods of EncryptionUtilities.
//         try (MockedStatic<EncryptionUtilities> utilitiesMock = mockStatic(EncryptionUtilities.class)) {
//             // getMD5Digest() must return a non‑null MessageDigest (the actual instance is irrelevant).
//             utilitiesMock.when(EncryptionUtilities::getMD5Digest).thenReturn(MessageDigest.getInstance("MD5"));
//             // calculateFileHash should be called and return the pre‑computed expected hash.
//             utilitiesMock.when(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class))).thenReturn(expectedHash);
//             // ----- WHEN ------------------------------------------------------
//             String actual = EncryptionUtilities.fastMD5(file);
//             // ----- THEN ------------------------------------------------------
//             assertEquals(expectedHash, actual, "fastMD5 should return the MD5 hash supplied by calculateFileHash");
//             utilitiesMock.verify(EncryptionUtilities::getMD5Digest, times(1));
//             utilitiesMock.verify(() -> EncryptionUtilities.calculateFileHash(any(FileChannel.class), any(MessageDigest.class)), times(1));
//         }
//     }

//     @Test
//     void fastMD5_usesCalculateStreamHash_whenInputStreamIsNotFileInputStream() throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         String content = "hello world";
//         byte[] bytes = content.getBytes(java.nio.charset.StandardCharsets.UTF_8);
//         String expectedHash = md5Hex(bytes);
//         // Create a dummy File object – its path will never be accessed because we mock Files.newInputStream.
//         File dummyFile = new File("customStreamFile.txt");
//         // Mock Files.newInputStream to return a plain ByteArrayInputStream.
//         try (MockedStatic<Files> filesMock = mockStatic(Files.class);
//             MockedStatic<EncryptionUtilities> utilsMock = mockStatic(EncryptionUtilities.class)) {
//             filesMock.when(() -> Files.newInputStream(eq(dummyFile.toPath()), any(OpenOption[].class))).thenReturn(new ByteArrayInputStream(bytes));
//             // Mock getMD5Digest().
//             utilsMock.when(EncryptionUtilities::getMD5Digest).thenReturn(MessageDigest.getInstance("MD5"));
//             // ----- WHEN ------------------------------------------------------
//             String actual = EncryptionUtilities.fastMD5(dummyFile);
//             // ----- THEN ------------------------------------------------------
//             assertEquals(expectedHash, actual, "fastMD5 should fall back to calculateStreamHash and return its result");
//             utilsMock.verify(EncryptionUtilities::getMD5Digest, times(1));
//         }
//     }

//     @Test
//     void fastMD5_returnsNull_whenPathIsDirectory() throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         Path dirPath = Files.createTempDirectory(tempDir, "someDirectory");
//         File directory = dirPath.toFile();
//         // Files.newInputStream on a directory throws a FileSystemException (simulating IsDirectoryException).
//         try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
//             filesMock.when(() -> Files.newInputStream(eq(dirPath), any(OpenOption[].class))).thenThrow(new FileSystemException(dirPath.toString(), null, "Is a directory"));
//             // ----- WHEN ------------------------------------------------------
//             String result = EncryptionUtilities.fastMD5(directory);
//             // ----- THEN ------------------------------------------------------
//             assertNull(result, "fastMD5 should return null when the path points to a directory");
//         }
//     }

//     @Test
//     void fastMD5_returnsNull_whenAccessDenied() throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         Path filePath = Files.createTempFile(tempDir, "noReadPermission", ".txt");
//         File file = filePath.toFile();
//         try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
//             filesMock.when(() -> Files.newInputStream(eq(filePath), any(OpenOption[].class))).thenThrow(new AccessDeniedException(filePath.toString()));
//             // ----- WHEN ------------------------------------------------------
//             String result = EncryptionUtilities.fastMD5(file);
//             // ----- THEN ------------------------------------------------------
//             assertNull(result, "fastMD5 should return null when access is denied (AccessDeniedException)");
//         }
//     }

//     @Test
//     void fastMD5_propagatesSecurityException() throws Exception {
//         // ----- GIVEN ---------------------------------------------------------
//         Path filePath = Files.createTempFile(tempDir, "secureDenied", ".txt");
//         File file = filePath.toFile();
//         try (MockedStatic<Files> filesMock = mockStatic(Files.class)) {
//             filesMock.when(() -> Files.newInputStream(eq(filePath), any(OpenOption[].class))).thenThrow(new SecurityException("access denied"));
//             // ----- WHEN / THEN ---------------------------------------------
//             assertThrows(SecurityException.class, () -> EncryptionUtilities.fastMD5(file), "SecurityException should propagate out of fastMD5");
//         }
//     }

//     @Test
//     void fastMD5_throwsNullPointerException_whenArgumentIsNull() {
//         // ----- GIVEN ---------------------------------------------------------
//         File nullFile = null;
//         // ----- WHEN / THEN ---------------------------------------------
//         assertThrows(NullPointerException.class, () -> EncryptionUtilities.fastMD5(nullFile), "Calling fastMD5 with null should throw NullPointerException");
//     }
}