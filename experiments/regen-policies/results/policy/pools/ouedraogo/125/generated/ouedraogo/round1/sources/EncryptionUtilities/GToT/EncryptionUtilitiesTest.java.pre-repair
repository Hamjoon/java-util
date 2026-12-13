package com.cedarsoftware.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.crypto.Cipher;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EncryptionUtilities}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Basic happy‑path functionality for every public method.</li>
 *   <li>Edge‑case handling such as {@code null} inputs, non‑existent files, and invalid parameters.</li>
 *   <li>Exception‑throwing behaviour (e.g. {@link IllegalArgumentException} and {@link IllegalStateException}).</li>
 *   <li>Round‑trip encryption / decryption including Unicode data.</li>
 * </ul>
 * </p>
 */
public class EncryptionUtilitiesTest {

    private File tempFile;
    private static final byte[] SAMPLE_CONTENT = "The quick brown fox jumps over the lazy dog".getBytes();

    /** Create a temporary file with known content for the file‑hash tests. */
    @Before
    public void setUp() throws IOException {
        tempFile = Files.createTempFile("encUtilTest", ".txt").toFile();
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write(SAMPLE_CONTENT);
        }
    }

    /** Delete the temporary file after each test. */
    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /* --------------------------------------------------------------
     * Helper utilities used by multiple tests
     * -------------------------------------------------------------- */

    private static String md5Hex(byte[] data) {
        try {
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            return ByteUtilities.encode(md5.digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private static String sha1Hex(byte[] data) {
        try {
            MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
            return ByteUtilities.encode(sha1.digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private static String sha256Hex(byte[] data) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            return ByteUtilities.encode(sha256.digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    private static String sha512Hex(byte[] data) {
        try {
            MessageDigest sha512 = MessageDigest.getInstance("SHA-512");
            return ByteUtilities.encode(sha512.digest(data));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    /* --------------------------------------------------------------
     * 1. fastMD5(File)
     * -------------------------------------------------------------- */

    @Test
    public void testFastMD5_HappyPath() {
        String expected = md5Hex(SAMPLE_CONTENT);
        String actual = EncryptionUtilities.fastMD5(tempFile);
        assertEquals(expected, actual);
    }

    @Test
    public void testFastMD5_NonExistingFile() {
        File missing = new File("this_file_does_not_exist_12345.tmp");
        assertNull(EncryptionUtilities.fastMD5(missing));
    }

    @Test
    public void testFastMD5_NullFile() {
        // Passing null will raise a NullPointerException before the method body,
        // which is acceptable – the contract does not define handling of null.
        try {
            EncryptionUtilities.fastMD5(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    /* --------------------------------------------------------------
     * 2. fastSHA1(File)
     * -------------------------------------------------------------- */

    @Test
    public void testFastSHA1_HappyPath() {
        String expected = sha1Hex(SAMPLE_CONTENT);
        String actual = EncryptionUtilities.fastSHA1(tempFile);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------
     * 3. fastSHA256(File)
     * -------------------------------------------------------------- */

    @Test
    public void testFastSHA256_HappyPath() {
        String expected = sha256Hex(SAMPLE_CONTENT);
        String actual = EncryptionUtilities.fastSHA256(tempFile);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------
     * 4. fastSHA512(File)
     * -------------------------------------------------------------- */

    @Test
    public void testFastSHA512_HappyPath() {
        String expected = sha512Hex(SAMPLE_CONTENT);
        String actual = EncryptionUtilities.fastSHA512(tempFile);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------
     * 5. calculateFileHash(FileChannel, MessageDigest)
     * -------------------------------------------------------------- */

    @Test
    public void testCalculateFileHash_HappyPath() throws IOException {
        try (FileChannel channel = new FileOutputStream(tempFile).getChannel()) {
            String expected = md5Hex(SAMPLE_CONTENT);
            String actual = EncryptionUtilities.calculateFileHash(channel, EncryptionUtilities.getMD5Digest());
            assertEquals(expected, actual);
        }
    }

    @Test
    public void testCalculateFileHash_EmptyFile() throws IOException {
        File empty = Files.createTempFile("empty", ".txt").toFile();
        try (FileChannel channel = new FileOutputStream(empty).getChannel()) {
            String expected = md5Hex(new byte[0]);
            String actual = EncryptionUtilities.calculateFileHash(channel, EncryptionUtilities.getMD5Digest());
            assertEquals(expected, actual);
        } finally {
            empty.delete();
        }
    }

    /* --------------------------------------------------------------
     * 6. calculateMD5Hash(byte[])
     * -------------------------------------------------------------- */

    @Test
    public void testCalculateMD5Hash_HappyPath() {
        String expected = md5Hex(SAMPLE_CONTENT);
        String actual = EncryptionUtilities.calculateMD5Hash(SAMPLE_CONTENT);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateMD5Hash_NullInput() {
        assertNull(EncryptionUtilities.calculateMD5Hash(null));
    }

    /* --------------------------------------------------------------
     * 7. getDigest(String)
     * -------------------------------------------------------------- */

    @Test
    public void testGetDigest_ValidAlgorithm() {
        MessageDigest md = EncryptionUtilities.getDigest("MD5");
        assertNotNull(md);
        assertEquals("MD5", md.getAlgorithm());
    }

    @Test
    public void testGetDigest_InvalidAlgorithm() {
        try {
            EncryptionUtilities.getDigest("NO_SUCH_ALGO");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("NO_SUCH_ALGO"));
        }
    }

    /* --------------------------------------------------------------
     * 8. getMD5Digest()
     * -------------------------------------------------------------- */

    @Test
    public void testGetMD5Digest() {
        assertEquals("MD5", EncryptionUtilities.getMD5Digest().getAlgorithm());
    }

    /* --------------------------------------------------------------
     * 9. calculateSHA1Hash(byte[])
     * -------------------------------------------------------------- */

    @Test
    public void testCalculateSHA1Hash() {
        String expected = sha1Hex(SAMPLE_CONTENT);
        String actual = EncryptionUtilities.calculateSHA1Hash(SAMPLE_CONTENT);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateSHA1Hash_Null() {
        assertNull(EncryptionUtilities.calculateSHA1Hash(null));
    }

    /* --------------------------------------------------------------
     * 10. getSHA1Digest()
     * -------------------------------------------------------------- */

    @Test
    public void testGetSHA1Digest() {
        assertEquals("SHA-1", EncryptionUtilities.getSHA1Digest().getAlgorithm());
    }

    /* --------------------------------------------------------------
     * 11. calculateSHA256Hash(byte[])
     * -------------------------------------------------------------- */

    @Test
    public void testCalculateSHA256Hash() {
        String expected = sha256Hex(SAMPLE_CONTENT);
        String actual = EncryptionUtilities.calculateSHA256Hash(SAMPLE_CONTENT);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateSHA256Hash_Null() {
        assertNull(EncryptionUtilities.calculateSHA256Hash(null));
    }

    /* --------------------------------------------------------------
     * 12. getSHA256Digest()
     * -------------------------------------------------------------- */

    @Test
    public void testGetSHA256Digest() {
        assertEquals("SHA-256", EncryptionUtilities.getSHA256Digest().getAlgorithm());
    }

    /* --------------------------------------------------------------
     * 13. calculateSHA512Hash(byte[])
     * -------------------------------------------------------------- */

    @Test
    public void testCalculateSHA512Hash() {
        String expected = sha512Hex(SAMPLE_CONTENT);
        String actual = EncryptionUtilities.calculateSHA512Hash(SAMPLE_CONTENT);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateSHA512Hash_Null() {
        assertNull(EncryptionUtilities.calculateSHA512Hash(null));
    }

    /* --------------------------------------------------------------
     * 14. getSHA512Digest()
     * -------------------------------------------------------------- */

    @Test
    public void testGetSHA512Digest() {
        assertEquals("SHA-512", EncryptionUtilities.getSHA512Digest().getAlgorithm());
    }

    /* --------------------------------------------------------------
     * 15. createCipherBytes(String, int)
     * -------------------------------------------------------------- */

    @Test
    public void testCreateCipherBytes_128Bits() {
        byte[] keyBytes = EncryptionUtilities.createCipherBytes("myPassword", 128);
        assertEquals(16, keyBytes.length); // 128 bits == 16 bytes
    }

    @Test
    public void testCreateCipherBytes_ZeroBits() {
        byte[] keyBytes = EncryptionUtilities.createCipherBytes("any", 0);
        assertEquals(0, keyBytes.length);
    }

    @Test
    public void testCreateCipherBytes_BitsNotDivisibleBy8() {
        // 130 bits -> integer division yields 16 bytes, the method should truncate safely.
        byte[] keyBytes = EncryptionUtilities.createCipherBytes("test", 130);
        assertEquals(16, keyBytes.length);
    }

    @Test
    public void testCreateCipherBytes_NullKey() {
        try {
            EncryptionUtilities.createCipherBytes(null, 128);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    /* --------------------------------------------------------------
     * 16. createAesEncryptionCipher(String) & createAesDecryptionCipher(String)
     * -------------------------------------------------------------- */

    @Test
    public void testCreateAesEncryptionCipher_HappyPath() throws Exception {
        Cipher cipher = EncryptionUtilities.createAesEncryptionCipher("secret");
        assertEquals(Cipher.ENCRYPT_MODE, cipher.getMode());
    }

    @Test
    public void testCreateAesDecryptionCipher_HappyPath() throws Exception {
        Cipher cipher = EncryptionUtilities.createAesDecryptionCipher("secret");
        assertEquals(Cipher.DECRYPT_MODE, cipher.getMode());
    }

    @Test
    public void testCreateAesCipher_NullKeyString() {
        try {
            EncryptionUtilities.createAesEncryptionCipher(null);
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            // Underlying NullPointerException wrapped
            assertTrue(e.getCause() instanceof NullPointerException);
        }
    }

    @Test
    public void testCreateAesCipher_InvalidMode() throws Exception {
        // Directly invoke the overload that takes a Key and an illegal mode.
        try {
            EncryptionUtilities.createAesCipher(
                    new javax.crypto.spec.SecretKeySpec(new byte[16], "AES"),
                    999);
            fail("Expected IllegalArgumentException or InvalidKeyException");
        } catch (Exception e) {
            // JCE throws IllegalArgumentException for unsupported mode
            assertTrue(e instanceof IllegalArgumentException);
        }
    }

    /* --------------------------------------------------------------
     * 17. encrypt(String, String) & decrypt(String, String)
     * -------------------------------------------------------------- */

    @Test
    public void testEncryptDecrypt_RoundTrip() {
        String key = "mySecretKey";
        String plain = "Hello, 世界!"; // contains Unicode characters
        String encrypted = EncryptionUtilities.encrypt(key, plain);
        assertNotNull(encrypted);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals(plain, decrypted);
    }

    @Test
    public void testEncrypt_NullContent() {
        try {
            EncryptionUtilities.encrypt("key", null);
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            assertTrue(e.getCause() instanceof NullPointerException);
        }
    }

    @Test
    public void testDecrypt_WithWrongKey() {
        String key = "rightKey";
        String wrongKey = "wrongKey";
        String plain = "Sensitive data";

        String encrypted = EncryptionUtilities.encrypt(key, plain);
        try {
            EncryptionUtilities.decrypt(wrongKey, encrypted);
            fail("Expected IllegalStateException due to bad padding");
        } catch (IllegalStateException e) {
            // JCE throws BadPaddingException wrapped in IllegalStateException
            assertTrue(e.getCause().getMessage().contains("pad"));
        }
    }

    /* --------------------------------------------------------------
     * 18. encryptBytes(String, byte[]) & decryptBytes(String, String)
     * -------------------------------------------------------------- */

    @Test
    public void testEncryptBytesDecryptBytes_RoundTrip() {
        String key = "binaryKey";
        byte[] data = new byte[]{0, 1, 2, 3, 4, 5, 100, (byte) 255};

        String encryptedHex = EncryptionUtilities.encryptBytes(key, data);
        assertNotNull(encryptedHex);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals(data, decrypted);
    }

    @Test
    public void testEncryptBytes_EmptyArray() {
        String key = "emptyKey";
        byte[] empty = new byte[0];
        String encrypted = EncryptionUtilities.encryptBytes(key, empty);
        assertNotNull(encrypted);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encrypted);
        assertArrayEquals(empty, decrypted);
    }

    @Test
    public void testDecryptBytes_MalformedHex() {
        try {
            EncryptionUtilities.decryptBytes("key", "THIS_IS_NOT_HEX");
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            // ByteUtilities.decode will throw IllegalArgumentException which is wrapped
            assertTrue(e.getCause() instanceof IllegalArgumentException);
        }
    }

    /* --------------------------------------------------------------
     * 19. calculateHash(MessageDigest, byte[])
     * -------------------------------------------------------------- */

    @Test
    public void testCalculateHash_HappyPath() throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        String expected = md5Hex(SAMPLE_CONTENT);
        String actual = EncryptionUtilities.calculateHash(md, SAMPLE_CONTENT);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateHash_NullBytes() {
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        assertNull(EncryptionUtilities.calculateHash(md, null));
    }

    @Test
    public void testCalculateHash_DigestIsUsedOnlyOnce() throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        String first = EncryptionUtilities.calculateHash(md, "first".getBytes());
        // Reset digest manually to ensure second call is independent
        md.reset();
        String second = EncryptionUtilities.calculateHash(md, "second".getBytes());
        assertNotEquals(first, second);
    }
}
