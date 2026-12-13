package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/**
 * Comprehensive JUnit‑4 test suite for {@link EncryptionUtilities}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>All fast‑hash methods (MD5, SHA‑1, SHA‑256, SHA‑512) for existing and missing files.</li>
 *   <li>Byte‑array hash calculations and the generic {@code calculateHash} helper.</li>
 *   <li>Invalid algorithm handling for {@code getDigest}.</li>
 *   <li>Key derivation via {@code createCipherBytes}.</li>
 *   <li>AES encryption/decryption for both {@code String} and {@code byte[]} payloads.</li>
 *   <li>Exception paths for encryption/decryption (null key, malformed hex).</li>
 * </ul>
 * </p>
 *
 * <p>All temporary files are created in the default temporary‑directory and are
 * deleted on JVM exit.</p>
 */
public class EncryptionUtilitiesTest {

    // -----------------------------------------------------------------------
    // Helper methods for the test suite
    // -----------------------------------------------------------------------

    /** Returns the hexadecimal representation of the digest of {@code data} using the supplied algorithm. */
    private static String digestHex(String algorithm, byte[] data) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance(algorithm);
        md.update(data);
        return ByteUtilities.encode(md.digest());
    }

    /** Writes {@code content} to a temporary file and returns the {@code File}. */
    private static File writeTempFile(String content) throws IOException {
        File tmp = File.createTempFile("EncryptionUtilitiesTest", ".tmp");
        tmp.deleteOnExit();
        Files.write(tmp.toPath(), content.getBytes(StandardCharsets.UTF_8));
        return tmp;
    }

    // -----------------------------------------------------------------------
    // Fast hash methods – normal file
    // -----------------------------------------------------------------------

    @Test
    public void testFastMD5_HashMatchesMessageDigest() throws Exception {
        File f = writeTempFile("The quick brown fox jumps over the lazy dog");
        String expected = digestHex("MD5", Files.readAllBytes(f.toPath()));
        String actual = EncryptionUtilities.fastMD5(f);
        assertEquals(expected, actual);
    }

    @Test
    public void testFastSHA1_HashMatchesMessageDigest() throws Exception {
        File f = writeTempFile("Hello World");
        String expected = digestHex("SHA-1", Files.readAllBytes(f.toPath()));
        String actual = EncryptionUtilities.fastSHA1(f);
        assertEquals(expected, actual);
    }

    @Test
    public void testFastSHA256_HashMatchesMessageDigest() throws Exception {
        File f = writeTempFile("Lorem ipsum dolor sit amet");
        String expected = digestHex("SHA-256", Files.readAllBytes(f.toPath()));
        String actual = EncryptionUtilities.fastSHA256(f);
        assertEquals(expected, actual);
    }

    @Test
    public void testFastSHA512_HashMatchesMessageDigest() throws Exception {
        File f = writeTempFile("Another test string");
        String expected = digestHex("SHA-512", Files.readAllBytes(f.toPath()));
        String actual = EncryptionUtilities.fastSHA512(f);
        assertEquals(expected, actual);
    }

    // -----------------------------------------------------------------------
    // Fast hash methods – missing file (should return null)
    // -----------------------------------------------------------------------

    @Test
    public void testFastMD5_FileNotFoundReturnsNull() {
        File missing = new File("this_file_should_not_exist_12345.tmp");
        assertFalse(missing.exists());
        assertNull(EncryptionUtilities.fastMD5(missing));
    }

    @Test
    public void testFastSHA1_FileNotFoundReturnsNull() {
        File missing = new File("this_file_should_not_exist_54321.tmp");
        assertFalse(missing.exists());
        assertNull(EncryptionUtilities.fastSHA1(missing));
    }

    @Test
    public void testFastSHA256_FileNotFoundReturnsNull() {
        File missing = new File("no_such_file_999.tmp");
        assertFalse(missing.exists());
        assertNull(EncryptionUtilities.fastSHA256(missing));
    }

    @Test
    public void testFastSHA512_FileNotFoundReturnsNull() {
        File missing = new File("no_such_file_888.tmp");
        assertFalse(missing.exists());
        assertNull(EncryptionUtilities.fastSHA512(missing));
    }

    // -----------------------------------------------------------------------
    // Byte‑array hash calculations
    // -----------------------------------------------------------------------

    @Test
    public void testCalculateMD5Hash_KnownValue() throws Exception {
        byte[] data = "abc".getBytes(StandardCharsets.UTF_8);
        String expected = digestHex("MD5", data);
        String actual = EncryptionUtilities.calculateMD5Hash(data);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateSHA1Hash_KnownValue() throws Exception {
        byte[] data = "abc".getBytes(StandardCharsets.UTF_8);
        String expected = digestHex("SHA-1", data);
        String actual = EncryptionUtilities.calculateSHA1Hash(data);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateSHA256Hash_KnownValue() throws Exception {
        byte[] data = "abc".getBytes(StandardCharsets.UTF_8);
        String expected = digestHex("SHA-256", data);
        String actual = EncryptionUtilities.calculateSHA256Hash(data);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateSHA512Hash_KnownValue() throws Exception {
        byte[] data = "abc".getBytes(StandardCharsets.UTF_8);
        String expected = digestHex("SHA-512", data);
        String actual = EncryptionUtilities.calculateSHA512Hash(data);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateHash_NullInputReturnsNull() {
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        assertNull(EncryptionUtilities.calculateHash(md, null));
    }

    // -----------------------------------------------------------------------
    // getDigest – valid & invalid algorithms
    // -----------------------------------------------------------------------

    @Test
    public void testGetDigest_ValidAlgorithm() {
        MessageDigest md = EncryptionUtilities.getDigest("MD5");
        assertNotNull(md);
        assertEquals("MD5", md.getAlgorithm());
    }

    @Test
    public void testGetDigest_InvalidAlgorithmThrowsIllegalArgumentException() {
        try {
            EncryptionUtilities.getDigest("THIS-ALGORITHM-DOES-NOT-EXIST");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("does not exist"));
        }
    }

    // -----------------------------------------------------------------------
    // createCipherBytes – length and content sanity
    // -----------------------------------------------------------------------

    @Test
    public void testCreateCipherBytes_ProducesCorrectLength() throws Exception {
        byte[] keyBytes = EncryptionUtilities.createCipherBytes("myPassword", 128);
        assertEquals(16, keyBytes.length); // 128 bits = 16 bytes
    }

    @Test
    public void testCreateCipherBytes_ContentMatchesMD5Substring() throws Exception {
        String password = "secret";
        // Expected: MD5 of password, then first 16 characters (bytes) of its UTF‑8 representation
        String md5Hex = EncryptionUtilities.calculateMD5Hash(password.getBytes(StandardCharsets.UTF_8));
        String expectedPrefix = md5Hex.substring(0, 16);
        byte[] derived = EncryptionUtilities.createCipherBytes(password, 128);
        String actualPrefix = new String(derived, StandardCharsets.UTF_8);
        assertEquals(expectedPrefix, actualPrefix);
    }

    // -----------------------------------------------------------------------
    // AES encryption / decryption (String)
    // -----------------------------------------------------------------------

    @Test
    public void testEncryptDecrypt_StringRoundTrip() {
        String key = "myKey123";
        String original = "The quick brown fox jumps over the lazy dog";
        String encrypted = EncryptionUtilities.encrypt(key, original);
        assertNotNull(encrypted);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals(original, decrypted);
    }

    @Test
    public void testDecrypt_WithWrongKeyThrowsIllegalStateException() {
        String key = "correctKey";
        String wrongKey = "wrongKey";
        String original = "Secret Message";
        String encrypted = EncryptionUtilities.encrypt(key, original);
        try {
            EncryptionUtilities.decrypt(wrongKey, encrypted);
            fail("Expected IllegalStateException due to bad key");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("decrypting"));
        }
    }

    @Test
    public void testEncrypt_NullKeyProducesIllegalStateException() {
        try {
            EncryptionUtilities.encrypt(null, "data");
            fail("Expected IllegalStateException for null key");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("encrypting"));
        }
    }

    @Test
    public void testDecrypt_MalformedHexThrowsIllegalStateException() {
        try {
            EncryptionUtilities.decrypt("anyKey", "ZZZZ"); // not valid hex
            fail("Expected IllegalStateException for malformed hex");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("decrypting"));
        }
    }

    // -----------------------------------------------------------------------
    // AES encryption / decryption (byte[])
    // -----------------------------------------------------------------------

    @Test
    public void testEncryptDecrypt_BytesRoundTrip() {
        String key = "byteKey";
        byte[] original = "binary data \u00A9 \u2603".getBytes(StandardCharsets.UTF_8);
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        assertNotNull(encryptedHex);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals(original, decrypted);
    }

    @Test
    public void testDecryptBytes_WithWrongKeyThrowsIllegalStateException() {
        String key = "goodKey";
        String badKey = "badKey";
        byte[] payload = "payload".getBytes(StandardCharsets.UTF_8);
        String encryptedHex = EncryptionUtilities.encryptBytes(key, payload);
        try {
            EncryptionUtilities.decryptBytes(badKey, encryptedHex);
            fail("Expected IllegalStateException due to wrong decryption key");
        } catch (IllegalStateException e) {
            assertTrue(e.getMessage().contains("decrypting"));
        }
    }

    // -----------------------------------------------------------------------
    // calculateFileHash – direct use with FileChannel
    // -----------------------------------------------------------------------

    @Test
    public void testCalculateFileHash_ProducesSameResultAsFastMD5() throws Exception {
        File f = writeTempFile("FileChannel test content");
        try (FileInputStream fis = new FileInputStream(f);
             FileChannel channel = fis.getChannel()) {
            String viaChannel = EncryptionUtilities.calculateFileHash(channel, EncryptionUtilities.getMD5Digest());
            String viaFast = EncryptionUtilities.fastMD5(f);
            assertEquals(viaFast, viaChannel);
        }
    }

    // -----------------------------------------------------------------------
    // Edge‑case: empty input for hash methods
    // -----------------------------------------------------------------------

    @Test
    public void testHashEmptyByteArray() {
        byte[] empty = new byte[0];
        String md5 = EncryptionUtilities.calculateMD5Hash(empty);
        String sha1 = EncryptionUtilities.calculateSHA1Hash(empty);
        String sha256 = EncryptionUtilities.calculateSHA256Hash(empty);
        String sha512 = EncryptionUtilities.calculateSHA512Hash(empty);
        // Verify that none are null and that they are distinct values
        assertNotNull(md5);
        assertNotNull(sha1);
        assertNotNull(sha256);
        assertNotNull(sha512);
        assertFalse(md5.equals(sha1));
        assertFalse(sha256.equals(sha512));
    }
}
