package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static com.cedarsoftware.util.StringUtilities.equalsWithTrim;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

// no mocks are actually needed, but kept to match the template
@ExtendWith(MockitoExtension.class)
class StringUtilities_equalsWithTrim_Test {

    private static Stream<Arguments> trimmedEqualityProvider() {
        return Stream.of(Arguments.of(" abc ", "abc"), Arguments.of("\tfoo\n", "foo"), // both become empty strings after trim
        Arguments.of("   ", ""), // already equal
        Arguments.of("", ""), // whitespace only
        Arguments.of("\n\r", ""), // already equal, no trimming needed
        Arguments.of("Bar", "Bar"));
    }

    private static Stream<Arguments> trimmedInequalityProvider() {
        return Stream.of(Arguments.of(" abc ", "abcd"), Arguments.of("foo", "bar"), Arguments.of("  a", "a  b"), Arguments.of("\txyz", "xy"), // literal "null" strings are not null references
        Arguments.of("null", "null"));
    }

    /**
     * Provides a {@link Stream} of test arguments that mirrors the JSON cases.
     * Unicode escape sequences are used for special characters such as
     * non‑breaking space (U+00A0), EM SPACE (U+2003), null character (U+0000),
     * and emoji (U+1F600).
     */
    private static Stream<Arguments> allEqualityScenarios() {
        return Stream.of(// Null handling
        Arguments.of(null, null, true, "Both arguments are null – the method should return true because the null‑check branch returns s1 == s2."), Arguments.of(null, "non-null", false, "First argument is null, second is non‑null – the null‑check branch should return false."), Arguments.of("non-null", null, false, "Second argument is null, first is non‑null – the null‑check branch should return false."), // Simple equal strings
        Arguments.of("HelloWorld", "HelloWorld", true, "Both strings are identical and contain no surrounding whitespace – after trim they remain equal."), Arguments.of("  HelloWorld  ", "\tHelloWorld\n", true, "Strings differ only by leading/trailing whitespace (spaces, tab, newline). After trim they become identical, so the method returns true."), // Internal whitespace differences
        Arguments.of("Hello World", "HelloWorld", false, "Internal whitespace differs; trim does not affect internal spaces, so the strings are not equal after trimming."), // Whitespace‑only strings
        Arguments.of("   ", "\n\t  ", true, "Both strings consist solely of whitespace characters. After trim each becomes an empty string, therefore they are considered equal."), Arguments.of("   ", "nonEmpty", false, "First string trims to empty, second trims to a non‑empty value – the method should return false."), // Unicode handling
        Arguments.of("ß", "ß", true, "Unicode characters are handled correctly; no trimming needed and strings are equal."), Arguments.of("", "", true, "Both strings are empty – after trim they remain empty, so the method returns true."), Arguments.of("", "   ", true, "First string is empty, second contains only spaces – trim turns the second into an empty string, making them equal."), Arguments.of("   ", "", true, "First string is whitespace‑only, second is empty – both become empty after trim."), // Case‑sensitivity
        Arguments.of("a", "A", false, "Case‑sensitive comparison – different case characters are not considered equal."), // Leading / trailing spaces
        Arguments.of("a ", "a", true, "Trailing space on first argument is removed by trim, resulting in equality."), Arguments.of(" a", "a", true, "Leading space on first argument is removed by trim, resulting in equality."), // Non‑breaking space (U+00A0) – not trimmed by String.trim()
        Arguments.of("\u00A0a\u00A0", "a", false, "Non‑breaking spaces (U+00A0) are not trimmed by String.trim, so strings remain different."), // EM SPACE (U+2003) – not trimmed
        Arguments.of("\u2003a\u2003", "a", false, "EM SPACE (U+2003) is not trimmed, causing inequality after trim."), // Null characters (U+0000) – trimmed because <= 32
        Arguments.of("\u0000a\u0000", "a", true, "Null characters (U+0000) are trimmed because they are <= space, so strings become equal."), Arguments.of("\u0000\u0000", "", true, "String of only null characters trims to empty, matching the empty second argument."), // Emoji handling
        Arguments.of("😀", "😀", true, "Identical Unicode emoji characters – no trimming needed, equality holds."), Arguments.of("😀 ", "😀", true, "Trailing space after an emoji is trimmed, making the strings equal."), Arguments.of("😀\u00A0", "😀", false, "Non‑breaking space after an emoji is not trimmed, so the strings remain different."));
    }

    /**
     * When both strings are {@code null} the method must return {@code true}
     * because the null‑check falls back to reference equality.
     */
    @Test
    void equalsWithTrim_bothNull_returnsTrue() {
        assertTrue(equalsWithTrim(null, null));
    }

    /**
     * When exactly one argument is {@code null} the method must return {@code false}.
     */
    @ParameterizedTest
    @CsvSource({ "null, 'abc'", "'abc', null" })
    void equalsWithTrim_oneNull_returnsFalse(String s1, String s2) {
        // JUnit will pass the literal string "null" – we need to convert it to a real null
        String a = "null".equals(s1) ? null : s1;
        String b = "null".equals(s2) ? null : s2;
        assertFalse(equalsWithTrim(a, b));
    }

    /**
     * Strings that are equal after trimming whitespace should be considered equal.
     */
    @ParameterizedTest
    @MethodSource("trimmedEqualityProvider")
    void equalsWithTrim_trimmedEquality(String s1, String s2) {
        assertTrue(equalsWithTrim(s1, s2), () -> "Expected equality after trim for [" + s1 + "] and [" + s2 + "]");
    }

    /**
     * Strings that differ after trimming should return {@code false}.
     */
    @ParameterizedTest
    @MethodSource("trimmedInequalityProvider")
    void equalsWithTrim_trimmedInequality(String s1, String s2) {
        assertFalse(equalsWithTrim(s1, s2), () -> "Expected inequality after trim for [" + s1 + "] and [" + s2 + "]");
    }

    @Test
    void equalsWithTrim_doesNotMutateArguments() {
        String original1 = "  hello  ";
        String original2 = "hello";
        assertTrue(equalsWithTrim(original1, original2));
        // Verify that the original strings are unchanged
        assertEquals("  hello  ", original1);
        assertEquals("hello", original2);
    }

    /**
     * Executes every scenario described in the supplied JSON test cases.
     * Each {@link Arguments} entry contains:
     *   - first string (may be {@code null})
     *   - second string (may be {@code null})
     *   - expected boolean result
     *   - a short description used as the assertion message
     */
    @ParameterizedTest(name = "{3}")
    @MethodSource("allEqualityScenarios")
    void equalsWithTrim_allScenarios(String s1, String s2, boolean expected, String description) {
        assertEquals(expected, equalsWithTrim(s1, s2), description);
    }
}