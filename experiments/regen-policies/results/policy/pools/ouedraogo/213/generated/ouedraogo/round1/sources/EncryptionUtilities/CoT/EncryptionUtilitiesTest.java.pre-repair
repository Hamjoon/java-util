package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EncryptionUtilitiesTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /** -----------------------------------------------------------------------
     *  List of public methods (extracted from EncryptionUtilities)
     * ----------------------------------------------------------------------- *
     *  public static String fastMD5(File file)
     *  public static String fastSHA1(File file)
     *  public static String fastSHA256(File file)
     *  public static String fastSHA512(File file)
     *  public static String calculateMD5Hash(byte[] bytes)
     *  public static MessageDigest getDigest(String digest)
     *  public static MessageDigest getMD5Digest()
     *  public static String calculateSHA1Hash(byte[] bytes)
     *  public static MessageDigest getSHA1Digest()
     *  public static String calculateSHA256Hash(byte[] bytes)
     *  public static MessageDigest getSHA256Digest()
     *  public static String calculateSHA512Hash(byte[] bytes)
     *  public static MessageDigest getSHA512Digest()
     *  public static byte[] createCipherBytes(String key, int bitsNeeded)
     *  public static Cipher createAesEncryptionCipher(String key) throws Exception
     *  public static Cipher createAesDecryptionCipher(String key) throws Exception
     *  public static Cipher createAesCipher(String key, int mode) throws Exception
     *  public static Cipher createAesCipher(Key key, int mode) throws Exception
     *  public static String encrypt(String key, String content)
     *  public static String encryptBytes(String key, byte[] content)
     *  public static String decrypt(String key, String hexStr)
     *  public static byte[] decryptBytes(String key, String hexStr)
     *  public static String calculateHash(MessageDigest d, byte[] bytes)
     * ----------------------------------------------------------------------- */

    /** --------------------------- Basic Functionality --------------------------- */

    @Test
    public void testFastMD5_EmptyFile() throws IOException {
        File empty = folder.newFile("empty.txt");
        String hash = EncryptionUtilities.fastMD5(empty);
        assertNotNull(hash);
        assertEquals(md5Hex(new byte[0]), hash);
    }

    @Test
    public void testFastMD5_NonEmptyFile() throws IOException {
        File f = folder.newFile("sample.txt");
        byte[] data = "Hello World".getBytes(StandardCharsets.UTF_8);
        java.nio.file.Files.write(f.toPath(), data);
        String hash = EncryptionUtilities.fastMD5(f);
        assertEquals(md5Hex(data), hash);
    }

    @Test
    public void testFastMD5_FileDoesNotExist() {
        File missing = new File(folder.getRoot(), "doesNotExist.txt");
        assertFalse(missing.exists());
        assertNull(EncryptionUtilities.fastMD5(missing));
    }

    @Test
    public void testFastSHA1_RoundTrip() throws IOException {
        File f = folder.newFile("sha1.txt");
        byte[] data = "some data".getBytes(StandardCharsets.UTF_8);
        java.nio.file.Files.write(f.toPath(), data);
        String hash = EncryptionUtilities.fastSHA1(f);
        assertEquals(sha1Hex(data), hash);
    }

    @Test
    public void testFastSHA256_RoundTrip() throws IOException {
        File f = folder.newFile("sha256.txt");
        byte[] data = "another string".getBytes(StandardCharsets.UTF_8);
        java.nio.file.Files.write(f.toPath(), data);
        String hash = EncryptionUtilities.fastSHA256(f);
        assertEquals(sha256Hex(data), hash);
    }

    @Test
    public void testFastSHA512_RoundTrip() throws IOException {
        File f = folder.newFile("sha512.txt");
        byte[] data = "yet another".getBytes(StandardCharsets.UTF_8);
        java.nio.file.Files.write(f.toPath(), data);
        String hash = EncryptionUtilities.fastSHA512(f);
        assertEquals(sha512Hex(data), hash);
    }

    @Test
    public void testCalculateMD5Hash_NullInput() {
        assertNull(EncryptionUtilities.calculateMD5Hash(null));
    }

    @Test
    public void testCalculateMD5Hash_EmptyArray() {
        assertEquals(md5Hex(new byte[0]), EncryptionUtilities.calculateMD5Hash(new byte[0]));
    }

    @Test
    public void testCalculateSHA1Hash_EmptyArray() {
        assertEquals(sha1Hex(new byte[0]), EncryptionUtilities.calculateSHA1Hash(new byte[0]));
    }

    @Test
    public void testCalculateSHA256Hash_EmptyArray() {
        assertEquals(sha256Hex(new byte[0]), EncryptionUtilities.calculateSHA256Hash(new byte[0]));
    }

    @Test
    public void testCalculateSHA512Hash_EmptyArray() {
        assertEquals(sha512Hex(new byte[0]), EncryptionUtilities.calculateSHA512Hash(new byte[0]));
    }

    @Test
    public void testCreateCipherBytes_Length() {
        byte[] keyBytes = EncryptionUtilities.createCipherBytes("mySecretPassword", 128);
        assertEquals(16, keyBytes.length); // 128 bits / 8 = 16 bytes
    }

    @Test
    public void testEncryptDecrypt_StringRoundTrip() {
        String key = "myKey";
        String plain = "The quick brown fox jumps over the lazy dog";
        String encrypted = EncryptionUtilities.encrypt(key, plain);
        assertNotNull(encrypted);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals(plain, decrypted);
    }

    @Test
    public void testEncryptDecrypt_EmptyString() {
        String key = "emptyKey";
        String encrypted = EncryptionUtilities.encrypt(key, "");
        assertNotNull(encrypted);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals("", decrypted);
    }

    @Test
    public void testEncryptBytesDecryptBytes_RoundTrip() {
        String key = "bytesKey";
        byte[] data = "binary \0 data \u00FF".getBytes(StandardCharsets.UTF_8);
        String encryptedHex = EncryptionUtilities.encryptBytes(key, data);
        assertNotNull(encryptedHex);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals(data, decrypted);
    }

    @Test
    public void testCreateAesCipher_WithKeyObject() throws Exception {
        byte[] raw = EncryptionUtilities.createCipherBytes("keyForObject", 128);
        Key secret = new SecretKeySpec(raw, "AES");
        Cipher enc = EncryptionUtilities.createAesCipher(secret, Cipher.ENCRYPT_MODE);
        Cipher dec = EncryptionUtilities.createAesCipher(secret, Cipher.DECRYPT_MODE);
        assertNotNull(enc);
        assertNotNull(dec);
        assertEquals(Cipher.ENCRYPT_MODE, enc.getMode());
        assertEquals(Cipher.DECRYPT_MODE, dec.getMode());
    }

    @Test
    public void testCalculateHash_NullInputReturnsNull() {
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        assertNull(EncryptionUtilities.calculateHash(md, null));
    }

    /** --------------------------- Edge Cases & Exceptions --------------------------- */

    @Test
    public void testGetDigest_UnsupportedAlgorithm() {
        try {
            EncryptionUtilities.getDigest("NON_EXISTENT_ALGO");
            fail("Expected IllegalArgumentException for unsupported algorithm");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("does not exist"));
        }
    }

    @Test
    public void testEncrypt_NullKeyThrowsIllegalState() {
        try {
            EncryptionUtilities.encrypt(null, "data");
            fail("Expected IllegalStateException due to null key");
        } catch (IllegalStateException e) {
            assertThat(e.getCause(), instanceOf(NullPointerException.class));
        }
    }

    @Test
    public void testDecrypt_MalformedHexThrowsIllegalState() {
        String key = "anyKey";
        String badHex = "ZZZZ"; // not valid hex
        try {
            EncryptionUtilities.decrypt(key, badHex);
            fail("Expected IllegalStateException because of malformed hex");
        } catch (IllegalStateException e) {
            // underlying cause can be IllegalArgumentException from ByteUtilities.decode
            assertThat(e.getCause(), instanceOf(RuntimeException.class));
        }
    }

    @Test
    public void testCreateCipherBytes_BitsNotMultipleOfEight() {
        // bitsNeeded not a multiple of 8 should still truncate correctly (e.g., 120 bits -> 15 bytes)
        byte[] keyBytes = EncryptionUtilities.createCipherBytes("oddBits", 120);
        assertEquals(15, keyBytes.length);
    }

    @Test
    public void testEncryptDecrypt_WithDifferentKeysFails() {
        String key1 = "keyOne";
        String key2 = "keyTwo";
        String plain = "secretMessage";
        String encrypted = EncryptionUtilities.encrypt(key1, plain);
        try {
            EncryptionUtilities.decrypt(key2, encrypted);
            fail("Decryption with a different key should fail");
        } catch (IllegalStateException e) {
            // Expected – decryption will throw a BadPaddingException wrapped in IllegalStateException
            assertNotNull(e.getCause());
        }
    }

    /** --------------------------- Helper Methods for Expected Hashes --------------------------- */

    private static String md5Hex(byte[] data) {
        return hexDigest("MD5", data);
    }

    private static String sha1Hex(byte[] data) {
        return hexDigest("SHA-1", data);
    }

    private static String sha256Hex(byte[] data) {
        return hexDigest("SHA-256", data);
    }

    private static String sha512Hex(byte[] data) {
        return hexDigest("SHA-512", data);
    }

    private static String hexDigest(String algorithm, byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance(algorithm);
            md.update(data);
            return ByteUtilities.encode(md.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
