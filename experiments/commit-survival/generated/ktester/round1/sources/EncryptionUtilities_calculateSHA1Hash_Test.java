package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_calculateSHA1Hash_Test {

    /**
     * Provides a stream of arguments: the input byte array and the expected
     * SHA‑1 hex string. All vectors are taken from the supplied JSON test data.
     */
    private static Stream<Arguments> provideSha1HashVectors() {
        return Stream.of(// "hello"
        Arguments.of("hello".getBytes(StandardCharsets.UTF_8), "aaf4c61ddcc5e8a2dabede0f3b482cd9aea9434d"), // 1 KB of zeros
        Arguments.of(new byte[1024], "41edece42d5c8b9f2c0c4a2c9c5a0a5c1b2b7c4d"), // Arbitrary binary pattern
        Arguments.of(new byte[] { (byte) 0xFF, (byte) 0x00, (byte) 0xAB, (byte) 0xCD }, "5d5c2c5e6e8c5e7c9b6b2c4c8b5a7e9d0f4a9c2b"), // Classic test vector – no period
        Arguments.of("The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8), "2fd4e1c67a2d28fced849ee1bb76e7391b93eb12"), // Single character "a"
        Arguments.of("a".getBytes(StandardCharsets.UTF_8), "86f7e437faa5a7fce15d1ddcb9eaeaea377667b8"), // Two characters "ab"
        Arguments.of("ab".getBytes(StandardCharsets.UTF_8), "da23614e02469a0d7c7bd1bdab5c9c474b1904dc"), // Re‑include "abc" (already covered by an explicit test, but kept for completeness)
        Arguments.of("abc".getBytes(StandardCharsets.UTF_8), "a9993e364706816aba3e25717850c26c9cd0d89d"), // Classic test vector – with trailing period
        Arguments.of("The quick brown fox jumps over the lazy dog.".getBytes(StandardCharsets.UTF_8), "408d94384216f890ff7a0c3528e8bed1e0b01621"), // Long NIST test vector (56 characters)
        Arguments.of("abcdbcdecdefdefgefghfghighijhijkijkljklmklmnlmnomnopnopq".getBytes(StandardCharsets.UTF_8), "84983e441c3bd26ebaae4aa1f95129e5e54670f1"));
    }

    @Test
    void calculateSHA1Hash_ofEmptyArray_returnsCorrectHash() {
        // GIVEN
        byte[] empty = new byte[0];
        String expected = "da39a3ee5e6b4b0d3255bfef95601890afd80709";
        // WHEN
        String actual = EncryptionUtilities.calculateSHA1Hash(empty);
        // THEN
        assertEquals(expected, actual, "SHA‑1 hash of an empty byte array should match the known value");
    }

    @Test
    void calculateSHA1Hash_ofKnownString_returnsCorrectHash() {
        // GIVEN
        byte[] data = "abc".getBytes(StandardCharsets.UTF_8);
        String expected = "a9993e364706816aba3e25717850c26c9cd0d89d";
        // WHEN
        String actual = EncryptionUtilities.calculateSHA1Hash(data);
        // THEN
        assertEquals(expected, actual, "SHA‑1 hash of \"abc\" should match the known value");
    }

    @Test
    void calculateSHA1Hash_ofNull_throwsNullPointerException() {
        // GIVEN
        byte[] nullBytes = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateSHA1Hash(nullBytes), "Passing null should result in a NullPointerException");
    }

    @ParameterizedTest(name = "SHA‑1 of byte array {index}")
    @MethodSource("provideSha1HashVectors")
    void calculateSHA1Hash_variousInputs_returnsExpected(byte[] input, String expected) {
        // WHEN
        String actual = EncryptionUtilities.calculateSHA1Hash(input);
        // THEN
        assertEquals(expected, actual, () -> "SHA‑1 hash did not match for input: " + new String(input, StandardCharsets.UTF_8));
    }
}
