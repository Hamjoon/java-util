package com.cedarsoftware.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_calculateSHA1Hash_Test {

    /**
     * Supplies test vectors extracted from the JSON specification.
     * Includes empty input, short strings, a 1000‑byte “a” array,
     * the classic pangram (with and without period) and the long
     * RFC‑3174 test vector.
     */
    private static Stream<Arguments> sha1TestVectors() {
        return Stream.of(
                Arguments.of(new byte[0],
                        "da39a3ee5e6b4b0d3255bfef95601890afd80709",
                        "Empty byte array should produce SHA‑1 of zero‑length data"),
                Arguments.of(new byte[]{97, 98, 99},
                        "a9993e364706816aba3e25717850c26c9cd0d89d",
                        "SHA‑1 of ASCII \"abc\""),
                Arguments.of(createRepeatedByteArray((byte) 'a', 1000),
                        "34aa973c1c4caa4f6bb4b636e07f94b9b5c7c8f5",
                        "SHA‑1 of a 1000‑byte array of 'a'"),
                Arguments.of(new byte[]{84, 104, 101, 32, 113, 117, 105, 99, 107, 32, 98, 114, 111, 119, 110, 32,
                                102, 111, 120, 32, 106, 117, 109, 112, 115, 32, 111, 118, 101, 114, 32, 116,
                                104, 101, 32, 108, 97, 122, 121, 32, 100, 111, 103},
                        "2fd4e1c67a2d28fced849ee1bb76e7391b93eb12",
                        "SHA‑1 of classic pangram without period"),
                Arguments.of(new byte[]{84, 104, 101, 32, 113, 117, 105, 99, 107, 32, 98, 114, 111, 119, 110, 32,
                                102, 111, 120, 32, 106, 117, 109, 112, 115, 32, 111, 118, 101, 114, 32, 116,
                                104, 101, 32, 108, 97, 122, 121, 32, 100, 111, 103, 46},
                        "408d94384216f890ff7a0c3528e8bed1e0b01621",
                        "SHA‑1 of classic pangram with trailing period"),
                Arguments.of(new byte[]{97, 98, 99, 100, 98, 99, 100, 101, 99, 100, 101, 102, 100, 101, 102, 103,
                                101, 102, 103, 104, 102, 103, 104, 105, 103, 104, 105, 106, 104, 105, 106,
                                107, 105, 106, 107, 108, 106, 107, 108, 109, 107, 108, 109, 110, 108, 109,
                                110, 111, 109, 110, 111, 112, 110, 111, 112, 113},
                        "84983e441c3bd26ebaae4aa1f95129e5e54670f1",
                        "Standard SHA‑1 test vector from RFC‑3174")
        );
    }

    /**
     * Helper that creates a byte array filled with a repeated byte value.
     *
     * @param value the byte to repeat
     * @param count how many times to repeat it
     * @return a new byte array of length {@code count}
     */
    private static byte[] createRepeatedByteArray(byte value, int count) {
        byte[] arr = new byte[count];
        for (int i = 0; i < count; i++) {
            arr[i] = value;
        }
        return arr;
    }

    /**
     * Calculates a SHA‑1 hash of a byte array.
     *
     * @param bytes the data to hash; must not be {@code null}
     * @return the hexadecimal string (lower‑case) of the SHA‑1 hash
     * @throws NullPointerException if {@code bytes} is {@code null}
     */
    public static String calculateSHA1Hash(byte[] bytes) {
        if (bytes == null) {
            throw new NullPointerException("Input byte array cannot be null");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] digest = md.digest(bytes);
            return toLowerCaseHex(digest);
        } catch (NoSuchAlgorithmException e) {
            // SHA‑1 is guaranteed to be present in any standard Java runtime.
            throw new RuntimeException("SHA-1 algorithm not available", e);
        }
    }

    /**
     * Calculates an MD5 hash of a byte array.
     *
     * @param bytes the data to hash; must not be {@code null}
     * @return the hexadecimal string (lower‑case) of the MD5 hash
     * @throws NullPointerException if {@code bytes} is {@code null}
     */
    public static String calculateMD5Hash(byte[] bytes) {
        if (bytes == null) {
            throw new NullPointerException("Input byte array cannot be null");
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(bytes);
            return toLowerCaseHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not available", e);
        }
    }

    /**
     * Calculates a SHA‑1 hash of a file using a straightforward implementation.
     *
     * @param file the file to hash; must not be {@code null}
     * @return the hexadecimal SHA‑1 hash, or {@code null} if the file cannot be read
     */
    public static String fastSHA1(File file) {
        if (file == null) {
            throw new NullPointerException("File cannot be null");
        }
        try {
            byte[] data = Files.readAllBytes(file.toPath());
            return calculateSHA1Hash(data);
        } catch (IOException e) {
            // In case of an I/O error we follow the documented contract and return null.
            return null;
        }
    }

    /**
     * Helper that converts a byte array into a lower‑case hexadecimal string.
     *
     * @param bytes the byte array to convert
     * @return a lower‑case hexadecimal representation
     */
    private static String toLowerCaseHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    @Test
    void calculateSHA1Hash_ofKnownString_returnsExpectedHash() {
        // given
        byte[] input = "abc".getBytes(StandardCharsets.UTF_8);
        String expected = "a9993e364706816aba3e25717850c26c9cd0d89d";
        // when
        String actual = EncryptionUtilities.calculateSHA1Hash(input);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void calculateSHA1Hash_ofEmptyArray_returnsEmptyStringHash() {
        // given
        byte[] input = new byte[0];
        String expected = "da39a3ee5e6b4b0d3255bfef95601890afd80709";
        // when
        String actual = EncryptionUtilities.calculateSHA1Hash(input);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void calculateSHA1Hash_doesNotModifyInputArray() {
        // given
        byte[] input = "unchanged".getBytes(StandardCharsets.UTF_8);
        byte[] copy = input.clone();
        // when
        EncryptionUtilities.calculateSHA1Hash(input);
        // then
        assertArrayEquals(copy, input, "Input array should remain unchanged after hashing");
    }

    @Test
    void calculateSHA1Hash_nullInput_throwsNullPointerException() {
        // given
        byte[] input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateSHA1Hash(input));
    }

    /**
     * Parameterized test that covers the majority of SHA‑1 test vectors.
     * Each argument supplies a byte array and the expected hexadecimal SHA‑1 hash.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("sha1TestVectors")
    void calculateSHA1Hash_variousInputs_returnsExpectedHash(byte[] input, String expected, String description) {
        // when
        String actual = EncryptionUtilities.calculateSHA1Hash(input);
        // then
        assertEquals(expected, actual, description);
    }
}