package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import java.util.stream.Stream;
import static com.cedarsoftware.util.StringUtilities.isEmpty;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class StringUtilities_isEmpty_2_Test {

    /* --------------------------------------------------------------------- *
     *  Parameter sources                                                    *
     * --------------------------------------------------------------------- */
    private static Stream<String> stringsWithAllWhitespace() {
        return Stream.of(" ", "\t", "\n", "\r", "\f", // Figure space
        "\u2007", // Narrow no‑break space
        "\u202F", // Combination of all above
        " \t\n\r\f\u2007\u202F");
    }

    private static Stream<String> stringsWithContentOtherThanWhitespace() {
        return Stream.of("a", "0", "false", "null", "text", "  a  ", "\tX\n", // Non‑ASCII character
        "•", "   1   ");
    }

    /**
     * Provides the exhaustive set of inputs described in the JSON test
     * specification together with the expected result.
     */
    private static Stream<Arguments> jsonBasedCases() {
        return Stream.of(// null input – JSON case
        Arguments.of(null, true, "null input should be considered empty"), // empty string
        Arguments.of("", true, "empty string should be reported as empty"), // only regular spaces
        Arguments.of("   ", true, "string containing only space characters should be considered empty"), // only control whitespace characters
        Arguments.of("\t\n\r", true, "string containing only tab, newline, carriage‑return should be considered empty"), // em‑space (U+2003) – classified as whitespace
        Arguments.of("\u2003", true, "string containing only an em‑space should be considered empty"), // non‑whitespace characters
        Arguments.of("abc", false, "string with non‑whitespace characters should not be considered empty"), // mix of whitespace and non‑whitespace
        Arguments.of(" abc ", false, "string that mixes whitespace and non‑whitespace characters should not be considered empty"), // non‑breaking space (U+00A0) – NOT whitespace per Character.isWhitespace
        Arguments.of("\u00A0", false, "string containing only a non‑breaking space should NOT be considered empty"), // zero‑width space (U+200B) – NOT whitespace
        Arguments.of("\u200B", false, "string containing only a zero‑width space should NOT be considered empty"), // ideographic (full‑width) space (U+3000) – whitespace
        Arguments.of("\u3000", true, "string containing only an ideographic space should be considered empty"), // line separator (U+2028) – whitespace
        Arguments.of("\u2028", true, "string containing only a line separator should be considered empty"), // paragraph separator (U+2029) – whitespace
        Arguments.of("\u2029", true, "string containing only a paragraph separator should be considered empty"), // mixture of various whitespace characters
        Arguments.of(" \t\u2003\u2028\u2029", true, "string composed of space, tab, em‑space, line separator, paragraph separator should be reported as empty"), // NBSP followed by zero‑width space – both non‑whitespace
        Arguments.of("\u00A0\u200B", false, "string containing NBSP followed by zero‑width space should NOT be considered empty"), // null character (U+0000) – not whitespace
        Arguments.of("\0", false, "string containing only the null character should NOT be considered empty"), // regular spaces surrounding a NBSP – NBSP makes it non‑empty
        Arguments.of(" \u00A0 ", false, "string with regular spaces surrounding a non‑breaking space should NOT be considered empty"));
    }

    @ParameterizedTest
    @MethodSource("stringsWithAllWhitespace")
    void testIsEmpty_whenStringHasOnlyWhitespace_returnsTrue(String s) {
        assertTrue(isEmpty(s), () -> "Expected true for whitespace‑only string: [" + s + "]");
    }

    @ParameterizedTest
    @MethodSource("stringsWithContentOtherThanWhitespace")
    void testIsEmpty_whenStringHasContent_returnsFalse(String s) {
        assertFalse(isEmpty(s), () -> "Expected false for string containing non‑whitespace: [" + s + "]");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void testIsEmpty_whenNullOrEmpty_returnsTrue(String s) {
        assertTrue(isEmpty(s), () -> "Expected true for null or empty string");
    }

    /**
     * Executes the exhaustive JSON‑derived test matrix.
     */
    @ParameterizedTest
    @MethodSource("jsonBasedCases")
    void testIsEmpty_jsonBasedCases(String input, boolean expected, String description) {
        assertEquals(expected, isEmpty(input), () -> description + " (input: [" + (input == null ? "null" : input) + "])");
    }
}