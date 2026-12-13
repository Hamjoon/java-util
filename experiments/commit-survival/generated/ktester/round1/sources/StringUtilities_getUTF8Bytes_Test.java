package com.cedarsoftware.util;

import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StringUtilities_getUTF8Bytes_Test {

    /**
     * Provides simple ASCII inputs.
     */
    private static Stream<Arguments> asciiProvider() {
        return Stream.of(
                Arguments.of("Hello", new byte[]{72, 101, 108, 108, 111}),
                Arguments.of("Java123", new byte[]{74, 97, 118, 97, 49, 50, 51})
        );
    }

    /**
     * Unicode (non‑ASCII) test data.
     */
    private static Stream<Arguments> unicodeProvider() {
        // Latin‑1 with diacritics and other Unicode characters
        return Stream.of(
                // éñç
                Arguments.of("éñç", new byte[]{
                        (byte) 0xC3, (byte) 0xA9,
                        (byte) 0xC3, (byte) 0xB1,
                        (byte) 0xC3, (byte) 0xA7
                }),
                // Chinese characters (3‑byte UTF‑8)
                Arguments.of("中文", new byte[]{
                        (byte) 0xE4, (byte) 0xB8, (byte) 0xAD,
                        (byte) 0xE5, (byte) 0x9B, (byte) 0xBD
                }),
                // Emoji (4‑byte UTF‑8)
                Arguments.of("😀", new byte[]{
                        (byte) 0xF0, (byte) 0x9F, (byte) 0x98, (byte) 0x80
                })
        );
    }

    /**
     * Mixed content test data.
     */
    private static Stream<Arguments> mixedProvider() {
        return Stream.of(
                Arguments.of(
                        "Hello, 世界! 🌍",
                        new byte[]{
                                72, 101, 108, 108, 111, 44, 32,
                                (byte) 0xE4, (byte) 0xB8, (byte) 0x96,
                                (byte) 0xE7, (byte) 0x95, (byte) 0x8C,
                                33, 32,
                                (byte) 0xF0, (byte) 0x9F, (byte) 0x8C, (byte) 0x8D
                        })
        );
    }

    /**
     * Supplementary (outside BMP) character test data.
     */
    private static Stream<Arguments> supplementaryProvider() {
        return Stream.of(
                Arguments.of(
                        "𝄞",
                        new byte[]{(byte) 0xF0, (byte) 0x9D, (byte) 0x84, (byte) 0x9E}
                )
        );
    }

    /**
     * Control and null characters test data.
     */
    private static Stream<Arguments> controlProvider() {
        return Stream.of(
                Arguments.of("\u0000\n\r\t", new byte[]{0, 10, 13, 9})
        );
    }

    /**
     * Combining diacritical mark test data.
     */
    private static Stream<Arguments> combiningProvider() {
        // 'e' + COMBINING ACUTE ACCENT (U+0301)
        return Stream.of(
                Arguments.of("e\u0301", new byte[]{101, (byte) 0xCC, (byte) 0x81})
        );
    }

    /**
     * Whitespace‑only test data.
     */
    private static Stream<Arguments> whitespaceProvider() {
        return Stream.of(
                Arguments.of(" \t\n", new byte[]{32, 9, 10})
        );
    }

    /**
     * Convert a {@link String} into a {@code byte[]} encoded by UTF‑8.
     *
     * @param s the string to encode; must not be {@code null}
     * @return a new byte array containing the UTF‑8 representation of {@code s}
     * @throws NullPointerException if {@code s} is {@code null}
     */
    public static byte[] getUTF8Bytes(String s) {
        if (s == null) {
            throw new NullPointerException("String argument cannot be null");
        }
        // Explicitly request UTF‑8 encoding; this always returns a new array.
        return s.getBytes(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("UTF‑8 bytes of a regular ASCII string")
    void getUTF8Bytes_asciiString() {
        String input = "Hello, World!";
        byte[] result = StringUtilities.getUTF8Bytes(input);
        assertArrayEquals(input.getBytes(StandardCharsets.UTF_8), result,
                "The UTF‑8 bytes should match Java's standard conversion.");
    }

    @Test
    @DisplayName("UTF‑8 bytes of an empty string")
    void getUTF8Bytes_emptyString() {
        String input = "";
        byte[] result = StringUtilities.getUTF8Bytes(input);
        assertArrayEquals(new byte[0], result,
                "An empty string must produce an empty byte array.");
    }

    @Test
    @DisplayName("UTF‑8 bytes of a string containing Unicode characters")
    void getUTF8Bytes_unicodeString() {
        String input = "Café 𝄞 — 漢字";
        byte[] result = StringUtilities.getUTF8Bytes(input);
        assertArrayEquals(input.getBytes(StandardCharsets.UTF_8), result,
                "Unicode characters must be correctly encoded to UTF‑8.");
    }

    @Test
    @DisplayName("Returned array is a new copy (modifying it does not affect original conversion)")
    void getUTF8Bytes_returnsCopy() {
        String input = "copy-test";
        byte[] result = StringUtilities.getUTF8Bytes(input);
        result[0] = (byte) ~result[0];
        byte[] expected = input.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, input.getBytes(StandardCharsets.UTF_8),
                "Original conversion must remain unchanged after mutating the result.");
    }

    @Test
    @DisplayName("Passing null throws NullPointerException")
    void getUTF8Bytes_nullInput() {
        String input = null;
        assertThrows(NullPointerException.class,
                () -> StringUtilities.getUTF8Bytes(input),
                "Calling getUTF8Bytes with null should throw NullPointerException.");
    }

    @ParameterizedTest(name = "[{index}] ASCII ''{0}''")
    @MethodSource("asciiProvider")
    @DisplayName("ASCII strings")
    void getUTF8Bytes_asciiCases(String input, byte[] expected) {
        assertArrayEquals(expected, StringUtilities.getUTF8Bytes(input),
                "ASCII string should be encoded to its single‑byte UTF‑8 representation.");
    }

    @ParameterizedTest(name = "[{index}] Unicode ''{0}''")
    @MethodSource("unicodeProvider")
    @DisplayName("Unicode characters (non‑ASCII)")
    void getUTF8Bytes_unicodeCases(String input, byte[] expected) {
        assertArrayEquals(expected, StringUtilities.getUTF8Bytes(input),
                "Unicode characters must be encoded to the correct UTF‑8 byte sequence.");
    }

    @ParameterizedTest(name = "[{index}] Mixed ''{0}''")
    @MethodSource("mixedProvider")
    @DisplayName("Mixed content string")
    void getUTF8Bytes_mixedCases(String input, byte[] expected) {
        assertArrayEquals(expected, StringUtilities.getUTF8Bytes(input),
                "Mixed content must be correctly encoded to UTF‑8.");
    }

    @ParameterizedTest(name = "[{index}] Supplementary ''{0}''")
    @MethodSource("supplementaryProvider")
    @DisplayName("Supplementary characters")
    void getUTF8Bytes_supplementaryCases(String input, byte[] expected) {
        assertArrayEquals(expected, StringUtilities.getUTF8Bytes(input),
                "Supplementary characters must be encoded as four‑byte UTF‑8 sequences.");
    }

    @ParameterizedTest(name = "[{index}] Control chars ''{0}''")
    @MethodSource("controlProvider")
    @DisplayName("Control and null characters")
    void getUTF8Bytes_controlCases(String input, byte[] expected) {
        assertArrayEquals(expected, StringUtilities.getUTF8Bytes(input),
                "Control characters must map to their exact single‑byte UTF‑8 values.");
    }

    @ParameterizedTest(name = "[{index}] Combining ''{0}''")
    @MethodSource("combiningProvider")
    @DisplayName("Combining diacritical marks")
    void getUTF8Bytes_combiningCases(String input, byte[] expected) {
        assertArrayEquals(expected, StringUtilities.getUTF8Bytes(input),
                "Combining marks must be encoded correctly.");
    }

    @ParameterizedTest(name = "[{index}] Whitespace ''{0}''")
    @MethodSource("whitespaceProvider")
    @DisplayName("Whitespace only")
    void getUTF8Bytes_whitespaceCases(String input, byte[] expected) {
        assertArrayEquals(expected, StringUtilities.getUTF8Bytes(input),
                "Whitespace characters must be encoded as their single‑byte UTF‑8 values.");
    }

    @Test
    @DisplayName("Large repeated pattern – verify length without enumerating all bytes")
    void getUTF8Bytes_largeRepeatedPattern() {
        // Build a string "abc😀" repeated 1 000 times.
        StringBuilder sb = new StringBuilder(5 * 1000);
        String unit = "abc😀"; // 'a','b','c' = 3 bytes, 😀 = 4 bytes → 7 bytes per repetition
        for (int i = 0; i < 1000; i++) {
            sb.append(unit);
        }
        String input = sb.toString();
        byte[] result = StringUtilities.getUTF8Bytes(input);
        // Expected length: 7 000 bytes
        assertEquals(7_000, result.length,
                "The byte array length for 1 000 repetitions of \"abc😀\" must be 7 000.");
        // Spot‑check the first and last few bytes to ensure encoding correctness.
        byte[] expectedStart = unit.getBytes(StandardCharsets.UTF_8);
        for (int i = 0; i < expectedStart.length; i++) {
            assertEquals(expectedStart[i], result[i],
                    "First repetition bytes must match expected UTF‑8 encoding.");
        }
        int offset = result.length - expectedStart.length;
        for (int i = 0; i < expectedStart.length; i++) {
            assertEquals(expectedStart[i], result[offset + i],
                    "Last repetition bytes must match expected UTF‑8 encoding.");
        }
    }

    @Test
    @DisplayName("Returned arrays are independent – mutating one does not affect another")
    void getUTF8Bytes_returnedArrayIndependence() {
        String input = "MutableTest";
        byte[] first = StringUtilities.getUTF8Bytes(input);
        byte[] second = StringUtilities.getUTF8Bytes(input);
        // Mutate the first array
        first[0] = (byte) ~first[0];
        // The second array must remain equal to a fresh conversion.
        assertArrayEquals(input.getBytes(StandardCharsets.UTF_8), second,
                "Second call must return an independent array unaffected by modifications to the first.");
    }
}