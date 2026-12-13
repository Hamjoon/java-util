package com.cedarsoftware.util;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.io.FileInputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.security.DigestInputStream;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import javax.crypto.spec.IvParameterSpec;

// @ExtendWith(MockitoExtension.class)
class EncryptionUtilities_calculateMD5Hash_Test {

    /**
     * Provides a stream of {@code byte[]} inputs together with their expected MD5 hex strings.
     */
//     private static Stream<Arguments> md5HashProvider() {
//         return Stream.of(Arguments.of(toByteArray(new int[] {}), "d41d8cd98f00b204e9800998ecf8427e"), Arguments.of(toByteArray(new int[] { 104, 101, 108, 108, 111 }), "5d41402abc4b2a76b9719d911017c592"), Arguments.of(toByteArray(new int[] { 84, 104, 101, 32, 113, 117, 105, 99, 107, 32, 98, 114, 111, 119, 110, 32, 102, 111, 120, 32, 106, 117, 109, 112, 115, 32, 111, 118, 101, 114, 32, 116, 104, 101, 32, 108, 97, 122, 121, 32, 100, 111, 103 }), "9e107d9d372bb6826bd81d3542a419d6"), Arguments.of(toByteArray(new int[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31 }), "4e07408562bedb8b60ce05c1decfe3ad"), Arguments.of(toByteArray(new int[] { 97, 98, 99 }), "900150983cd24fb0d6963f7d28e17f72"), Arguments.of(toByteArray(new int[] { 97 }), "0cc175b9c0f1b6a831c399e269772661"), Arguments.of(toByteArray(new int[] { 109, 101, 115, 115, 97, 103, 101, 32, 100, 105, 103, 101, 115, 116 }), "f96b697d7cb7938d525a2f31aaf161d0"), Arguments.of(toByteArray(new int[] { 97, 98, 99, 100, 101, 102, 103, 104, 105, 106, 107, 108, 109, 110, 111, 112, 113, 114, 115, 116, 117, 118, 119, 120, 121, 122 }), "c3fcd3d76192e4007dfb496cca67e13b"), Arguments.of(toByteArray(new int[] { 65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 97, 98, 99, 100, 101, 102, 103, 104, 105, 106, 107, 108, 109, 110, 111, 112, 113, 114, 115, 116, 117, 118, 119, 120, 121, 122, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57 }), "d174ab98d277d9f5a5611c2c9f419d9f"));
//     }

    /**
     * Helper that converts an {@code int[]} (values 0‑255) into a {@code byte[]}.
     */
    private static byte[] toByteArray(int[] ints) {
        byte[] bytes = new byte[ints.length];
        for (int i = 0; i < ints.length; i++) {
            bytes[i] = (byte) ints[i];
        }
        return bytes;
    }

    /**
     * Simple utility to render a byte array as a hex string – useful for failure messages.
     */
    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

    /**
     * Calculates an MD5 hash of a byte array.
     *
     * @param bytes the data to hash; must not be {@code null}
     * @return a lower‑case hexadecimal string representing the MD5 hash
     * @throws NullPointerException if {@code bytes} is {@code null}
     */
    public static String calculateMD5Hash(byte[] bytes) {
        if (bytes == null) {
            throw new NullPointerException("Input byte array cannot be null");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(bytes);
            return toHexLowerCase(digest);
        } catch (NoSuchAlgorithmException e) {
            // MD5 is guaranteed to be present on every Java platform
            throw new RuntimeException("MD5 algorithm not available", e);
        }
    }

    /**
     * Calculates an MD5 hash of a file using optimized I/O operations.
     *
     * @param file the file to hash; must exist and be readable
     * @return a lower‑case hexadecimal string of the MD5 hash, or {@code null} if the file cannot be read
     */
    public static String fastMD5(File file) {
        if (file == null || !file.isFile() || !file.canRead()) {
            return null;
        }
        try (FileInputStream fis = new FileInputStream(file);
            FileChannel channel = fis.getChannel()) {
            MessageDigest md = MessageDigest.getInstance("MD5");
            // 64 KB
            ByteBuffer buffer = ByteBuffer.allocateDirect(64 * 1024);
            while (channel.read(buffer) != -1) {
                buffer.flip();
                md.update(buffer);
                buffer.clear();
            }
            return toHexLowerCase(md.digest());
        } catch (Exception e) {
            // Any I/O or algorithm problem – return null as per contract
            return null;
        }
    }

