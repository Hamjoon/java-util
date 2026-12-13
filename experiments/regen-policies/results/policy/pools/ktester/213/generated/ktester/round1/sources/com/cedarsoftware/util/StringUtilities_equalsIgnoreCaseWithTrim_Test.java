package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static com.cedarsoftware.util.StringUtilities.equalsIgnoreCaseWithTrim;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

// No mocks required but kept for consistency with template
@ExtendWith(MockitoExtension.class)
class StringUtilities_equalsIgnoreCaseWithTrim_Test {

    private static Stream<Arguments> trimAndCaseData() {
        return Stream.of(// identical after trim, same case
        Arguments.of("hello", "hello", true), // identical after trim, different case
        Arguments.of("Hello", "hello", true), // leading/trailing whitespace
        Arguments.of("  hello", "hello  ", true), // mixed whitespace and case
        Arguments.of("\tHeLLo\n", "  hEllO  ", true), // different content
        Arguments.of("hello", "world", false), // same after trim but extra internal spaces (should be false)
        Arguments.of("he llo", "hello", false), // empty strings and whitespace only
        Arguments.of("", "   ", true), // both empty after trim
        Arguments.of("   ", "\t\n", true), // one empty after trim, other non‑empty
        Arguments.of("", "a", false));
    }

    private static Stream<Arguments> jsonBasedData() {
        return Stream.of(// Both null – already covered, but kept for completeness
        Arguments.of(null, null, true), // First null, second non‑null
        Arguments.of(null, "non-null", false), // First non‑null, second null
        Arguments.of("non-null", null, false), // Trimming + case‑insensitive equality
        Arguments.of("  Hello ", "hello", true), // Different content after trimming
        Arguments.of("Hello", "World", false), // Same letters, different case
        Arguments.of("Test", "test", true), // Internal spaces preserved – strings match after case‑ignore
        Arguments.of("Hello World", "hello world", true), // Tab and newline trimmed
        Arguments.of("\tFoo\n", "foo", true), // Both become empty after trim
        Arguments.of("   ", "", true), // German sharp‑s vs "ss"
        Arguments.of("ß", "ss", false), // Leading non‑breaking space (U+00A0) is NOT trimmed
        Arguments.of("\u00A0Hello", "Hello", false), // Turkish dotted capital I does NOT match plain 'i' (locale‑independent)
        Arguments.of("İstanbul", "istanbul", false), // Greek capital sigma vs small sigma
        Arguments.of("Σ", "σ", true), // Greek small sigma vs final sigma
        Arguments.of("σ", "ς", true), // Precomposed vs decomposed acute e (no normalization)
        Arguments.of("\u00E9", "e\u0301", false), // Emoji with surrounding whitespace
        Arguments.of("  😊  ", "😊", true), // Internal multiple spaces cause inequality
        Arguments.of("Hello  World", "Hello World", false), // EM SPACE (U+2003) is not trimmed
        Arguments.of("\u2003Hello", "Hello", false), // Only a non‑breaking space (U+00A0) – not trimmed to empty
        Arguments.of("\u00A0", "", false), // Zero‑width space (U+200B) not trimmed
        Arguments.of("test\u200B", "test", false), // Only newline characters – trimmed to empty
        Arguments.of("\n\n", "", true));
    }

    @Test
    void testBothNull_returnsTrue() {
        assertTrue(equalsIgnoreCaseWithTrim(null, null), "Both arguments null should be considered equal");
    }

    @Test
    void testFirstNullSecondNonNull_returnsFalse() {
        assertFalse(equalsIgnoreCaseWithTrim(null, "abc"), "Null compared with non‑null should be false");
    }

    @Test
    void testSecondNullFirstNonNull_returnsFalse() {
        assertFalse(equalsIgnoreCaseWithTrim("abc", null), "Non‑null compared with null should be false");
    }

    @ParameterizedTest
    @MethodSource("trimAndCaseData")
    void testEqualsIgnoreCaseWithTrim(String s1, String s2, boolean expected) {
        assertEquals(expected, equalsIgnoreCaseWithTrim(s1, s2), () -> String.format("Comparing [%s] with [%s] should be %s", s1, s2, expected));
    }

    @Test
    void testUnicodeCaseInsensitiveComparison() {
        // Turkish i problem – toLowerCase is locale‑independent in this method
        // capital dotted I
        String s1 = "İstanbul";
        // small i + combining dot above
        String s2 = "i̇stanbul";
        // The utility uses String.equalsIgnoreCase which is locale‑independent,
        // so these two strings are considered equal.
        assertTrue(equalsIgnoreCaseWithTrim(s1, s2));
    }

    @Test
    void testStringsWithDifferentLengthsAfterTrim() {
        assertFalse(equalsIgnoreCaseWithTrim(" abc", "ab c"));
    }

    @Test
    void testOriginalStringsUnchanged() {
        String original1 = "  FooBar  ";
        String original2 = "foobar";
        boolean result = equalsIgnoreCaseWithTrim(original1, original2);
        assertTrue(result);
        // Ensure the original references still contain the original whitespace
        assertEquals("  FooBar  ", original1);
        assertEquals("foobar", original2);
    }

    @ParameterizedTest
    @MethodSource("trimAndCaseData")
    void testEqualsIgnoreCaseWithTrim_Basic(String s1, String s2, boolean expected) {
        assertEquals(expected, equalsIgnoreCaseWithTrim(s1, s2), () -> String.format("Comparing [%s] with [%s] should be %s", s1, s2, expected));
    }

    @ParameterizedTest(name = "[{index}] {0} vs {1} → {2}")
    @MethodSource("jsonBasedData")
    void testEqualsIgnoreCaseWithTrim_JsonCases(String s1, String s2, boolean expected) {
        assertEquals(expected, equalsIgnoreCaseWithTrim(s1, s2), () -> String.format("Comparing [%s] with [%s] should be %s", s1, s2, expected));
    }
}
