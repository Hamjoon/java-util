package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringUtilities_getUTF8Bytes_Test {

    /**
     * Provides the test data for {@link #getUTF8Bytes_variousInputs_returnsCorrectBytes}.
     *
     * <p>Each {@code Arguments} consists of the input {@code String} and the
     * expected byte array computed with the JDK UTF‑8 encoder.</p>
     */
    static Stream<Arguments> utf8BytesProvider() {
        return Stream.of(// Empty string
        Arguments.of("", new byte[0]), // Simple ASCII
        Arguments.of("Hello", "Hello".getBytes(StandardCharsets.UTF_8)), // Latin‑1 character (é)
        Arguments.of("Café", "Café".getBytes(StandardCharsets.UTF_8)), // Chinese characters (3‑byte UTF‑8 each)
        Arguments.of("汉字", "汉字".getBytes(StandardCharsets.UTF_8)), // Emoji with zero‑width joiner (woman technologist)
        Arguments.of("👩\u200D💻", "👩\u200D💻".getBytes(StandardCharsets.UTF_8)), // Surrogate pair (musical G clef, U+1D11E)
        Arguments.of("a𝄞b", "a𝄞b".getBytes(StandardCharsets.UTF_8)), // Repeating ASCII characters (verify length/content)
        Arguments.of("repeat", "repeat".getBytes(StandardCharsets.UTF_8)), // Single NUL character
        Arguments.of("\u0000", "\u0000".getBytes(StandardCharsets.UTF_8)), // Unpaired high surrogate
        Arguments.of("\uD800", "\uD800".getBytes(StandardCharsets.UTF_8)), // Unpaired low surrogate
        Arguments.of("\uDC00", "\uDC00".getBytes(StandardCharsets.UTF_8)), // Base character + combining diacritical mark
        Arguments.of("e\u0301", "e\u0301".getBytes(StandardCharsets.UTF_8)), // Mixed ASCII and CJK
        Arguments.of("Hello世界", "Hello世界".getBytes(StandardCharsets.UTF_8)), // Character outside the BMP (U+10348)
        Arguments.of("\uD800\uDF48", "\uD800\uDF48".getBytes(StandardCharsets.UTF_8)), // Long ASCII string (used for mutability test – content not checked here)
        Arguments.of("Mutable", "Mutable".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void getUTF8Bytes_asciiString_returnsCorrectBytes() {
        String input = "Hello, World!";
        byte[] expected = input.getBytes(StandardCharsets.UTF_8);
        byte[] actual = StringUtilities.getUTF8Bytes(input);
        assertArrayEquals(expected, actual, "UTF‑8 bytes for an ASCII string should match");
    }

    @Test
    void getUTF8Bytes_unicodeString_returnsCorrectBytes() {
        // Includes characters that are encoded with multiple bytes in UTF‑8
        // contains é, non‑breaking space, coffee emoji, rocket emoji
        String input = "Café ☕️🚀";
        byte[] expected = input.getBytes(StandardCharsets.UTF_8);
        byte[] actual = StringUtilities.getUTF8Bytes(input);
        assertArrayEquals(expected, actual, "UTF‑8 bytes for a Unicode string should match");
    }

    @Test
    void getUTF8Bytes_emptyString_returnsEmptyArray() {
        String input = "";
        byte[] expected = new byte[0];
        byte[] actual = StringUtilities.getUTF8Bytes(input);
        assertArrayEquals(expected, actual, "UTF‑8 bytes for an empty string should be an empty array");
    }

    @Test
    void getUTF8Bytes_nullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringUtilities.getUTF8Bytes(null), "Passing null to getUTF8Bytes should throw NullPointerException");
    }

    /**
     * Parameterized test that verifies the UTF‑8 byte representation for a wide
     * range of inputs, including ASCII, Latin‑1, CJK, emojis, surrogate pairs,
     * combining characters, zero‑width joiners and unpaired surrogates.
     *
     * <p>The expected byte array is obtained by delegating to
     * {@code String#getBytes(StandardCharsets.UTF_8)} – this is the canonical
     * way Java encodes a {@code String} to UTF‑8 and matches the behaviour of
     * {@code StringUtilities.getUTF8Bytes}.</p>
     */
    @ParameterizedTest(name = "[{index}] \"{0}\"")
    @MethodSource("utf8BytesProvider")
    @DisplayName("getUTF8Bytes – various inputs")
    void getUTF8Bytes_variousInputs_returnsCorrectBytes(String input, byte[] expected) {
        byte[] actual = StringUtilities.getUTF8Bytes(input);
        assertArrayEquals(expected, actual, () -> "UTF‑8 bytes for input \"" + input + "\" did not match expected");
    }

    /**
     * Ensures that each invocation returns a fresh {@code byte[]} instance.
     * Mutating the array returned from the first call must not affect the
     * array returned from a subsequent call with the same input.
     */
    @Test
    @DisplayName("getUTF8Bytes – returned array is a new instance")
    void getUTF8Bytes_mutabilityReturnedArrayIsFresh() {
        String input = "Mutable";
        // First call – obtain the array and mutate it
        byte[] first = StringUtilities.getUTF8Bytes(input);
        assertNotNull(first, "First returned array should not be null");
        byte originalFirstByte = first[0];
        // corrupt the first element
        first[0] = (byte) 0xFF;
        // Second call – should return an untouched copy
        byte[] second = StringUtilities.getUTF8Bytes(input);
        assertNotNull(second, "Second returned array should not be null");
        assertArrayEquals(input.getBytes(StandardCharsets.UTF_8), second, "Second call must return the correct UTF‑8 bytes, unaffected by mutation of the first array");
        // Verify that the mutation did not leak into the second array
        assertNotEquals((byte) 0xFF, second[0], "Mutation of the first returned array must not affect the second array");
        assertEquals(originalFirstByte, second[0], "Second array's first byte should match the original encoding");
    }
}