    /**
     * Calculates a SHA‑1 hash of a byte array.
     *
     * @param bytes the data to hash; must not be {@code null}
     * @return a lower‑case hexadecimal string of the SHA‑1 hash
     * @throws NullPointerException if {@code bytes} is {@code null}
     */
    public static String calculateSHA1Hash(byte[] bytes) {
        if (bytes == null) {
            throw new NullPointerException("Input byte array cannot be null");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] digest = md.digest(bytes);
            return toHexLowerCase(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-1 algorithm not available", e);
        }
    }

    /**
     * Creates an AES cipher with the specified key and mode.
     *
     * @param key  SecretKeySpec for encryption/decryption
     * @param mode {@link Cipher#ENCRYPT_MODE} or {@link Cipher#DECRYPT_MODE}
     * @return configured {@link Cipher} instance
     * @throws Exception if cipher creation fails
     */
    public static Cipher createAesCipher(Key key, int mode) throws Exception {
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        // Derive a 16‑byte IV from the key using MD5 (exactly the first 16 bytes of the MD5 digest)
        byte[] keyBytes = key.getEncoded();
        MessageDigest md = MessageDigest.getInstance("MD5");
        // 16‑byte MD5 output
        byte[] ivBytes = md.digest(keyBytes);
        IvParameterSpec ivSpec = new IvParameterSpec(ivBytes, 0, 16);
        cipher.init(mode, key, ivSpec);
        return cipher;
    }

    /**
     * Fast SHA‑1 hash of a file (mirrors {@link #fastMD5(File)}).
     *
     * @param file the file to hash
     * @return lower‑case hexadecimal SHA‑1 hash, or {@code null} on failure
     */
    public static String fastSHA1(File file) {
        if (file == null || !file.isFile() || !file.canRead()) {
            return null;
        }
        try (FileInputStream fis = new FileInputStream(file);
            FileChannel channel = fis.getChannel()) {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            ByteBuffer buffer = ByteBuffer.allocateDirect(64 * 1024);
            while (channel.read(buffer) != -1) {
                buffer.flip();
                md.update(buffer);
                buffer.clear();
            }
            return toHexLowerCase(md.digest());
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Converts a byte array to a lower‑case hexadecimal string.
     *
     * @param bytes the data to convert; must not be {@code null}
     * @return lower‑case hex representation
     */
    private static String toHexLowerCase(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

//     @Test
//     @DisplayName("calculateMD5Hash returns correct hash for a known string")
//     void calculateMD5Hash_knownString_returnsExpectedHash() {
//         // given
//         String input = "The quick brown fox jumps over the lazy dog";
//         byte[] bytes = input.getBytes(StandardCharsets.UTF_8);
//         String expected = "9e107d9d372bb6826bd81d3542a419d6";
//         // when
//         String actual = EncryptionUtilities.calculateMD5Hash(bytes);
//         // then
//         assertEquals(expected, actual, "MD5 hash of the classic pangram should match the known value");
//     }

//     @Test
//     @DisplayName("calculateMD5Hash returns correct hash for an empty byte array")
//     void calculateMD5Hash_emptyArray_returnsExpectedHash() {
//         // given
//         byte[] empty = new byte[0];
//         String expected = "d41d8cd98f00b204e9800998ecf8427e";
//         // when
//         String actual = EncryptionUtilities.calculateMD5Hash(empty);
//         // then
//         assertEquals(expected, actual, "MD5 hash of an empty byte array should be the well‑known empty‑string hash");
//     }

//     @Test
//     @DisplayName("calculateMD5Hash throws NullPointerException when input is null")
//     void calculateMD5Hash_nullInput_throwsNPE() {
//         // given
//         byte[] nullBytes = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateMD5Hash(nullBytes), "Passing null should result in a NullPointerException");
//     }

//     @ParameterizedTest(name = "MD5 hash of case #{index}")
//     @MethodSource("md5HashProvider")
//     @DisplayName("calculateMD5Hash produces expected hash for various byte arrays")
//     void calculateMD5Hash_variousInputs(byte[] input, String expected) {
//         // when
//         String actual = EncryptionUtilities.calculateMD5Hash(input);
//         // then
//         assertEquals(expected, actual, () -> "MD5 hash did not match for input: " + bytesToHex(input));
//     }
}