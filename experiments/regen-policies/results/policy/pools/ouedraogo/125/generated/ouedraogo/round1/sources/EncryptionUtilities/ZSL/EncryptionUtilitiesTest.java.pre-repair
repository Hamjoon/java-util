package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/**
 * Comprehensive JUnit‑4 test suite for {@link EncryptionUtilities}.
 * Covers:
 * <ul>
 *   <li>File hash helpers (fastMD5, fastSHA1, fastSHA256, fastSHA512)</li>
 *   <li>Byte‑array hash helpers (calculateMD5Hash, calculateSHA1Hash, calculateSHA256Hash, calculateSHA512Hash)</li>
 *   <li>Digest factory methods (getDigest, getMD5Digest, …)</li>
 *   <li>Key generation (createCipherBytes)</li>
 *   <li>AES cipher creation and round‑trip encryption/decryption (encrypt / decrypt, encryptBytes / decryptBytes)</li>
 *   <li>Utility method calculateHash (null handling)</li>
 * </ul>
 */
public class EncryptionUtilitiesTest {

    // ----------------------------------------------------------------------
    // Helper utilities used only by the test suite
    // ----------------------------------------------------------------------
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

    private static File createTempFileWithContent(String content) throws IOException {
        File tmp = Files.createTempFile("encUtilTest", ".txt").toFile();
        tmp.deleteOnExit();
        Files.write(tmp.toPath(), content.getBytes(StandardCharsets.UTF_8));
        return tmp;
    }

    // ----------------------------------------------------------------------
    // Digest factory tests
    // ----------------------------------------------------------------------
    @Test
    public void testGetDigestValidAlgorithms() throws Exception {
        MessageDigest md5 = EncryptionUtilities.getDigest("MD5");
        assertNotNull(md5);
        assertEquals("MD5", md5.getAlgorithm());

        MessageDigest sha1 = EncryptionUtilities.getDigest("SHA-1");
        assertNotNull(sha1);
        assertEquals("SHA-1", sha1.getAlgorithm());

        MessageDigest sha256 = EncryptionUtilities.getDigest("SHA-256");
        assertNotNull(sha256);
        assertEquals("SHA-256", sha256.getAlgorithm());

        MessageDigest sha512 = EncryptionUtilities.getDigest("SHA-512");
        assertNotNull(sha512);
        assertEquals("SHA-512", sha512.getAlgorithm());
    }

