package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static com.cedarsoftware.util.StringUtilities.equalsWithTrim;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringUtilities_equalsWithTrim_Test {

    private static Stream<Arguments> trimmedEqualCases() {
        return Stream.of(Arguments.of("abc", "abc"), Arguments.of(" abc", "abc"), Arguments.of("abc ", "abc"), Arguments.of("  abc  ", "abc"), Arguments.of("\tabc\n", "abc"), Arguments.of("\n  abc\t", "abc"), // internal spaces are preserved
        Arguments.of("   a b c   ", "a b c"));
    }

    private static Stream<Arguments> trimmedNotEqualCases() {
        return Stream.of(Arguments.of("abc", "abd"), Arguments.of("abc", "ab"), Arguments.of("abc", " abcdef"), Arguments.of(" abc", "ab c"), // internal spaces make them different
        Arguments.of("a b c", "abc"), // case‑sensitive comparison
        Arguments.of("abc", "ABC"));
    }

    /**
     * Cases that exercise whitespace handling beyond the standard ASCII space,
     * non‑breaking spaces, EM SPACE, and mixed whitespace scenarios.
     */
    private static Stream<Arguments> additionalCases() {
        return Stream.of(// Empty vs whitespace‑only (both become empty after trim)
        Arguments.of("", "   ", true), // Non‑breaking space (U+00A0) is NOT trimmed → false
        Arguments.of("\u00A0hello", "hello", false), // All trim‑able whitespace characters around "hello" → true
        Arguments.of("\t\n\rhello\u000C", "hello", true), // Different internal spacing – trim does not affect internal spaces → false
        Arguments.of("a b", "a  b", false), // Leading/trailing spaces around a single character → true
        Arguments.of("   a   ", "a", true), // Trailing space only → true
        Arguments.of("hello ", "hello", true), // Leading space only → true
        Arguments.of(" hello", "hello", true), // EM SPACE (U+2003) is NOT trimmed → false
        Arguments.of("\u2003hello\u2003", "hello", false), // Mixed regular spaces (trim‑able) and NBSP (not trim‑able) → false
        Arguments.of("\u00A0 hello \u00A0", "hello", false));
    }

    /**
     * Helper to make invisible characters visible in assertion messages.
     */
    private static String repr(String s) {
        return s == null ? "null" : s.replace("\n", "\\n").replace("\t", "\\t").replace("\r", "\\r").replace("\f", "\\f").replace("\u00A0", "\\u00A0").replace("\u2003", "\\u2003");
    }

    @Test
    void bothNull_returnsTrue() {
        assertTrue(equalsWithTrim(null, null), "Both null should be considered equal");
    }

    @Test
    void oneNull_otherNotNull_returnsFalse() {
        assertFalse(equalsWithTrim(null, "abc"), "null vs non‑null must be false");
        assertFalse(equalsWithTrim("abc", null), "non‑null vs null must be false");
    }

    @ParameterizedTest
    @MethodSource("trimmedEqualCases")
    void stringsEqualAfterTrim_returnTrue(String s1, String s2) {
        assertTrue(equalsWithTrim(s1, s2), () -> String.format("Expected true for [%s] and [%s] after trimming", s1, s2));
    }

    @ParameterizedTest
    @MethodSource("trimmedNotEqualCases")
    void stringsNotEqualAfterTrim_returnFalse(String s1, String s2) {
        assertFalse(equalsWithTrim(s1, s2), () -> String.format("Expected false for [%s] and [%s] after trimming", s1, s2));
    }

    @ParameterizedTest
    @NullAndEmptySource
    void emptyOrNullStrings_whenBothEmptyOrNull_returnTrue(String s) {
        // When both arguments are the same (null or empty) the method should return true.
        assertTrue(equalsWithTrim(s, s));
    }

    @Test
    void whitespaceOnlyStrings_areConsideredEqual() {
        assertTrue(equalsWithTrim("   ", "\t\n"), "Strings containing only whitespace should be equal after trim");
    }

    /**
     * Additional edge‑case scenarios taken from the supplied JSON test matrix.
     * The expected result is supplied explicitly because some cases are false.
     */
    @ParameterizedTest(name = "[{index}] s1=''{0}'' s2=''{1}'' → {2}")
    @MethodSource("additionalCases")
    void additionalEqualityScenarios(String s1, String s2, boolean expected) {
        assertEquals(expected, equalsWithTrim(s1, s2), () -> String.format("equalsWithTrim(%s, %s) should be %s", repr(s1), repr(s2), expected));
    }
}