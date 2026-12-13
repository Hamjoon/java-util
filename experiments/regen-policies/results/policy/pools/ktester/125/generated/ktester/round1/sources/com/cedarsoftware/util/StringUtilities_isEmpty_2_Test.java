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
class StringUtilities_isEmpty_2_Test {

    /**
     * Strings that consist solely of whitespace characters (including Unicode).
     */
    private static Stream<Arguments> stringsWithAllWhitespace() {
        return Stream.of(Arguments.of(" "), Arguments.of("\t"), Arguments.of("\n"), Arguments.of("\r\n"), Arguments.of("   \t  \n "), // EM SPACE
        Arguments.of("\u2003"), // IDEOGRAPHIC SPACE
        Arguments.of("\u3000"));
    }

    /**
     * Strings that contain at least one character that is not whitespace.
     */
    private static Stream<Arguments> stringsWithContentOtherThanWhitespace() {
        return Stream.of(Arguments.of("a"), Arguments.of(" a"), Arguments.of("a "), Arguments.of(" a "), Arguments.of("text"), Arguments.of("text\t"), Arguments.of("\ntext"), Arguments.of(" \u2003x\u3000 "), Arguments.of("0"), Arguments.of("false"));
    }

    /**
     * Provides all cases from the supplied JSON test description.
     */
    private static Stream<Arguments> provideIsEmptyCases() {
        return Stream.of(// Null input
        Arguments.of(null, true), // Empty string
        Arguments.of("", true), // Only regular spaces
        Arguments.of("   ", true), // Various whitespace characters (tab, newline, carriage‑return)
        Arguments.of("\t\n\r", true), // Unicode whitespace (EM SPACE, EN SPACE)
        Arguments.of("\u2003\u2002", true), // Non‑whitespace mixed with spaces – should be false
        Arguments.of(" a ", false), // Pure non‑whitespace characters
        Arguments.of("abc", false), // Non‑breaking space (U+00A0) – NOT recognised as whitespace by Character.isWhitespace
        Arguments.of("\u00A0", false), // Zero‑width space (U+200B) – NOT a whitespace character
        Arguments.of("\u200B", false), // Unicode line separator (U+2028) and paragraph separator (U+2029) – are whitespace
        Arguments.of("\u2028\u2029", true), // Form feed (U+000C) – is whitespace
        Arguments.of("\f", true), // Null character (U+0000) – NOT whitespace
        Arguments.of("\u0000", false), // Spaces + zero‑width space – should be false because of ZWSP
        Arguments.of(" \u200B ", false), // Spaces + non‑breaking space – should be false because NBSP is not whitespace
        Arguments.of(" \u00A0 ", false), // Spaces + control character (U+0001) – should be false
        Arguments.of(" \t\u0001 ", false));
    }

    /**
     * Returns a visible representation of a possibly‑null string for error messages.
     */
    private static String escapeVisible(String s) {
        if (s == null)
            return "null";
        return s.replace("\t", "\\t").replace("\n", "\\n").replace("\r", "\\r").replace("\f", "\\f").replace("\u00A0", "\\u00A0").replace("\u2002", "\\u2002").replace("\u2003", "\\u2003").replace("\u200B", "\\u200B").replace("\u2028", "\\u2028").replace("\u2029", "\\u2029").replace("\u0000", "\\u0000").replace("\u0001", "\\u0001");
    }

    @ParameterizedTest
    @MethodSource("stringsWithAllWhitespace")
    void testIsEmpty_whenStringHasOnlyWhitespace_returnsTrue(String candidate) {
        assertTrue(StringUtilities.isEmpty(candidate), () -> "Expected true for whitespace‑only string: [" + candidate + "]");
    }

    @ParameterizedTest
    @MethodSource("stringsWithContentOtherThanWhitespace")
    void testIsEmpty_whenStringHasNonWhitespaceContent_returnsFalse(String candidate) {
        assertFalse(StringUtilities.isEmpty(candidate), () -> "Expected false for string containing non‑whitespace: [" + candidate + "]");
    }

    @ParameterizedTest
    @NullAndEmptySource
    void testIsEmpty_whenNullOrEmpty_returnsTrue(String candidate) {
        assertTrue(StringUtilities.isEmpty(candidate), () -> "Expected true for null or empty string");
    }

    /**
     * Executes the full list of cases defined in the JSON test matrix.
     *
     * @param input    the string to evaluate (may be {@code null})
     * @param expected the expected result from {@link StringUtilities#isEmpty(String)}
     */
    @ParameterizedTest(name = "[{index}] isEmpty({0}) == {1}")
    @MethodSource("provideIsEmptyCases")
    void testIsEmpty_exhaustive(String input, boolean expected) {
        assertEquals(expected, StringUtilities.isEmpty(input), () -> "isEmpty(\"" + escapeVisible(input) + "\") should be " + expected);
    }
}