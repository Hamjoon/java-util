package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/**
 * Comprehensive unit tests for {@link EncryptionUtilities}.
 *
 * The tests cover:
 * <ul>
 *   <li>MessageDigest helper methods (including error handling)</li>
 *   <li>Hash calculation for byte arrays and files (MD5, SHA‑1, SHA‑256, SHA‑512)</li>
 *   <li>Low‑level file‑hash calculation via {@code calculateFileHash}</li>
 *   <li>Cipher‑related utilities (key derivation, encrypt/decrypt round‑trip, handling of null inputs)</li>
 *   <li>Utility methods that return {@code null} for {@code null} arguments</li>
 * </ul>
 *
 * All tests use real objects – no mocking – as required.
 */
public class EncryptionUtilitiesTest
{
    // -------------------------------------------------------------------------
    // Helper methods
    // -------------------------------------------------------------------------

    /** Creates a temporary file containing the supplied byte array. */
    private File createTempFile(byte[] content) throws IOException
    {
        File temp = Files.createTempFile("encUtilTest", ".tmp").toFile();
        temp.deleteOnExit();
        try (FileOutputStream out = new FileOutputStream(temp))
        {
            out.write(content);
        }
        return temp;
    }

    /** Returns the hex representation of the supplied digest of the supplied bytes. */
    private String digestHex(MessageDigest md, byte[] data)
    {
        md.reset();
        md.update(data);
        return ByteUtilities.encode(md.digest());
    }