    @Test
    public void testGetDigestInvalidAlgorithmThrows() {
        try {
            EncryptionUtilities.getDigest("NON_EXISTENT_ALGO");
            fail("Expected IllegalArgumentException for unknown algorithm");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("NON_EXISTENT_ALGO"));
        }
    }

    @Test
    public void testConvenientDigestMethods() {
        assertEquals("MD5", EncryptionUtilities.getMD5Digest().getAlgorithm());
        assertEquals("SHA-1", EncryptionUtilities.getSHA1Digest().getAlgorithm());
        assertEquals("SHA-256", EncryptionUtilities.getSHA256Digest().getAlgorithm());
        assertEquals("SHA-512", EncryptionUtilities.getSHA512Digest().getAlgorithm());
    }

    // ----------------------------------------------------------------------
    // Byte‑array hash tests
    // ----------------------------------------------------------------------
    @Test
    public void testCalculateMD5Hash() throws Exception {
        byte[] data = "The quick brown fox".getBytes(StandardCharsets.UTF_8);
        String expected = bytesToHex(MessageDigest.getInstance("MD5").digest(data));
        assertEquals(expected, EncryptionUtilities.calculateMD5Hash(data));
    }

    @Test
    public void testCalculateSHA1Hash() throws Exception {
        byte[] data = "jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        String expected = bytesToHex(MessageDigest.getInstance("SHA-1").digest(data));
        assertEquals(expected, EncryptionUtilities.calculateSHA1Hash(data));
    }

    @Test
    public void testCalculateSHA256Hash() throws Exception {
        byte[] data = "Hello, World!".getBytes(StandardCharsets.UTF_8);
        String expected = bytesToHex(MessageDigest.getInstance("SHA-256").digest(data));
        assertEquals(expected, EncryptionUtilities.calculateSHA256Hash(data));
    }

    @Test
    public void testCalculateSHA512Hash() throws Exception {
        byte[] data = "Lorem ipsum dolor sit amet".getBytes(StandardCharsets.UTF_8);
        String expected = bytesToHex(MessageDigest.getInstance("SHA-512").digest(data));
        assertEquals(expected, EncryptionUtilities.calculateSHA512Hash(data));
    }

    @Test
    public void testCalculateHashNullInputReturnsNull() {
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        assertNull(EncryptionUtilities.calculateHash(md, null));
    }

    // ----------------------------------------------------------------------
    // File hash tests (fastMD5, fastSHA1, fastSHA256, fastSHA512)
    // ----------------------------------------------------------------------
    @Test
    public void testFastMD5AndFastSHA1OnRealFile() throws Exception {
        File file = createTempFileWithContent("Sample content for hashing");
        // Expected MD5
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        byte[] fileBytes = Files.readAllBytes(file.toPath());
        String expectedMD5 = bytesToHex(md5.digest(fileBytes));
        assertEquals(expectedMD5, EncryptionUtilities.fastMD5(file));

        // Expected SHA‑1
        MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
        String expectedSHA1 = bytesToHex(sha1.digest(fileBytes));
        assertEquals(expectedSHA1, EncryptionUtilities.fastSHA1(file));
    }

    @Test
    public void testFastSHA256AndFastSHA512OnRealFile() throws Exception {
        File file = createTempFileWithContent("Another file content for SHA‑256/512 testing");
        byte[] fileBytes = Files.readAllBytes(file.toPath());

        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        String expectedSHA256 = bytesToHex(sha256.digest(fileBytes));
        assertEquals(expectedSHA256, EncryptionUtilities.fastSHA256(file));

        MessageDigest sha512 = MessageDigest.getInstance("SHA-512");
        String expectedSHA512 = bytesToHex(sha512.digest(fileBytes));
        assertEquals(expectedSHA512, EncryptionUtilities.fastSHA512(file));
    }

    @Test
    public void testFastHashMethodsReturnNullForMissingFile() {
        File nonExistent = new File("this_file_should_not_exist_12345.tmp");
        assertFalse(nonExistent.exists());

        assertNull(EncryptionUtilities.fastMD5(nonExistent));
        assertNull(EncryptionUtilities.fastSHA1(nonExistent));
        assertNull(EncryptionUtilities.fastSHA256(nonExistent));
        assertNull(EncryptionUtilities.fastSHA512(nonExistent));
    }

    // ----------------------------------------------------------------------
    // Cipher / encryption tests
    // ----------------------------------------------------------------------
    @Test
    public void testCreateCipherBytesLength() {
        String password = "mySecretPassword";
        byte[] key128 = EncryptionUtilities.createCipherBytes(password, 128);
        assertEquals(16, key128.length); // 128 bits = 16 bytes

        byte[] key192 = EncryptionUtilities.createCipherBytes(password, 192);
        assertEquals(24, key192.length); // 192 bits = 24 bytes

        byte[] key256 = EncryptionUtilities.createCipherBytes(password, 256);
        assertEquals(32, key256.length); // 256 bits = 32 bytes
    }

    @Test
    public void testEncryptDecryptStringRoundTrip() {
        String key = "myPassword";
        String plain = "Sensitive data with emojis 🚀 and accents éèê";

        String encryptedHex = EncryptionUtilities.encrypt(key, plain);
        assertNotNull(encryptedHex);
        // Encrypted data should be different from plaintext (hex vs plain)
        assertNotEquals(plain, encryptedHex);

        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals(plain, decrypted);
    }

    @Test
    public void testEncryptDecryptBytesRoundTrip() {
        String key = "anotherKey";
        byte[] plainBytes = new byte[256];
        for (int i = 0; i < plainBytes.length; i++) {
            plainBytes[i] = (byte) i;
        }

        String encryptedHex = EncryptionUtilities.encryptBytes(key, plainBytes);
        assertNotNull(encryptedHex);

        byte[] decryptedBytes = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals(plainBytes, decryptedBytes);
    }

    @Test
    public void testEncryptDecryptConsistencyBetweenStringAndBytesMethods() {
        String key = "consistentKey";
        String message = "The quick brown fox jumps over the lazy dog";

        // Encrypt via string API
        String encryptedFromString = EncryptionUtilities.encrypt(key, message);
        // Decrypt via bytes API (decode the hex then decrypt)
        byte[] decryptedBytes = EncryptionUtilities.decryptBytes(key, encryptedFromString);
        String roundTrip = new String(decryptedBytes, StandardCharsets.UTF_8);

        assertEquals(message, roundTrip);
    }

    @Test
    public void testCreateAesCipherEncryptionAndDecryptionModes() throws Exception {
        String key = "cipherTestKey";
        Cipher enc = EncryptionUtilities.createAesEncryptionCipher(key);
        Cipher dec = EncryptionUtilities.createAesDecryptionCipher(key);

        assertEquals(Cipher.ENCRYPT_MODE, enc.getMode());
        assertEquals(Cipher.DECRYPT_MODE, dec.getMode());

        // Ensure both ciphers are initialized with the same IV (derived from key)
        byte[] ivEnc = ((IvParameterSpec) enc.getParameters().getParameterSpec(IvParameterSpec.class)).getIV();
        byte[] ivDec = ((IvParameterSpec) dec.getParameters().getParameterSpec(IvParameterSpec.class)).getIV();
        assertArrayEquals(ivEnc, ivDec);
    }

    // ----------------------------------------------------------------------
    // calculateFileHash direct test (used internally by fast* methods)
    // ----------------------------------------------------------------------
    @Test
    public void testCalculateFileHashDirectlyMatchesFastMD5() throws Exception {
        File file = createTempFileWithContent("Direct file hash test content");
        try (FileInputStream fis = new FileInputStream(file)) {
            java.nio.channels.FileChannel channel = fis.getChannel();
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            String expected = EncryptionUtilities.calculateFileHash(channel, md5);
            // fastMD5 uses the same logic internally, so the results must match
            String fastResult = EncryptionUtilities.fastMD5(file);
            assertEquals(expected, fastResult);
        }
    }

    // ----------------------------------------------------------------------
    // Edge cases for encrypt/decrypt error handling
    // ----------------------------------------------------------------------
    @Test
    public void testDecryptWithInvalidHexThrowsIllegalStateException() {
        try {
            EncryptionUtilities.decrypt("key", "ZZZZ"); // not valid hex
            fail("Expected IllegalStateException due to decoding error");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("decrypting"));
        }
    }

    @Test
    public void testEncryptWithNullKeyThrowsIllegalStateException() {
        try {
            EncryptionUtilities.encrypt(null, "data");
            fail("Expected IllegalStateException because key is null");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("encrypting"));
        }
    }
}
