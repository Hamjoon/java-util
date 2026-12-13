package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// No mocks are needed but kept to match template
@ExtendWith(MockitoExtension.class)
class StringUtilities_equalsWithTrim_Test {

    private static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(Arguments.of(null, null, true, "Both arguments are null – method should treat them as equal."), Arguments.of(null, "any", false, "First argument is null while second is non‑null – should return false."), Arguments.of("any", null, false, "Second argument is null while first is non‑null – should return false."));
    }

    private static Stream<Arguments> exactMatchProvider() {
        return Stream.of(Arguments.of("hello", "hello", true, "Identical strings with no surrounding whitespace should be equal."), Arguments.of("world", "World", false, "Case‑sensitive comparison – different case yields false even without whitespace."));
    }

    private static Stream<Arguments> leadingTrimProvider() {
        return Stream.of(Arguments.of("   padded", "padded", true, "Leading spaces are removed by trim, resulting in equality."), Arguments.of("\t\ttabbed", "tabbed", true, "Tab characters are considered whitespace and are trimmed."));
    }

    private static Stream<Arguments> trailingTrimProvider() {
        return Stream.of(Arguments.of("trailing   ", "trailing", true, "Trailing spaces are removed by trim, yielding equality."), Arguments.of("newline\n", "newline", true, "Newline at the end is trimmed."));
    }

    private static Stream<Arguments> bothSidesTrimProvider() {
        return Stream.of(Arguments.of("  surrounded  ", "surrounded", true, "Both leading and trailing whitespace are removed, strings become equal."), Arguments.of("\n\r  mix \t ", "mix", true, "Mixed whitespace characters are all trimmed."));
    }

    private static Stream<Arguments> internalWhitespaceProvider() {
        return Stream.of(Arguments.of("a b c", "abc", false, "Internal spaces are not removed by trim, so strings differ."), Arguments.of("line\nbreak", "linebreak", false, "Newline inside the string is not trimmed, causing inequality."));
    }

    private static Stream<Arguments> emptyAndWhitespaceProvider() {
        return Stream.of(Arguments.of("", "", true, "Two empty strings are equal."), Arguments.of("   ", "", true, "String with only spaces trims to empty, matching an empty string."), Arguments.of("\t\n\r", " ", true, "Different whitespace characters all trim to empty, resulting in equality."));
    }

    private static Stream<Arguments> unicodeWhitespaceProvider() {
        return Stream.of(Arguments.of("  café  ", "café", true, "Unicode characters are preserved; only surrounding whitespace is trimmed."), Arguments.of("\u202f\u202fnon‑breaking\u202fspace\u202f", "non‑breaking\u00a0space", true, "Non‑breaking spaces (U+00A0) are also trimmed by String.trim()."));
    }

    private static Stream<Arguments> mixedWhitespaceProvider() {
        return Stream.of(Arguments.of(" \t  mixed \n whitespace \r ", "mixed \n whitespace", true, "All leading/trailing whitespace (spaces, tabs, newlines, carriage returns) are removed; internal whitespace stays unchanged, so strings stay equal."), Arguments.of("mixed \n whitespace", "mixed whitespace", false, "Internal newline is not trimmed, causing inequality."));
    }

    @Test
    @DisplayName("Both strings are null – should return true")
    void bothNullReturnsTrue() {
        // given
        String s1 = null;
        String s2 = null;
        // when
        boolean result = StringUtilities.equalsWithTrim(s1, s2);
        // then
        assertTrue(result, "When both arguments are null the method should return true");
    }

    @Test
    @DisplayName("One string null, the other non‑null – should return false")
    void oneNullOtherNotNullReturnsFalse() {
        // given
        String s1 = null;
        String s2 = "non-null";
        // when
        boolean result = StringUtilities.equalsWithTrim(s1, s2);
        // then
        assertFalse(result, "When only one argument is null the method should return false");
    }

    @Test
    @DisplayName("Identical strings without surrounding whitespace – should return true")
    void identicalStringsNoTrimNeeded() {
        // given
        String s1 = "HelloWorld";
        String s2 = "HelloWorld";
        // when
        boolean result = StringUtilities.equalsWithTrim(s1, s2);
        // then
        assertTrue(result);
    }

    @Test
    @DisplayName("Strings differ only by leading/trailing whitespace – should return true")
    void stringsDifferOnlyByWhitespace() {
        // given
        String s1 = "  trimmed  ";
        String s2 = "trimmed";
        // when
        boolean result = StringUtilities.equalsWithTrim(s1, s2);
        // then
        assertTrue(result);
    }

    @Test
    @DisplayName("Strings differ after trimming – should return false")
    void stringsDifferAfterTrim() {
        // given
        String s1 = "  foo  ";
        String s2 = "bar";
        // when
        boolean result = StringUtilities.equalsWithTrim(s1, s2);
        // then
        assertFalse(result);
    }

    @Test
    @DisplayName("Empty strings and strings containing only whitespace")
    void emptyAndWhitespaceStrings() {
        // given
        String s1 = "";
        String s2 = "   ";
        // when
        boolean result = StringUtilities.equalsWithTrim(s1, s2);
        // then
        assertTrue(result, "Both strings become empty after trim, so they should be considered equal");
    }

    @Test
    @DisplayName("Unicode whitespace handling")
    void unicodeWhitespaceIsTrimmed() {
        // given
        // \u2003 is an EM SPACE, which trim treats as whitespace
        String s1 = "\u2003Unicode\u2003";
        String s2 = "Unicode";
        // when
        boolean result = StringUtilities.equalsWithTrim(s1, s2);
        // then
        assertTrue(result);
    }

    /**
     * Group: Null handling for equalsWithTrim
     */
    @ParameterizedTest(name = "[{index}] s1={0}, s2={1} → expected={2}")
    @MethodSource("nullHandlingProvider")
    void nullHandling(String s1, String s2, boolean expected, String description) {
        // when
        boolean result = StringUtilities.equalsWithTrim(s1, s2);
        // then
        assertEquals(expected, result, description);
    }

    /**
     * Group: Exact match without whitespace
     */
    @ParameterizedTest(name = "[{index}] s1=\"{0}\", s2=\"{1}\" → expected={2}")
    @MethodSource("exactMatchProvider")
    void exactMatchWithoutWhitespace(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsWithTrim(s1, s2);
        assertEquals(expected, result, description);
    }

    /**
     * Group: Match after trimming leading spaces (including tabs)
     */
    @ParameterizedTest(name = "[{index}] s1=\"{0}\", s2=\"{1}\" → expected={2}")
    @MethodSource("leadingTrimProvider")
    void matchAfterTrimmingLeadingSpaces(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsWithTrim(s1, s2);
        assertEquals(expected, result, description);
    }

    /**
     * Group: Match after trimming trailing spaces (including newlines)
     */
    @ParameterizedTest(name = "[{index}] s1=\"{0}\", s2=\"{1}\" → expected={2}")
    @MethodSource("trailingTrimProvider")
    void matchAfterTrimmingTrailingSpaces(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsWithTrim(s1, s2);
        assertEquals(expected, result, description);
    }

    /**
     * Group: Match after trimming both leading and trailing spaces
     */
    @ParameterizedTest(name = "[{index}] s1=\"{0}\", s2=\"{1}\" → expected={2}")
    @MethodSource("bothSidesTrimProvider")
    void matchAfterTrimmingBothSides(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsWithTrim(s1, s2);
        assertEquals(expected, result, description);
    }

    /**
     * Group: Mismatch due to internal whitespace (not trimmed)
     */
    @ParameterizedTest(name = "[{index}] s1=\"{0}\", s2=\"{1}\" → expected={2}")
    @MethodSource("internalWhitespaceProvider")
    void mismatchDueToInternalWhitespace(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsWithTrim(s1, s2);
        assertEquals(expected, result, description);
    }

    /**
     * Group: Unicode characters with surrounding whitespace
     */
    @ParameterizedTest(name = "[{index}] s1=\"{0}\", s2=\"{1}\" → expected={2}")
    @MethodSource("unicodeWhitespaceProvider")
    void unicodeCharactersWithSurroundingWhitespace(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsWithTrim(s1, s2);
        assertEquals(expected, result, description);
    }

    /**
     * Group: Very long strings with identical trimmed content
     *
     * <p>We generate a long string consisting of many spaces followed by a repeated pattern.
     * After trimming, both strings become identical.</p>
     */
    @Test
    @DisplayName("Very long strings with identical trimmed content – should return true")
    void veryLongStringsIdenticalAfterTrim() {
        // given: 10,000 leading spaces + a repeated token
        String token = "TOKEN";
        StringBuilder sb = new StringBuilder(10_000 + token.length() * 100);
        for (int i = 0; i < 10_000; i++) sb.append(' ');
        for (int i = 0; i < 100; i++) sb.append(token);
        String s1 = sb.toString();
        // s2 is the same token sequence without the leading spaces
        StringBuilder sb2 = new StringBuilder(token.length() * 100);
        for (int i = 0; i < 100; i++) sb2.append(token);
        String s2 = sb2.toString();
        // when
        boolean result = StringUtilities.equalsWithTrim(s1, s2);
        // then
        assertTrue(result, "Long strings that differ only by leading whitespace should be equal after trim");
    }

    /**
     * Group: Strings with mixed whitespace characters
     */
    @ParameterizedTest(name = "[{index}] s1=\"{0}\", s2=\"{1}\" → expected={2}")
    @MethodSource("mixedWhitespaceProvider")
    void stringsWithMixedWhitespace(String s1, String s2, boolean expected, String description) {
        boolean result = StringUtilities.equalsWithTrim(s1, s2);
        assertEquals(expected, result, description);
    }
}