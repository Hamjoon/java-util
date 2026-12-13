package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

// No mocks are required but the annotation satisfies the template
@ExtendWith(MockitoExtension.class)
class StringUtilities_createUtf8String_Test {

    private static Stream<Arguments> validUtf8Provider() {
        return Stream.of(// "hello"
        Arguments.of(new byte[] { 104, 101, 108, 108, 111 }, "hello"), // Euro sign (€) – 0xE2 0x82 0xAC
        Arguments.of(new byte[] { (byte) 0xE2, (byte) 0x82, (byte) 0xAC }, "€"), // empty array
        Arguments.of(new byte[0], ""));
    }

    private static Stream<Arguments> invalidOrEdgeProvider() {
        return Stream.of(// 0xC3 followed by '(' – the start byte is invalid, '(' is valid ASCII
        // Expected: replacement char + '('
        Arguments.of(new byte[] { (byte) 0xC3, (byte) 0x28 }, "\uFFFD("), // Completely invalid bytes – each becomes a replacement character
        Arguments.of(new byte[] { (byte) 0xFF, (byte) 0xFE, (byte) 0xFD }, "\uFFFD\uFFFD\uFFFD"));
    }

    /* --------------------------------------------------------------------- */
    private static String byteArrayToString(byte[] bytes) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < bytes.length; i++) {
            sb.append(String.format("0x%02X", bytes[i]));
            if (i < bytes.length - 1)
                sb.append(", ");
        }
        sb.append(']');
        return sb.toString();
    }

    @Test
    void createUtf8String_givenNull_returnsNull() {
        assertNull(StringUtilities.createUtf8String(null), "createUtf8String(null) should return null");
    }

    @Test
    void createUtf8String_givenEmptyArray_returnsEmptyString() {
        assertEquals("", StringUtilities.createUtf8String(new byte[0]), "An empty byte array must produce an empty string");
    }

    @Test
    void createUtf8String_givenAsciiBytes_returnsCorrectString() {
        byte[] bytes = "Hello, world!".getBytes(StandardCharsets.UTF_8);
        String result = StringUtilities.createUtf8String(bytes);
        assertEquals("Hello, world!", result, "ASCII characters should be decoded unchanged");
    }

    @Test
    void createUtf8String_givenMultibyteCharacters_returnsCorrectString() {
        // The string contains: Latin (é), Cyrillic (ж), Chinese (汉)
        String original = "Café ж 汉";
        byte[] utf8 = original.getBytes(StandardCharsets.UTF_8);
        String decoded = StringUtilities.createUtf8String(utf8);
        assertEquals(original, decoded, "Multibyte UTF‑8 characters must be decoded correctly");
    }

    @Test
    void createUtf8String_givenMalformedUtf8_returnsStringWithReplacementChar() {
        // 0xC3 is a start byte for a 2‑byte sequence but the continuation byte is missing.
        byte[] malformed = new byte[] { (byte) 0xC3, (byte) 0x28 };
        String decoded = StringUtilities.createUtf8String(malformed);
        // The JDK replaces each malformed sequence with the Unicode replacement character U+FFFD.
        // The expected result is two replacement characters because the sequence is considered
        // invalid at the start byte and then the stray '(' byte is also invalid.
        String expected = "\uFFFD(";
        assertEquals(expected, decoded, "Malformed UTF‑8 should be handled using the standard replacement character");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] bytes={0} → \"{1}\"")
    @MethodSource("validUtf8Provider")
    void createUtf8String_validUtf8(byte[] bytes, String expected) {
        String actual = StringUtilities.createUtf8String(bytes);
        assertEquals(expected, actual, () -> "Expected decoded string to match for bytes " + byteArrayToString(bytes));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] malformed bytes={0}")
    @MethodSource("invalidOrEdgeProvider")
    void createUtf8String_invalidOrEdge(byte[] bytes, String expected) {
        String actual = StringUtilities.createUtf8String(bytes);
        assertEquals(expected, actual, () -> "Malformed bytes should be replaced by the Unicode replacement character");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createUtf8String_nullArgument_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringUtilities.createUtf8String(null), "Passing null should result in NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createUtf8String_mixedValidCharacters() {
        // "hello € 😀"
        byte[] bytes = new byte[] { // "hello "
        104, // "hello "
        101, // "hello "
        108, // "hello "
        108, // "hello "
        111, // "hello "
        32, // Euro sign
        (byte) 0xE2, // Euro sign
        (byte) 0x82, // Euro sign
        (byte) 0xAC, 32, // Grinning face emoji
        (byte) 0xF0, // Grinning face emoji
        (byte) 0x9F, // Grinning face emoji
        (byte) 0x98, // Grinning face emoji
        (byte) 0x80 };
        String expected = "hello € 😀";
        String actual = StringUtilities.createUtf8String(bytes);
        assertEquals(expected, actual, "Mixed UTF‑8 sequence should decode correctly");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createUtf8String_fourByteEmoji() {
        byte[] bytes = new byte[] { (byte) 0xF0, (byte) 0x9F, (byte) 0x98, (byte) 0x80 };
        // Unicode representation of 😀
        String expected = "\uD83D\uDE00";
        String actual = StringUtilities.createUtf8String(bytes);
        assertEquals(expected, actual, "Emoji should be decoded to a single character");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createUtf8String_withByteOrderMark() {
        // BOM (EF BB BF) followed by "Hi"
        byte[] bytes = new byte[] { (byte) 0xEF, (byte) 0xBB, (byte) 0xBF, 72, 105 };
        // The BOM is treated as the ZERO WIDTH NO‑BREAK SPACE character
        String expected = "\uFEFFHi";
        String actual = StringUtilities.createUtf8String(bytes);
        assertEquals(expected, actual, "BOM should be preserved as U+FEFF");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createUtf8String_containsNullByte() {
        // "H\0i"
        byte[] bytes = new byte[] { 72, 0, 105 };
        String expected = "H\u0000i";
        String actual = StringUtilities.createUtf8String(bytes);
        assertEquals(expected, actual, "Embedded NUL byte must be preserved");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createUtf8String_invalidSingleContinuation() {
        // Lone continuation byte
        byte[] bytes = new byte[] { (byte) 0x80 };
        String expected = "\uFFFD";
        String actual = StringUtilities.createUtf8String(bytes);
        assertEquals(expected, actual, "Lone continuation byte should become replacement character");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createUtf8String_invalidStartByteAlone() {
        // Start byte without following continuation
        byte[] bytes = new byte[] { (byte) 0xC2 };
        String expected = "\uFFFD";
        String actual = StringUtilities.createUtf8String(bytes);
        assertEquals(expected, actual, "Start byte without continuation should be replaced");
    }

    @Test
    void createUtf8String_twoConsecutiveInvalidStartBytes() {
        byte[] bytes = new byte[] { (byte) 0xC2, (byte) 0xC3 };
        String expected = "\uFFFD\uFFFD";
        String actual = StringUtilities.createUtf8String(bytes);
        assertEquals(expected, actual, "Each invalid start byte should become a replacement character");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createUtf8String_inputArrayIsNotModified() {
        // "abc"
        byte[] original = new byte[] { 97, 98, 99 };
        byte[] copyBefore = original.clone();
        String result = StringUtilities.createUtf8String(original);
        assertEquals("abc", result, "Decoded string should be correct");
        // Verify the original array has not been altered by the method.
        assertArrayEquals(copyBefore, original, "The input byte array must remain unchanged after the call");
    }
}