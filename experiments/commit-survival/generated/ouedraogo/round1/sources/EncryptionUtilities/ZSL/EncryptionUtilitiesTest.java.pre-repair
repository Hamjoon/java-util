package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EncryptionUtilitiesTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    /** Helper to compute a hex string using the library's own encoder. */
    private static String hexDigest(MessageDigest md, byte[] data) {
        md.update(data);
        return ByteUtilities.encode(md.digest());
    }

    @Test
    public void testFastMD5_ValidFile() throws Exception {
        File f = tempFolder.newFile("testFastMD5.txt");
        try (FileOutputStream out = new FileOutputStream(f)) {
            out.write("The quick brown fox".getBytes("UTF-8"));
        }

        String expected = hexDigest(EncryptionUtilities.getMD5Digest(),
                "The quick brown fox".getBytes("UTF-8"));
        String actual = EncryptionUtilities.fastMD5(f);
        assertEquals(expected, actual);
    }

    @Test
    public void testFastMD5_NonExistingFileReturnsNull() {
        File f = new File("nonexistent_file_12345.tmp");
        assertFalse(f.exists());
        assertNull(EncryptionUtilities.fastMD5(f));
    }

    @Test
    public void testFastSHA1_ValidFile() throws Exception {
        File f = tempFolder.newFile("testFastSHA1.txt");
        try (FileOutputStream out = new FileOutputStream(f)) {
            out.write("Hello World".getBytes("UTF-8"));
        }

        String expected = hexDigest(EncryptionUtilities.getSHA1Digest(),
                "Hello World".getBytes("UTF-8"));
        String actual = EncryptionUtilities.fastSHA1(f);
        assertEquals(expected, actual);
    }

    @Test
    public void testFastSHA256_ValidFile() throws Exception {
        File f = tempFolder.newFile("testFastSHA256.txt");
        try (FileOutputStream out = new FileOutputStream(f)) {
            out.write("data".getBytes("UTF-8"));
        }

        String expected = hexDigest(EncryptionUtilities.getSHA256Digest(),
                "data".getBytes("UTF-8"));
        String actual = EncryptionUtilities.fastSHA256(f);
        assertEquals(expected, actual);
    }

    @Test
    public void testFastSHA512_ValidFile() throws Exception {
        File f = tempFolder.newFile("testFastSHA512.txt");
        try (FileOutputStream out = new FileOutputStream(f)) {
            out.write("another test".getBytes("UTF-8"));
        }

        String expected = hexDigest(EncryptionUtilities.getSHA512Digest(),
                "another test".getBytes("UTF-8"));
        String actual = EncryptionUtilities.fastSHA512(f);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateFileHash_EmptyFile() throws Exception {
        File f = tempFolder.newFile("empty.bin");
        // empty file => zero bytes
        String md5 = EncryptionUtilities.fastMD5(f);
        String expected = hexDigest(EncryptionUtilities.getMD5Digest(), new byte[0]);
        assertEquals(expected, md5);
    }

    @Test
    public void testCalculateMD5Hash() {
        byte[] data = "sample".getBytes(StandardCharsets.UTF_8);
        String expected = hexDigest(EncryptionUtilities.getMD5Digest(), data);
        String actual = EncryptionUtilities.calculateMD5Hash(data);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateSHA1Hash() {
        byte[] data = "sample".getBytes(StandardCharsets.UTF_8);
        String expected = hexDigest(EncryptionUtilities.getSHA1Digest(), data);
        String actual = EncryptionUtilities.calculateSHA1Hash(data);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateSHA256Hash() {
        byte[] data = "sample".getBytes(StandardCharsets.UTF_8);
        String expected = hexDigest(EncryptionUtilities.getSHA256Digest(), data);
        String actual = EncryptionUtilities.calculateSHA256Hash(data);
        assertEquals(expected, actual);
    }

    @Test
    public void testCalculateSHA512Hash() {
        byte[] data = "sample".getBytes(StandardCharsets.UTF_8);
        String expected = hexDigest(EncryptionUtilities.getSHA512Digest(), data);
        String actual = EncryptionUtilities.calculateSHA512Hash(data);
        assertEquals(expected, actual);
    }

    @Test
    public void testGetDigest_ValidAlgorithm() {
        MessageDigest md = EncryptionUtilities.getDigest("MD5");
        assertNotNull(md);
        assertEquals("MD5", md.getAlgorithm());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetDigest_InvalidAlgorithmThrows() {
        EncryptionUtilities.getDigest("THIS-ALGO-DOES-NOT-EXIST");
    }

    @Test
    public void testCreateCipherBytes_LengthMatchesBitsNeeded() {
        String key = "my secret passphrase";
        int bits = 128;
        byte[] cipherBytes = EncryptionUtilities.createCipherBytes(key, bits);
        assertEquals(bits / 8, cipherBytes.length);
        // Deterministic: calling again yields same bytes
        byte[] again = EncryptionUtilities.createCipherBytes(key, bits);
        assertArrayEquals(cipherBytes, again);
    }

    @Test
    public void testEncryptDecrypt_StringRoundTrip() {
        String key = "encryptionKey123";
        String original = "The quick brown fox jumps over the lazy dog";

        String encryptedHex = EncryptionUtilities.encrypt(key, original);
        assertNotNull(encryptedHex);
        // Encrypted string should be hex characters only
        assertThat(encryptedHex, matchesPattern("[0-9A-F]+"));

        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals(original, decrypted);
    }

    @Test
    public void testEncryptDecrypt_BytesRoundTrip() {
        String key = "anotherKey!";
        byte[] original = new byte[] {0, 1, 2, 3, 4, 5, (byte)255};

        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        assertNotNull(encryptedHex);
        assertThat(encryptedHex, matchesPattern("[0-9A-F]+"));

        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals(original, decrypted);
    }

    @Test
    public void testCalculateHash_NullInputReturnsNull() {
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        assertNull(EncryptionUtilities.calculateHash(md, null));
    }

    @Test
    public void testCreateAesCipher_EncryptDecryptConsistency() throws Exception {
        String key = "consistentKey";
        // Use the low‑level overload that accepts a Key object
        Cipher enc = EncryptionUtilities.createAesCipher(
                new SecretKeySpec(EncryptionUtilities.createCipherBytes(key, 128), "AES"),
                Cipher.ENCRYPT_MODE);
        Cipher dec = EncryptionUtilities.createAesCipher(
                new SecretKeySpec(EncryptionUtilities.createCipherBytes(key, 128), "AES"),
                Cipher.DECRYPT_MODE);

        byte[] plaintext = "plain text".getBytes(StandardCharsets.UTF_8);
        byte[] ciphertext = enc.doFinal(plaintext);
        byte[] recovered = dec.doFinal(ciphertext);
        assertArrayEquals(plaintext, recovered);
    }

    @Test
    public void testFastSHA1_NullFileReturnsNull() {
        assertNull(EncryptionUtilities.fastSHA1(null));
    }

    @Test
    public void testFastSHA256_NullFileReturnsNull() {
        assertNull(EncryptionUtilities.fastSHA256(null));
    }

    @Test
    public void testFastSHA512_NullFileReturnsNull() {
        assertNull(EncryptionUtilities.fastSHA512(null));
    }

    @Test
    public void testEncrypt_Decrypt_WithDifferentKeysFails() {
        String key1 = "keyOne";
        String key2 = "keyTwo";
        String original = "SecretMessage";

        String encrypted = EncryptionUtilities.encrypt(key1, original);
        assertNotNull(encrypted);

        try {
            EncryptionUtilities.decrypt(key2, encrypted);
            fail("Decryption with wrong key should have thrown IllegalStateException");
        } catch (IllegalStateException e) {
            // Expected path
        }
    }
}
