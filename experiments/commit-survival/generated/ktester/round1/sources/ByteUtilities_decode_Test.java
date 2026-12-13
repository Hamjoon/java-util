package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ByteUtilities_decode_Test {

    private static Stream<Arguments> provideValidHexCases() {
        return Stream.of(// Empty string → empty array
        Arguments.of("", new byte[] {}), // Single byte 0x00
        Arguments.of("00", new byte[] { 0 }), // Single byte 0xFF (signed -1)
        Arguments.of("FF", new byte[] { (byte) 0xFF }), // Multiple bytes, normal hex
        Arguments.of("0A1B2C", new byte[] { 0x0A, 0x1B, 0x2C }), // Mixed‑case hex characters
        Arguments.of("aBcDeF", new byte[] { (byte) 0xAB, (byte) 0xCD, (byte) 0xEF }));
    }

    private static Stream<Arguments> provideInvalidLengthCases() {
        return Stream.of(Arguments.of("ABC"), Arguments.of("0"));
    }

    private static Stream<Arguments> provideNonHexCases() {
        return Stream.of(// Both characters invalid: hi=-1, lo=-1 → (-1*16)+(-1) = -17
        Arguments.of("GG", new byte[] { (byte) -17 }), // Second character is a space (invalid): hi=0, lo=-1 → -1
        Arguments.of("0 ", new byte[] { (byte) -1 }), // First character invalid (hi=-1), second valid (lo=1): (-1*16)+1 = -15
        Arguments.of("Z1", new byte[] { (byte) -15 }), // First valid (0), second invalid (G → -1): 0*16 + (-1) = -1
        Arguments.of("0G", new byte[] { (byte) -1 }));
    }

    /**
     * Verify that a normal even‑length hexadecimal string is decoded correctly.
     */
    @Test
    void decode_ValidHexString_ReturnsExpectedBytes() {
        // given
        // mixed case, even length (12 chars → 6 bytes)
        String hex = "0A1b2C3d4E5f";
        // when
        byte[] result = ByteUtilities.decode(hex);
        // then
        byte[] expected = new byte[] { (byte) 0x0A, (byte) 0x1B, (byte) 0x2C, (byte) 0x3D, (byte) 0x4E, (byte) 0x5F };
        assertArrayEquals(expected, result, "Decoded bytes do not match expected values");
    }

    /**
     * An odd‑length string cannot be parsed; the method should return {@code null}.
     */
    @Test
    void decode_OddLengthString_ReturnsNull() {
        // given
        // length 3
        String oddHex = "ABC";
        // when
        byte[] result = ByteUtilities.decode(oddHex);
        // then
        assertNull(result, "Method should return null for odd‑length input");
    }

    /**
     * An empty string is a valid even‑length input and should result in a zero‑length array.
     */
    @Test
    void decode_EmptyString_ReturnsEmptyArray() {
        // given
        String empty = "";
        // when
        byte[] result = ByteUtilities.decode(empty);
        // then
        assertNotNull(result, "Result should not be null for empty input");
        assertEquals(0, result.length, "Resulting array should have length 0");
    }

    /**
     * Verify that the method correctly handles hexadecimal digits '0'‑'9' and 'a'‑'f'/'A'‑'F'.
     */
    @Test
    void decode_AllHexDigits_ReturnsCorrectByteValues() {
        // given
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            sb.append(Integer.toHexString(i));
        }
        // sb now contains "0123456789abcdef"
        // length 16 → 8 bytes
        String hex = sb.toString();
        // when
        byte[] result = ByteUtilities.decode(hex);
        // then
        byte[] expected = new byte[] { // 0x0 0x1 → 0x01
        0x01, 0x23, 0x45, 0x67, (byte) 0x89, (byte) 0xAB, (byte) 0xCD, (byte) 0xEF };
        assertArrayEquals(expected, result, "All hex digits should be decoded correctly");
    }

    /**
     * Valid hexadecimal inputs (including empty string) that should decode to the
     * expected byte array. The expected values are expressed as signed bytes,
     * matching Java's {@code byte} semantics.
     */
    @ParameterizedTest(name = "decode \"{0}\" → {1}")
    @MethodSource("provideValidHexCases")
    void decode_ValidHex_ReturnsExpected(String hex, byte[] expected) {
        byte[] result = ByteUtilities.decode(hex);
        assertArrayEquals(expected, result, () -> "Decoding of \"" + hex + "\" did not produce the expected byte array");
    }

    /**
     * Inputs with an odd number of characters should cause the method to return {@code null}.
     */
    @ParameterizedTest(name = "decode odd‑length \"{0}\" → null")
    @MethodSource("provideInvalidLengthCases")
    void decode_InvalidLength_ReturnsNull(String hex) {
        assertNull(ByteUtilities.decode(hex), () -> "Expected null for odd‑length input \"" + hex + "\"");
    }

    /**
     * Passing {@code null} as the input string should result in a {@link NullPointerException},
     * because the implementation invokes {@code s.length()} without a null‑check.
     */
    @Test
    void decode_NullInput_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ByteUtilities.decode(null), "decode(null) should throw NullPointerException");
    }

    /**
     * Non‑hexadecimal characters are not validated; {@link Character#digit(char, int)} returns {@code -1}
     * for such characters, which leads to negative byte values after the arithmetic
     * {@code hi * 16 + lo}. These tests verify that behaviour.
     */
    @ParameterizedTest(name = "decode non‑hex \"{0}\" → {1}")
    @MethodSource("provideNonHexCases")
    void decode_NonHexCharacters_ReturnsCalculatedBytes(String hex, byte[] expected) {
        byte[] result = ByteUtilities.decode(hex);
        assertArrayEquals(expected, result, () -> "Decoding of non‑hex input \"" + hex + "\" did not match expected bytes");
    }
}
