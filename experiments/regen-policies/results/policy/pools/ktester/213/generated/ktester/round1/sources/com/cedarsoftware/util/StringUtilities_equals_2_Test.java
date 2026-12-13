package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringUtilities_equals_2_Test {

    private static Stream<Arguments> equalStringPairs() {
        return Stream.of(// both null – null‑safe equality should be true
        Arguments.of(null, null), // both empty
        Arguments.of("", ""), // same literal instance
        Arguments.of("foo", "foo"), // different objects but same content
        Arguments.of(new String("bar"), new String("bar")), // strings containing whitespace that matches exactly
        Arguments.of("  spaced  ", "  spaced  "), // Unicode characters
        Arguments.of("café", "café"), // newline characters
        Arguments.of("line1\nline2", "line1\nline2"));
    }

    private static Stream<Arguments> unequalStringPairs() {
        return Stream.of(// one null, one non‑null
        Arguments.of(null, ""), Arguments.of("", null), Arguments.of(null, "nonNull"), // different content
        Arguments.of("foo", "bar"), // same letters but different case (method is case‑sensitive)
        Arguments.of("Test", "test"), // same letters with extra whitespace
        Arguments.of("test", " test "), // different length
        Arguments.of("short", "longer"), // prefix case
        Arguments.of("abc", "ab"), // whitespace differences (tab vs space)
        Arguments.of("tab\tseparated", "tab separated"));
    }

    private static Stream<Arguments> nullHandlingCases() {
        return Stream.of(Arguments.of(null, null, true), Arguments.of(null, "any", false), Arguments.of("any", null, false));
    }

    @ParameterizedTest
    @MethodSource("equalStringPairs")
    void equals_returnsTrue_whenStringsAreEqual(String s1, String s2) {
        assertTrue(StringUtilities.equals(s1, s2), () -> "Expected true for equals(\"" + s1 + "\", \"" + s2 + "\")");
    }

    @ParameterizedTest
    @MethodSource("unequalStringPairs")
    void equals_returnsFalse_whenStringsAreNotEqual(String s1, String s2) {
        assertFalse(StringUtilities.equals(s1, s2), () -> "Expected false for equals(\"" + s1 + "\", \"" + s2 + "\")");
    }

    @Test
    void equals_isReflexive() {
        String s = "reflexive";
        assertTrue(StringUtilities.equals(s, s), "Equality must be reflexive");
    }

    @Test
    void equals_isSymmetric() {
        String a = "symmetric";
        String b = new String("symmetric");
        assertTrue(StringUtilities.equals(a, b), "a equals b");
        assertTrue(StringUtilities.equals(b, a), "b equals a");
    }

    @Test
    void equals_handlesCharSequenceImplementation() {
        // Internally the String overload delegates to the CharSequence overload.
        CharSequence cs1 = new StringBuilder("builder");
        CharSequence cs2 = "builder";
        assertTrue(StringUtilities.equals(cs1.toString(), cs2.toString()), "Equality should work for CharSequence‑derived content");
    }

    // but we keep a dedicated test for documentation clarity.
    @ParameterizedTest(name = "Null handling: equals({0}, {1}) → {2}")
    @MethodSource("nullHandlingCases")
    void equals_nullHandling(String s1, String s2, boolean expected) {
        assertEquals(expected, StringUtilities.equals(s1, s2), () -> "Null handling case failed for (" + s1 + ", " + s2 + ")");
    }

    // Reference equality group – ensures same object reference returns true.
    @Test
    void equals_referenceEquality() {
        String ref = "reference";
        assertTrue(StringUtilities.equals(ref, ref), "Two references to the same String instance must be equal");
    }

    // Content equality group – already covered but explicit test for empty string.
    @Test
    void equals_contentEquality_EmptyStrings() {
        assertTrue(StringUtilities.equals("", ""), "Two empty strings must be equal");
    }

    // Length mismatch group – already covered, but a focused test for early exit.
    @Test
    void equals_lengthMismatchEarlyReturn() {
        // The method should detect length mismatch before character‑by‑character comparison.
        assertFalse(StringUtilities.equals("short", "longer"), "Different lengths should cause false");
    }

    // Case sensitivity group – already covered, but explicit test.
    @Test
    void equals_caseSensitivity() {
        assertFalse(StringUtilities.equals("Case", "case"), "Method is case‑sensitive; differing case must return false");
    }

    // Special characters group – already covered, but explicit test for newline.
    @Test
    void equals_specialCharacters_Newline() {
        String s1 = "line1\nline2";
        String s2 = "line1\nline2";
        assertTrue(StringUtilities.equals(s1, s2), "Newline characters should be treated like any other character");
    }

    @Test
    void equals_specialCharacters_TabVsSpace() {
        assertFalse(StringUtilities.equals("tab\tseparated", "tab separated"), "Tab vs space difference must be considered unequal");
    }
}