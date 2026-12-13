package com.cedarsoftware.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StringUtilities_encode_Test {

    private static final char[] HEX_DIGITS = "0123456789abcdef".toCharArray();

    private static Stream<Arguments> singleByteProvider() {
        return Stream.of(Arguments.of((byte) 0x00, "00"), Arguments.of((byte) 0x0F, "0f"), Arguments.of((byte) 0xF0, "f0"), Arguments.of((byte) 0xFF, "ff"), Arguments.of((byte) 0x5A, "5a"), Arguments.of((byte) 0xA5, "a5"));
    }

    private static Stream<Arguments> randomByteArrayProvider() {
        return Stream.of(Arguments.of(new byte[] { 0x01, 0x23, 0x45, 0x67 }), Arguments.of(new byte[] { (byte) 0x89, (byte) 0xAB, (byte) 0xCD, (byte) 0xEF }), Arguments.of(new byte[] { 0x00, 0x11, 0x22, 0x33, 0x44, 0x55 }), Arguments.of(new byte[] { (byte) 0xFF, (byte) 0xEE, (byte) 0xDD, (byte) 0xCC, (byte) 0xBB, (byte) 0xAA }));
    }

    private static char toHexChar(int value) {
        if (value < 0 || value > 15) {
            throw new IllegalArgumentException("value must be between 0 and 15 inclusive");
        }
        return (char) (value < 10 ? ('0' + value) : ('a' + (value - 10)));
    }

    public static String encode(byte[] bytes) {
        if (bytes == null) {
            throw new NullPointerException("bytes");
        }
        if (bytes.length == 0) {
            return "";
        }
        char[] result = new char[bytes.length * 2];
        int pos = 0;
        for (byte b : bytes) {
            int v = b & 0xFF;
            result[pos++] = HEX_DIGITS[v >>> 4];
            result[pos++] = HEX_DIGITS[v & 0x0F];
        }
        return new String(result);
    }

    @Test
    void encode_givenEmptyArray_returnsEmptyString() {
        byte[] input = new byte[0];
        String result = StringUtilities.encode(input);
        assertEquals("", result, "Encoding an empty byte array should yield an empty string");
    }

    @Test
    void encode_givenNullArray_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringUtilities.encode(null));
    }

    @ParameterizedTest
    @MethodSource("singleByteProvider")
    void encode_givenSingleByte_returnsTwoHexChars(byte input, String expectedHex) {
        String result = StringUtilities.encode(new byte[] { input });
        assertEquals(expectedHex, result, () -> String.format("Encoding byte 0x%02X should produce \"%s\"", input, expectedHex));
    }

    @Test
    void encode_givenMultipleBytes_returnsConcatenatedHexString() {
        byte[] input = new byte[] { 0x12, (byte) 0xAB, 0x00, (byte) 0xFF };
        String expected = "12ab00ff";
        String actual = StringUtilities.encode(input);
        assertEquals(expected, actual, "Encoding a multi‑byte array should concatenate each byte's two‑character hex representation");
    }

    @ParameterizedTest
    @MethodSource("randomByteArrayProvider")
    void encode_randomByteArray_isConsistentWithManualHexConversion(byte[] input) {
        StringBuilder manual = new StringBuilder(input.length << 1);
        for (byte b : input) {
            manual.append(toHexChar((b >> 4) & 0xF));
            manual.append(toHexChar(b & 0xF));
        }
        String expected = manual.toString();
        String actual = StringUtilities.encode(input);
        assertEquals(expected, actual, "Encoded string should match manual hex conversion");
    }
}
