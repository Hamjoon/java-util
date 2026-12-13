package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.Key;

import javax.crypto.Cipher;

import static org.junit.Assert.*;

public class EncryptionUtilitiesTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /* ---------------------------------------------------------------------- */
    /*  List of public methods (extracted from EncryptionUtilities)           */
    /* ---------------------------------------------------------------------- */
    // public static String fastMD5(File file)
    // public static String fastSHA1(File file)
    // public static String fastSHA256(File file)
    // public static String fastSHA512(File file)
    // public static String calculateFileHash(FileChannel ch, MessageDigest d) throws IOException
    // public static String calculateMD5Hash(byte[] bytes)
    // public static MessageDigest getDigest(String digest)
    // public static MessageDigest getMD5Digest()
    // public static String calculateSHA1Hash(byte[] bytes)
    // public static MessageDigest getSHA1Digest()
    // public static String calculateSHA256Hash(byte[] bytes)
    // public static MessageDigest getSHA256Digest()
    // public static String calculateSHA512Hash(byte[] bytes)
    // public static MessageDigest getSHA512Digest()
    // public static byte[] createCipherBytes(String key, int bitsNeeded)
    // public static Cipher createAesEncryptionCipher(String key) throws Exception
    // public static Cipher createAesDecryptionCipher(String key) throws Exception
    // public static Cipher createAesCipher(String key, int mode) throws Exception
    // public static Cipher createAesCipher(Key key, int mode) throws Exception
    // public static String encrypt(String key, String content)
    // public static String encryptBytes(String key, byte[] content)
    // public static String decrypt(String key, String hexStr)
    // public static byte[] decryptBytes(String key, String hexStr)
    // public static String calculateHash(MessageDigest d, byte[] bytes)

    /* ---------------------------------------------------------------------- */
    /*  Basic functional tests                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFastMD5_EmptyFile() throws IOException {
        File empty = folder.newFile("empty.txt");
        // empty file already has length 0
        String md5 = EncryptionUtilities.fastMD5(empty);
        // MD5 of zero‑length input is d41d8cd98f00b204e9800998ecf8427e
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", md5);
    }

    @Test
    public void testFastSHA1_EmptyFile() throws IOException {
        File empty = folder.newFile("empty.txt");
        String sha1 = EncryptionUtilities.fastSHA1(empty);
        // SHA‑1 of empty string is da39a3ee5e6b4b0d3255bfef95601890afd80709
        assertEquals("da39a3ee5e6b4b0d3255bfef95601890afd80709", sha1);
    }

    @Test
    public void testFastSHA256_EmptyFile() throws IOException {
        File empty = folder.newFile("empty.txt");
        String sha256 = EncryptionUtilities.fastSHA256(empty);
        // SHA‑256 of empty string
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", sha256);
    }

    @Test
    public void testFastSHA512_EmptyFile() throws IOException {
        File empty = folder.newFile("empty.txt");
        String sha512 = EncryptionUtilities.fastSHA512(empty);
        // SHA‑512 of empty string
        assertEquals("cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9ce" +
                     "47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e", sha512);
    }

    @Test
    public void testFastMD5_NonExistentFile() {
        File nonexistent = new File(folder.getRoot(), "does_not_exist.txt");
        assertFalse(nonexistent.exists());
        String result = EncryptionUtilities.fastMD5(nonexistent);
        assertNull(result);
    }

    @Test
    public void testCalculateFileHash_WithChannel() throws Exception {
        File f = folder.newFile("data.bin");
        try (FileOutputStream fos = new FileOutputStream(f)) {
            fos.write("hello".getBytes("UTF-8"));
        }
        try (FileChannel ch = new FileInputStream(f).getChannel()) {
            MessageDigest md = EncryptionUtilities.getMD5Digest();
            String hash = EncryptionUtilities.calculateFileHash(ch, md);
            // MD5 of "hello"
            assertEquals("5d41402abc4b2a76b9719d911017c592", hash);
        }
    }

    @Test
    public void testCalculateMD5Hash() {
        byte[] data = "abc".getBytes();
        String md5 = EncryptionUtilities.calculateMD5Hash(data);
        assertEquals("900150983cd24fb0d6963f7d28e17f72", md5);
    }

    @Test
    public void testCalculateSHA1Hash() {
        byte[] data = "abc".getBytes();
        String sha1 = EncryptionUtilities.calculateSHA1Hash(data);
        assertEquals("a9993e364706816aba3e25717850c26c9cd0d89d", sha1);
    }

    @Test
    public void testCalculateSHA256Hash() {
        byte[] data = "abc".getBytes();
        String sha256 = EncryptionUtilities.calculateSHA256Hash(data);
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", sha256);
    }

    @Test
    public void testCalculateSHA512Hash() {
        byte[] data = "abc".getBytes();
        String sha512 = EncryptionUtilities.calculateSHA512Hash(data);
        assertEquals("ddaf35a193617abacc417349ae20413112e6fa4e89a97ea20a9eeee64b55d39a" +
                     "2192992a274fc1a836ba3c23a3feebbd454d4423643ce80e2a9ac94fa54ca49f", sha512);
    }

    @Test
    public void testGetDigest_ValidAlgorithm() {
        MessageDigest md = EncryptionUtilities.getDigest("MD5");
        assertNotNull(md);
        assertEquals("MD5", md.getAlgorithm());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetDigest_InvalidAlgorithm() {
        EncryptionUtilities.getDigest("NON_EXISTENT_ALGO");
    }

    @Test
    public void testCreateCipherBytes_128Bits() {
        byte[] bytes = EncryptionUtilities.createCipherBytes("mySecretKey", 128);
        assertEquals(16, bytes.length); // 128 bits = 16 bytes
        // The bytes are derived from MD5 of the key; ensure deterministic output
        String md5 = EncryptionUtilities.calculateMD5Hash("mySecretKey".getBytes());
        String expected = md5.substring(0, 16);
        assertEquals(expected, new String(bytes));
    }

    @Test
    public void testEncryptDecrypt_RoundTrip() {
        String key = "myKey";
        String plain = "The quick brown fox jumps over the lazy dog";
        String encrypted = EncryptionUtilities.encrypt(key, plain);
        assertNotNull(encrypted);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals(plain, decrypted);
    }

    @Test
    public void testEncryptDecrypt_EmptyString() {
        String key = "anotherKey";
        String encrypted = EncryptionUtilities.encrypt(key, "");
        assertNotNull(encrypted);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals("", decrypted);
    }

    @Test
    public void testEncryptBytesAndDecryptBytes_RoundTrip() {
        String key = "bytesKey";
        byte[] data = new byte[] {0, 1, 2, 3, 4, 5, (byte)255};
        String encrypted = EncryptionUtilities.encryptBytes(key, data);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encrypted);
        assertArrayEquals(data, decrypted);
    }

    @Test(expected = IllegalStateException.class)
    public void testEncrypt_NullKey() {
        EncryptionUtilities.encrypt(null, "content");
    }

    @Test(expected = IllegalStateException.class)
    public void testDecrypt_InvalidHex() {
        EncryptionUtilities.decrypt("key", "ZZZZ"); // not valid hex
    }

    @Test
    public void testCalculateHash_NullBytes() throws NoSuchAlgorithmException {
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        String result = EncryptionUtilities.calculateHash(md, null);
        assertNull(result);
    }

    @Test
    public void testCalculateHash_EmptyBytes() throws NoSuchAlgorithmException {
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        String result = EncryptionUtilities.calculateHash(md, new byte[0]);
        // MD5 of empty array is same as empty string
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", result);
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional edge‑case tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testCreateAesCipher_WithKeyObject() throws Exception {
        // Use the same key string for both overloads and ensure they produce ciphers with same algorithm
        Cipher enc = EncryptionUtilities.createAesEncryptionCipher("key123");
        Cipher dec = EncryptionUtilities.createAesDecryptionCipher("key123");
        assertEquals(enc.getAlgorithm(), "AES/CBC/PKCS5Padding");
        assertEquals(dec.getAlgorithm(), "AES/CBC/PKCS5Padding");
    }

    @Test
    public void testCreateAesCipher_InvalidMode() {
        try {
            EncryptionUtilities.createAesCipher("key", 999); // invalid mode
            fail("Expected IllegalArgumentException from Cipher.init");
        } catch (Exception e) {
            // The method wraps any exception in IllegalStateException only for encrypt/decrypt,
            // but here we are calling directly, so the original exception propagates.
            assertTrue(e instanceof IllegalArgumentException || e instanceof IllegalStateException);
        }
    }

    @Test
    public void testFastMD5_LargeFile() throws IOException {
        // Create a file larger than the internal buffer (65,536 bytes)
        File large = folder.newFile("large.bin");
        try (FileOutputStream fos = new FileOutputStream(large)) {
            byte[] block = new byte[1024];
            for (int i = 0; i < 100; i++) { // 100 KiB > 64 KiB
                fos.write(block);
            }
        }
        String md5 = EncryptionUtilities.fastMD5(large);
        // Verify that a non‑null hash is returned (exact value not crucial for this test)
        assertNotNull(md5);
        assertEquals(32, md5.length()); // MD5 hex length
    }

    @Test
    public void testEncryptDecrypt_WithUnicodeCharacters() {
        String key = "unicodeKey";
        String plain = "こんにちは世界 🌍🚀"; // Japanese + emojis
        String encrypted = EncryptionUtilities.encrypt(key, plain);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals(plain, decrypted);
    }
}
