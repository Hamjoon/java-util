package com.cedarsoftware.util;

import java.util.Random;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StringUtilities_encode_Test {

    private static final Random RANDOM = new Random();

    private static Stream<Arguments> singleByteProvider() {
        return Stream.of(Arguments.of((byte) 0x00, "00"), Arguments.of((byte) 0x01, "01"), Arguments.of((byte) 0x05, "05"), Arguments.of((byte) 0x0A, "0a"), Arguments.of((byte) 0x0F, "0f"), Arguments.of((byte) 0x10, "10"), Arguments.of((byte) 0x7F, "7f"), Arguments.of((byte) 0x80, "80"), Arguments.of((byte) 0xA0, "a0"), Arguments.of((byte) 0xAB, "ab"), Arguments.of((byte) 0xF0, "f0"), Arguments.of((byte) 0xFE, "fe"), Arguments.of((byte) 0xFF, "ff"));
    }

    private static Stream<Arguments> randomByteArrayProvider() {
        return Stream.of(Arguments.of(randomBytes(1)), Arguments.of(randomBytes(5)), Arguments.of(randomBytes(16)), Arguments.of(randomBytes(32)));
    }

    private static byte[] randomBytes(int length) {
        byte[] bytes = new byte[length];
        RANDOM.nextBytes(bytes);
        return bytes;
    }

    private static char toHexChar(int value) {
        int v = value & 0xF;
        return (char) (v < 10 ? ('0' + v) : ('a' + (v - 10)));
    }

    private static Stream<Arguments> multiByteProvider() {
        return Stream.of(Arguments.of(new byte[] { (byte) 0x12, (byte) 0xAB, 0x00 }, "12ab00"), Arguments.of(new byte[] { -1 }, "ff"), Arguments.of(new byte[] { 0x05 }, "05"), Arguments.of(new byte[] { (byte) 0xA0 }, "a0"), Arguments.of(new byte[] { (byte) 0x80 }, "80"), Arguments.of(new byte[] { (byte) 0xFE }, "fe"), Arguments.of(new byte[] { 0x01, (byte) 0xFE, 0x10, (byte) 0x80 }, "01fe1080"), Arguments.of(new byte[] { 0x00, 0x11, 0x22, 0x33, 0x44, 0x55, 0x66, 0x77, (byte) 0x88, (byte) 0x99, (byte) 0xAA, (byte) 0xBB, (byte) 0xCC, (byte) 0xDD, (byte) 0xEE, (byte) 0xFF }, "00112233445566778899aabbccddeeff"), Arguments.of(new byte[] { 0x7F }, "7f"));
    }

    private static String byteArrayToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < bytes.length; i++) {
            sb.append(String.format("0x%02X", bytes[i]));
            if (i < bytes.length - 1) {
                sb.append(", ");
            }
        }
        sb.append(']');
        return sb.toString();
    }

    public static String encode(byte[] bytes) {
        if (bytes == null) {
            throw new NullPointerException("bytes is null");
        }
        if (bytes.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder(bytes.length << 1);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }

    @Test
    void encode_whenEmptyArray_returnsEmptyString() {
        byte[] empty = new byte[0];
        String result = StringUtilities.encode(empty);
        assertEquals("", result, "Encoding an empty byte array should yield an empty string");
    }

    @Test
    void encode_whenNullArray_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringUtilities.encode(null));
    }

    @ParameterizedTest
    @MethodSource("singleByteProvider")
    void encode_singleByte_correctHexRepresentation(byte input, String expectedHex) {
        String actual = StringUtilities.encode(new byte[] { input });
        assertEquals(expectedHex, actual, () -> String.format("Byte 0x%02X should be encoded as \"%s\"", input, expectedHex));
    }

    @Test
    void encode_multipleBytes_knownSequence() {
        byte[] data = new byte[] { (byte) 0xDE, (byte) 0xAD, (byte) 0xBE, (byte) 0xEF };
        String expected = "deadbeef";
        assertEquals(expected, StringUtilities.encode(data));
    }

    @ParameterizedTest
    @MethodSource("randomByteArrayProvider")
    void encode_randomByteArray_matchesManualHexConversion(byte[] input) {
        StringBuilder manual = new StringBuilder(input.length << 1);
        for (byte b : input) {
            manual.append(toHexChar(b >> 4));
            manual.append(toHexChar(b & 0x0F));
        }
        String expected = manual.toString();
        String actual = StringUtilities.encode(input);
        assertEquals(expected, actual, () -> "Random byte array conversion failed. Expected: " + expected);
    }

    @ParameterizedTest(name = "encode({0}) → \"{1}\"")
    @MethodSource("multiByteProvider")
    void encode_multiByte_correctHexRepresentation(byte[] input, String expectedHex) {
        String actual = StringUtilities.encode(input);
        assertEquals(expectedHex, actual, () -> "Encoding " + byteArrayToHex(input) + " should produce \"" + expectedHex + "\"");
    }
}
