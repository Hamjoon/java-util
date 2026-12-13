package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.assertj.core.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringUtilities_trimToNull_Test {

    private static Stream<String> whitespaceStrings() {
        return Stream.of(" ", "\t", "\n", "\r\n", " \t \n ", // em space
        "\u2003", // ideographic space
        "\u3000");
    }

    private static Stream<Arguments> nonWhitespaceStrings() {
        return Stream.of(Arguments.of("foo", "foo"), Arguments.of(" foo", "foo"), Arguments.of("foo ", "foo"), Arguments.of("  foo  ", "foo"), Arguments.of("\tbar\n", "bar"), // surrounding Unicode spaces that are trimmed
        Arguments.of("\u2003baz\u3000", "baz"));
    }

    /**
     * Provides strings that contain only the non‑breaking space character (U+00A0).
     * According to {@link String#trim()}, this character is *not* considered whitespace,
     * so {@code trimToNull} must return the original string rather than {@code null}.
     */
    private static Stream<String> unicodeNonBreakingSpaceStrings() {
        return Stream.of(// single NBSP
        "\u00A0", // two NBSPs
        "\u00A0\u00A0");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void trimToNull_returnsNull_whenInputIsNullOrEmpty(String input) {
        // Null or empty input must lead to a null result.
        assertNull(StringUtilities.trimToNull(input));
    }

    @ParameterizedTest
    @MethodSource("whitespaceStrings")
    void trimToNull_returnsNull_whenInputIsOnlyWhitespace(String input) {
        // Any string that consists solely of whitespace characters should be trimmed
        // to an empty string, causing trimToNull to return null.
        assertNull(StringUtilities.trimToNull(input));
    }

    @ParameterizedTest
    @MethodSource("nonWhitespaceStrings")
    void trimToNull_returnsTrimmedString_whenInputHasContent(String input, String expected) {
        // After trimming, a non‑empty value must be returned unchanged.
        assertEquals(expected, StringUtilities.trimToNull(input));
    }

    @ParameterizedTest
    @MethodSource("unicodeNonBreakingSpaceStrings")
    void trimToNull_returnsOriginalWhenOnlyNonBreakingSpaces(String input) {
        // java.lang.String.trim() does NOT remove U+00A0 (non‑breaking space),
        // therefore trimToNull should return the original (non‑null) value.
        assertEquals(input, StringUtilities.trimToNull(input));
    }
}