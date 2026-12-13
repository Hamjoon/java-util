package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EncryptionUtilities}.
 *
 * The tests are organised in three logical groups:
 *
 * 1. **Hashing methods** – verifies correct hash values for files and byte arrays,
 *    null handling, and illegal algorithm names.
 * 2. **Cipher/key creation** – checks key‑derivation, cipher initialisation,
 *    and error situations (unsupported key length, unknown algorithm).
 * 3. **Encryption / Decryption** – round‑trip tests for strings and byte arrays,
 *    handling of empty inputs, mismatched keys and malformed hex strings.
 *
 * All tests use only the public API that appears in the source file (no mocking,
 * no external libraries besides JUnit and the Java SDK).
 */
public class EncryptionUtilitiesTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /*======================================================================
     * 1.  Public method signatures (extracted from the source)
     *======================================================================
     *
     * public static String fastMD5(File file)
     * public static String fastSHA1(File file)
     * public static String fastSHA256(File file)
     * public static String fastSHA512(File file)
     *
     * public static String calculateMD5Hash(byte[] bytes)
     * public static String calculateSHA1Hash(byte[] bytes)
     * public static String calculateSHA256Hash(byte[] bytes)
     * public static String calculateSHA512Hash(byte[] bytes)
     *
     * public static MessageDigest getDigest(String digest)
     * public static MessageDigest getMD5Digest()
     * public static MessageDigest getSHA1Digest()
     * public static MessageDigest getSHA256Digest()
     * public static MessageDigest getSHA512Digest()
     *
     * public static byte[] createCipherBytes(String key, int bitsNeeded)
     *
     * public static Cipher createAesEncryptionCipher(String key) throws Exception
     * public static Cipher createAesDecryptionCipher(String key) throws Exception
     * public static Cipher createAesCipher(String key, int mode) throws Exception
     * public static Cipher createAesCipher(Key key, int mode) throws Exception
     *
     * public static String encrypt(String key, String content)
     * public static String encryptBytes(String key, byte[] content)
     * public static String decrypt(String key, String hexStr)
     * public static byte[] decryptBytes(String key, String hexStr)
     *
     * public static String calculateHash(MessageDigest d, byte[] bytes)
     */

    /*======================================================================
     * 2.  Helper utilities used by many tests
     *======================================================================
     */

    /** Compute a hex string using a given MessageDigest – mirrors the internal logic. */
    private static String hashWithDigest(MessageDigest md, byte[] data) {
        md.update(data);
        return ByteUtilities.encode(md.digest());
    }

    /** Write a temporary file with the supplied content and return the {@link File} object. */
    private File writeTempFile(String content) throws IOException {
        File f = folder.newFile("tmp.txt");
        Files.write(f.toPath(), content.getBytes(StandardCharsets.UTF_8));
        return f;
    }

    /*======================================================================
     * 3.  Hashing – files
     *======================================================================
     */

    @Test
    public void fastMD5_HashMatchesManualDigest() throws Exception {
        File f = writeTempFile("Hello World");
        String expected = hashWithDigest(MessageDigest.getInstance("MD5"),
                "Hello World".getBytes(StandardCharsets.UTF_8));
        assertEquals(expected, EncryptionUtilities.fastMD5(f));
    }

    @Test
    public void fastSHA1_HashMatchesManualDigest() throws Exception {
        File f = writeTempFile("Hello World");
        String expected = hashWithDigest(MessageDigest.getInstance("SHA-1"),
                "Hello World".getBytes(StandardCharsets.UTF_8));
        assertEquals(expected, EncryptionUtilities.fastSHA1(f));
    }

    @Test
    public void fastSHA256_HashMatchesManualDigest() throws Exception {
        File f = writeTempFile("Hello World");
        String expected = hashWithDigest(MessageDigest.getInstance("SHA-256"),
                "Hello World".getBytes(StandardCharsets.UTF_8));
        assertEquals(expected, EncryptionUtilities.fastSHA256(f));
    }

    @Test
    public void fastSHA512_HashMatchesManualDigest() throws Exception {
        File f = writeTempFile("Hello World");
        String expected = hashWithDigest(MessageDigest.getInstance("SHA-512"),
                "Hello World".getBytes(StandardCharsets.UTF_8));
        assertEquals(expected, EncryptionUtilities.fastSHA512(f));
    }

    @Test
    public void fastHash_NonExistingFileReturnsNull() {
        File missing = new File(folder.getRoot(), "does-not-exist.txt");
        assertNull(EncryptionUtilities.fastMD5(missing));
        assertNull(EncryptionUtilities.fastSHA1(missing));
        assertNull(EncryptionUtilities.fastSHA256(missing));
        assertNull(EncryptionUtilities.fastSHA512(missing));
    }

    /*======================================================================
     * 4.  Hashing – byte arrays
     *======================================================================
     */

    @Test
    public void calculateMD5Hash_ValidInput() throws Exception {
        byte[] data = "abc".getBytes(StandardCharsets.UTF_8);
        String expected = hashWithDigest(MessageDigest.getInstance("MD5"), data);
        assertEquals(expected, EncryptionUtilities.calculateMD5Hash(data));
    }

    @Test
    public void calculateSHA1Hash_ValidInput() throws Exception {
        byte[] data = "abc".getBytes(StandardCharsets.UTF_8);
        String expected = hashWithDigest(MessageDigest.getInstance("SHA-1"), data);
        assertEquals(expected, EncryptionUtilities.calculateSHA1Hash(data));
    }

    @Test
    public void calculateSHA256Hash_ValidInput() throws Exception {
        byte[] data = "abc".getBytes(StandardCharsets.UTF_8);
        String expected = hashWithDigest(MessageDigest.getInstance("SHA-256"), data);
        assertEquals(expected, EncryptionUtilities.calculateSHA256Hash(data));
    }

    @Test
    public void calculateSHA512Hash_ValidInput() throws Exception {
        byte[] data = "abc".getBytes(StandardCharsets.UTF_8);
        String expected = hashWithDigest(MessageDigest.getInstance("SHA-512"), data);
        assertEquals(expected, EncryptionUtilities.calculateSHA512Hash(data));
    }

    @Test
    public void calculateHash_NullInputReturnsNull() {
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        assertNull(EncryptionUtilities.calculateHash(md, null));
    }

    @Test
    public void calculateHash_EmptyArrayWorks() {
        MessageDigest md = EncryptionUtilities.getSHA256Digest();
        String hex = EncryptionUtilities.calculateHash(md, new byte[0]);
        // SHA‑256 of empty input is a well known constant
        assertEquals("e3b0c44298fc1c149afbf4c8996fb924" +
                     "27ae41e4649b934ca495991b7852b855", hex);
    }

    /*======================================================================
     * 5.  MessageDigest factory – error handling
     *======================================================================
     */

    @Test(expected = IllegalArgumentException.class)
    public void getDigest_UnsupportedAlgorithmThrows() {
        EncryptionUtilities.getDigest("NON‑EXISTENT‑ALG");
    }

    @Test
    public void getDigest_KnownAlgorithmsReturnNonNull() {
        assertNotNull(EncryptionUtilities.getMD5Digest());
        assertNotNull(EncryptionUtilities.getSHA1Digest());
        assertNotNull(EncryptionUtilities.getSHA256Digest());
        assertNotNull(EncryptionUtilities.getSHA512Digest());
    }

    /*======================================================================
     * 6.  Cipher key derivation
     *======================================================================
     */

    @Test
    public void createCipherBytes_Returns16ByteKeyFor128Bits() {
        byte[] keyBytes = EncryptionUtilities.createCipherBytes("myPassword", 128);
        assertEquals(16, keyBytes.length);
        // Verify that the derived key matches the first 16 characters of the MD5 hex string
        String md5Hex = EncryptionUtilities.calculateMD5Hash("myPassword".getBytes(StandardCharsets.UTF_8));
        assertArrayEquals(md5Hex.substring(0, 16).getBytes(StandardCharsets.UTF_8), keyBytes);
    }

    @Test(expected = StringIndexOutOfBoundsException.class)
    public void createCipherBytes_BitsNotSupportedThrows() {
        // 192‑bit request would need 24 hex characters, but MD5 hex is only 32 → still OK,
        // however 256‑bit (32 bytes) needs 64 characters → will overflow.
        EncryptionUtilities.createCipherBytes("key", 256);
    }

    /*======================================================================
     * 7.  Cipher creation – basic sanity checks
     *======================================================================
     */

    @Test
    public void createAesEncryptionCipher_InitialisesCorrectly() throws Exception {
        Cipher c = EncryptionUtilities.createAesEncryptionCipher("secret");
        assertEquals(Cipher.ENCRYPT_MODE, c.getMode());
    }

    @Test
    public void createAesDecryptionCipher_InitialisesCorrectly() throws Exception {
        Cipher c = EncryptionUtilities.createAesDecryptionCipher("secret");
        assertEquals(Cipher.DECRYPT_MODE, c.getMode());
    }

    @Test
    public void createAesCipher_WithKeyObjectWorks() throws Exception {
        byte[] raw = EncryptionUtilities.createCipherBytes("anotherKey", 128);
        Key key = new javax.crypto.spec.SecretKeySpec(raw, "AES");
        Cipher enc = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
        Cipher dec = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
        assertEquals(Cipher.ENCRYPT_MODE, enc.getMode());
        assertEquals(Cipher.DECRYPT_MODE, dec.getMode());
    }

    /*======================================================================
     * 8.  Encryption / Decryption – happy path
     *======================================================================
     */

    @Test
    public void encryptAndDecrypt_StringRoundTrip() {
        String key = "myKey";
        String plain = "The quick brown fox jumps over the lazy dog.";
        String encrypted = EncryptionUtilities.encrypt(key, plain);
        assertNotNull(encrypted);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals(plain, decrypted);
    }

    @Test
    public void encryptAndDecrypt_EmptyString() {
        String key = "emptyKey";
        String encrypted = EncryptionUtilities.encrypt(key, "");
        assertNotNull(encrypted);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals("", decrypted);
    }

    @Test
    public void encryptBytesAndDecryptBytes_RoundTrip() {
        String key = "bytesKey";
        byte[] data = "binary‑data‑123".getBytes(StandardCharsets.UTF_8);
        String encryptedHex = EncryptionUtilities.encryptBytes(key, data);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals(data, decrypted);
    }

    @Test
    public void encryptBytes_EmptyArray() {
        String key = "emptyArrayKey";
        String encrypted = EncryptionUtilities.encryptBytes(key, new byte[0]);
        assertNotNull(encrypted);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encrypted);
        assertArrayEquals(new byte[0], decrypted);
    }

    /*======================================================================
     * 9.  Encryption / Decryption – error scenarios
     *======================================================================
     */

    @Test(expected = IllegalStateException.class)
    public void decrypt_WithWrongKeyThrows() {
        String key1 = "keyOne";
        String key2 = "keyTwo";
        String encrypted = EncryptionUtilities.encrypt(key1, "secret");
        // Attempt to decrypt with a different key – should result in a padding/crypto error
        EncryptionUtilities.decrypt(key2, encrypted);
    }

    @Test(expected = IllegalStateException.class)
    public void decryptBytes_WithWrongKeyThrows() {
        String key1 = "keyOne";
        String key2 = "keyTwo";
        String encrypted = EncryptionUtilities.encryptBytes(key1, "payload".getBytes(StandardCharsets.UTF_8));
        EncryptionUtilities.decryptBytes(key2, encrypted);
    }

    @Test(expected = IllegalStateException.class)
    public void decrypt_WithMalformedHexThrows() {
        EncryptionUtilities.decrypt("anyKey", "ZZZZNotHex");
    }

    @Test(expected = IllegalStateException.class)
    public void decryptBytes_WithMalformedHexThrows() {
        EncryptionUtilities.decryptBytes("anyKey", "12345G");
    }

    /*======================================================================
     * 10.  Additional sanity – calculateHash with custom digest
     *======================================================================
     */

    @Test
    public void calculateHash_WithProvidedDigestMatchesUtilityMethod() throws Exception {
        byte[] data = "sample".getBytes(StandardCharsets.UTF_8);
        MessageDigest md = EncryptionUtilities.getSHA1Digest();
        String viaUtility = EncryptionUtilities.calculateSHA1Hash(data);
        String viaGeneric = EncryptionUtilities.calculateHash(md, data);
        assertEquals(viaUtility, viaGeneric);
    }
}
