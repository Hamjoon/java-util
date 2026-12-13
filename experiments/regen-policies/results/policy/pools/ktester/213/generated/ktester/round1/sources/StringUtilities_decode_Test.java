package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.of;
import org.mockito.junit.jupiter.MockitoExtension;

// Mockito not required for these tests but kept from the template
@ExtendWith(MockitoExtension.class)
class StringUtilities_decode_Test {

    private static Stream<Arguments> validHexStrings() {
        return Stream.of(// empty string → empty byte array
        of("", new byte[] {}), // single byte
        of("00", new byte[] { 0x00 }), of("0F", new byte[] { 0x0F }), of("ff", new byte[] { (byte) 0xFF }), // multiple bytes, mixed case
        of("012345", new byte[] { 0x01, 0x23, 0x45 }), of("deadBEEF", new byte[] { (byte) 0xDE, (byte) 0xAD, (byte) 0xBE, (byte) 0xEF }), of("a1b2c3d4e5f6", new byte[] { (byte) 0xA1, (byte) 0xB2, (byte) 0xC3, (byte) 0xD4, (byte) 0xE5, (byte) 0xF6 }), // additional cases from the specification
        of("0A1B", new byte[] { 0x0A, 0x1B }), // (hi=-1, lo=1) → -15
        of("G1", new byte[] { (byte) -15 }), // 0xAF → -81
        of("aF", new byte[] { (byte) -81 }), of("1234567890ABCDEF", new byte[] { 0x12, 0x34, 0x56, 0x78, (byte) 0x90, (byte) 0xAB, (byte) 0xCD, (byte) 0xEF }), of("FF", new byte[] { (byte) -1 }), of("7F", new byte[] { 0x7F }), of("80", new byte[] { (byte) -128 }), // (10*16)+(-1)=159 → -97
        of("AZ", new byte[] { (byte) -97 }), // (-1*16)+0 = -16
        of("G0", new byte[] { (byte) -16 }), // (-1*16)+(-1) = -17
        of("GG", new byte[] { (byte) -17 }), // four spaces → two bytes of -17
        of("    ", new byte[] { (byte) -17, (byte) -17 }), // two copyright signs
        of("\u00A9\u00A9", new byte[] { (byte) -17 }), // '+' and '-' are non‑hex
        of("+-", new byte[] { (byte) -17 }));
    }

    @ParameterizedTest
    @MethodSource("validHexStrings")
    void decode_validEvenLengthHex_returnsExpectedBytes(String hex, byte[] expected) {
        byte[] actual = StringUtilities.decode(hex);
        assertArrayEquals(expected, actual, () -> "decode(\"" + hex + "\") did not produce the expected byte array");
    }

    @Test
    void decode_oddLengthString_returnsNull() {
        // length 1
        assertNull(StringUtilities.decode("A"));
        // length 3
        assertNull(StringUtilities.decode("ABC"));
        // length 5
        assertNull(StringUtilities.decode("12345"));
        // another odd length example
        assertNull(StringUtilities.decode("ABCDEF1"));
    }

    @Test
    void decode_nullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringUtilities.decode(null));
    }

    @Test
    void decode_invalidHexCharacters_returnsArrayWithNegativeValues() {
        // Character.digit returns -1 for non‑hex characters, which leads to a negative byte value.
        // both characters are invalid hex digits
        String input = "zz";
        byte[] result = StringUtilities.decode(input);
        assertNotNull(result);
        assertEquals(1, result.length);
        // (hi = -1, lo = -1) → (-1 * 16) + (-1) = -17 → (byte) -17 == 0xEF
        assertEquals((byte) 0xEF, result[0], () -> "Expected byte value 0xEF (-17) for input \"zz\"");
    }
}