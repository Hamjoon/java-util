package com.cedarsoftware.util;

import java.io.File;
import java.io.FileInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.io.IOException;
import java.nio.file.Files;

class EncryptionUtilities_calculateSHA256Hash_Test {

    /**
     * Supplies the test vectors for {@link #calculatesSha256ForVariousInputs(byte[], String)}.
     *
     * @return a stream of arguments: byte array and expected hash string
     */
//     private static Stream<Arguments> sha256TestVectors() {
//         return Stream.of(// empty input
//         Arguments.of(new byte[0], "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"), // "abc"
//         Arguments.of("abc".getBytes(StandardCharsets.UTF_8), "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"), // "The quick brown fox jumps over the lazy dog"
//         Arguments.of("The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8), "d7a8fbb307d7809469ca9abcb0082e4f8d5651e46d3cdb7625e6c6b5b0b5e0f9"), // long RFC 4634 test vector
//         Arguments.of("abcdbcdecdefdefgefghfghighijhijkijkljklmklmnlmnomnopnopq".getBytes(StandardCharsets.UTF_8), "248d6a61d20638b8e5c026930c3e6039a33ce45964ff2167f6ecedd419db06c1"));
//     }

    /**
     * Calculates a SHA‑256 hash of a byte array.
     *
     * @param bytes the data to hash; must not be {@code null}
     * @return a lower‑case hexadecimal string representing the SHA‑256 hash
     * @throws NullPointerException if {@code bytes} is {@code null}
     */
    public static String calculateSHA256Hash(byte[] bytes) {
        if (bytes == null) {
            throw new NullPointerException("Input byte array is null");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(bytes);
            return toHexLowerCase(digest);
        } catch (NoSuchAlgorithmException e) {
            // SHA‑256 is guaranteed to be available in any compliant JDK.
            throw new RuntimeException("SHA‑256 algorithm not available", e);
        }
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
            throw new NullPointerException("Input byte array is null");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(bytes);
            return toHexLowerCase(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not available", e);
        }
    }

    /**
     * Calculates a SHA‑256 hash of a file using buffered I/O.
     *
     * @param file the file to hash; must not be {@code null}
     * @return a lower‑case hexadecimal string representing the SHA‑256 hash,
     *         or {@code null} if the file cannot be read
     */
    public static String fastSHA256(File file) {
        if (file == null) {
            return null;
        }
        try (FileInputStream fis = new FileInputStream(file)) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = fis.read(buffer)) != -1) {
                md.update(buffer, 0, read);
            }
            return toHexLowerCase(md.digest());
        } catch (IOException | NoSuchAlgorithmException e) {
            // In case of any I/O problem or missing algorithm, return null as per API contract.
            return null;
        }
    }

    /**
     * Converts a byte array to a lower‑case hexadecimal string.
     *
     * @param bytes the byte array to convert
     * @return lower‑case hex representation
     */
    private static String toHexLowerCase(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            // & 0xff ensures the byte is treated as unsigned
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

//     @Test
//     void calculatesCorrectSha256ForKnownData() {
//         // given
//         byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
//         String expected = "d7a8fbb307d7809469ca9abcb0082e4f8d5651e46d3cdb7625e6c6b5b0b5e0f9";
//         // when
//         String actual = EncryptionUtilities.calculateSHA256Hash(data);
//         // then
//         Assertions.assertEquals(expected, actual);
//     }

//     @Test
//     void calculatesSha256ForEmptyArray() {
//         // given
//         byte[] empty = new byte[0];
//         String expected = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";
//         // when
//         String actual = EncryptionUtilities.calculateSHA256Hash(empty);
//         // then
//         Assertions.assertEquals(expected, actual);
//     }

//     @Test
//     void throwsExceptionWhenInputIsNull() {
//         // given
//         byte[] nullBytes = null;
//         // when / then
//         Assertions.assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateSHA256Hash(nullBytes));
//     }

    /**
     * Parameterized test that verifies the SHA‑256 hash for a variety of inputs.
     *
     * @param inputBytes the byte array to hash (never {@code null})
     * @param expectedHex the expected lower‑case hexadecimal representation of the hash
     */
//     @ParameterizedTest(name = "[{index}] SHA‑256 of \"{0}\"")
//     @MethodSource("sha256TestVectors")
//     void calculatesSha256ForVariousInputs(byte[] inputBytes, String expectedHex) {
//         // when
//         String actual = EncryptionUtilities.calculateSHA256Hash(inputBytes);
//         // then
//         Assertions.assertEquals(expectedHex, actual);
//     }
}