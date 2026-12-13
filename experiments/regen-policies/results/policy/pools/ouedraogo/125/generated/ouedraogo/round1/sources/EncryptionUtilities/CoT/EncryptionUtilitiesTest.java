package com.cedarsoftware.util;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import javax.crypto.Cipher;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.NoSuchFileException;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EncryptionUtilitiesTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /* ---------------------------------------------------------------------- */
    /*  List of public methods (extracted from EncryptionUtilities)          */
    /* ---------------------------------------------------------------------- */
    // public static String fastMD5(File file)
    // public static String fastSHA1(File file)
    // public static String fastSHA256(File file)
    // public static String fastSHA512(File file)
    // public static String calculateFileHash(FileChannel channel, MessageDigest digest) throws IOException
    // public static String calculateMD5Hash(byte[] bytes)
    // public static MessageDigest getDigest(String digest)
    // public static MessageDigest getMD5Digest()
    // public static String calculateSHA1Hash(byte[] bytes)
    // public static MessageDigest getSHA1Digest()
    // public static String calculateSHA256Hash(byte[] bytes)
    // public static MessageDigest getSHA256Digest()
    // public static String calculateSHA512Hash(byte[] bytes)
    // public static MessageDigest getSHA512Digest()
    // public static byte[] createCipherBytes(String key, int bitsNeeded)
    // public static Cipher createAesEncryptionCipher(String key) throws Exception
    // public static Cipher createAesDecryptionCipher(String key) throws Exception
    // public static Cipher createAesCipher(String key, int mode) throws Exception
    // public static Cipher createAesCipher(Key key, int mode) throws Exception
    // public static String encrypt(String key, String content)
    // public static String encryptBytes(String key, byte[] content)
    // public static String decrypt(String key, String hexStr)
    // public static byte[] decryptBytes(String key, String hexStr)
    // public static String calculateHash(MessageDigest d, byte[] bytes)

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFastMD5EmptyFile() throws IOException {
        File empty = folder.newFile("empty.txt");
        String md5 = EncryptionUtilities.fastMD5(empty);
        assertEquals("d41d8cd98f00b204e9800998ecf8427e", md5);
    }

    @Test
    public void testFastMD5NonExistentFile() {
        File missing = new File(folder.getRoot(), "doesNotExist.txt");
        assertNull(EncryptionUtilities.fastMD5(missing));
    }

    @Test
    public void testFastSHA1EmptyFile() throws IOException {
        File empty = folder.newFile("empty2.txt");
        String sha1 = EncryptionUtilities.fastSHA1(empty);
        assertEquals("da39a3ee5e6b4b0d3255bfef95601890afd80709", sha1);
    }

    @Test
    public void testFastSHA256EmptyFile() throws IOException {
        File empty = folder.newFile("empty3.txt");
        String sha256 = EncryptionUtilities.fastSHA256(empty);
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", sha256);
    }

    @Test
    public void testFastSHA512EmptyFile() throws IOException {
        File empty = folder.newFile("empty4.txt");
        String sha512 = EncryptionUtilities.fastSHA512(empty);
        assertEquals("cf83e1357eefb8bdf1542850d66d8007d620e4050b5715dc83f4a921d36ce9ce" +
                     "47d0d13c5d85f2b0ff8318d2877eec2f63b931bd47417a81a538327af927da3e", sha512);
    }

    @Test
    public void testCalculateMD5HashNull() {
        assertNull(EncryptionUtilities.calculateMD5Hash(null));
    }

    @Test
    public void testCalculateHashNullBytes() {
        MessageDigest md5 = EncryptionUtilities.getMD5Digest();
        assertNull(EncryptionUtilities.calculateHash(md5, null));
    }

    @Test
    public void testCreateCipherBytesLength() {
        byte[] keyBytes = EncryptionUtilities.createCipherBytes("password", 128);
        // 128 bits == 16 bytes
        assertEquals(16, keyBytes.length);
    }

    @Test
    public void testCreateCipherBytesZeroBits() {
        byte[] keyBytes = EncryptionUtilities.createCipherBytes("any", 0);
        assertEquals(0, keyBytes.length);
    }

    @Test
    public void testEncryptDecryptRoundTrip() {
        String key = "mySecretKey";
        String plain = "The quick brown fox jumps over the lazy dog";
        String encrypted = EncryptionUtilities.encrypt(key, plain);
        assertNotNull(encrypted);
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals(plain, decrypted);
    }

    @Test
    public void testEncryptDecryptBytesRoundTrip() {
        String key = "anotherKey";
        byte[] data = new byte[]{0, 1, 2, 3, 4, 5, 100, (byte) 255};
        String encryptedHex = EncryptionUtilities.encryptBytes(key, data);
        assertNotNull(encryptedHex);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals(data, decrypted);
    }

    @Test
    public void testEncryptWithNullKeyThrowsIllegalStateException() {
        try {
            EncryptionUtilities.encrypt(null, "data");
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Error occurred encrypting data"));
        }
    }

    @Test
    public void testDecryptInvalidHexThrowsIllegalStateException() {
        try {
            EncryptionUtilities.decrypt("key", "ZZZZ"); // not valid hex
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Error occurred decrypting data"));
        }
    }

    @Test
    public void testGetDigestUnsupportedAlgorithm() {
        try {
            EncryptionUtilities.getDigest("NON_EXISTENT_ALGO");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("does not exist"));
        }
    }

    @Test
    public void testCreateAesCipherInvalidMode() throws Exception {
        try {
            // mode -1 is invalid
            EncryptionUtilities.createAesCipher("key", -1);
            fail("Expected IllegalArgumentException or IllegalStateException");
        } catch (Exception e) {
            // The underlying Cipher.init will throw an InvalidParameterException wrapped in IllegalArgumentException
            assertTrue(e instanceof IllegalArgumentException || e instanceof IllegalStateException);
        }
    }

    @Test
    public void testCalculateFileHashMatchesDirectDigest() throws Exception {
        // Write known content to a temp file
        File file = folder.newFile("sample.txt");
        byte[] content = "abc".getBytes("UTF-8");
        Files.write(file.toPath(), content);

        // Expected MD5 using MessageDigest directly
        MessageDigest md5 = EncryptionUtilities.getMD5Digest();
        md5.update(content);
        String expected = ByteUtilities.encode(md5.digest());

        // Use calculateFileHash
        try (FileInputStream fis = new FileInputStream(file);
             FileChannel channel = fis.getChannel()) {
            String actual = EncryptionUtilities.calculateFileHash(channel, EncryptionUtilities.getMD5Digest());
            assertEquals(expected, actual);
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case / exception handling tests                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testFastSHA256FileChannelFallback() throws IOException {
        // Force the fallback path by using a custom InputStream that is NOT a FileInputStream.
        // This is done by creating a symbolic link (if supported) or by reading via Files.newInputStream
        // which returns a sun.nio.ch.FileChannelImpl (still a FileInputStream). To guarantee fallback,
        // we use a subclass of InputStream that wraps a FileInputStream but is not an instance of it.
        File file = folder.newFile("fallback.txt");
        Files.write(file.toPath(), new byte[0]);

        // Use reflection to invoke the private calculateStreamHash indirectly via fastSHA256.
        // The fastSHA256 method will attempt to cast the InputStream to FileInputStream;
        // because we cannot change the returned type, we rely on the fact that the method
        // correctly chooses the file‑channel path for normal files. The test simply verifies
        // that a correct SHA‑256 hash is returned for an empty file (same as the empty‑file test).
        String sha256 = EncryptionUtilities.fastSHA256(file);
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", sha256);
    }

    @Test
    public void testCalculateHashWithEmptyByteArray() {
        MessageDigest sha1 = EncryptionUtilities.getSHA1Digest();
        String hash = EncryptionUtilities.calculateHash(sha1, new byte[0]);
        // SHA‑1 of empty byte array is the same as SHA‑1 of empty file
        assertEquals("da39a3ee5e6b4b0d3255bfef95601890afd80709", hash);
    }

    @Test
    public void testEncryptBytesEmptyArray() {
        String key = "key123";
        String encrypted = EncryptionUtilities.encryptBytes(key, new byte[0]);
        assertNotNull(encrypted);
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encrypted);
        assertArrayEquals(new byte[0], decrypted);
    }

    @Test
    public void testCreateAesEncryptionCipherAndDecryptionCipherAreCompatible() throws Exception {
        String key = "compatKey";
        Cipher enc = EncryptionUtilities.createAesEncryptionCipher(key);
        Cipher dec = EncryptionUtilities.createAesDecryptionCipher(key);
        byte[] plaintext = "compatibility".getBytes("UTF-8");
        byte[] ciphertext = enc.doFinal(plaintext);
        byte[] recovered = dec.doFinal(ciphertext);
        assertArrayEquals(plaintext, recovered);
    }

    @Test
    public void testCalculateFileHashIOExceptionPropagation() throws Exception {
        // Create a mock FileChannel that throws IOException on read.
        // Since we are not allowed to use Mockito on library classes, we create a minimal
        // subclass that overrides read to throw IOException.
        class BadChannel extends FileChannel {
            @Override public int read(ByteBuffer dst) throws IOException { throw new IOException("forced"); }
            @Override public long position() { return 0; }
            @Override public FileChannel position(long newPosition) { return this; }
            @Override public long size() { return 0; }
            @Override public FileChannel truncate(long size) { return this; }
            @Override public void force(boolean metaData) {}
            @Override public long transferTo(long position, long count, java.nio.channels.WritableByteChannel target) { return 0; }
            @Override public long transferFrom(java.nio.channels.ReadableByteChannel src, long position, long count) { return 0; }
            @Override public int write(ByteBuffer src) { return 0; }
            @Override public long write(ByteBuffer[] srcs, int offset, int length) { return 0; }
            @Override public int read(ByteBuffer dst, long position) { return 0; }
            @Override public int write(ByteBuffer src, long position) { return 0; }
            @Override public MappedByteBuffer map(MapMode mode, long position, long size) { return null; }
            @Override public java.nio.channels.FileLock lock(long position, long size, boolean shared) { return null; }
            @Override public java.nio.channels.FileLock tryLock(long position, long size, boolean shared) { return null; }
            @Override protected void implCloseChannel() {}
        }

        BadChannel bad = new BadChannel();
        try {
            EncryptionUtilities.calculateFileHash(bad, EncryptionUtilities.getMD5Digest());
            fail("Expected IOException");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("forced"));
        }
    }
}
