package com.cedarsoftware.util;

import java.util.stream.Stream;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link StringUtilities#damerauLevenshteinDistance(CharSequence, CharSequence)}.
 */
@ExtendWith(MockitoExtension.class)
class StringUtilities_damerauLevenshteinDistance_Test {

    /** Empty string constant used for null‑safe handling in the (optional) helper implementation. */
    private static final String EMPTY = "";

    /**
     * A {@link CharSequence} that throws {@link IndexOutOfBoundsException} on any {@code charAt} call.
     */
    private static final class FaultyCharSequenceThrows implements CharSequence {

        private final String delegate;

        FaultyCharSequenceThrows(String delegate) {
            this.delegate = delegate;
        }

        @Override
        public int length() {
            return delegate.length();
        }

        @Override
        public char charAt(int index) {
            throw new IndexOutOfBoundsException("Forced for test");
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return delegate.subSequence(start, end);
        }

        @Override
        public String toString() {
            return delegate;
        }
    }

    /**
     * A {@link CharSequence} that pretends to have a negative length.
     */
    private static final class FaultyCharSequenceNegativeLength implements CharSequence {

        @Override
        public int length() {
            // illegal length
            return -1;
        }

        @Override
        public char charAt(int index) {
            // should never be called; dummy implementation
            return 'x';
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return "";
        }

        @Override
        public String toString() {
            return "";
        }
    }

    /* --------------------------------------------------------------------- */
    /* Data providers                                                       */
    /* --------------------------------------------------------------------- */

    private static Stream<Arguments> nullOrEmptySource() {
        return Stream.of(
                Arguments.of(null, null),
                Arguments.of("", ""),
                Arguments.of(null, ""),
                Arguments.of("", null)
        );
    }

    private static Stream<Arguments> oneEmptySource() {
        return Stream.of(
                Arguments.of(null, "abc", 3),
                Arguments.of("", "abc", 3),
                Arguments.of("abc", null, 3),
                Arguments.of("abc", "", 3)
        );
    }

    private static Stream<Arguments> basicDistanceSource() {
        return Stream.of(
                // identical strings
                Arguments.of("identical", "identical", 0),
                // substitution
                Arguments.of("cat", "cut", 1),
                // insertion / deletion
                Arguments.of("cat", "cats", 1),
                Arguments.of("cats", "cat", 1),
                Arguments.of("a", "", 1),
                Arguments.of("", "b", 1),
                // classic Levenshtein example – Damerau distance equals Levenshtein here
                Arguments.of("kitten", "sitting", 3),
                // Unicode handling
                Arguments.of("café", "cafe", 1),
                // case‑sensitivity
                Arguments.of("Test", "test", 1)
        );
    }

    private static Stream<Arguments> transpositionSource() {
        return Stream.of(
                // simple two‑character swap
                Arguments.of("ab", "ba", 1),
                // swap in the middle
                Arguments.of("abcd", "abdc", 1),
                // two separate transpositions – each counted as 1
                Arguments.of("abcd", "acbd", 1),
                // longer word with a middle swap
                Arguments.of("abcdef", "abcfde", 2),
                // swap of adjacent repeated characters
                Arguments.of("converse", "conevrse", 1),
                Arguments.of("aabbcc", "bbaacc", 2)
        );
    }

    private static Stream<Arguments> mixedOperationsSource() {
        return Stream.of(
                // mixed insertions + substitution
                Arguments.of("kitten", "sitting", 3),
                // single deletion in the middle of a phrase
                Arguments.of("dixon", "dicksonx", 3),
                Arguments.of("hello world", "hell world", 1),
                Arguments.of(
                        "abcdeabcdeabcdeabcdeabcde",
                        "abcdeabcdeabcdeabcdeabcdf",
                        1)
        );
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* --------------------------------------------------------------------- */

    @ParameterizedTest
    @MethodSource("nullOrEmptySource")
    void returnsZeroWhenBothAreNullOrEmpty(CharSequence source, CharSequence target) {
        int distance = StringUtilities.damerauLevenshteinDistance(source, target);
        assertEquals(0, distance);
    }

    @ParameterizedTest
    @MethodSource("oneEmptySource")
    void returnsLengthWhenOneSideIsEmpty(CharSequence source, CharSequence target, int expected) {
        int distance = StringUtilities.damerauLevenshteinDistance(source, target);
        assertEquals(expected, distance);
    }

    @ParameterizedTest
    @MethodSource("basicDistanceSource")
    void calculatesCorrectDistance(CharSequence source, CharSequence target, int expected) {
        int distance = StringUtilities.damerauLevenshteinDistance(source, target);
        assertEquals(expected, distance);
    }

    @ParameterizedTest
    @MethodSource("transpositionSource")
    void transpositionIsCountedAsSingleEdit(CharSequence source, CharSequence target, int expected) {
        int distance = StringUtilities.damerauLevenshteinDistance(source, target);
        assertEquals(expected, distance);
    }

    @Test
    void longStringsWithNoDifferencesReturnZero() {
        StringBuilder sb = new StringBuilder(5000);
        for (int i = 0; i < 5000; i++) sb.append('a');
        String longString = sb.toString();
        int distance = StringUtilities.damerauLevenshteinDistance(longString, longString);
        assertEquals(0, distance);
    }

    @Test
    void repeatedCharactersWithMultipleTranspositions() {
        String source = "aabbcc";
        String target = "bbaacc";
        int distance = StringUtilities.damerauLevenshteinDistance(source, target);
        assertEquals(2, distance);
    }

    @ParameterizedTest
    @MethodSource("mixedOperationsSource")
    void mixedOperationsScenarios(CharSequence source, CharSequence target, int expected) {
        int distance = StringUtilities.damerauLevenshteinDistance(source, target);
        assertEquals(expected, distance);
    }

    @Test
    void throwsWhenCharSequenceCharAtFails() {
        CharSequence faulty = new FaultyCharSequenceThrows("any");
        assertThrows(IndexOutOfBoundsException.class,
                () -> StringUtilities.damerauLevenshteinDistance(faulty, "abc"));
    }

    @Test
    void throwsWhenCharSequenceHasNegativeLength() {
        CharSequence faulty = new FaultyCharSequenceNegativeLength();
        assertThrows(NegativeArraySizeException.class,
                () -> StringUtilities.damerauLevenshteinDistance(faulty, "abc"));
    }

    @Test
    @Disabled("Running this test would require >1 GB heap and cause OOM on CI. " +
            "It is kept for documentation purposes.")
    void veryLargeStringsMayCauseOutOfMemoryError() {
        int size = 200_000;
        StringBuilder sb = new StringBuilder(size);
        for (int i = 0; i < size; i++) sb.append('x');
        String huge = sb.toString();
        assertThrows(OutOfMemoryError.class,
                () -> StringUtilities.damerauLevenshteinDistance(huge, huge));
    }
}