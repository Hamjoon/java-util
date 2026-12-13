package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.assertj.core.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

// Mockito not actually used but kept per template
@ExtendWith(MockitoExtension.class)
class StringUtilities_regionMatches_Test {

    private static Stream<Arguments> regionMatches_trueCases() {
        return Stream.of(// plain String, case‑sensitive exact match
        arguments("HelloWorld", false, 5, "World", 0, 5), // plain String, case‑insensitive match
        arguments("HelloWorld", true, 5, "world", 0, 5), // StringBuilder vs StringBuilder – generic loop path
        arguments(new StringBuilder("abcdefg"), false, 2, new StringBuilder("CDE"), 0, 3), // Mixed CharSequence types (StringBuilder vs String) – generic loop path
        arguments(new StringBuilder("ABCxyz"), true, 0, "abcXYZ", 0, 6), // Zero length – should always be true when indices are valid
        arguments("anything", false, 3, "else", 2, 0), // Non‑String CharSequence implementations (StringBuilder vs StringBuffer)
        arguments(new StringBuilder("HelloWorld"), false, 5, new StringBuffer("World"), 0, 5), // Exact end‑boundary match (region ends at the end of both sequences)
        arguments("abcde", false, 2, "cde", 0, 3), // Exact end‑boundary match where substring is longer than needed
        arguments("abcde", false, 2, "cdefg", 0, 3), // Mixed CharSequence types (fallback path) – source String, substring StringBuilder
        arguments("HelloWorld", true, 5, new StringBuilder("world"), 0, 5));
    }

    private static Stream<Arguments> regionMatches_falseCases() {
        return Stream.of(// Mismatch in characters (case‑sensitive)
        arguments("HelloWorld", false, 5, "world", 0, 5), // Mismatch because of length too long for source
        arguments("short", false, 0, "longer", 0, 6), // start index out of bounds (negative)
        arguments("abc", false, -1, "a", 0, 1), // start index out of bounds (beyond length)
        arguments("abc", false, 4, "a", 0, 1), // length exceeds remaining characters in either source
        arguments("abcde", false, 2, "xyz", 0, 4), // Region length insufficient – source too short
        arguments("abc", false, 1, "defg", 0, 3), // Region length insufficient – substring too short
        arguments("abcdef", false, 0, "xyz", 2, 2), // Ignore case true but final character differs
        arguments("AbCdEf", true, 0, "aBcDeG", 0, 6), // Zero length with negative thisStart (should be false)
        arguments("abc", false, -1, "abc", 0, 0), // Zero length with negative subStart (should be false)
        arguments("abc", false, 0, "abc", -2, 0), // Empty source with non‑zero length (cannot be satisfied)
        arguments("", false, 0, "nonempty", 0, 1));
    }

    private static Stream<Arguments> regionMatches_nullArguments() {
        return Stream.of(// cs null
        Arguments.of(null, true, 0, "anything", 0, 0, "cs to be processed cannot be null"), // substring null
        Arguments.of("anything", true, 0, null, 0, 0, "substring cannot be null"), // both null (cs checked first)
        Arguments.of(null, true, 0, null, 0, 0, "cs to be processed cannot be null"));
    }

    private static Stream<Arguments> selfMatchOffsetCases() {
        StringBuilder sb = new StringBuilder("aaaaa");
        StringBuilder sb2 = new StringBuilder("abcde");
        return Stream.of(// whole string matches itself
        arguments(sb, false, 0, sb, 0, sb.length(), true), // offset regions identical ("aaa")
        arguments(sb, false, 0, sb, 2, 3, true), // different offsets but still identical region ("aaa")
        arguments(sb, false, 0, sb, 1, 3, true), // same underlying content but mismatching regions ("abc" vs "cde")
        arguments(sb2, false, 0, sb2, 2, 3, false));
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("regionMatches_trueCases")
    void testRegionMatches_returnsTrue(CharSequence cs, boolean ignoreCase, int thisStart, CharSequence sub, int subStart, int length) {
        boolean result = StringUtilities.regionMatches(cs, ignoreCase, thisStart, sub, subStart, length);
        assertThat(result).as("Expected true for given parameters").isTrue();
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("regionMatches_falseCases")
    void testRegionMatches_returnsFalse(CharSequence cs, boolean ignoreCase, int thisStart, CharSequence sub, int subStart, int length) {
        boolean result = StringUtilities.regionMatches(cs, ignoreCase, thisStart, sub, subStart, length);
        assertThat(result).as("Expected false for given parameters").isFalse();
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("regionMatches_nullArguments")
    void testRegionMatches_nullArguments_throwIllegalArgumentException(CharSequence cs, boolean ignoreCase, int thisStart, CharSequence sub, int subStart, int length, String expectedMessage) {
        assertThatExceptionOfType(IllegalArgumentException.class).isThrownBy(() -> StringUtilities.regionMatches(cs, ignoreCase, thisStart, sub, subStart, length)).withMessageContaining(expectedMessage);
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void testRegionMatches_zeroLengthAndSameReference() {
        CharSequence cs = "same";
        // same reference, zero length – should be true even if start indexes are out of range
        boolean result = StringUtilities.regionMatches(cs, false, 10, cs, 20, 0);
        assertThat(result).isTrue();
    }

    @Test
    void testRegionMatches_sameObjectWholeString() {
        CharSequence cs = "identical";
        // whole string compared with itself
        boolean result = StringUtilities.regionMatches(cs, false, 0, cs, 0, cs.length());
        assertThat(result).isTrue();
    }

    /* ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] cs={0}, thisStart={2}, subStart={4}, length={5}")
    @MethodSource("selfMatchOffsetCases")
    void testRegionMatches_selfMatchWithOffset(CharSequence cs, boolean ignoreCase, int thisStart, CharSequence sub, int subStart, int length, boolean expected) {
        // `cs` and `sub` are the same instance (or same underlying content)
        boolean result = StringUtilities.regionMatches(cs, ignoreCase, thisStart, sub, subStart, length);
        assertThat(result).isEqualTo(expected);
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void testRegionMatches_emptySourceZeroLength() {
        // Zero‑length region on an empty source should succeed
        boolean result = StringUtilities.regionMatches("", true, 0, "anything", 0, 0);
        assertThat(result).isTrue();
    }
}