package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.After;
import org.junit.Before;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.Key;
import java.util.Arrays;

import static org.junit.Assert.*;

public class EncryptionUtilitiesTest {

    private Path tempFile;

    /** Helper to convert a byte array to a lower‑case hex string (no leading “0x”). */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    @Before
    public void setUp() throws IOException {
        // Create a temporary file with known content for the fast* hash tests
        tempFile = Files.createTempFile("encUtilTest", ".txt");
        Files.write(tempFile, "The quick brown fox jumps over the lazy dog".getBytes("UTF-8"));
    }

    @After
    public void tearDown() throws IOException {
        Files.deleteIfExists(tempFile);
    }

    /* --------------------------------------------------------------
     *  Digest creation helpers
     * -------------------------------------------------------------- */
    @Test
    public void testGetDigestValidAlgorithms() throws NoSuchAlgorithmException {
        MessageDigest md5 = EncryptionUtilities.getDigest("MD5");
        assertEquals("MD5", md5.getAlgorithm());

        MessageDigest sha1 = EncryptionUtilities.getDigest("SHA-1");
        assertEquals("SHA-1", sha1.getAlgorithm());

        MessageDigest sha256 = EncryptionUtilities.getDigest("SHA-256");
        assertEquals("SHA-256", sha256.getAlgorithm());

        MessageDigest sha512 = EncryptionUtilities.getDigest("SHA-512");
        assertEquals("SHA-512", sha512.getAlgorithm());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetDigestInvalidAlgorithm() {
        EncryptionUtilities.getDigest("NON-EXISTENT-ALG");
    }

    /* --------------------------------------------------------------
     *  Byte‑array hash functions
     * -------------------------------------------------------------- */
    @Test
    public void testCalculateMD5Hash() throws Exception {
        byte[] data = "hello world".getBytes("UTF-8");
        String expected = toHex(MessageDigest.getInstance("MD5").digest(data));
        assertEquals(expected, EncryptionUtilities.calculateMD5Hash(data));
    }

    @Test
    public void testCalculateMD5HashNull() {
        assertNull(EncryptionUtilities.calculateMD5Hash(null));
    }

    @Test
    public void testCalculateSHA1Hash() throws Exception {
        byte[] data = "foo bar".getBytes("UTF-8");
        String expected = toHex(MessageDigest.getInstance("SHA-1").digest(data));
        assertEquals(expected, EncryptionUtilities.calculateSHA1Hash(data));
    }

    @Test
    public void testCalculateSHA1HashNull() {
        assertNull(EncryptionUtilities.calculateSHA1Hash(null));
    }

    @Test
    public void testCalculateSHA256Hash() throws Exception {
        byte[] data = "some random data".getBytes("UTF-8");
        String expected = toHex(MessageDigest.getInstance("SHA-256").digest(data));
        assertEquals(expected, EncryptionUtilities.calculateSHA256Hash(data));
    }

    @Test
    public void testCalculateSHA256HashNull() {
        assertNull(EncryptionUtilities.calculateSHA256Hash(null));
    }

    @Test
    public void testCalculateSHA512Hash() throws Exception {
        byte[] data = "another test".getBytes("UTF-8");
        String expected = toHex(MessageDigest.getInstance("SHA-512").digest(data));
        assertEquals(expected, EncryptionUtilities.calculateSHA512Hash(data));
    }

    @Test
    public void testCalculateSHA512HashNull() {
        assertNull(EncryptionUtilities.calculateSHA512Hash(null));
    }

    /* --------------------------------------------------------------
     *  calculateHash (generic helper)
     * -------------------------------------------------------------- */
    @Test
    public void testCalculateHashGeneric() throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] payload = "payload".getBytes("UTF-8");
        String expected = toHex(md.digest(payload));
        // Need a fresh MessageDigest for the method call because calculateHash updates the digest.
        MessageDigest fresh = MessageDigest.getInstance("SHA-256");
        assertEquals(expected, EncryptionUtilities.calculateHash(fresh, payload));
    }

    @Test
    public void testCalculateHashNullInput() throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        assertNull(EncryptionUtilities.calculateHash(md, null));
    }

    /* --------------------------------------------------------------
     *  File‑hashing methods (fastMD5, fastSHA1, fastSHA256, fastSHA512)
     * -------------------------------------------------------------- */
    @Test
    public void testFastMD5() throws Exception {
        String expected = toHex(MessageDigest.getInstance("MD5")
                .digest(Files.readAllBytes(tempFile)));
        assertEquals(expected, EncryptionUtilities.fastMD5(tempFile.toFile()));
    }

    @Test
    public void testFastSHA1() throws Exception {
        String expected = toHex(MessageDigest.getInstance("SHA-1")
                .digest(Files.readAllBytes(tempFile)));
        assertEquals(expected, EncryptionUtilities.fastSHA1(tempFile.toFile()));
    }

    @Test
    public void testFastSHA256() throws Exception {
        String expected = toHex(MessageDigest.getInstance("SHA-256")
                .digest(Files.readAllBytes(tempFile)));
        assertEquals(expected, EncryptionUtilities.fastSHA256(tempFile.toFile()));
    }

    @Test
    public void testFastSHA512() throws Exception {
        String expected = toHex(MessageDigest.getInstance("SHA-512")
                .digest(Files.readAllBytes(tempFile)));
        assertEquals(expected, EncryptionUtilities.fastSHA512(tempFile.toFile()));
    }

    @Test
    public void testFastHashFileNotFound() {
        File missing = new File("nonexistent_file_12345.tmp");
        assertNull(EncryptionUtilities.fastMD5(missing));
        assertNull(EncryptionUtilities.fastSHA1(missing));
        assertNull(EncryptionUtilities.fastSHA256(missing));
        assertNull(EncryptionUtilities.fastSHA512(missing));
    }

    /* --------------------------------------------------------------
     *  calculateFileHash (direct channel)
     * -------------------------------------------------------------- */
    @Test
    public void testCalculateFileHash() throws Exception {
        try (FileChannel channel = FileChannel.open(tempFile)) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            String expected = toHex(md.digest(Files.readAllBytes(tempFile)));
            String actual = EncryptionUtilities.calculateFileHash(channel, MessageDigest.getInstance("SHA-256"));
            assertEquals(expected, actual);
        }
    }

    /* --------------------------------------------------------------
     *  calculateStreamHash (using a ByteArrayInputStream)
     * -------------------------------------------------------------- */
    @Test
    public void testCalculateStreamHash() throws Exception {
        byte[] data = "stream data for hashing".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        MessageDigest md = MessageDigest.getInstance("MD5");
        String expected = toHex(md.digest(data));

        // Use reflection to invoke the private method calculateStreamHash
        java.lang.reflect.Method method = EncryptionUtilities.class
                .getDeclaredMethod("calculateStreamHash", InputStream.class, MessageDigest.class);
        method.setAccessible(true);
        String actual = (String) method.invoke(null, in, MessageDigest.getInstance("MD5"));
        assertEquals(expected, actual);
    }

    /* --------------------------------------------------------------
     *  createCipherBytes
     * -------------------------------------------------------------- */
    @Test
    public void testCreateCipherBytesLength() {
        byte[] cipherBytes = EncryptionUtilities.createCipherBytes("myPassword", 128);
        // 128 bits = 16 bytes
        assertEquals(16, cipherBytes.length);
        // Ensure the bytes are ASCII (UTF‑8) characters from the MD5 hex string
        for (byte b : cipherBytes) {
            assertTrue(b >= 0x30 && b <= 0x7a); // rough check (hex chars)
        }
    }

    /* --------------------------------------------------------------
     *  AES cipher creation and round‑trip encryption/decryption
     * -------------------------------------------------------------- */
    @Test
    public void testAesEncryptionDecryptionRoundTrip() {
        String key = "secretKey";
        String plaintext = "The quick brown fox jumps over the lazy dog";

        String encryptedHex = EncryptionUtilities.encrypt(key, plaintext);
        assertNotNull(encryptedHex);
        assertFalse(encryptedHex.isEmpty());

        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals(plaintext, decrypted);
    }

    @Test
    public void testAesEncryptionDecryptionEmptyString() {
        String key = "anotherKey";
        String plaintext = "";

        String encryptedHex = EncryptionUtilities.encrypt(key, plaintext);
        assertNotNull(encryptedHex);
        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals(plaintext, decrypted);
    }

    @Test
    public void testEncryptBytesDecryptBytesRoundTrip() {
        String key = "binaryKey";
        byte[] original = new byte[256];
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) i;
        }

        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        assertNotNull(encryptedHex);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals(original, decrypted);
    }

    /* --------------------------------------------------------------
     *  createAesCipher overloads (ensure they produce compatible ciphers)
     * -------------------------------------------------------------- */
    @Test
    public void testCreateAesCipherWithKeyObjectAndMode() throws Exception {
        // Create a SecretKeySpec manually using the same derivation logic
        byte[] keyBytes = EncryptionUtilities.createCipherBytes("myKey", 128);
        Key secretKey = new javax.crypto.spec.SecretKeySpec(keyBytes, "AES");

        Cipher encCipher = EncryptionUtilities.createAesCipher(secretKey, Cipher.ENCRYPT_MODE);
        Cipher decCipher = EncryptionUtilities.createAesCipher(secretKey, Cipher.DECRYPT_MODE);

        byte[] data = "sample data".getBytes("UTF-8");
        byte[] encrypted = encCipher.doFinal(data);
        byte[] decrypted = decCipher.doFinal(encrypted);
        assertArrayEquals(data, decrypted);
    }

    /* --------------------------------------------------------------
     *  verify that encrypt/decrypt throw IllegalStateException on bad input
     * -------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void testDecryptWithInvalidHexThrowsException() {
        EncryptionUtilities.decrypt("anyKey", "ZZZZ"); // not valid hex -> decode will fail
    }

    @Test(expected = IllegalStateException.class)
    public void testDecryptBytesWithInvalidHexThrowsException() {
        EncryptionUtilities.decryptBytes("anyKey", "12345G"); // invalid hex character
    }

}
