package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.*;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import static org.junit.Assert.*;

public class EncryptionUtilitiesTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /* -------------------------------------------------
     * Helper methods
     * ------------------------------------------------- */

    /** Returns the hex string of the digest of the supplied bytes using the supplied algorithm. */
    private static String hashHex(String algorithm, byte[] data) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance(algorithm);
        md.update(data);
        return ByteUtilities.encode(md.digest());
    }

    /** Writes the supplied text to a temporary file and returns the File object. */
    private File writeTempFile(String content) throws IOException {
        File f = folder.newFile();
        try (Writer w = new OutputStreamWriter(new FileOutputStream(f), "UTF-8")) {
            w.write(content);
        }
        return f;
    }

    /* -------------------------------------------------
     * Tests for fastMD5 / fastSHA* on real files
     * ------------------------------------------------- */

    @Test
    public void testFastMD5_andFastSHA1_onFile() throws Exception {
        String text = "The quick brown fox jumps over the lazy dog";
        File f = writeTempFile(text);
        byte[] bytes = text.getBytes("UTF-8");

        String expectedMD5 = hashHex("MD5", bytes);
        String expectedSHA1 = hashHex("SHA-1", bytes);

        assertEquals(expectedMD5, EncryptionUtilities.fastMD5(f));
        assertEquals(expectedSHA1, EncryptionUtilities.fastSHA1(f));
    }

    @Test
    public void testFastSHA256_andFastSHA512_onFile() throws Exception {
        String text = "Lorem ipsum dolor sit amet, consectetur adipiscing elit.";
        File f = writeTempFile(text);
        byte[] bytes = text.getBytes("UTF-8");

        String expectedSHA256 = hashHex("SHA-256", bytes);
        String expectedSHA512 = hashHex("SHA-512", bytes);

        assertEquals(expectedSHA256, EncryptionUtilities.fastSHA256(f));
        assertEquals(expectedSHA512, EncryptionUtilities.fastSHA512(f));
    }

    @Test
    public void testFastMethods_returnNullWhenFileMissing() {
        File missing = new File(folder.getRoot(), "does-not-exist.txt");
        assertNull(EncryptionUtilities.fastMD5(missing));
        assertNull(EncryptionUtilities.fastSHA1(missing));
        assertNull(EncryptionUtilities.fastSHA256(missing));
        assertNull(EncryptionUtilities.fastSHA512(missing));
    }

    /* -------------------------------------------------
     * Tests for calculateFileHash (direct channel)
     * ------------------------------------------------- */

    @Test
    public void testCalculateFileHashMatchesStandardDigest() throws Exception {
        String content = "Data for channel hash test";
        File f = writeTempFile(content);
        byte[] bytes = content.getBytes("UTF-8");

        String expected = hashHex("MD5", bytes);

        try (FileChannel channel = new FileInputStream(f).getChannel()) {
            String actual = EncryptionUtilities.calculateFileHash(channel, EncryptionUtilities.getMD5Digest());
            assertEquals(expected, actual);
        }
    }

    /* -------------------------------------------------
     * Tests for calculateStreamHash
     * ------------------------------------------------- */

    @Test
    public void testCalculateStreamHashMatchesStandardDigest() throws Exception {
        byte[] data = "Stream based hashing".getBytes("UTF-8");
        InputStream in = new ByteArrayInputStream(data);
        MessageDigest md = EncryptionUtilities.getSHA256Digest();

        String expected = hashHex("SHA-256", data);
        String actual = EncryptionUtilities.calculateStreamHash(in, md);
        assertEquals(expected, actual);
    }

    @Test(expected = IOException.class)
    public void testCalculateStreamHashPropagatesIOException() throws Exception {
        InputStream bad = new InputStream() {
            @Override public int read() throws IOException { throw new IOException("boom"); }
        };
        EncryptionUtilities.calculateStreamHash(bad, EncryptionUtilities.getMD5Digest());
    }

    /* -------------------------------------------------
     * Tests for byte‑array hash helpers
     * ------------------------------------------------- */

    @Test
    public void testCalculateMD5Hash_andOthers() throws Exception {
        byte[] data = "hash me".getBytes("UTF-8");

        assertEquals(hashHex("MD5", data), EncryptionUtilities.calculateMD5Hash(data));
        assertEquals(hashHex("SHA-1", data), EncryptionUtilities.calculateSHA1Hash(data));
        assertEquals(hashHex("SHA-256", data), EncryptionUtilities.calculateSHA256Hash(data));
        assertEquals(hashHex("SHA-512", data), EncryptionUtilities.calculateSHA512Hash(data));
    }

    @Test
    public void testCalculateHashReturnsNullForNullInput() {
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        assertNull(EncryptionUtilities.calculateHash(md, null));
    }

    /* -------------------------------------------------
     * Tests for getDigest & related factories
     * ------------------------------------------------- */

    @Test
    public void testGetDigestValidAlgorithms() throws Exception {
        assertNotNull(EncryptionUtilities.getDigest("MD5"));
        assertNotNull(EncryptionUtilities.getDigest("SHA-1"));
        assertNotNull(EncryptionUtilities.getDigest("SHA-256"));
        assertNotNull(EncryptionUtilities.getDigest("SHA-512"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetDigestInvalidAlgorithmThrows() {
        EncryptionUtilities.getDigest("NO-SUCH-ALGO");
    }

    /* -------------------------------------------------
     * Tests for createCipherBytes (key derivation)
     * ------------------------------------------------- */

    @Test
    public void testCreateCipherBytesProducesCorrectLengthAndContent() throws Exception {
        String password = "mySecretPassword";
        // MD5 of the UTF‑8 bytes of the password
        String md5Hex = hashHex("MD5", password.getBytes("UTF-8"));
        // The method returns the first (bitsNeeded/8) characters of that hex string,
        // encoded again as UTF‑8 bytes.
        byte[] expected = md5Hex.substring(0, 16).getBytes("UTF-8"); // 128 bits = 16 bytes

        byte[] actual = EncryptionUtilities.createCipherBytes(password, 128);
        assertArrayEquals(expected, actual);
    }

    /* -------------------------------------------------
     * Tests for AES encryption / decryption round‑trip
     * ------------------------------------------------- */

    @Test
    public void testEncryptDecryptStringRoundTrip() {
        String key = "encryptionKey";
        String plain = "Sensitive data with 😃 emojis and \0 null byte";

        String encryptedHex = EncryptionUtilities.encrypt(key, plain);
        assertNotNull(encryptedHex);
        assertNotEquals(plain, encryptedHex);

        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals(plain, decrypted);
    }

    @Test
    public void testEncryptDecryptBytesRoundTrip() {
        String key = "binaryKey";
        byte[] plain = new byte[]{0, 1, 2, 3, 4, 5, (byte)255, (byte)128};

        String encryptedHex = EncryptionUtilities.encryptBytes(key, plain);
        assertNotNull(encryptedHex);

        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals(plain, decrypted);
    }

    @Test
    public void testEncryptEmptyString() {
        String key = "emptyKey";
        String encrypted = EncryptionUtilities.encrypt(key, "");
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals("", decrypted);
    }

    @Test(expected = IllegalStateException.class)
    public void testDecryptWithInvalidHexThrows() {
        EncryptionUtilities.decrypt("anyKey", "ZZZZ"); // not a valid hex representation
    }

    /* -------------------------------------------------
     * Tests for direct cipher creation (internal sanity)
     * ------------------------------------------------- */

    @Test
    public void testCreateAesEncryptionAndDecryptionCiphersWork() throws Exception {
        String key = "cipherTestKey";
        Cipher enc = EncryptionUtilities.createAesEncryptionCipher(key);
        Cipher dec = EncryptionUtilities.createAesDecryptionCipher(key);

        byte[] payload = "payload".getBytes("UTF-8");
        byte[] encrypted = enc.doFinal(payload);
        byte[] decrypted = dec.doFinal(encrypted);

        assertArrayEquals(payload, decrypted);
    }

    @Test(expected = IllegalStateException.class)
    public void testEncryptPropagatesCipherException() throws Exception {
        // Force a failure by passing a null key – the internal method will throw a NullPointerException,
        // which should be wrapped in IllegalStateException by encrypt().
        EncryptionUtilities.encrypt(null, "data");
    }

    @Test(expected = IllegalStateException.class)
    public void testDecryptPropagatesCipherException() throws Exception {
        // Use a mismatching key to cause a BadPaddingException during decryption.
        String key1 = "keyOne";
        String key2 = "keyTwo";
        String encrypted = EncryptionUtilities.encrypt(key1, "secret");
        EncryptionUtilities.decrypt(key2, encrypted);
    }
}
