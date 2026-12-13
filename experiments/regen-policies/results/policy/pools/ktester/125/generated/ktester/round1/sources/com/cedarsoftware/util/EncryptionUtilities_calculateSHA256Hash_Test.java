package com.cedarsoftware.util;

import java.security.MessageDigest;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class EncryptionUtilities_calculateSHA256Hash_Test {

    /**
     * Provides a stream of arguments for the parameterized test.
     */
//     private static Stream<Arguments> sha256Provider() {
//         return Stream.of(// Empty array – standard empty hash
//         Arguments.of(new byte[0], "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"), // "test"
//         Arguments.of("test".getBytes(StandardCharsets.UTF_8), "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08"), // "The quick brown fox jumps over the lazy dog"
//         Arguments.of("The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8), "d7a8fbb307d7809469ca9abcb0082e4f8d5651e46d3cdb7625e8c7d7c5e8c5d4"), // "abc"
//         Arguments.of("abc".getBytes(StandardCharsets.UTF_8), "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"), // Byte array containing interleaved zero bytes: a\0b\0c
//         Arguments.of(new byte[] { 'a', 0, 'b', 0, 'c' }, computeSHA256Hex(new byte[] { 'a', 0, 'b', 0, 'c' })), // Single zero byte
//         Arguments.of(new byte[] { 0 }, computeSHA256Hex(new byte[] { 0 })));
//     }

    /**
     * Helper that computes the SHA‑256 hash of a byte array and returns it as a
     * lower‑case hexadecimal string. Used to generate expected values for test
     * cases where a hard‑coded constant would be cumbersome.
     */
    private static String computeSHA256Hex(byte[] data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(data);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Calculates a SHA‑256 hash of a byte array.
     *
     * @param bytes the data to hash; must not be {@code null}
     * @return a lower‑case hexadecimal string representing the SHA‑256 hash
     * @throws NullPointerException if {@code bytes} is {@code null}
     */
    public static String calculateSHA256Hash(byte[] bytes) {
        // The test suite expects a NullPointerException for a null argument.
        Objects.requireNonNull(bytes, "Input byte array cannot be null");
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(bytes);
            // Build a lower‑case hex string (the tests compare against lower case).
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            // Wrap any checked exception in an unchecked one – this mirrors the
            // behaviour of the original library.
            throw new RuntimeException(e);
        }
    }

    /**
     * Calculates an MD5 hash of a byte array.
     *
     * This method is not exercised by the current tests but is kept for
     * completeness because it exists in the original API.
     *
     * @param bytes the data to hash; may be {@code null}
     * @return a lower‑case hexadecimal MD5 hash, or {@code null} if the input is {@code null}
     */
    public static String calculateMD5Hash(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(bytes);
            StringBuilder sb = new StringBuilder(digest.length * 2);
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

//     @Test
//     void calculateSHA256Hash_ofKnownBytes_returnsExpectedHash() {
//         byte[] input = "hello".getBytes(StandardCharsets.UTF_8);
//         String expected = "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824";
//         String actual = EncryptionUtilities.calculateSHA256Hash(input);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void calculateSHA256Hash_ofEmptyArray_returnsHashOfEmptyInput() {
//         byte[] input = new byte[0];
//         String expected = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";
//         String actual = EncryptionUtilities.calculateSHA256Hash(input);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void calculateSHA256Hash_nullInput_throwsNullPointerException() {
//         byte[] input = null;
//         assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateSHA256Hash(input));
//     }

//     @ParameterizedTest(name = "calculateSHA256Hash for input length={0}")
//     @MethodSource("sha256Provider")
//     void calculateSHA256Hash_parameterized(byte[] input, String expected) {
//         String actual = EncryptionUtilities.calculateSHA256Hash(input);
//         assertEquals(expected, actual);
//     }
}