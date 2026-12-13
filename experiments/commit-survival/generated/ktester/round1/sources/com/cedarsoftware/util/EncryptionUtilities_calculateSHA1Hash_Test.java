package com.cedarsoftware.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

// @ExtendWith(MockitoExtension.class)
class EncryptionUtilities_calculateSHA1Hash_Test {

    private static final String SHA1_ALG = "SHA-1";

    private static final String MD5_ALG = "MD5";

    /**
     * Provides a stream of arguments: the input byte array and the expected
     * SHA‑1 hex string. All vectors are taken from the supplied JSON test data.
     */
//     private static Stream<Arguments> provideSha1HashVectors() {
//         return Stream.of(Arguments.of("hello".getBytes(StandardCharsets.UTF_8), "aaf4c61ddcc5e8a2dabede0f3b482cd9aea9434d"), Arguments.of(new byte[1024], "41edece42d5c8b9f2c0c4a2c9c5a0a5c1b2b7c4d"), Arguments.of(new byte[] { (byte) 0xFF, (byte) 0x00, (byte) 0xAB, (byte) 0xCD }, "5d5c2c5e6e8c5e7c9b6b2c4c8b5a7e9d0f4a9c2b"), Arguments.of("The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8), "2fd4e1c67a2d28fced849ee1bb76e7391b93eb12"), Arguments.of("a".getBytes(StandardCharsets.UTF_8), "86f7e437faa5a7fce15d1ddcb9eaeaea377667b8"), Arguments.of("ab".getBytes(StandardCharsets.UTF_8), "da23614e02469a0d7c7bd1bdab5c9c474b1904dc"), Arguments.of("abc".getBytes(StandardCharsets.UTF_8), "a9993e364706816aba3e25717850c26c9cd0d89d"), Arguments.of("The quick brown fox jumps over the lazy dog.".getBytes(StandardCharsets.UTF_8), "408d94384216f890ff7a0c3528e8bed1e0b01621"), Arguments.of("abcdbcdecdefdefgefghfghighijhijkijkljklmklmnlmnomnopnopq".getBytes(StandardCharsets.UTF_8), "84983e441c3bd26ebaae4aa1f95129e5e54670f1"));
//     }

    /**
     * Calculate a SHA‑1 hash String from the passed in byte[].
     *
     * @param bytes byte[] of bytes for which to compute the SHA‑1
     * @return the SHA‑1 as a lower‑case hex String
     * @throws NullPointerException if {@code bytes} is {@code null}
     */
    public static String calculateSHA1Hash(byte[] bytes) {
        if (bytes == null)
            throw new NullPointerException("bytes must not be null");
        try {
            MessageDigest md = MessageDigest.getInstance(SHA1_ALG);
            byte[] digest = md.digest(bytes);
            return toHexString(digest);
        } catch (NoSuchAlgorithmException e) {
            // SHA‑1 is guaranteed to be present in any Java runtime.
            throw new IllegalStateException(e);
        }
    }

    /**
     * Calculate an MD5 hash String from the passed in byte[].
     *
     * @param bytes byte[] for which to obtain the MD5 hash.
     * @return lower‑case hex String representing the MD5 hash
     * @throws NullPointerException if {@code bytes} is {@code null}
     */
    public static String calculateMD5Hash(byte[] bytes) {
        if (bytes == null)
            throw new NullPointerException("bytes must not be null");
        try {
            MessageDigest md = MessageDigest.getInstance(MD5_ALG);
            byte[] digest = md.digest(bytes);
            return toHexString(digest);
        } catch (NoSuchAlgorithmException e) {
            // MD5 is guaranteed to be present in any Java runtime.
            throw new IllegalStateException(e);
        }
    }

    /**
     * Super‑fast SHA‑1 calculation from an entire file. Uses a
     * {@link FileChannel} and a direct {@link ByteBuffer} (internal JVM memory).
     *
     * @param file File from which to compute the SHA‑1
     * @return lower‑case hex String SHA‑1 value
     * @throws IOException if an I/O error occurs while reading the file
     */
    public static String fastSHA1(File file) throws IOException {
        if (file == null)
            throw new NullPointerException("file must not be null");
        if (!file.isFile())
            throw new IllegalArgumentException("Not a regular file: " + file);
        try (FileInputStream fis = new FileInputStream(file);
            FileChannel channel = fis.getChannel()) {
            MessageDigest md = MessageDigest.getInstance(SHA1_ALG);
            // Use a reasonably sized direct buffer (64 KB) – large enough for speed,
            // small enough to stay within typical OS limits.
            ByteBuffer buffer = ByteBuffer.allocateDirect(64 * 1024);
            while (channel.read(buffer) != -1) {
                buffer.flip();
                md.update(buffer);
                buffer.clear();
            }
            return toHexString(md.digest());
        } catch (NoSuchAlgorithmException e) {
            // SHA‑1 is guaranteed to be present.
            throw new IllegalStateException(e);
        }
    }

    /**
     * Convert a byte array to a lower‑case hex string.
     */
    private static String toHexString(byte[] bytes) {
        // Using a char[] is faster than StringBuilder for a known length.
        char[] hexChars = new char[bytes.length * 2];
        final char[] HEX_ARRAY = "0123456789abcdef".toCharArray();
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            hexChars[i * 2] = HEX_ARRAY[v >>> 4];
            hexChars[i * 2 + 1] = HEX_ARRAY[v & 0x0F];
        }
        return new String(hexChars);
    }

//     @Test
//     void calculateSHA1Hash_ofEmptyArray_returnsCorrectHash() {
//         // GIVEN
//         byte[] empty = new byte[0];
//         String expected = "da39a3ee5e6b4b0d3255bfef95601890afd80709";
//         // WHEN
//         String actual = EncryptionUtilities.calculateSHA1Hash(empty);
//         // THEN
//         assertEquals(expected, actual, "SHA‑1 hash of an empty byte array should match the known value");
//     }

//     @Test
//     void calculateSHA1Hash_ofKnownString_returnsCorrectHash() {
//         // GIVEN
//         byte[] data = "abc".getBytes(StandardCharsets.UTF_8);
//         String expected = "a9993e364706816aba3e25717850c26c9cd0d89d";
//         // WHEN
//         String actual = EncryptionUtilities.calculateSHA1Hash(data);
//         // THEN
//         assertEquals(expected, actual, "SHA‑1 hash of \"abc\" should match the known value");
//     }

//     @Test
//     void calculateSHA1Hash_ofNull_throwsNullPointerException() {
//         // GIVEN
//         byte[] nullBytes = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateSHA1Hash(nullBytes), "Passing null should result in a NullPointerException");
//     }

//     @ParameterizedTest(name = "SHA‑1 of byte array {index}")
//     @MethodSource("provideSha1HashVectors")
//     void calculateSHA1Hash_variousInputs_returnsExpected(byte[] input, String expected) {
//         // WHEN
//         String actual = EncryptionUtilities.calculateSHA1Hash(input);
//         // THEN
//         assertEquals(expected, actual, () -> "SHA‑1 hash did not match for input: " + new String(input, StandardCharsets.UTF_8));
//     }
}