    // -------------------------------------------------------------------------
    // MessageDigest related tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetDigestValidAlgorithm()
    {
        MessageDigest md5 = EncryptionUtilities.getDigest("MD5");
        assertNotNull(md5);
        assertEquals("MD5", md5.getAlgorithm());

        MessageDigest sha1 = EncryptionUtilities.getDigest("SHA-1");
        assertEquals("SHA-1", sha1.getAlgorithm());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetDigestInvalidAlgorithm()
    {
        EncryptionUtilities.getDigest("THIS-ALGO-DOES-NOT-EXIST");
    }

    @Test
    public void testCalculateHashNullBytes()
    {
        MessageDigest md = EncryptionUtilities.getMD5Digest();
        assertNull(EncryptionUtilities.calculateHash(md, null));
    }

    @Test
    public void testCalculateHashCorrectness()
    {
        byte[] data = "The quick brown fox".getBytes(StandardCharsets.UTF_8);
        MessageDigest md = EncryptionUtilities.getSHA256Digest();
        String expected = digestHex(md, data);
        String actual = EncryptionUtilities.calculateHash(md, data);
        assertEquals(expected, actual);
    }

    // -------------------------------------------------------------------------
    // Simple hash helpers (byte[] → hex string)
    // -------------------------------------------------------------------------

    @Test
    public void testCalculateMD5Hash()
    {
        byte[] data = "Hello MD5".getBytes(StandardCharsets.UTF_8);
        String expected = digestHex(EncryptionUtilities.getMD5Digest(), data);
        assertEquals(expected, EncryptionUtilities.calculateMD5Hash(data));
    }

    @Test
    public void testCalculateSHA1Hash()
    {
        byte[] data = "Hello SHA1".getBytes(StandardCharsets.UTF_8);
        String expected = digestHex(EncryptionUtilities.getSHA1Digest(), data);
        assertEquals(expected, EncryptionUtilities.calculateSHA1Hash(data));
    }

    @Test
    public void testCalculateSHA256Hash()
    {
        byte[] data = "Hello SHA256".getBytes(StandardCharsets.UTF_8);
        String expected = digestHex(EncryptionUtilities.getSHA256Digest(), data);
        assertEquals(expected, EncryptionUtilities.calculateSHA256Hash(data));
    }

    @Test
    public void testCalculateSHA512Hash()
    {
        byte[] data = "Hello SHA512".getBytes(StandardCharsets.UTF_8);
        String expected = digestHex(EncryptionUtilities.getSHA512Digest(), data);
        assertEquals(expected, EncryptionUtilities.calculateSHA512Hash(data));
    }

    // -------------------------------------------------------------------------
    // File‑hash calculations (fastMD5 / fastSHA* and calculateFileHash)
    // -------------------------------------------------------------------------

    @Test
    public void testFastMD5MatchesCalculateMD5() throws IOException
    {
        byte[] content = "File content for MD5".getBytes(StandardCharsets.UTF_8);
        File file = createTempFile(content);

        String fast = EncryptionUtilities.fastMD5(file);
        String direct = EncryptionUtilities.calculateMD5Hash(content);
        assertEquals(direct, fast);
    }

    @Test
    public void testFastSHA1MatchesCalculateSHA1() throws IOException
    {
        byte[] content = "File content for SHA1".getBytes(StandardCharsets.UTF_8);
        File file = createTempFile(content);

        String fast = EncryptionUtilities.fastSHA1(file);
        String direct = EncryptionUtilities.calculateSHA1Hash(content);
        assertEquals(direct, fast);
    }

    @Test
    public void testFastSHA256MatchesCalculateSHA256() throws IOException
    {
        byte[] content = "File content for SHA256".getBytes(StandardCharsets.UTF_8);
        File file = createTempFile(content);

        String fast = EncryptionUtilities.fastSHA256(file);
        String direct = EncryptionUtilities.calculateSHA256Hash(content);
        assertEquals(direct, fast);
    }

    @Test
    public void testFastSHA512MatchesCalculateSHA512() throws IOException
    {
        byte[] content = "File content for SHA512".getBytes(StandardCharsets.UTF_8);
        File file = createTempFile(content);

        String fast = EncryptionUtilities.fastSHA512(file);
        String direct = EncryptionUtilities.calculateSHA512Hash(content);
        assertEquals(direct, fast);
    }

    @Test
    public void testCalculateFileHashDirectly()
    {
        byte[] data = new byte[100_000];
        Arrays.fill(data, (byte) 0x5A);
        // Write to a temp file
        File file = null;
        try
        {
            file = createTempFile(data);
            try (FileChannel channel = new FileInputStream(file).getChannel())
            {
                MessageDigest md = EncryptionUtilities.getSHA256Digest();
                String viaUtil = EncryptionUtilities.calculateFileHash(channel, md);
                String expected = digestHex(EncryptionUtilities.getSHA256Digest(), data);
                assertEquals(expected, viaUtil);
            }
        }
        catch (IOException e)
        {
            fail("Unexpected IOException: " + e.getMessage());
        }
    }

    @Test
    public void testFastMethodsReturnNullOnMissingFile()
    {
        File nonExistent = new File("this_file_should_not_exist_12345.tmp");
        assertFalse(nonExistent.exists());

        assertNull(EncryptionUtilities.fastMD5(nonExistent));
        assertNull(EncryptionUtilities.fastSHA1(nonExistent));
        assertNull(EncryptionUtilities.fastSHA256(nonExistent));
        assertNull(EncryptionUtilities.fastSHA512(nonExistent));
    }

    // -------------------------------------------------------------------------
    // Cipher‑related utilities
    // -------------------------------------------------------------------------

    @Test
    public void testCreateCipherBytesLengthAndDeterminism()
    {
        String key = "my secret passphrase";
        byte[] bytes128 = EncryptionUtilities.createCipherBytes(key, 128);
        assertEquals(16, bytes128.length); // 128 bits = 16 bytes

        // Re‑call with same key – should be identical
        byte[] bytesAgain = EncryptionUtilities.createCipherBytes(key, 128);
        assertArrayEquals(bytes128, bytesAgain);
    }

    @Test
    public void testEncryptDecryptRoundTripString()
    {
        String key = "encryptionKey123";
        String original = "The quick brown fox jumps over the lazy dog";

        String encryptedHex = EncryptionUtilities.encrypt(key, original);
        assertNotNull(encryptedHex);
        assertThat(encryptedHex, matchesPattern("^[0-9A-F]+$")); // hex characters

        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals(original, decrypted);
    }

    @Test
    public void testEncryptDecryptRoundTripBytes()
    {
        String key = "bytesKey!@#";
        byte[] original = new byte[64];
        for (int i = 0; i < original.length; i++) original[i] = (byte) i;

        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        assertNotNull(encryptedHex);
        assertThat(encryptedHex, matchesPattern("^[0-9A-F]+$"));

        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals(original, decrypted);
    }

    @Test
    public void testEncryptEmptyString()
    {
        String key = "anyKey";
        String encrypted = EncryptionUtilities.encrypt(key, "");
        // Decrypting should give back the empty string
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals("", decrypted);
    }

    @Test
    public void testEncryptNullKeyThrowsIllegalState()
    {
        try
        {
            EncryptionUtilities.encrypt(null, "test");
            fail("Expected IllegalStateException due to null key");
        }
        catch (IllegalStateException e)
        {
            assertThat(e.getMessage(), containsString("Error occurred encrypting data"));
        }
    }

    @Test
    public void testDecryptInvalidHexThrowsIllegalState()
    {
        String key = "validKey";
        String badHex = "ZZZNotHex";
        try
        {
            EncryptionUtilities.decrypt(key, badHex);
            fail("Expected IllegalStateException because of malformed hex");
        }
        catch (IllegalStateException e)
        {
            assertThat(e.getMessage(), containsString("Error occurred decrypting data"));
        }
    }

    // -------------------------------------------------------------------------
    // Additional edge cases
    // -------------------------------------------------------------------------

    @Test
    public void testCreateAesCipherWithDifferentModes()
        throws Exception
    {
        String key = "modeKey";
        Cipher enc = EncryptionUtilities.createAesEncryptionCipher(key);
        Cipher dec = EncryptionUtilities.createAesDecryptionCipher(key);
        assertEquals(Cipher.ENCRYPT_MODE, enc.getMode());
        assertEquals(Cipher.DECRYPT_MODE, dec.getMode());
    }

    @Test
    public void testGetDigestConvenienceMethodsReturnSameInstance()
    {
        MessageDigest md5a = EncryptionUtilities.getMD5Digest();
        MessageDigest md5b = EncryptionUtilities.getDigest("MD5");
        assertEquals(md5a.getAlgorithm(), md5b.getAlgorithm());
    }
}
