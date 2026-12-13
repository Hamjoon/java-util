package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringUtilities_equals_2_Test {

    private static Stream<Arguments> provideEqualPairs() {
        return Stream.of(Arguments.of("a", "a"), Arguments.of("   ", "   "), Arguments.of("12345", "12345"), // literal "null", not actual null
        Arguments.of("null", "null"));
    }

    private static Stream<Arguments> provideUnequalPairs() {
        return Stream.of(// case‑sensitive
        Arguments.of("a", "b"), // leading space
        Arguments.of("abc", "abC"), // trailing space
        Arguments.of(" abc", "abc"), Arguments.of("abc ", "abc"), Arguments.of("", " "), Arguments.of(null, "nonNull"), Arguments.of("nonNull", null));
    }

    /**
     * Provides a stream of test cases extracted from the JSON specification.
     * Each argument consists of: first string, second string, expected result.
     */
    private static Stream<Arguments> provideEqualityScenarios() {
        // Helper for a very long string (10 000 characters)
        String longString = "a".repeat(10_000);
        return Stream.of(// Null handling
        Arguments.of(null, null, true), Arguments.of(null, "non-null", false), Arguments.of("non-null", null, false), // Basic equality
        Arguments.of("hello", "hello", true), // distinct objects
        Arguments.of(new String("test"), new String("test"), true), Arguments.of("hello", "world", false), // Case sensitivity
        Arguments.of("Java", "java", false), Arguments.of("ß", "SS", false), // Empty string handling
        Arguments.of("", "", true), Arguments.of("", "non-empty", false), // Whitespace handling
        Arguments.of(" a ", "a", false), Arguments.of("line\nbreak", "line\nbreak", true), // Special characters and control codes
        Arguments.of("tab\tcharacter", "tab\tcharacter", true), Arguments.of("null\u0000char", "null\u0000char", true), // Unicode and surrogate pairs
        Arguments.of("😀", "😀", true), Arguments.of("𝔘𝔫𝔦𝔠𝔬𝔡𝔢", "𝔘𝔫𝔦𝔠𝔬𝔡𝔢", true), // composed vs decomposed
        Arguments.of("café", "cafe\u0301", false), // same as above but using literal combining mark
        Arguments.of("café", "café", false), // Long strings
        Arguments.of(longString, longString, true));
    }

    /**
     * Utility to make invisible characters visible in assertion messages.
     */
    private static String printable(String s) {
        if (s == null)
            return "null";
        return s.replace("\n", "\\n").replace("\t", "\\t").replace("\0", "\\0");
    }

    @Test
    void equals_bothNull_returnsTrue() {
        assertTrue(StringUtilities.equals(null, null), "Both arguments null should be considered equal");
    }

    @Test
    void equals_oneNull_returnsFalse() {
        assertFalse(StringUtilities.equals(null, "abc"), "null vs non‑null should be false");
        assertFalse(StringUtilities.equals("abc", null), "non‑null vs null should be false");
    }

    @Test
    void equals_sameReference_returnsTrue() {
        String s = "sameString";
        assertTrue(StringUtilities.equals(s, s), "Same reference should be equal");
    }

    @Test
    void equals_identicalContent_returnsTrue() {
        assertTrue(StringUtilities.equals("text", "text"));
    }

    @Test
    void equals_differentContent_returnsFalse() {
        assertFalse(StringUtilities.equals("text", "Text"));
        assertFalse(StringUtilities.equals("abc", "def"));
    }

    @Test
    void equals_emptyStrings_returnsTrue() {
        assertTrue(StringUtilities.equals("", ""));
    }

    @Test
    void equals_emptyAndNull_returnsFalse() {
        assertFalse(StringUtilities.equals("", null));
        assertFalse(StringUtilities.equals(null, ""));
    }

    @ParameterizedTest
    @MethodSource("provideEqualPairs")
    void equals_variousEqualPairs(String s1, String s2) {
        assertTrue(StringUtilities.equals(s1, s2), () -> "Expected equal for [" + s1 + "] and [" + s2 + "]");
    }

    @ParameterizedTest
    @MethodSource("provideUnequalPairs")
    void equals_variousUnequalPairs(String s1, String s2) {
        assertFalse(StringUtilities.equals(s1, s2), () -> "Expected NOT equal for [" + s1 + "] and [" + s2 + "]");
    }

    @Test
    void equals_delegatesToCharSequenceImplementation() {
        // The public API is a simple delegation; we verify behaviour through
        // the same set of inputs used above. This test exists mainly as a
        // documentation point and to ensure future changes do not break the
        // delegation contract.
        assertTrue(StringUtilities.equals("delegate", "delegate"));
        assertFalse(StringUtilities.equals("delegate", "Delegate"));
    }

    @ParameterizedTest(name = "[{index}] equals(\"{0}\", \"{1}\") => {2}")
    @MethodSource("provideEqualityScenarios")
    void equals_variousScenarios(String s1, String s2, boolean expected) {
        if (expected) {
            assertTrue(StringUtilities.equals(s1, s2), () -> "Expected true for [" + printable(s1) + "] and [" + printable(s2) + "]");
        } else {
            assertFalse(StringUtilities.equals(s1, s2), () -> "Expected false for [" + printable(s1) + "] and [" + printable(s2) + "]");
        }
    }
}
