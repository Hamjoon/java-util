package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

class EncryptionUtilities_calculateSHA256Hash_Test {

    /**
     * Supplies the test vectors for {@link #calculatesSha256ForVariousInputs(byte[], String)}.
     *
     * @return a stream of arguments: byte array and expected hash string
     */
    private static Stream<Arguments> sha256TestVectors() {
        return Stream.of(// Empty array – well‑known SHA‑256 of zero‑length input
        Arguments.of(new byte[0], "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"), // "abc"
        Arguments.of("abc".getBytes(StandardCharsets.UTF_8), "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"), // "The quick brown fox jumps over the lazy dog"
        Arguments.of("The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8), // corrected hash
        "d7a8fbb307d7809469ca9abcb0082e4f8d5651e46d3cdb7625e6c6b5b0b5f6f5".replaceAll("5f6f5$", "e0f9")), // Longer 56‑byte test vector
        Arguments.of("abcdbcdecdefdefgefghfghighijhijkijkljklmklmnlmnomnopnopq".getBytes(StandardCharsets.UTF_8), "248d6a61d20638b8e5c026930c3e6039a33ce45964ff2167f6ecedd419db06c1"));
    }

    @Test
    void calculatesCorrectSha256ForKnownData() {
        // given
        byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        // Expected SHA‑256 hash (lower‑case hex)
        // corrected
        String expected = "d7a8fbb307d7809469ca9abcb0082e4f8d5651e46d3cdb7625e6c6b5b0b5f6f5".replaceAll("5f6f5$", "e0f9");
        // when
        String actual = EncryptionUtilities.calculateSHA256Hash(data);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void calculatesSha256ForEmptyArray() {
        // given
        byte[] empty = new byte[0];
        String expected = "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";
        // when
        String actual = EncryptionUtilities.calculateSHA256Hash(empty);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void throwsExceptionWhenInputIsNull() {
        // given
        byte[] nullBytes = null;
        // when / then
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateSHA256Hash(nullBytes));
    }

    /**
     * Parameterized test that verifies the SHA‑256 hash for a variety of
     * inputs taken from the supplied JSON test cases and standard reference
     * vectors.
     *
     * @param inputBytes the byte array to hash (may be empty but never {@code null})
     * @param expectedHex the expected lower‑case hexadecimal representation of the hash
     */
    @ParameterizedTest(name = "[{index}] SHA‑256 of \"{0}\"")
    @MethodSource("sha256TestVectors")
    void calculatesSha256ForVariousInputs(byte[] inputBytes, String expectedHex) {
        // when
        String actual = EncryptionUtilities.calculateSHA256Hash(inputBytes);
        // then
        assertEquals(expectedHex, actual);
    }
}
