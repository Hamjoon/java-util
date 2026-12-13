package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Random;
import java.util.stream.Stream;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.mockito.junit.jupiter.MockitoExtension;

// No mocks are used but kept for consistency with the template
@ExtendWith(MockitoExtension.class)
class StringUtilities_lastIndexOf_Test {

    private static Stream<Arguments> provideStringsAndChars() {
        return Stream.of(// empty string – character not found
        Arguments.of("", 'x', -1), // single‑character string – match and no‑match cases
        Arguments.of("a", 'a', 0), Arguments.of("a", 'b', -1), // multiple occurrences – should return the last position
        Arguments.of("abracadabra", 'a', 10), Arguments.of("abracadabra", 'b', 8), Arguments.of("abracadabra", 'r', 9), // character at the end
        Arguments.of("hello!", '!', 5), // character at the beginning
        Arguments.of("!hello", '!', 0), // Unicode characters
        Arguments.of("café naïve", 'é', 3), Arguments.of("café naïve", 'ï', 8), // space character
        Arguments.of("a b c d", ' ', 5));
    }

    private static Stream<Arguments> provideNullAndBasicCases() {
        return Stream.of(// Null path
        Arguments.of(null, 'a', -1, "When the input string is null the method should immediately return -1 without throwing an exception."), // Empty string – character not found
        Arguments.of("", 'x', -1, "Empty string does not contain any character; lastIndexOf should return -1."), // Single occurrence
        Arguments.of("abcde", 'c', 2, "Character 'c' appears once at index 2; method should return that index."), // Character not present
        Arguments.of("abcde", 'z', -1, "Character not present in the string; method should return -1."), // Multiple occurrences
        Arguments.of("aaaaa", 'a', 4, "Multiple occurrences of the character; lastIndexOf should return the index of the right‑most occurrence."), // Beginning of string
        Arguments.of("xyz", 'x', 0, "Character appears at the very beginning; lastIndexOf should return 0."), // End of string
        Arguments.of("xyz", 'z', 2, "Character appears at the very end; lastIndexOf should return the last index."), // Unicode character (é) appears twice
        Arguments.of("aébéc", 'é', 4, "Unicode character (é) appears twice; method must correctly handle multi‑byte Unicode and return the last index."), // Newline character
        Arguments.of("line1\nline2\nline3", '\n', 11, "Search for newline character; should return the index of the last newline."), // Space character – many leading spaces
        Arguments.of("   leading spaces", ' ', 2, "Space character occurs many times; last occurrence before the first non‑space character is at index 2."));
    }

    private static Stream<Arguments> provideAdditionalCases() {
        // Helper strings for very long inputs
        // 100 'a's
        String longA = "a".repeat(100);
        // 66 'a's then 'b' (index 66)
        String longAEndingB = "a".repeat(66) + "b";
        return Stream.of(// Embedded null characters (\u0000)
        Arguments.of("ab\u0000cd\u0000ef", '\0', 5, "String contains embedded null characters (\\u0000); the method should locate the last occurrence at index 5."), // Tab character
        Arguments.of("line1\tline2\tline3", '\t', 11, "Search for a tab character (\\t) which appears twice; the last index should be 11."), // Carriage‑return
        Arguments.of("first\rsecond\rthird", '\r', 12, "Search for carriage‑return (\\r); the last occurrence is at index 12."), // Case‑sensitive search
        Arguments.of("AaAaA", 'a', 4, "Case‑sensitive search: lower‑case 'a' appears at indices 1,3,4; the method should return the right‑most index 4."), // Very long string without target character
        Arguments.of(longA, 'b', -1, "Very long string (100+ characters) without the target character; method must still return -1 efficiently."), // Long string ending with target character
        Arguments.of(longAEndingB, 'b', 66, "Long string ending with the target character; last index should be the final position (length‑1)."), // Character at start and end
        Arguments.of("abca", 'a', 3, "Character 'a' appears at the start and at the end; method must return the last occurrence (index 3)."), // Interleaved occurrences
        Arguments.of("ababa", 'b', 3, "Multiple interleaved occurrences of 'b'; the right‑most index is 3."), // High surrogate of emoji
        Arguments.of("\uD83D\uDE00", '\uD83D', 0, "String consists of a single emoji (code point U+1F600) represented by a surrogate pair; searching for the high surrogate (\\uD83D) should return index 0."), // Low surrogate of emoji
        Arguments.of("\uD83D\uDE00", '\uDE00', 1, "Same emoji string; searching for the low surrogate (\\uDE00) should return index 1."), // Single‑character match
        Arguments.of("x", 'x', 0, "Single‑character string where the character matches; last index should be 0."), // Single‑character non‑match
        Arguments.of("x", 'y', -1, "Single‑character string where the character does not match; method should return -1."));
    }

    @Test
    void lastIndexOf_whenPathIsNull_returnsMinusOne() {
        int result = StringUtilities.lastIndexOf(null, 'a');
        assertEquals(-1, result, "Expected -1 when the input string is null");
    }

    @ParameterizedTest
    @MethodSource("provideStringsAndChars")
    void lastIndexOf_returnsExpectedIndex(String path, char ch, int expected) {
        int actual = StringUtilities.lastIndexOf(path, ch);
        assertEquals(expected, actual, () -> String.format("lastIndexOf('%s', '%c') should be %d", path, ch, expected));
    }

    @Test
    void lastIndexOf_randomStrings_matchStringImplementation() {
        Random random = new Random(12345);
        for (int i = 0; i < 100; i++) {
            // generate a random length between 0 and 20
            int len = random.nextInt(21);
            StringBuilder sb = new StringBuilder(len);
            for (int j = 0; j < len; j++) {
                // printable ASCII range 32‑126
                char c = (char) (32 + random.nextInt(95));
                sb.append(c);
            }
            String path = sb.toString();
            // pick a random character (could be outside the string)
            char ch = (char) (32 + random.nextInt(95));
            int expected = path.lastIndexOf(ch);
            int actual = StringUtilities.lastIndexOf(path, ch);
            assertThat(actual).as("Random test %d – path=\"%s\", ch='%c'", i, path, ch).isEqualTo(expected);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Parameterised tests for the first JSON group: null_and_basic_cases
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideNullAndBasicCases")
    void lastIndexOf_nullAndBasicCases(String path, char ch, int expected, String description) {
        int actual = StringUtilities.lastIndexOf(path, ch);
        assertEquals(expected, actual, description);
    }

    /* --------------------------------------------------------------------- *
     *  Parameterised tests for the second JSON group: additional_cases
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideAdditionalCases")
    void lastIndexOf_additionalCases(String path, char ch, int expected, String description) {
        int actual = StringUtilities.lastIndexOf(path, ch);
        assertEquals(expected, actual, description);
    }
}
