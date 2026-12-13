package com.cedarsoftware.util;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

import static org.junit.Assert.*;

public class EncryptionUtilitiesTest {

    private File tempFile;
    private final byte[] sampleBytes = "The quick brown fox jumps over the lazy dog".getBytes();

    @Before
    public void setUp() throws IOException {
        // create a temporary file with known content
        tempFile = File.createTempFile("EncryptionUtilitiesTest", ".txt");
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write(new String(sampleBytes));
        }
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /* --------------------  File hash methods  -------------------- */

    @Test
    public void testFastMD5MatchesStandardDigest() throws Exception {
        String expected = digestHex("MD5", sampleBytes);
        String actual = EncryptionUtilities.fastMD5(tempFile);
        assertEquals(expected, actual);
    }

    @Test
    public void testFastSHA1MatchesStandardDigest() throws Exception {
        String expected = digestHex("SHA-1", sampleBytes);
        String actual = EncryptionUtilities.fastSHA1(tempFile);
        assertEquals(expected, actual);
    }

    @Test
    public void testFastSHA256MatchesStandardDigest() throws Exception {
        String expected = digestHex("SHA-256", sampleBytes);
        String actual = EncryptionUtilities.fastSHA256(tempFile);
        assertEquals(expected, actual);
    }

    @Test
    public void testFastSHA512MatchesStandardDigest() throws Exception {
        String expected = digestHex("SHA-512", sampleBytes);
        String actual = EncryptionUtilities.fastSHA512(tempFile);
        assertEquals(expected, actual);
    }

    @Test
    public void testFastHashReturnsNullWhenFileNotFound() {
        File nonExistent = new File("nonexistent_file_12345.tmp");
        assertFalse(nonExistent.exists());

        assertNull(EncryptionUtilities.fastMD5(nonExistent));
        assertNull(EncryptionUtilities.fastSHA1(nonExistent));
        assertNull(EncryptionUtilities.fastSHA256(nonExistent));
        assertNull(EncryptionUtilities.fastSHA512(nonExistent));
    }

    @Test
    public void testCalculateFileHashDirectly() throws Exception {
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        try (java.io.FileInputStream fis = new java.io.FileInputStream(tempFile);
             java.nio.channels.FileChannel ch = fis.getChannel()) {
            String hash = EncryptionUtilities.calculateFileHash(ch, md);
            assertEquals(digestHex("MD5", sampleBytes), hash);
        }
    }

    /* --------------------  Byte‑array hash methods  -------------------- */

    @Test
    public void testCalculateMD5Hash() {
        String expected = digestHex("MD5", sampleBytes);
        String actual = EncryptionUtilities.calculateMD5Hash(sampleBytes);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateSHA1Hash() {
        String expected = digestHex("SHA-1", sampleBytes);
        String actual = EncryptionUtilities.calculateSHA1Hash(sampleBytes);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateSHA256Hash() {
        String expected = digestHex("SHA-256", sampleBytes);
        String actual = EncryptionUtilities.calculateSHA256Hash(sampleBytes);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateSHA512Hash() {
        String expected = digestHex("SHA-512", sampleBytes);
        String actual = EncryptionUtilities.calculateSHA512Hash(sampleBytes);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateHashWithNullBytesReturnsNull() {
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        assertNull(EncryptionUtilities.calculateHash(md, null));
    }

    /* --------------------  MessageDigest factory  -------------------- */

    @Test
    public void testGetDigestValidAlgorithm() throws NoSuchAlgorithmException {
        MessageDigest md = EncryptionUtilities.getDigest("MD5");
        assertNotNull(md);
        assertEquals("MD5", md.getAlgorithm());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetDigestInvalidAlgorithmThrows() {
        EncryptionUtilities.getDigest("NON-EXISTENT-ALG");
    }

    /* --------------------  Cipher byte generation  -------------------- */

    @Test
    public void testCreateCipherBytesLengthAndContent() {
        String key = "my secret passphrase";
        byte[] cipherBytes = EncryptionUtilities.createCipherBytes(key, 128);
        assertEquals(16, cipherBytes.length); // 128 bits = 16 bytes

        // The bytes should be the first 16 bytes of the MD5 hex string of the key
        String md5Hex = EncryptionUtilities.calculateMD5Hash(key.getBytes());
        String expected = md5Hex.substring(0, 16);
        assertArrayEquals(expected.getBytes(), cipherBytes);
    }

    /* --------------------  Encryption / Decryption  -------------------- */

    @Test
    public void testEncryptDecryptStringRoundTrip() {
        String key = "encryptionKey123";
        String plain = "Hello, EncryptionUtilities!";

        String encryptedHex = EncryptionUtilities.encrypt(key, plain);
        assertNotNull(encryptedHex);
        assertFalse(encryptedHex.isEmpty());

        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals(plain, decrypted);
    }

    @Test
    public void testEncryptDecryptBytesRoundTrip() {
        String key = "bytesKey456";
        byte[] plainBytes = new byte[]{0, 1, 2, 3, 4, 5, 127, -128, -1};

        String encryptedHex = EncryptionUtilities.encryptBytes(key, plainBytes);
        assertNotNull(encryptedHex);
        assertFalse(encryptedHex.isEmpty());

        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals(plainBytes, decrypted);
    }

    @Test(expected = IllegalStateException.class)
    public void testEncryptWithNullKeyThrowsIllegalStateException() {
        EncryptionUtilities.encrypt(null, "some data");
    }

    @Test(expected = IllegalStateException.class)
    public void testDecryptWithInvalidHexThrowsIllegalStateException() {
        EncryptionUtilities.decrypt("anyKey", "ZZZZ"); // not valid hex
    }

    /* --------------------  Helper method for expected digests -------------------- */

    /**
     * Computes the hex representation of a MessageDigest on the given bytes.
     */
    private static String digestHex(String algorithm, byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance(algorithm);
            md.update(data);
            byte[] digest = md.digest();
            // Convert to hex using the same logic as ByteUtilities.encode (assumed to be hex)
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b & 0xff));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
