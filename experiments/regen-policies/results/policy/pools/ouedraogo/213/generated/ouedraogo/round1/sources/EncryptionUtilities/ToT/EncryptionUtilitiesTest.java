package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import static org.junit.Assert.*;

public class EncryptionUtilitiesTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */

    private static String md5Hex(byte[] data) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("MD5");
        md.update(data);
        return ByteUtilities.encode(md.digest());
    }

    private static String sha1Hex(byte[] data) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-1");
        md.update(data);
        return ByteUtilities.encode(md.digest());
    }

    private static String sha256Hex(byte[] data) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        md.update(data);
        return ByteUtilities.encode(md.digest());
    }

    private static String sha512Hex(byte[] data) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-512");
        md.update(data);
        return ByteUtilities.encode(md.digest());
    }

    /* ----------------------------------------------------------------------
     * fastMD5 – normal file, empty file and missing file
     * ---------------------------------------------------------------------- */
    @Test
    public void testFastMD5_FileExists() throws Exception {
        File f = folder.newFile("sample.txt");
        Files.write(f.toPath(), "Hello World".getBytes());

        String expected = md5Hex("Hello World".getBytes());
        String actual = EncryptionUtilities.fastMD5(f);

        assertEquals(expected, actual);
    }

    @Test
    public void testFastMD5_EmptyFile() throws Exception {
        File f = folder.newFile("empty.txt");
        Files.write(f.toPath(), new byte[0]);

        String expected = md5Hex(new byte[0]);
        String actual = EncryptionUtilities.fastMD5(f);

        assertEquals(expected, actual);
    }

    @Test
    public void testFastMD5_FileNotFound() {
        File f = new File(folder.getRoot(), "does-not-exist.txt");
        assertNull(EncryptionUtilities.fastMD5(f));
    }

    /* ----------------------------------------------------------------------
     * fastSHA1 – normal file and missing file
     * ---------------------------------------------------------------------- */
    @Test
    public void testFastSHA1_FileExists() throws Exception {
        File f = folder.newFile("sample1.txt");
        Files.write(f.toPath(), "abc123".getBytes());

        String expected = sha1Hex("abc123".getBytes());
        String actual = EncryptionUtilities.fastSHA1(f);

        assertEquals(expected, actual);
    }

    @Test
    public void testFastSHA1_FileNotFound() {
        File f = new File(folder.getRoot(), "nope.txt");
        assertNull(EncryptionUtilities.fastSHA1(f));
    }

    /* ----------------------------------------------------------------------
     * fastSHA256 – normal file
     * ---------------------------------------------------------------------- */
    @Test
    public void testFastSHA256_FileExists() throws Exception {
        File f = folder.newFile("sample2.txt");
        Files.write(f.toPath(), "some data".getBytes());

        String expected = sha256Hex("some data".getBytes());
        String actual = EncryptionUtilities.fastSHA256(f);

        assertEquals(expected, actual);
    }

    /* ----------------------------------------------------------------------
     * fastSHA512 – normal file
     * ---------------------------------------------------------------------- */
    @Test
    public void testFastSHA512_FileExists() throws Exception {
        File f = folder.newFile("sample3.txt");
        Files.write(f.toPath(), "more data".getBytes());

        String expected = sha512Hex("more data".getBytes());
        String actual = EncryptionUtilities.fastSHA512(f);

        assertEquals(expected, actual);
    }

    /* ----------------------------------------------------------------------
     * calculateFileHash – using a FileChannel directly
     * ---------------------------------------------------------------------- */
    @Test
    public void testCalculateFileHash_DirectChannel() throws Exception {
        File f = folder.newFile("direct.txt");
        byte[] content = "direct channel test".getBytes();
        Files.write(f.toPath(), content);

        try (FileChannel channel = new FileInputStream(f).getChannel()) {
            String expected = md5Hex(content);
            String actual = EncryptionUtilities.calculateFileHash(channel, EncryptionUtilities.getMD5Digest());
            assertEquals(expected, actual);
        }
    }

    /* ----------------------------------------------------------------------
     * calculateStreamHash – InputStream that is not a FileInputStream
     * ---------------------------------------------------------------------- */
    @Test
    public void testCalculateStreamHash_NonFileStream() throws Exception {
        byte[] data = "stream data".getBytes();
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        String expected = sha256Hex(data);
        String actual = EncryptionUtilities.calculateStreamHash(bais, EncryptionUtilities.getSHA256Digest());
        assertEquals(expected, actual);
    }

    /* ----------------------------------------------------------------------
     * calculateMD5Hash – null and normal input
     * ---------------------------------------------------------------------- */
    @Test
    public void testCalculateMD5Hash_NullInput() {
        assertNull(EncryptionUtilities.calculateMD5Hash(null));
    }

    @Test
    public void testCalculateMD5Hash_Valid() throws Exception {
        byte[] data = "hash me".getBytes();
        String expected = md5Hex(data);
        String actual = EncryptionUtilities.calculateMD5Hash(data);
        assertEquals(expected, actual);
    }

    /* ----------------------------------------------------------------------
     * getDigest – valid and invalid algorithm names
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetDigest_ValidAlgorithm() {
        MessageDigest md = EncryptionUtilities.getDigest("MD5");
        assertNotNull(md);
        assertEquals("MD5", md.getAlgorithm());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetDigest_InvalidAlgorithm() {
        EncryptionUtilities.getDigest("NO-SUCH-ALG");
    }

    /* ----------------------------------------------------------------------
     * createCipherBytes – length verification
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateCipherBytes_Length() throws Exception {
        String password = "mySecretPassword";
        byte[] keyBytes = EncryptionUtilities.createCipherBytes(password, 128);
        assertEquals(16, keyBytes.length); // 128 bits = 16 bytes
    }

    /* ----------------------------------------------------------------------
     * encrypt / decrypt – round‑trip with String
     * ---------------------------------------------------------------------- */
    @Test
    public void testEncryptDecrypt_StringRoundTrip() {
        String key = "encryptionKey";
        String plain = "The quick brown fox jumps over the lazy dog";

        String encrypted = EncryptionUtilities.encrypt(key, plain);
        assertNotNull(encrypted);
        assertNotEquals(plain, encrypted);

        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals(plain, decrypted);
    }

    /* ----------------------------------------------------------------------
     * encryptBytes / decryptBytes – round‑trip with byte[]
     * ---------------------------------------------------------------------- */
    @Test
    public void testEncryptDecrypt_BytesRoundTrip() {
        String key = "bytesKey";
        byte[] data = "binary data \0 with null".getBytes();

        String encryptedHex = EncryptionUtilities.encryptBytes(key, data);
        assertNotNull(encryptedHex);

        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals(data, decrypted);
    }

    /* ----------------------------------------------------------------------
     * decrypt – invalid hex string should result in IllegalStateException
     * ---------------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void testDecrypt_InvalidHex() {
        EncryptionUtilities.decrypt("anyKey", "ZZZZ"); // not a valid hex string
    }

    /* ----------------------------------------------------------------------
     * calculateHash – null input returns null, normal input works
     * ---------------------------------------------------------------------- */
    @Test
    public void testCalculateHash_NullInput() throws Exception {
        MessageDigest md = EncryptionUtilities.getSHA1Digest();
        assertNull(EncryptionUtilities.calculateHash(md, null));
    }

    @Test
    public void testCalculateHash_ValidInput() throws Exception {
        byte[] data = "some other data".getBytes();
        MessageDigest md = EncryptionUtilities.getSHA1Digest();
        String expected = sha1Hex(data);
        String actual = EncryptionUtilities.calculateHash(md, data);
        assertEquals(expected, actual);
    }
}
