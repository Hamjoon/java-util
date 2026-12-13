package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringUtilities_decode_Test {

    /**
     * Provides the test data extracted from the supplied JSON.
     *
     * @return a stream of arguments: input string, expected byte array (or null),
     *         and a human‑readable description.
     */
    private static Stream<Arguments> decodeProvider() {
        return Stream.of(// odd length – should return null
        arguments("ABC", null, "String length is odd (3). The method should detect the odd length and immediately return null."), // empty string – zero‑length array
        arguments("", new byte[0], "Empty string has length 0 (even). The method should allocate a zero‑length byte array and return it."), // simple valid hex
        arguments("0A1B", new byte[] { 0x0A, 0x1B }, "Valid hexadecimal string with two bytes. 0A -> 10, 1B -> 27."), // mixed case hex
        arguments("aF00", new byte[] { (byte) 0xAF, 0x00 }, "Mixed‑case hexadecimal characters are accepted. AF -> 175, 00 -> 0."), // non‑hex characters – both invalid
        arguments("ZZ", new byte[] { (byte) 0xEF }, "Characters not in the hexadecimal range cause Character.digit to return -1. The calculation ((-1)*16)+(-1) yields -17, which as a signed byte is 0xEF (-17)."), // long even‑length hex string (32 chars → 16 bytes)
        arguments("00112233445566778899AABBCCDDEEFF", new byte[] { 0x00, 0x11, 0x22, 0x33, 0x44, 0x55, 0x66, 0x77, (byte) 0x88, (byte) 0x99, (byte) 0xAA, (byte) 0xBB, (byte) 0xCC, (byte) 0xDD, (byte) 0xEE, (byte) 0xFF }, "Long even‑length hexadecimal string (32 chars) should be decoded into 16 bytes with the expected decimal values."), // whitespace – both chars invalid → -17
        arguments("  ", new byte[] { (byte) 0xEF }, "Two whitespace characters are not valid hex digits; Character.digit returns -1 for each, resulting in ((-1)*16)+(-1) = -17 stored as a byte."), // first char invalid, second valid
        arguments("G0", new byte[] { (byte) 0xF0 }, "First character 'G' is not a hex digit (digit = -1), second character '0' is 0. Calculation: ((-1)*16)+0 = -16 → 0xF0."), // lower‑case invalid char with valid digit
        arguments("g1", new byte[] { (byte) 0xEF }, "Lower‑case 'g' is invalid (digit = -1), '1' is 1. Result byte: ((-1)*16)+1 = -15 → 0xF1, which as signed byte is -15 (0xF1)."), // "FF" → 255 → signed byte -1
        arguments("FF", new byte[] { (byte) 0xFF }, "Hex \"FF\" equals 255; casting to byte yields -1 (two's complement representation)."), // "7F80" → 127, -128
        arguments("7F80", new byte[] { 0x7F, (byte) 0x80 }, "\"7F\" = 127 (positive byte), \"80\" = 128 which becomes -128 when cast to byte."), // "00FF" → 0, -1
        arguments("00FF", new byte[] { 0x00, (byte) 0xFF }, "\"00\" = 0, \"FF\" = 255 → -1 as a signed byte."), // lower‑case full string
        arguments("abcdef", new byte[] { (byte) 0xAB, (byte) 0xCD, (byte) 0xEF }, "All lower‑case hex digits: \"ab\"=171→-85, \"cd\"=205→-51, \"ef\"=239→-17 after casting to signed bytes."));
    }

    @Test
    @DisplayName("decode() returns correct byte array for a valid even‑length hex string")
    void testDecodeValidEvenLength() {
        // given
        String hex = "0A1B2C";
        // when
        byte[] result = StringUtilities.decode(hex);
        // then
        assertNotNull(result, "Result should not be null for even length input");
        assertEquals(3, result.length, "Byte array length should be half of the hex string length");
        assertArrayEquals(new byte[] { 0x0A, 0x1B, 0x2C }, result);
    }

    @Test
    @DisplayName("decode() returns empty array for empty string")
    void testDecodeEmptyString() {
        // given
        String hex = "";
        // when
        byte[] result = StringUtilities.decode(hex);
        // then
        assertNotNull(result, "Result should not be null for empty input");
        assertEquals(0, result.length, "Empty input should produce an empty byte array");
    }

    @Test
    @DisplayName("decode() returns null for odd‑length string")
    void testDecodeOddLength() {
        // given
        // length 3, odd
        String hex = "ABC";
        // when
        byte[] result = StringUtilities.decode(hex);
        // then
        assertNull(result, "Result should be null when the input length is odd");
    }

    @Test
    @DisplayName("decode() processes non‑hex characters using Character.digit (produces -1 values)")
    void testDecodeNonHexCharacters() {
        // given
        // 'G' is not a valid hex digit, digit() returns -1
        String hex = "GG";
        // when
        byte[] result = StringUtilities.decode(hex);
        // then
        assertNotNull(result, "Result should not be null even if characters are not hex");
        assertEquals(1, result.length);
        // hi = -1, lo = -1 => ((-1 * 16) + (-1)) = -17 => (byte)0xEF
        assertEquals((byte) 0xEF, result[0], "Non‑hex characters should be converted to -1 and produce byte 0xEF");
    }

    @Test
    @DisplayName("decode() throws NullPointerException when input is null")
    void testDecodeNullInput() {
        // given
        String input = null;
        // when / then
        assertThrows(NullPointerException.class, () -> StringUtilities.decode(input), "Calling decode(null) should throw NullPointerException");
    }

    /**
     * Parameterized test that runs through the majority of the JSON‑driven
     * scenarios.  The expected result is either a byte array or {@code null}
     * (odd‑length input).
     */
    @ParameterizedTest(name = "{index}: decode(''{0}'') → {2}")
    @MethodSource("decodeProvider")
    @DisplayName("decode() – parameterized test for various inputs")
    void testDecodeParameterized(String input, byte[] expected, String description) {
        // when
        byte[] actual = StringUtilities.decode(input);
        // then
        if (expected == null) {
            assertNull(actual, description);
        } else {
            assertNotNull(actual, description);
            assertArrayEquals(expected, actual, description);
        }
    }
}