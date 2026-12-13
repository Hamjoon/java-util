package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

// No mocks are required, but keep the annotation as per template
@ExtendWith(MockitoExtension.class)
class StringUtilities_trimToNull_Test {

    private static Stream<Arguments> basicAndEdgeCases() {
        return Stream.of(// Input is null – trim(null) should return null, isEmpty(null) is true, so method returns null.
        arguments(null, null, "Input is null"), // Empty string – trim(\"\") returns \"\", isEmpty(\"\") is true, method returns null.
        arguments("", null, "Empty string"), // String containing only regular whitespace – trim removes all spaces, resulting in empty string.
        arguments("   ", null, "Only regular spaces"), // String containing only control whitespace characters – trim should strip them.
        arguments("\t\n\r", null, "Only control whitespace characters"), // String containing only Unicode em‑space characters – trim treats them as whitespace.
        arguments("\u2003\u2003", null, "Only Unicode em‑space characters"), // String with leading and trailing whitespace – trim produces \"abc\".
        arguments("  abc  ", "abc", "Leading and trailing whitespace"), // String without any surrounding whitespace – trim returns the same string.
        arguments("xyz", "xyz", "No surrounding whitespace"), // String with internal spaces – trim only removes outer spaces.
        arguments(" a b c ", "a b c", "Internal spaces preserved"), // String containing only a narrow no‑break space (U+202F) – trim treats it as whitespace.
        arguments("\u202f", null, "Only narrow no‑break space (U+202F)"), // Unicode non‑breaking space (U+00A0) together with regular spaces.
        arguments(" \u00A0 ", "\u00A0", "Regular spaces surrounding a non‑breaking space"));
    }

    private static Stream<Arguments> nonStandardWhitespaceCases() {
        return Stream.of(// String consists solely of a non‑breaking space (U+00A0). String.trim does not remove it.
        arguments("\u00A0", "\u00A0", "Only non‑breaking space (U+00A0) – not trimmed"), // String consists solely of a zero‑width space (U+200B). trim does not treat it as whitespace.
        arguments("\u200B", "\u200B", "Only zero‑width space (U+200B) – not trimmed"), // String consists solely of an IDEOGRAPHIC SPACE (U+3000). Not trimmed by String.trim().
        arguments("\u3000", "\u3000", "Only IDEOGRAPHIC SPACE (U+3000) – not trimmed"), // Regular spaces surrounding a non‑breaking space.
        arguments(" \u00A0 ", "\u00A0", "Regular spaces around a non‑breaking space – NBSP remains"), // Two zero‑width spaces – none are trimmed.
        arguments("\u200B\u200B", "\u200B\u200B", "Two zero‑width spaces – unchanged"), // Fullwidth spaces (U+3000) around regular characters – not trimmed.
        arguments("\u3000abc\u3000", "\u3000abc\u3000", "Fullwidth spaces around characters – unchanged"));
    }

    @Test
    @DisplayName("trimToNull returns null when input is null")
    void trimToNull_givenNull_returnsNull() {
        // given
        String input = null;
        // when
        String result = StringUtilities.trimToNull(input);
        // then
        assertNull(result, "Expected null when the input is null");
    }

    @Test
    @DisplayName("trimToNull returns null when input is empty string")
    void trimToNull_givenEmptyString_returnsNull() {
        // given
        String input = "";
        // when
        String result = StringUtilities.trimToNull(input);
        // then
        assertNull(result, "Expected null for an empty string");
    }

    @Test
    @DisplayName("trimToNull returns null when input is whitespace only")
    void trimToNull_givenWhitespaceOnly_returnsNull() {
        // given
        String input = "   \t\n  ";
        // when
        String result = StringUtilities.trimToNull(input);
        // then
        assertNull(result, "Expected null for a string that contains only whitespace");
    }

    @Test
    @DisplayName("trimToNull trims leading and trailing whitespace and returns the trimmed value")
    void trimToNull_givenStringWithWhitespace_returnsTrimmedString() {
        // given
        String input = "   hello world   ";
        // when
        String result = StringUtilities.trimToNull(input);
        // then
        assertEquals("hello world", result, "Expected the trimmed non‑empty string");
    }

    @Test
    @DisplayName("trimToNull returns the original string when it has no surrounding whitespace")
    void trimToNull_givenAlreadyTrimmedString_returnsSameString() {
        // given
        String input = "alreadyTrimmed";
        // when
        String result = StringUtilities.trimToNull(input);
        // then
        assertEquals("alreadyTrimmed", result, "Expected the original string when no trimming is needed");
    }

    @Test
    @DisplayName("trimToNull works correctly with Unicode whitespace characters")
    void trimToNull_givenUnicodeWhitespace_returnsTrimmedString() {
        // given: Unicode non‑breaking space (U+00A0) and em‑space (U+2003)
        String input = "\u00A0\u2003unicode\u00A0";
        // when
        String result = StringUtilities.trimToNull(input);
        // then
        // The underlying trim() uses Character.isWhitespace, which treats these as whitespace.
        assertEquals("unicode", result, "Expected Unicode whitespace to be trimmed as well");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicAndEdgeCases")
    @DisplayName("trimToNull – basic and edge cases")
    void trimToNull_basicAndEdgeCases(String input, String expected, String description) {
        // when
        String result = StringUtilities.trimToNull(input);
        // then
        if (expected == null) {
            assertNull(result, description);
        } else {
            assertEquals(expected, result, description);
        }
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nonStandardWhitespaceCases")
    @DisplayName("trimToNull – non‑standard whitespace handling")
    void trimToNull_nonStandardWhitespace(String input, String expected, String description) {
        // when
        String result = StringUtilities.trimToNull(input);
        // then
        if (expected == null) {
            assertNull(result, description);
        } else {
            assertEquals(expected, result, description);
        }
    }
}
