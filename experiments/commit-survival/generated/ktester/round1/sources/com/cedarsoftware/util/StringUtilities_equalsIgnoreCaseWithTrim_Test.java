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
class StringUtilities_equalsIgnoreCaseWithTrim_Test {

    private static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(// Both null → true
        Arguments.of(null, null, true), // First null, second non‑null → false
        Arguments.of(null, "non-null", false), // Second null, first non‑null → false
        Arguments.of("non-null", null, false));
    }

    private static Stream<Arguments> trimCaseInsensitivityProvider() {
        return Stream.of(// Simple leading/trailing whitespace, different case
        Arguments.of("  Hello ", "hello", true), // Surrounding whitespace on the second argument
        Arguments.of("Test", " test ", true), // Different content after trim
        Arguments.of("Hello", "World", false), // Internal whitespace differs (trim does not affect)
        Arguments.of("a b", "a  b", false), // Both become empty after trim
        Arguments.of("   ", "", true));
    }

    private static Stream<Arguments> unicodeWhitespaceProvider() {
        return Stream.of(// Non‑breaking space (U+00A0) is not trimmed
        Arguments.of("\u00A0Hello", "Hello", false), // Tab and newline are trimmed, case ignored
        Arguments.of("\tHello\n", "hello", true), // EM SPACE (U+2003) is not trimmed
        Arguments.of("\u2003World", "world", false));
    }

    private static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(// German sharp‑s vs. SS
        Arguments.of("Straße", "STRASSE", false), // Accented characters, case ignored
        Arguments.of("café", "CAFÉ", true));
    }

    private static Stream<Arguments> nullVsEmptyProvider() {
        return Stream.of(// null vs empty string → false
        Arguments.of(null, "", false), // empty string vs null → false
        Arguments.of("", null, false));
    }

    @Test
    @DisplayName("Both arguments null → true")
    void bothNullReturnsTrue() {
        // given
        String s1 = null;
        String s2 = null;
        // when
        boolean result = StringUtilities.equalsIgnoreCaseWithTrim(s1, s2);
        // then
        assertTrue(result, "Both null values should be considered equal");
    }

    @Test
    @DisplayName("One argument null, the other non‑null → false")
    void oneNullReturnsFalse() {
        // given
        String s1 = null;
        String s2 = "nonNull";
        // when
        boolean result = StringUtilities.equalsIgnoreCaseWithTrim(s1, s2);
        // then
        assertFalse(result, "A null value and a non‑null value must not be equal");
    }

    @Test
    @DisplayName("Strings equal after trimming and ignoring case")
    void equalIgnoringCaseAndTrim() {
        // given
        String s1 = "  HeLLo WoRLd  ";
        String s2 = "hello world";
        // when
        boolean result = StringUtilities.equalsIgnoreCaseWithTrim(s1, s2);
        // then
        assertTrue(result, "Strings should be equal after trim and case‑insensitive comparison");
    }

    @Test
    @DisplayName("Strings differ after trimming (case‑insensitive) → false")
    void differentStringsReturnFalse() {
        // given
        String s1 = "  hello world  ";
        // extra space inside, not removed by trim
        String s2 = "hello  world";
        // when
        boolean result = StringUtilities.equalsIgnoreCaseWithTrim(s1, s2);
        // then
        assertFalse(result, "Internal whitespace differences should cause inequality");
    }

    @Test
    @DisplayName("Empty strings and strings containing only whitespace")
    void emptyAndWhitespaceStrings() {
        // given
        String s1 = "";
        String s2 = "   ";
        // when
        boolean result = StringUtilities.equalsIgnoreCaseWithTrim(s1, s2);
        // then
        assertTrue(result, "Empty string and whitespace‑only string should be equal after trim");
    }

    @Test
    @DisplayName("Strings with different characters after trim")
    void differentCharactersAfterTrim() {
        // given
        String s1 = "  abc  ";
        String s2 = "def";
        // when
        boolean result = StringUtilities.equalsIgnoreCaseWithTrim(s1, s2);
        // then
        assertFalse(result, "Different characters after trimming must result in false");
    }

    /* -------------------------------------------------------------
     *  Null handling
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] s1={0}, s2={1} → expected={2}")
    @MethodSource("nullHandlingProvider")
    @DisplayName("Null handling scenarios")
    void nullHandling(String s1, String s2, boolean expected) {
        boolean result = StringUtilities.equalsIgnoreCaseWithTrim(s1, s2);
        assertEquals(expected, result, () -> String.format("equalsIgnoreCaseWithTrim(%s, %s) should be %s", String.valueOf(s1), String.valueOf(s2), expected));
    }

    /* -------------------------------------------------------------
     *  Trim and case‑insensitivity
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] s1=\"{0}\", s2=\"{1}\" → expected={2}")
    @MethodSource("trimCaseInsensitivityProvider")
    @DisplayName("Trim and case‑insensitivity scenarios")
    void trimAndCaseInsensitivity(String s1, String s2, boolean expected) {
        boolean result = StringUtilities.equalsIgnoreCaseWithTrim(s1, s2);
        assertEquals(expected, result, () -> String.format("equalsIgnoreCaseWithTrim(\"%s\", \"%s\") should be %s", s1, s2, expected));
    }

    /* -------------------------------------------------------------
     *  Unicode whitespace handling
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] s1=\"{0}\", s2=\"{1}\" → expected={2}")
    @MethodSource("unicodeWhitespaceProvider")
    @DisplayName("Unicode whitespace handling")
    void unicodeWhitespace(String s1, String s2, boolean expected) {
        boolean result = StringUtilities.equalsIgnoreCaseWithTrim(s1, s2);
        assertEquals(expected, result, () -> String.format("equalsIgnoreCaseWithTrim(\"%s\", \"%s\") should be %s", s1, s2, expected));
    }

    /* -------------------------------------------------------------
     *  Special characters and case mapping
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] s1=\"{0}\", s2=\"{1}\" → expected={2}")
    @MethodSource("specialCharactersProvider")
    @DisplayName("Special characters and case mapping")
    void specialCharacters(String s1, String s2, boolean expected) {
        boolean result = StringUtilities.equalsIgnoreCaseWithTrim(s1, s2);
        assertEquals(expected, result, () -> String.format("equalsIgnoreCaseWithTrim(\"%s\", \"%s\") should be %s", s1, s2, expected));
    }

    /* -------------------------------------------------------------
     *  Null vs empty string
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] s1={0}, s2={1} → expected={2}")
    @MethodSource("nullVsEmptyProvider")
    @DisplayName("Null versus empty string")
    void nullVsEmpty(String s1, String s2, boolean expected) {
        boolean result = StringUtilities.equalsIgnoreCaseWithTrim(s1, s2);
        assertEquals(expected, result, () -> String.format("equalsIgnoreCaseWithTrim(%s, %s) should be %s", String.valueOf(s1), String.valueOf(s2), expected));
    }

    /* -------------------------------------------------------------
     *  Surrogate pair (emoji) equality
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Emoji surrounded by whitespace should be equal after trim")
    void emojiSurrogatePairEquality() {
        String s1 = "  😊  ";
        String s2 = "😊";
        boolean result = StringUtilities.equalsIgnoreCaseWithTrim(s1, s2);
        assertTrue(result, "Emoji with surrounding whitespace should be equal after trim");
    }

    /* -------------------------------------------------------------
     *  Mixed whitespace and case
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Combination of various whitespace characters and mixed case")
    void mixedWhitespaceAndCase() {
        String s1 = "\n\t  HeLLo WoRLd  \t";
        String s2 = "hello world";
        boolean result = StringUtilities.equalsIgnoreCaseWithTrim(s1, s2);
        assertTrue(result, "Mixed leading/trailing whitespace and case should be normalized");
    }
}
