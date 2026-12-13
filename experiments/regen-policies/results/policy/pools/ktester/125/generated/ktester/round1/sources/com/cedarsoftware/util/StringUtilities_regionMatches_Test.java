package com.cedarsoftware.util;

import java.nio.CharBuffer;
import java.util.stream.Stream;
import javax.swing.text.Segment;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StringUtilities_regionMatches_Test {

    /* ---------- Providers ---------- */

    private static Stream<Arguments> positiveMatchProvider() {
        return Stream.of(
                Arguments.of("HelloWorld", false, 0, "HelloWorld", 0, 10,
                        "Exact match of whole string, case‑sensitive"),
                Arguments.of("HelloWorld", false, 5, "World", 0, 5,
                        "Middle part match, case‑sensitive"),
                Arguments.of("HelloWorld", true, 0, "helloworld", 0, 10,
                        "Case‑insensitive full match"),
                Arguments.of(new StringBuilder("abcDEFghi"), true, 3,
                        new StringBuilder("def"), 0, 3,
                        "StringBuilder, ignore case, matching region"),
                Arguments.of(new Segment("SegmentTest".toCharArray(), 0, 11), false, 0,
                        new Segment("SegmentTest".toCharArray(), 0, 11), 0, 11,
                        "Segment exact match"),
                Arguments.of("anything", false, 2, "else", 1, 0,
                        "Zero‑length region with valid indices"),
                Arguments.of(new StringBuilder("StringBuilder:HelloWorld"), false, 13,
                        "World", 0, 5,
                        "Mixed types (StringBuilder vs String), exact match"),
                Arguments.of(repeat('a', 100), false, 0, repeat('a', 100), 0, 100,
                        "Long identical strings, full match")
        );
    }

    private static Stream<Arguments> negativeMatchProvider() {
        return Stream.of(
                Arguments.of("HelloWorld", false, 0, "helloworld", 0, 10,
                        "Case‑sensitive mismatch of whole string"),
                Arguments.of("short", false, 0, "shorter", 0, 6,
                        "Length exceeds source region"),
                Arguments.of("longer", false, 0, "short", 0, 6,
                        "Length exceeds substring region"),
                Arguments.of("abc", false, -1, "abc", 0, 3,
                        "Negative thisStart index"),
                Arguments.of("abc", false, 0, "abc", -1, 3,
                        "Negative subStart index"),
                Arguments.of("abc", false, 0, "abc", 0, -1,
                        "Negative length"),
                Arguments.of("abcdef", false, 0, "abczef", 0, 6,
                        "Mismatch in the middle"),
                Arguments.of("JavaTesting", false, 0, "java", 0, 4,
                        "Case‑sensitive mismatch at first character"),
                Arguments.of(new StringBuilder("StringBuilder:JavaTesting"), true, 0,
                        new StringBuilder("StringBuilder:jaX"), 0, 4,
                        "Case‑insensitive mismatch in StringBuilder"),
                Arguments.of("abc", false, 4, "def", 0, 0,
                        "Zero length with thisStart beyond cs length"),
                Arguments.of("abc", false, 0, "def", 3, 0,
                        "Zero length with subStart beyond substring length"),
                Arguments.of("abc", false, -1, "def", 0, 0,
                        "Zero length with negative thisStart"),
                Arguments.of("abc", false, 0, "def", -2, 0,
                        "Zero length with negative subStart"),
                Arguments.of("abcde", false, 5, "xyz", 0, 1,
                        "thisStart at end of cs with length > 0"),
                Arguments.of(new StringBuilder("CaseTest"), true, 0,
                        new StringBuilder("cAsEtxst"), 0, 8,
                        "Mixed CharSequences, ignoreCase true, but one char differs")
        );
    }

    private static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(
                Arguments.of(null, false, 0, "anything", 0, 4,
                        "cs to be processed cannot be null"),
                Arguments.of("anything", false, 0, null, 0, 4,
                        "substring cannot be null"),
                Arguments.of(null, false, 0, null, 0, 4,
                        "cs to be processed cannot be null")
        );
    }

    /* ---------- Helper utilities ---------- */

    /**
     * Utility to create a {@link Segment} from a {@link String}.
     */
    private static Segment segmentFrom(String s) {
        return new Segment(s.toCharArray(), 0, s.length());
    }

    /**
     * Returns a {@code String} consisting of {@code count} repetitions of {@code ch}.
     */
    private static String repeat(char ch, int count) {
        char[] arr = new char[count];
        java.util.Arrays.fill(arr, ch);
        return new String(arr);
    }

    /* ---------- Tests ---------- */

    @ParameterizedTest
    @MethodSource("positiveMatchProvider")
    void testRegionMatches_returnsTrue(CharSequence cs, boolean ignoreCase,
                                      int thisStart, CharSequence substring,
                                      int subStart, int length, String _desc) {
        assertThat(StringUtilities.regionMatches(cs, ignoreCase, thisStart,
                substring, subStart, length))
                .as("Expected regions to match: " + _desc)
                .isTrue();
    }

    @ParameterizedTest
    @MethodSource("negativeMatchProvider")
    void testRegionMatches_returnsFalse(CharSequence cs, boolean ignoreCase,
                                       int thisStart, CharSequence substring,
                                       int subStart, int length, String _desc) {
        assertThat(StringUtilities.regionMatches(cs, ignoreCase, thisStart,
                substring, subStart, length))
                .as("Expected regions NOT to match: " + _desc)
                .isFalse();
    }

    @ParameterizedTest
    @MethodSource("nullArgumentProvider")
    void testRegionMatches_throwsIllegalArgumentException(CharSequence cs, boolean ignoreCase,
                                                        int thisStart, CharSequence substring,
                                                        int subStart, int length,
                                                        String expectedMessage) {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> StringUtilities.regionMatches(cs, ignoreCase,
                        thisStart, substring, subStart, length))
                .withMessageContaining(expectedMessage);
    }

    @Test
    void testRegionMatches_StringBuilder_caseSensitiveMismatch() {
        CharSequence cs = new StringBuilder("AbCdEf");
        CharSequence sub = new StringBuilder("abCdeF");
        // ignoreCase = false → should be false
        assertFalse(StringUtilities.regionMatches(cs, false, 0, sub, 0, cs.length()));
        // ignoreCase = true → should be true
        assertTrue(StringUtilities.regionMatches(cs, true, 0, sub, 0, cs.length()));
    }

    @Test
    void testRegionMatches_ZeroLengthAlwaysTrueWhenIndicesValid() {
        // Even when the source strings are different, a zero‑length comparison must succeed
        assertTrue(StringUtilities.regionMatches("foo", false, 1, "bar", 2, 0));
    }

    @ParameterizedTest(name = "[{index}] cs={0}, substring={3}")
    @MethodSource("nullArgumentProvider")
    void testRegionMatches_nullArguments_throwsIllegalArgumentExceptionAgain(
            CharSequence cs, boolean ignoreCase, int thisStart,
            CharSequence substring, int subStart, int length,
            String expectedMessage) {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> StringUtilities.regionMatches(cs, ignoreCase,
                        thisStart, substring, subStart, length))
                .withMessageContaining(expectedMessage);
    }

    @Test
    void testRegionMatches_MixedCharSequenceTypes_StringBuilder_vs_CharBuffer() {
        CharSequence cs = new StringBuilder("MixedTypes");
        CharSequence sub = CharBuffer.wrap("MixedTypes".toCharArray());
        assertTrue(StringUtilities.regionMatches(cs, false, 0, sub, 0, 10));
    }

    @Test
    void testRegionMatches_IgnoreCaseTrue_WithStringInstances_VariousCases() {
        // All‑lowercase substring
        assertTrue(StringUtilities.regionMatches("HelloWorld", true, 0, "helloworld", 0, 10));
        // All‑uppercase substring
        assertTrue(StringUtilities.regionMatches("HelloWorld", true, 0, "HELLOWORLD", 0, 10));
        // Mixed case substring
        assertTrue(StringUtilities.regionMatches("HelloWorld", true, 0, "HeLLoWoRLd", 0, 10));
        // Partial match (first 5 chars)
        assertTrue(StringUtilities.regionMatches("HelloWorld", true, 0, "HelloUniverse", 0, 5));
        // Mismatch despite ignoreCase
        assertFalse(StringUtilities.regionMatches("HelloWorld", true, 0, "helloxorld", 0, 10));
    }

    @Test
    void testRegionMatches_FullStringMatch_LongStrings() {
        String longA = repeat('a', 100);
        String longB = repeat('a', 99) + "b";
        assertTrue(StringUtilities.regionMatches(longA, false, 0, longA, 0, 100));
        assertFalse(StringUtilities.regionMatches(longA, false, 0, longB, 0, 100));
    }
}