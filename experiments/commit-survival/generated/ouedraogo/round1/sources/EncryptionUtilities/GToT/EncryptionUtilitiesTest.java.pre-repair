package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.crypto.Cipher;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

import static org.junit.Assert.*;

public class EncryptionUtilitiesTest {

    /* --------------------------------------------------------------------- */
    /*  Test data shared by many test cases                                 */
    /* --------------------------------------------------------------------- */
    private static final String TEST_STRING = "The quick brown fox jumps over the lazy dog";
    private static final byte[] TEST_BYTES = TEST_STRING.getBytes(java.nio.charset.StandardCharsets.UTF_8);
    private File tempFile;

    @Before
    public void setUp() throws IOException {
        // Create a temporary file containing TEST_BYTES
        tempFile = File.createTempFile("encUtilTest", ".txt");
        try (FileOutputStream out = new FileOutputStream(tempFile)) {
            out.write(TEST_BYTES);
        }
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Helper methods to compute expected digests                           */
    /* --------------------------------------------------------------------- */
    private static String md5Hex(byte[] data) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        return ByteUtilities.encode(md.digest(data));
    }

    private static String sha1Hex(byte[] data) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        return ByteUtilities.encode(md.digest(data));
    }

    private static String sha256Hex(byte[] data) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        return ByteUtilities.encode(md.digest(data));
    }

    private static String sha512Hex(byte[] data) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        return ByteUtilities.encode(md.digest(data));
    }

    /* --------------------------------------------------------------------- */
    /*  1. fastMD5, fastSHA1, fastSHA256, fastSHA512                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFastMD5() throws Exception {
        String expected = md5Hex(TEST_BYTES);
        String actual = EncryptionUtilities.fastMD5(tempFile);
        assertEquals(expected, actual);
    }

    @Test
    public void testFastSHA1() throws Exception {
        String expected = sha1Hex(TEST_BYTES);
        String actual = EncryptionUtilities.fastSHA1(tempFile);
        assertEquals(expected, actual);
    }

    @Test
    public void testFastSHA256() throws Exception {
        String expected = sha256Hex(TEST_BYTES);
        String actual = EncryptionUtilities.fastSHA256(tempFile);
        assertEquals(expected, actual);
    }

    @Test
    public void testFastSHA512() throws Exception {
        String expected = sha512Hex(TEST_BYTES);
        String actual = EncryptionUtilities.fastSHA512(tempFile);
        assertEquals(expected, actual);
    }

    @Test
    public void testFastHashFileNotFoundReturnsNull() {
        File missing = new File("nonexistent_file_12345.tmp");
        assertFalse(missing.exists());
        assertNull(EncryptionUtilities.fastMD5(missing));
        assertNull(EncryptionUtilities.fastSHA1(missing));
        assertNull(EncryptionUtilities.fastSHA256(missing));
        assertNull(EncryptionUtilities.fastSHA512(missing));
    }

    @Test(expected = NullPointerException.class)
    public void testFastMD5_NullFileThrowsNPE() {
        EncryptionUtilities.fastMD5(null);
    }

    /* --------------------------------------------------------------------- */
    /*  2. calculateFileHash (direct usage)                                  */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCalculateFileHash() throws Exception {
        try (FileChannel channel = new java.io.RandomAccessFile(tempFile, "r").getChannel()) {
            MessageDigest md = MessageDigest.getInstance("MD5");
            String expected = ByteUtilities.encode(md.digest(TEST_BYTES));
            String actual = EncryptionUtilities.calculateFileHash(channel, md);
            assertEquals(expected, actual);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  3. calculateMD5Hash / calculateSHA*Hash                               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCalculateMD5Hash() throws Exception {
        String expected = md5Hex(TEST_BYTES);
        String actual = EncryptionUtilities.calculateMD5Hash(TEST_BYTES);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateSHA1Hash() throws Exception {
        String expected = sha1Hex(TEST_BYTES);
        String actual = EncryptionUtilities.calculateSHA1Hash(TEST_BYTES);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateSHA256Hash() throws Exception {
        String expected = sha256Hex(TEST_BYTES);
        String actual = EncryptionUtilities.calculateSHA256Hash(TEST_BYTES);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateSHA512Hash() throws Exception {
        String expected = sha512Hex(TEST_BYTES);
        String actual = EncryptionUtilities.calculateSHA512Hash(TEST_BYTES);
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------------- */
    /*  4. getDigest – valid and invalid algorithm                           */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetDigestValid() {
        MessageDigest md = EncryptionUtilities.getDigest("MD5");
        assertNotNull(md);
        assertEquals("MD5", md.getAlgorithm());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetDigestInvalid() {
        EncryptionUtilities.getDigest("NON-EXISTENT-ALG");
    }

    @Test
    public void testGetSpecificDigestHelpers() {
        assertNotNull(EncryptionUtilities.getMD5Digest());
        assertNotNull(EncryptionUtilities.getSHA1Digest());
        assertNotNull(EncryptionUtilities.getSHA256Digest());
        assertNotNull(EncryptionUtilities.getSHA512Digest());
    }

    /* --------------------------------------------------------------------- */
    /*  5. createCipherBytes – length and deterministic output               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCreateCipherBytesLength() {
        byte[] cipherBytes = EncryptionUtilities.createCipherBytes("mySecretKey", 128);
        assertEquals(16, cipherBytes.length); // 128 bits / 8 = 16 bytes
    }

    @Test
    public void testCreateCipherBytesDeterministic() {
        byte[] first = EncryptionUtilities.createCipherBytes("sameKey", 128);
        byte[] second = EncryptionUtilities.createCipherBytes("sameKey", 128);
        assertArrayEquals(first, second);
    }

    /* --------------------------------------------------------------------- */
    /*  6. createAesCipher (key & mode) – basic functional test             */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCreateAesEncryptionAndDecryptionCipherRoundTrip() throws Exception {
        Cipher enc = EncryptionUtilities.createAesEncryptionCipher("key123");
        Cipher dec = EncryptionUtilities.createAesDecryptionCipher("key123");

        byte[] encrypted = enc.doFinal(TEST_BYTES);
        byte[] decrypted = dec.doFinal(encrypted);
        assertArrayEquals(TEST_BYTES, decrypted);
    }

    @Test(expected = IllegalStateException.class)
    public void testCreateAesCipherWithNullKeyThrows() throws Exception {
        // Passing null will cause NPE inside createCipherBytes, which is wrapped as IllegalStateException by encrypt()
        EncryptionUtilities.encrypt(null, TEST_STRING);
    }

    /* --------------------------------------------------------------------- */
    /*  7. encrypt / encryptBytes / decrypt / decryptBytes – round‑trip       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testEncryptDecryptRoundTrip() {
        String key = "superSecret";
        String encryptedHex = EncryptionUtilities.encrypt(key, TEST_STRING);
        assertNotNull(encryptedHex);
        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals(TEST_STRING, decrypted);
    }

    @Test
    public void testEncryptBytesDecryptBytesRoundTrip() {
        String key = "anotherSecret";
        String encryptedHex = EncryptionUtilities.encryptBytes(key, TEST_BYTES);
        assertNotNull(encryptedHex);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals(TEST_BYTES, decrypted);
    }

    @Test
    public void testEncryptEmptyStringAndDecrypt() {
        String key = "emptyKey";
        String encryptedHex = EncryptionUtilities.encrypt(key, "");
        assertNotNull(encryptedHex);
        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals("", decrypted);
    }

    @Test
    public void testEncryptBytesEmptyAndDecryptBytes() {
        String key = "emptyKey";
        String encryptedHex = EncryptionUtilities.encryptBytes(key, new byte[0]);
        assertNotNull(encryptedHex);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals(new byte[0], decrypted);
    }

    /* --------------------------------------------------------------------- */
    /*  8. calculateHash – null handling and normal operation                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testCalculateHashNormal() throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        String expected = md5Hex(TEST_BYTES);
        String actual = EncryptionUtilities.calculateHash(md, TEST_BYTES);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateHashNullBytesReturnsNull() throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        assertNull(EncryptionUtilities.calculateHash(md, null));
    }

    /* --------------------------------------------------------------------- */
    /*  9. Edge cases for file‑based fast hash methods (empty file)          */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFastHashOnEmptyFile() throws IOException, NoSuchAlgorithmException {
        File empty = File.createTempFile("empty", ".tmp");
        empty.deleteOnExit();

        // Ensure file is truly empty
        try (FileOutputStream out = new FileOutputStream(empty)) {
            out.write(new byte[0]);
        }

        String md5 = EncryptionUtilities.fastMD5(empty);
        String expectedMd5 = md5Hex(new byte[0]);
        assertEquals(expectedMd5, md5);
    }
}
