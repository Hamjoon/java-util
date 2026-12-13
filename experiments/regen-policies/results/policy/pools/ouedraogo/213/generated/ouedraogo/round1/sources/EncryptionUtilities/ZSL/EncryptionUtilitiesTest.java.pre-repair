package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EncryptionUtilitiesTest {

    private static final String SAMPLE_TEXT = "The quick brown fox jumps over the lazy dog";
    private File tempFile;

    @Before
    public void setUp() throws IOException {
        // Create a temporary file with known content
        tempFile = File.createTempFile("EncryptionUtilitiesTest", ".txt");
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write(SAMPLE_TEXT.getBytes(StandardCharsets.UTF_8));
        }
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /** Helper to convert a byte array to a lower‑case hex string (same format as ByteUtilities.encode). */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

    /** Compute a hash using the JDK directly – used to verify fast* methods. */
    private static String computeHash(File file, String algorithm) throws IOException, NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance(algorithm);
        try (FileChannel channel = FileChannel.open(file.toPath())) {
            final int BUFFER_SIZE = 64 * 1024;
            java.nio.ByteBuffer buffer = java.nio.ByteBuffer.allocateDirect(BUFFER_SIZE);
            while (channel.read(buffer) != -1) {
                buffer.flip();
                md.update(buffer);
                buffer.clear();
            }
        }
        return toHex(md.digest());
    }

    @Test
    public void testFastMD5_HashMatchesJDK() throws Exception {
        String expected = computeHash(tempFile, "MD5");
        String actual = EncryptionUtilities.fastMD5(tempFile);
        assertNotNull(actual);
        assertEquals(expected, actual);
    }

    @Test
    public void testFastSHA1_HashMatchesJDK() throws Exception {
        String expected = computeHash(tempFile, "SHA-1");
        String actual = EncryptionUtilities.fastSHA1(tempFile);
        assertNotNull(actual);
        assertEquals(expected, actual);
    }

    @Test
    public void testFastSHA256_HashMatchesJDK() throws Exception {
        String expected = computeHash(tempFile, "SHA-256");
        String actual = EncryptionUtilities.fastSHA256(tempFile);
        assertNotNull(actual);
        assertEquals(expected, actual);
    }

    @Test
    public void testFastSHA512_HashMatchesJDK() throws Exception {
        String expected = computeHash(tempFile, "SHA-512");
        String actual = EncryptionUtilities.fastSHA512(tempFile);
        assertNotNull(actual);
        assertEquals(expected, actual);
    }

    @Test
    public void testFastHash_NonExistentFileReturnsNull() {
        File missing = new File("this_file_does_not_exist_12345.tmp");
        assertFalse(missing.exists());
        assertNull(EncryptionUtilities.fastMD5(missing));
        assertNull(EncryptionUtilities.fastSHA1(missing));
        assertNull(EncryptionUtilities.fastSHA256(missing));
        assertNull(EncryptionUtilities.fastSHA512(missing));
    }

    @Test
    public void testCalculateMD5Hash_ByteArray() {
        byte[] data = SAMPLE_TEXT.getBytes(StandardCharsets.UTF_8);
        String expected = toHex(hashWithJDK("MD5", data));
        String actual = EncryptionUtilities.calculateMD5Hash(data);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateSHA1Hash_ByteArray() {
        byte[] data = SAMPLE_TEXT.getBytes(StandardCharsets.UTF_8);
        String expected = toHex(hashWithJDK("SHA-1", data));
        String actual = EncryptionUtilities.calculateSHA1Hash(data);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateSHA256Hash_ByteArray() {
        byte[] data = SAMPLE_TEXT.getBytes(StandardCharsets.UTF_8);
        String expected = toHex(hashWithJDK("SHA-256", data));
        String actual = EncryptionUtilities.calculateSHA256Hash(data);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateSHA512Hash_ByteArray() {
        byte[] data = SAMPLE_TEXT.getBytes(StandardCharsets.UTF_8);
        String expected = toHex(hashWithJDK("SHA-512", data));
        String actual = EncryptionUtilities.calculateSHA512Hash(data);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateHash_NullInputReturnsNull() {
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        assertNull(EncryptionUtilities.calculateHash(md, null));
    }

    @Test
    public void testGetDigest_InvalidAlgorithmThrows() {
        try {
            EncryptionUtilities.getDigest("NON-EXISTENT-ALG");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("does not exist"));
        }
    }

    @Test
    public void testCreateCipherBytes_LengthAndContent() {
        String password = "mySecretPassword";
        byte[] keyBytes = EncryptionUtilities.createCipherBytes(password, 128);
        assertEquals(16, keyBytes.length); // 128 bits / 8 = 16 bytes

        // The bytes should be the UTF‑8 representation of the first 16 chars of the MD5 hex string
        String md5Hex = EncryptionUtilities.calculateMD5Hash(password.getBytes(StandardCharsets.UTF_8));
        String expectedPrefix = md5Hex.substring(0, 16);
        assertArrayEquals(expectedPrefix.getBytes(StandardCharsets.UTF_8), keyBytes);
    }

    @Test
    public void testEncryptDecrypt_String_RoundTrip() {
        String key = "encryptionKey";
        String original = "Sensitive information 12345!";

        String encryptedHex = EncryptionUtilities.encrypt(key, original);
        assertNotNull(encryptedHex);
        assertNotEquals(original, encryptedHex); // ciphertext should differ

        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals(original, decrypted);
    }

    @Test
    public void testEncryptDecrypt_Bytes_RoundTrip() {
        String key = "bytesKey";
        byte[] original = SAMPLE_TEXT.getBytes(StandardCharsets.UTF_8);

        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        assertNotNull(encryptedHex);
        assertNotEquals(toHex(original), encryptedHex);

        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals(original, decrypted);
    }

    @Test
    public void testDecrypt_WithWrongKey_ThrowsIllegalStateException() {
        String correctKey = "correctKey";
        String wrongKey = "wrongKey";
        String payload = "payload data";

        String encrypted = EncryptionUtilities.encrypt(correctKey, payload);
        try {
            EncryptionUtilities.decrypt(wrongKey, encrypted);
            fail("Expected IllegalStateException due to wrong key");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Error occurred decrypting data"));
        }
    }

    @Test
    public void testCreateAesCipher_EncryptionAndDecryptionCompatibility() throws Exception {
        String key = "compatKey";
        Cipher encCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        Cipher decCipher = EncryptionUtilities.createAesDecryptionCipher(key);

        byte[] plain = SAMPLE_TEXT.getBytes(StandardCharsets.UTF_8);
        byte[] encrypted = encCipher.doFinal(plain);
        byte[] decrypted = decCipher.doFinal(encrypted);

        assertArrayEquals(plain, decrypted);
    }

    @Test
    public void testCalculateFileHash_DirectChannel() throws Exception {
        // Use the same file we created in setUp()
        MessageDigest md = MessageDigest.getInstance("MD5");
        String expected = computeHash(tempFile, "MD5");

        try (FileChannel channel = FileChannel.open(tempFile.toPath())) {
            String actual = EncryptionUtilities.calculateFileHash(channel, md);
            assertEquals(expected, actual);
        }
    }

    /** Utility to compute a digest for a byte array using the JDK. */
    private static byte[] hashWithJDK(String algorithm, byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance(algorithm);
            md.update(data);
            return md.digest();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
