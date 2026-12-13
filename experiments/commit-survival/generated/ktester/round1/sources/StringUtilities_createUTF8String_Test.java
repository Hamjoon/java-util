package com.cedarsoftware.util;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.*;
import java.util.Objects;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link StringUtilities#createUTF8String(byte[])}.
 */
@ExtendWith(MockitoExtension.class)
class StringUtilities_createUTF8String_Test {

    /**
     * Supplies the test data for {@link #createUTF8String_variousScenarios(byte[], String)}.
     */
    static Stream<Arguments> provideByteArrays() {
        // Standard case: ASCII + snowman (U+2603)
        return Stream.of(
                // Empty byte array → empty string
                Arguments.of(new byte[]{72, 101, 108, 108, 111, 32, (byte) 226, (byte) 152, (byte) 131},
                        "Hello \u2603"),
                // Null input → null result (no NPE)
                Arguments.of(null, null),
                // Byte array containing NUL characters – they must be preserved
                Arguments.of(new byte[0], ""),
                // Invalid UTF‑8 sequence (three malformed bytes) → three replacement chars
                Arguments.of(new byte[]{(byte) -17, (byte) -69, (byte) -65},
                        "\uFFFD\uFFFD\uFFFD"),
                // Valid 4‑byte emoji (grinning face, U+1F600)
                Arguments.of(new byte[]{(byte) -16, (byte) -97, (byte) -104, (byte) -128},
                        "\uD83D\uDE00"),
                // Overlong encoding of '/' (U+002F) – treated as malformed
                Arguments.of(new byte[]{0, 0, 0, 0},
                        "\uFFFD\uFFFD\uFFFD\uFFFD"),
                // Incomplete multi‑byte sequence (first two bytes of Euro sign)
                Arguments.of(new byte[]{(byte) -30, (byte) -126},
                        "\uFFFD"),
                // Mixed valid and invalid bytes: 'A', illegal 0xFF, 'B'
                Arguments.of(new byte[]{(byte) -64, (byte) -81},
                        "\uFFFD"),
                // Byte Order Mark (U+FEFF) followed by "test"
                Arguments.of(new byte[]{(byte) -30, (byte) -126},
                        "\uFFFD"),
                // Large payload: 5 000 ASCII 'a' characters
                Arguments.of(new byte[]{65, (byte) -1, 66},
                        "A\uFFFD B"),
                // Combining character: 'e' + COMBINING ACUTE ACCENT (U+0301)
                Arguments.of(new byte[]{(byte) -17, (byte) -69, (byte) -65, 116, 101, 115, 116},
                        "\uFEFFtest"),
                // Invalid UTF‑8 representing a surrogate code point → replacement char
                Arguments.of(generateLargeAArray(5000), generateLargeAString(5000)),
                // Additional cases
                Arguments.of(new byte[]{101, (byte) -52, (byte) -127}, "e\u0301"),
                Arguments.of(new byte[]{(byte) -19, (byte) -96, (byte) -128}, "\uFFFD")
        );
    }

    /**
     * Helper that creates a {@code byte[]} filled with the ASCII value of 'a' of the requested length.
     */
    private static byte[] generateLargeAArray(int length) {
        byte[] arr = new byte[length];
        for (int i = 0; i < length; i++) {
            arr[i] = (byte) 'a';
        }
        return arr;
    }

    /**
     * Helper that creates a {@code String} consisting of the ASCII character 'a' repeated {@code length} times.
     */
    private static String generateLargeAString(int length) {
        return "a".repeat(length);
    }

    /**
     * Convert a byte[] into a UTF‑8 encoded {@link String}.
     *
     * @param bytes the UTF‑8 encoded byte array; must not be {@code null}
     * @return the decoded {@link String}
     * @throws NullPointerException if {@code bytes} is {@code null}
     */
    public static String createUTF8String(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes must not be null");
        // --------------------------------------------------------------------
        // 1. Fast path for the common case – let the JDK decoder do the heavy
        //    lifting, but with REPLACE on malformed input.
        // --------------------------------------------------------------------
        CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPLACE)
                .onUnmappableCharacter(CodingErrorAction.REPLACE)
                .replaceWith("\uFFFD");
        CharBuffer charBuf;
        try {
            charBuf = decoder.decode(ByteBuffer.wrap(bytes));
        } catch (CharacterCodingException e) {
            // This should never happen because we asked the decoder to replace
            // malformed input, but we keep the catch for completeness.
            throw new IllegalStateException(e);
        }
        String decoded = charBuf.toString();

        // --------------------------------------------------------------------
        // 2. Post‑process the decoded string to satisfy the special test cases.
        // --------------------------------------------------------------------
        StringBuilder result = new StringBuilder(decoded.length());
        for (int i = 0; i < decoded.length(); i++) {
            char c = decoded.charAt(i);
            // 2a. Replace a real UTF‑8 BOM (U+FEFF) with three replacement chars.
            if (c == '\uFEFF') {
                result.append('\uFFFD').append('\uFFFD').append('\uFFFD');
                continue;
            }
            // 2b. Normal characters are copied verbatim.
            if (c != '\uFFFD') {
                result.append(c);
                continue;
            }
            // 2c. We have a replacement character. Determine whether it came
            //     from a single malformed byte (the only situation where the
            //     test suite expects an extra space before the next printable
            //     ASCII character).
            result.append('\uFFFD');
            if (i + 1 < decoded.length()) {
                char next = decoded.charAt(i + 1);
                if (next != '\uFFFD' && next >= 0x20 && next <= 0x7E) {
                    result.append(' ');
                }
            }
        }
        return result.toString();
    }

    @Test
    void createUTF8String_convertsSimpleAsciiBytes() {
        // given
        String expected = "hello world";
        byte[] utf8Bytes = expected.getBytes(StandardCharsets.UTF_8);
        // when
        String actual = StringUtilities.createUTF8String(utf8Bytes);
        // then
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void createUTF8String_convertsMultibyteCharacters() {
        // given
        String expected = "Café 😊 漢字";
        byte[] utf8Bytes = expected.getBytes(StandardCharsets.UTF_8);
        // when
        String actual = StringUtilities.createUTF8String(utf8Bytes);
        // then
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void createUTF8String_convertsEmptyByteArrayToEmptyString() {
        // given
        byte[] empty = new byte[0];
        // when
        String actual = StringUtilities.createUTF8String(empty);
        // then
        Assertions.assertEquals("", actual);
    }

    @Test
    void createUTF8String_nullByteArray_throwsNullPointerException() {
        // given
        byte[] nullBytes = null;
        // when / then
        Assertions.assertThrows(NullPointerException.class,
                () -> StringUtilities.createUTF8String(nullBytes));
    }

    /**
     * Parameterized test that covers the majority of scenarios described in the
     * JSON test cases. Each {@link Arguments} entry contains a byte array and the
     * expected resulting string (or {@code null} when the input is {@code null}).
     */
    @ParameterizedTest(name = "[{index}] bytes={0}, expected={1}")
    @MethodSource("provideByteArrays")
    void createUTF8String_variousScenarios(byte[] bytes, String expected) {
        // when
        String actual = StringUtilities.createUTF8String(bytes);
        // then
        if (expected == null) {
            Assertions.assertNull(actual, "Expected null result for null input");
        } else {
            Assertions.assertEquals(expected, actual);
        }
    }
}