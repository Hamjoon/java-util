package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class StringUtilities_decode_Test {

    /**
     * Provides a stream of arguments: the hex string and the expected byte array.
     */
    private static Stream<Arguments> validHexProvider() {
        return Stream.of(// "0A1B" → {0x0A, 0x1B}
        Arguments.of("0A1B", new byte[] { 0x0A, 0x1B }), // "aF" → {0xAF}
        Arguments.of("aF", new byte[] { (byte) 0xAF }), // empty string → empty array
        Arguments.of("", new byte[0]), // mixed case, longer string
        Arguments.of("AaBbCc", new byte[] { 0x0A, 0x0B, 0x0C }), // upper‑case example from original test
        Arguments.of("0A1B2C", new byte[] { 0x0A, 0x1B, 0x2C }));
    }

    /**
     * Provides odd‑length strings.
     */
    private static Stream<Arguments> oddLengthProvider() {
        return Stream.of(Arguments.of("0"), Arguments.of("ABC"), Arguments.of("12345"));
    }

    @Test
    @DisplayName("decode should convert a valid even‑length hex string to the correct byte array")
    void testDecode_validHexString() {
        // "0A1B2C" -> {0x0A, 0x1B, 0x2C}
        byte[] expected = new byte[] { 0x0A, 0x1B, 0x2C };
        byte[] actual = StringUtilities.decode("0A1B2C");
        assertArrayEquals(expected, actual);
    }

    @Test
    @DisplayName("decode should be case‑insensitive for hex digits")
    void testDecode_caseInsensitive() {
        // mixed case input should produce the same result as upper‑case
        byte[] expected = StringUtilities.decode("AaBbCc");
        byte[] actual = StringUtilities.decode("aAbBcC");
        assertArrayEquals(expected, actual);
    }

    @Test
    @DisplayName("decode should return null for strings with odd length")
    void testDecode_oddLengthReturnsNull() {
        // 3 characters
        assertNull(StringUtilities.decode("ABC"));
        // 5 characters
        assertNull(StringUtilities.decode("12345"));
    }

    @Test
    @DisplayName("decode should handle an empty string and return an empty array")
    void testDecode_emptyString() {
        byte[] result = StringUtilities.decode("");
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    @DisplayName("decode should treat non‑hex characters as -1 (Character.digit returns -1)")
    void testDecode_invalidHexCharacter() {
        // 'G' is not a valid hex digit, Character.digit returns -1
        // Expected byte: ((-1) * 16) + 0 = -16 (0xF0)
        byte[] expected = new byte[] { (byte) 0xF0 };
        byte[] actual = StringUtilities.decode("G0");
        assertArrayEquals(expected, actual);
    }

    @Test
    @DisplayName("decode should throw NullPointerException when passed null")
    void testDecode_nullInput() {
        assertThrows(NullPointerException.class, () -> StringUtilities.decode(null));
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for valid hexadecimal strings
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] decode(\"{0}\") → {1}")
    @MethodSource("validHexProvider")
    @DisplayName("decode should convert a valid even‑length hex string to the correct byte array")
    void testDecode_validHexStrings(String input, byte[] expected) {
        byte[] actual = StringUtilities.decode(input);
        assertArrayEquals(expected, actual, () -> "Failed for input \"" + input + "\"");
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for odd‑length inputs (should return null)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] decode(\"{0}\") → null")
    @MethodSource("oddLengthProvider")
    @DisplayName("decode should return null for strings with odd length")
    void testDecode_oddLengthStrings(String input) {
        assertNull(StringUtilities.decode(input), () -> "Expected null for odd‑length input \"" + input + "\"");
    }
}
