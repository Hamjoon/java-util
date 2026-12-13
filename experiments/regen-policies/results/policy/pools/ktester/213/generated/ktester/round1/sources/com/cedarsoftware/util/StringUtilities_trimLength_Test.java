package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringUtilities_trimLength_Test {

    /* --------------------------------------------------------------------- *
     *  Edge‑case handling – null, empty and whitespace‑only strings.
     * --------------------------------------------------------------------- */
    @Nested
    @DisplayName("trimLength(String) edge‑case handling")
    class EdgeCases {

        @Test
        @DisplayName("null input returns length 0")
        void trimLength_null_returnsZero() {
            assertEquals(0, StringUtilities.trimLength(null), "trimLength(null) should be 0 because trimToEmpty(null) returns \"\"");
        }

        @Test
        @DisplayName("empty string returns length 0")
        void trimLength_emptyString_returnsZero() {
            assertEquals(0, StringUtilities.trimLength(""), "trimLength(\"\") should be 0");
        }

        @Test
        @DisplayName("string containing only whitespace returns length 0")
        void trimLength_whitespaceOnly_returnsZero() {
            assertEquals(0, StringUtilities.trimLength("   \t\n"), "All‑whitespace strings are trimmed to empty, length 0");
        }
    }

    /* --------------------------------------------------------------------- *
     *  Normal behaviour – typical strings, Unicode, long inputs, etc.
     * --------------------------------------------------------------------- */
    @Nested
    @DisplayName("trimLength(String) normal behaviour")
    class NormalBehaviour {

        @Test
        @DisplayName("string with leading and trailing spaces is trimmed before length is measured")
        void trimLength_surroundedBySpaces_isTrimmed() {
            String input = "  hello world  ";
            // After trimming -> "hello world" (length 11)
            assertEquals(11, StringUtilities.trimLength(input));
        }

        @Test
        @DisplayName("string without surrounding whitespace returns its original length")
        void trimLength_noSurroundingSpaces_returnsOriginalLength() {
            String input = "foobar";
            assertEquals(6, StringUtilities.trimLength(input));
        }

        @Test
        @DisplayName("string containing internal whitespace is preserved")
        void trimLength_internalWhitespace_preserved() {
            String input = "a b c";
            // No leading/trailing whitespace, so length = 5
            assertEquals(5, StringUtilities.trimLength(input));
        }

        @Test
        @DisplayName("Unicode characters are counted correctly")
        void trimLength_unicodeCharacters_counted() {
            // 4 Unicode code points, each a single char in Java
            String input = "éàçñ";
            assertEquals(4, StringUtilities.trimLength(input));
        }

        @Test
        @DisplayName("very long string is handled correctly")
        void trimLength_longString_correctLength() {
            StringBuilder sb = new StringBuilder(10_000);
            for (int i = 0; i < 10_000; i++) {
                sb.append('x');
            }
            String longString = sb.toString();
            assertEquals(10_000, StringUtilities.trimLength(longString));
        }
    }

    /* --------------------------------------------------------------------- *
     *  Additional edge‑cases derived from the supplied JSON test matrix.
     *  These cover non‑breaking spaces, various Unicode whitespace, null chars,
     *  and surrogate‑pair emojis.
     * --------------------------------------------------------------------- */
    @Nested
    @DisplayName("trimLength(String) additional edge‑cases")
    class AdditionalCases {

        /**
         * Provides a stream of arguments: input string and the expected trimmed length.
         * The data mirrors the JSON test cases supplied in the task description.
         */
        static Stream<Arguments> additionalTrimLengthProvider() {
            return Stream.of(// Two non‑breaking spaces (U+00A0) are NOT trimmed by String.trim()
            Arguments.of("\u00A0\u00A0", 2, "Two non‑breaking space characters remain after trimming."), // Figure space (U+2007) is not trimmed
            Arguments.of("\u2007abc\u2007", 5, "Figure spaces are retained; length = 5."), // CR and LF are <= '\\u0020' and therefore trimmed
            Arguments.of("\r\nHello\r\n", 5, "Carriage return and line feed are trimmed; remaining \"Hello\"."), // Line separator (U+2028) and paragraph separator (U+2029) are NOT trimmed
            Arguments.of("\u2028\u2029Hello\u2028\u2029", 9, "Line/paragraph separators stay; length = 9."), // Null character (U+0000) is not removed by trim
            Arguments.of("Hello\u0000World", 11, "Embedded null char stays; length = 11."), // Mix of standard spaces (trimmed) and a non‑breaking space (kept)
            Arguments.of("   \u00A0   ", 1, "Only the NBSP survives trimming; length = 1."), // Two emoji (each surrogate pair = 2 chars) plus two trailing spaces
            Arguments.of("\uD83D\uDE00\uD83D\uDE00  ", 4, "Emoji are two char units each; trailing spaces trimmed."), // Zero‑width space (U+200B) is not trimmed
            Arguments.of("\u200BHello\u200B", 7, "Zero‑width spaces remain; length = 7."));
        }

        @ParameterizedTest(name = "[{index}] \"{0}\" → expected length {1}")
        @MethodSource("additionalTrimLengthProvider")
        @DisplayName("trimLength(String) with assorted Unicode/whitespace scenarios")
        void trimLength_additionalScenarios(String input, int expectedLength, String description) {
            // The description is only used for readability in the test name.
            assertEquals(expectedLength, StringUtilities.trimLength(input), () -> "Failed for case: " + description);
        }
    }
}
