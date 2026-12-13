package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringUtilities_trimToEmpty_Test {

    private static Stream<Arguments> nullInputProvider() {
        return Stream.of(Arguments.of(null, StringUtilities.EMPTY, "When the input is null the method should return the constant EMPTY (empty string) instead of throwing an exception."));
    }

    private static Stream<Arguments> trimmingBehaviorProvider() {
        return Stream.of(Arguments.of("", "", "An already empty string should be returned unchanged."), Arguments.of("   ", "", "A string containing only standard whitespace characters should be trimmed to an empty string."), Arguments.of("  abc  ", "abc", "Leading and trailing spaces are removed while the inner content remains."), Arguments.of("\t\nabc\r\n ", "abc", "All whitespace characters (tabs, newlines, carriage returns, spaces) at the start and end are trimmed."), Arguments.of("a b c", "a b c", "Internal whitespace is preserved; only leading/trailing whitespace is removed."), Arguments.of("\u00A0abc\u00A0", "\u00A0abc\u00A0", "Non‑breaking space (U+00A0) is not considered trim‑able by String.trim(), so the original string is returned unchanged."));
    }

    private static Stream<Arguments> controlCharactersProvider() {
        return Stream.of(Arguments.of("\u0000\u0000abc\u0000", "abc", "String contains null characters (U+0000) at both ends; these are <= '\\u0020' and should be trimmed, leaving only the core content."), Arguments.of("\f\n\r abc \t", "abc", "String starts with form‑feed, newline, carriage‑return and a space and ends with a space and tab; all are <= '\\u0020' and must be removed, yielding the inner word."));
    }

    private static Stream<Arguments> mixedWhitespaceProvider() {
        return Stream.of(Arguments.of(" \u00A0abc", "\u00A0abc", "A standard space (trim‑able) precedes a non‑breaking space (U+00A0, not trim‑able). The leading space is removed, but trimming stops at the NBSP, so the result starts with the NBSP."), Arguments.of("\u00A0 abc\u00A0", "\u00A0 abc\u00A0", "String is surrounded by non‑breaking spaces; because they are > '\\u0020', String.trim() does not remove any characters, so the original string is returned unchanged."));
    }

    private static Stream<Arguments> zeroWidthSpaceProvider() {
        return Stream.of(Arguments.of("\u200B\u200Babc\u200B", "\u200B\u200Babc\u200B", "Zero‑width space (U+200B) is not considered whitespace by String.trim(); the method should leave the string exactly as it is."), Arguments.of("\u200B abc \u200B", "\u200B abc \u200B", "Even though ordinary spaces appear after a zero‑width space, trimming stops at the first character (U+200B) that is > '\\u0020', so no characters are removed."));
    }

    private static Stream<Arguments> onlyNonTrimWhitespaceProvider() {
        return Stream.of(Arguments.of("\u00A0\u00A0", "\u00A0\u00A0", "String consists solely of non‑breaking spaces, which are not trimmed; the method should return the original string unchanged."));
    }

    @Test
    void givenNullString_whenTrimToEmpty_thenReturnsEmptyConstant() {
        // given
        String input = null;
        // when
        String result = StringUtilities.trimToEmpty(input);
        // then
        assertEquals(StringUtilities.EMPTY, result);
    }

    @Test
    void givenEmptyString_whenTrimToEmpty_thenReturnsEmptyString() {
        // given
        String input = "";
        // when
        String result = StringUtilities.trimToEmpty(input);
        // then
        assertEquals("", result);
    }

    @Test
    void givenStringWithOnlyWhitespace_whenTrimToEmpty_thenReturnsEmptyString() {
        // given
        String input = "   \t\n  ";
        // when
        String result = StringUtilities.trimToEmpty(input);
        // then
        assertEquals("", result);
    }

    @Test
    void givenStringWithLeadingAndTrailingWhitespace_whenTrimToEmpty_thenTrimsCorrectly() {
        // given
        String input = "  hello world  ";
        // when
        String result = StringUtilities.trimToEmpty(input);
        // then
        assertEquals("hello world", result);
    }

    @Test
    void givenStringWithoutWhitespace_whenTrimToEmpty_thenReturnsSameInstance() {
        // given
        String input = "test";
        // when
        String result = StringUtilities.trimToEmpty(input);
        // then
        assertSame(input, result);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("nullInputProvider")
    void trimToEmpty_NullInput(String input, String expected, String description) {
        assertEquals(expected, StringUtilities.trimToEmpty(input), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("trimmingBehaviorProvider")
    void trimToEmpty_TrimmingBehavior(String input, String expected, String description) {
        assertEquals(expected, StringUtilities.trimToEmpty(input), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("controlCharactersProvider")
    void trimToEmpty_ControlCharacters(String input, String expected, String description) {
        assertEquals(expected, StringUtilities.trimToEmpty(input), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("mixedWhitespaceProvider")
    void trimToEmpty_MixedWhitespace(String input, String expected, String description) {
        assertEquals(expected, StringUtilities.trimToEmpty(input), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("zeroWidthSpaceProvider")
    void trimToEmpty_ZeroWidthSpace(String input, String expected, String description) {
        assertEquals(expected, StringUtilities.trimToEmpty(input), description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("onlyNonTrimWhitespaceProvider")
    void trimToEmpty_OnlyNonTrimWhitespace(String input, String expected, String description) {
        assertEquals(expected, StringUtilities.trimToEmpty(input), description);
    }
}
