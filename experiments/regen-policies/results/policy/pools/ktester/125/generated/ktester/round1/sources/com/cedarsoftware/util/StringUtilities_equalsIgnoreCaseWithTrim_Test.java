package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.junit.jupiter.MockitoExtension.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringUtilities_equalsIgnoreCaseWithTrim_Test {

    private static Stream<Arguments> nullAndNonNullPairs() {
        return Stream.of(// both null
        Arguments.of(null, null, true), // one null
        Arguments.of(null, "foo", false), // one null
        Arguments.of("bar", null, false));
    }

    private static Stream<Arguments> trimAndCasePairs() {
        return Stream.of(// Simple equality after trim, case‑insensitive
        Arguments.of("  hello  ", "HeLLo", true), // Different after trim
        Arguments.of("  hello  ", "world", false), // Both strings become empty after trim
        Arguments.of("   ", "\t\n", true), // Internal spaces are significant – should not be removed by trim
        Arguments.of("a b", "a b", true), Arguments.of("a b", "ab", false), // Already trimmed strings
        Arguments.of("FooBar", "foobar", true), // Mixed whitespace characters
        Arguments.of("\n\r\tTest", "test", true), // Strings with leading/trailing whitespace but different core content
        Arguments.of("  foo", "bar  ", false));
    }

    private static Stream<Arguments> allJsonCases() {
        return Stream.of(// Null handling (already covered, but kept for completeness)
        Arguments.of(null, null, true, "Both arguments are null – method should return true because they are equal."), Arguments.of(null, "any", false, "First argument is null, second is non‑null – method should return false."), Arguments.of("any", null, false, "Second argument is null, first is non‑null – method should return false."), // Basic equality
        Arguments.of("HelloWorld", "HelloWorld", true, "Identical strings without whitespace – should be equal."), Arguments.of("  HelloWorld  ", "HelloWorld", true, "First string has leading/trailing spaces, second does not – trim makes them equal."), Arguments.of("HelloWorld", "helloworld", true, "Same letters, different case – equalsIgnoreCase should treat them as equal."), Arguments.of("  HelloWorld  ", "helloworld", true, "Combination of whitespace and case differences – both trim and ignore‑case make them equal."), Arguments.of("HelloWorld", "HelloWorld!", false, "Different content (extra character) – should return false."), // Whitespace handling
        Arguments.of("\tHelloWorld", "HelloWorld\n", true, "Leading tab on first string and trailing newline on second – both trimmed, content identical."), Arguments.of("Hello World", "HelloWorld", false, "Internal space is not removed by trim – strings differ after trimming."), Arguments.of("   ", "\t\n  ", true, "Both strings consist solely of whitespace characters – trim results in empty strings, considered equal."), Arguments.of("  FooBar  ", "FooBarBaz", false, "After trimming, the contents are still different – should return false."), // Empty and whitespace‑only strings
        Arguments.of("", "", true, "Both strings are empty – should be equal."), Arguments.of("", "   ", true, "One empty string and one string with only spaces – trim makes both empty."), Arguments.of("   ", "\t\n", true, "Both strings contain only whitespace (spaces, tab, newline) – after trim they are empty and equal."), Arguments.of("", "nonempty", false, "One empty string versus a non‑empty string – should return false."), // Unicode and special characters
        Arguments.of("café", "CAFÉ", true, "Unicode characters with accents, different case – equalsIgnoreCase should treat them as equal."), Arguments.of("naïve", "NAÏVE", true, "Another Unicode example with diaeresis, case‑insensitive comparison should succeed."), Arguments.of("😀", "😀", true, "Identical emoji characters – should be equal."), Arguments.of("😀", "😃", false, "Different emoji characters – should return false."), Arguments.of("Straße", "STRASSE", false, "German sharp‑s (ß) vs. \"SS\" – equalsIgnoreCase does not treat them as equal, so result is false."), // Mixed whitespace and case with Unicode
        Arguments.of("  Café ", "\tCAFÉ\n", true, "Combination of leading/trailing whitespace, tab, newline and Unicode case differences – after trim and ignore‑case they match."), Arguments.of("  naïve ", "NAIVE", false, "Whitespace trimmed, but the second string lacks the diaeresis, so contents differ – should be false."));
    }

    @ParameterizedTest
    @MethodSource("nullAndNonNullPairs")
    void testEqualsIgnoreCaseWithTrim_NullScenarios(String s1, String s2, boolean expected) {
        assertEquals(expected, StringUtilities.equalsIgnoreCaseWithTrim(s1, s2), () -> String.format("equalsIgnoreCaseWithTrim(%s, %s) should be %s", s1, s2, expected));
    }

    @ParameterizedTest
    @MethodSource("trimAndCasePairs")
    void testEqualsIgnoreCaseWithTrim_TrimAndCase(String s1, String s2, boolean expected) {
        assertEquals(expected, StringUtilities.equalsIgnoreCaseWithTrim(s1, s2), () -> String.format("equalsIgnoreCaseWithTrim(%s, %s) should be %s", s1, s2, expected));
    }

    @Test
    void testEqualsIgnoreCaseWithTrim_EmptyStrings() {
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("", ""));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("   ", ""));
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("", "   "));
    }

    @Test
    void testEqualsIgnoreCaseWithTrim_NoTrimNeeded() {
        assertTrue(StringUtilities.equalsIgnoreCaseWithTrim("Case", "case"));
        assertFalse(StringUtilities.equalsIgnoreCaseWithTrim("Case", "cases"));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("allJsonCases")
    void testEqualsIgnoreCaseWithTrim_AllJsonCases(String s1, String s2, boolean expected, String description) {
        assertEquals(expected, StringUtilities.equalsIgnoreCaseWithTrim(s1, s2), () -> String.format("Scenario: %s – equalsIgnoreCaseWithTrim(%s, %s) expected %s", description, s1, s2, expected));
    }
}