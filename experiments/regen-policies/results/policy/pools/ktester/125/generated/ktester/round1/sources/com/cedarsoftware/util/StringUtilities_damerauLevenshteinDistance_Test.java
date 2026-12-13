package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static com.cedarsoftware.util.StringUtilities.damerauLevenshteinDistance;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

// No mocks are actually required, but kept for consistency with the template
@ExtendWith(MockitoExtension.class)
class StringUtilities_damerauLevenshteinDistance_Test {

    /**
     * CharSequence whose {@code charAt} always throws {@link IndexOutOfBoundsException}.
     */
    private static final class ThrowingCharSequence implements CharSequence {

        private final String data;

        ThrowingCharSequence(String data) {
            this.data = data;
        }

        @Override
        public int length() {
            return data.length();
        }

        @Override
        public char charAt(int index) {
            throw new IndexOutOfBoundsException("forced for testing");
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return data.subSequence(start, end);
        }

        @Override
        public String toString() {
            return data;
        }
    }

    /**
     * CharSequence that reports {@link Integer#MAX_VALUE} as its length.
     * This triggers an overflow when the algorithm allocates the distance matrix.
     */
    private static final class MaxIntLengthCharSequence implements CharSequence {

        @Override
        public int length() {
            return Integer.MAX_VALUE;
        }

        @Override
        public char charAt(int index) {
            // The method should never be called because allocation fails first.
            return 'a';
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return this;
        }

        @Override
        public String toString() {
            return "";
        }
    }

    /**
     * CharSequence that returns a negative length, causing array allocation to fail.
     */
    private static final class NegativeLengthCharSequence implements CharSequence {

        @Override
        public int length() {
            return -1;
        }

        @Override
        public char charAt(int index) {
            return 'a';
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return this;
        }

        @Override
        public String toString() {
            return "";
        }
    }

    /* ----------------------------------------------------------------------
     *  Test data providers
     * ---------------------------------------------------------------------- */
    private static Stream<Arguments> basicDistanceProvider() {
        return Stream.of(// source, target, expected distance
        Arguments.of(null, null, 0), Arguments.of("", "", 0), Arguments.of(null, "", 0), Arguments.of("", null, 0), Arguments.of(null, "abc", 3), Arguments.of("abc", null, 3), Arguments.of("", "abc", 3), Arguments.of("abc", "", 3), // classic Levenshtein example – no transpositions
        Arguments.of("kitten", "sitting", 3), Arguments.of("flaw", "lawn", 2));
    }

    private static Stream<Arguments> transpositionProvider() {
        return Stream.of(// source, target, expected distance (transposition should reduce cost by 1)
        // single transposition
        Arguments.of("ca", "ac", 1), // transposition in the middle
        Arguments.of("abcd", "acbd", 1), // simple swap
        Arguments.of("ab", "ba", 1), // transposition near the end
        Arguments.of("converse", "convesre", 1), // one transposition + one substitution
        Arguments.of("book", "boko", 2));
    }

    private static Stream<Arguments> mixedProvider() {
        return Stream.of(// source, target, expected distance (mix of insert/delete/substitution/transposition)
        Arguments.of("example", "samples", 3), // deletion
        Arguments.of("test", "tst", 1), // insertion
        Arguments.of("tst", "test", 1), // substitution
        Arguments.of("test", "tent", 1), // transposition
        Arguments.of("test", "tset", 1));
    }

    // ------------------------------------------------------------------
    private static Stream<Arguments> nullOrEmptyProvider() {
        return Stream.of(Arguments.of(null, null, 0), Arguments.of(null, "", 0), Arguments.of("", null, 0), Arguments.of("", "", 0), Arguments.of(null, "abc", 3), Arguments.of("abc", null, 3), Arguments.of("", "abc", 3), Arguments.of("abc", "", 3));
    }

    // ------------------------------------------------------------------
    private static Stream<Arguments> basicLevenshteinProvider() {
        return Stream.of(// classic example
        Arguments.of("kitten", "sitting", 3), Arguments.of("a", "a", 0), Arguments.of("a", "b", 1), Arguments.of("ab", "ab", 0));
    }

    // ------------------------------------------------------------------
    private static Stream<Arguments> insertDeleteProvider() {
        return Stream.of(Arguments.of("ab", "abc", 1), Arguments.of("abc", "ab", 1), Arguments.of("kitten", "kitte", 1), Arguments.of("saturday", "sunday", 3));
    }

    // ------------------------------------------------------------------
    private static Stream<Arguments> unicodeProvider() {
        return Stream.of(Arguments.of("😀", "😁", 1), Arguments.of("café", "cafe", 1));
    }

    // ------------------------------------------------------------------
    private static Stream<Arguments> multipleTranspositionsProvider() {
        return Stream.of(Arguments.of("ca", "ac", 1), Arguments.of("abcd", "badc", 2), Arguments.of("aab", "aba", 1), Arguments.of("abc", "cba", 2));
    }

    // ------------------------------------------------------------------
    private static Stream<Arguments> longStringProvider() {
        String source = "a".repeat(1000);
        // last character differs
        String target = "a".repeat(999) + "b";
        return Stream.of(Arguments.of(source, target, 1));
    }

    // ------------------------------------------------------------------
    private static Stream<Arguments> invalidCharSequenceProvider() {
        return Stream.of(Arguments.of(new ThrowingCharSequence("source"), "abc"), Arguments.of("abc", new ThrowingCharSequence("target")));
    }

    // ------------------------------------------------------------------
    private static Stream<Arguments> lengthOverflowSourceProvider() {
        return Stream.of(Arguments.of(new MaxIntLengthCharSequence(), ""));
    }

    // ------------------------------------------------------------------
    private static Stream<Arguments> lengthOverflowTargetProvider() {
        return Stream.of(Arguments.of("", new MaxIntLengthCharSequence()));
    }

    // ------------------------------------------------------------------
    private static Stream<Arguments> negativeLengthProvider() {
        return Stream.of(Arguments.of(new NegativeLengthCharSequence(), "abc"));
    }

    /* ----------------------------------------------------------------------
     *  Tests
     * ---------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("basicDistanceProvider")
    void testBasicCases(String source, String target, int expected) {
        int actual = damerauLevenshteinDistance(source, target);
        assertEquals(expected, actual, () -> String.format("Distance between \"%s\" and \"%s\" should be %d", source, target, expected));
    }

    @ParameterizedTest
    @MethodSource("transpositionProvider")
    void testTranspositionsAreHandled(String source, String target, int expected) {
        int actual = damerauLevenshteinDistance(source, target);
        assertEquals(expected, actual, () -> String.format("Transposition distance between \"%s\" and \"%s\" should be %d", source, target, expected));
    }

    @ParameterizedTest
    @MethodSource("mixedProvider")
    void testMixedEditOperations(String source, String target, int expected) {
        int actual = damerauLevenshteinDistance(source, target);
        assertEquals(expected, actual, () -> String.format("Mixed edit distance between \"%s\" and \"%s\" should be %d", source, target, expected));
    }

    @Test
    void testSymmetry() {
        // Damerau‑Levenshtein distance is symmetric
        String a = "example";
        String b = "samples";
        int d1 = StringUtilities.damerauLevenshteinDistance(a, b);
        int d2 = StringUtilities.damerauLevenshteinDistance(b, a);
        assertEquals(d1, d2, "Distance should be symmetric");
    }

    @Test
    void testLongStringsPerformance() {
        // Build two relatively long strings that differ by a few edits
        StringBuilder sb1 = new StringBuilder();
        StringBuilder sb2 = new StringBuilder();
        for (int i = 0; i < 200; i++) {
            sb1.append("a");
            // every 50th char is different
            sb2.append(i % 50 == 0 ? "b" : "a");
        }
        // Expected distance is number of differing positions (200/50 = 4)
        int expected = 4;
        int actual = damerauLevenshteinDistance(sb1, sb2);
        assertEquals(expected, actual);
    }

    @ParameterizedTest
    @MethodSource("nullOrEmptyProvider")
    void testNullOrEmptyInputs(String source, String target, int expected) {
        int actual = StringUtilities.damerauLevenshteinDistance(source, target);
        assertEquals(expected, actual, () -> String.format("Distance between \"%s\" and \"%s\" should be %d", source, target, expected));
    }

    @ParameterizedTest
    @MethodSource("basicLevenshteinProvider")
    void testBasicLevenshteinScenarios(String source, String target, int expected) {
        int actual = StringUtilities.damerauLevenshteinDistance(source, target);
        assertEquals(expected, actual, () -> String.format("Levenshtein distance between \"%s\" and \"%s\" should be %d", source, target, expected));
    }

    @ParameterizedTest
    @MethodSource("transpositionProvider")
    void testTranspositionCases(String source, String target, int expected) {
        int actual = StringUtilities.damerauLevenshteinDistance(source, target);
        assertEquals(expected, actual, () -> String.format("Transposition distance between \"%s\" and \"%s\" should be %d", source, target, expected));
    }

    @ParameterizedTest
    @MethodSource("insertDeleteProvider")
    void testInsertDeleteCases(String source, String target, int expected) {
        int actual = StringUtilities.damerauLevenshteinDistance(source, target);
        assertEquals(expected, actual, () -> String.format("Insert/Delete distance between \"%s\" and \"%s\" should be %d", source, target, expected));
    }

    @ParameterizedTest
    @MethodSource("unicodeProvider")
    void testUnicodeAndAccent(String source, String target, int expected) {
        int actual = StringUtilities.damerauLevenshteinDistance(source, target);
        assertEquals(expected, actual, () -> String.format("Unicode distance between \"%s\" and \"%s\" should be %d", source, target, expected));
    }

    @ParameterizedTest
    @MethodSource("multipleTranspositionsProvider")
    void testMultipleTranspositions(String source, String target, int expected) {
        int actual = StringUtilities.damerauLevenshteinDistance(source, target);
        assertEquals(expected, actual, () -> String.format("Multiple transposition distance between \"%s\" and \"%s\" should be %d", source, target, expected));
    }

    @ParameterizedTest
    @MethodSource("longStringProvider")
    void testLongStringPerformance(String source, String target, int expected) {
        int actual = StringUtilities.damerauLevenshteinDistance(source, target);
        assertEquals(expected, actual, () -> "Long‑string distance should match expected value");
    }

    @ParameterizedTest
    @MethodSource("invalidCharSequenceProvider")
    void testCharSequenceThrowsIndexOutOfBounds(CharSequence source, CharSequence target) {
        assertThrows(IndexOutOfBoundsException.class, () -> StringUtilities.damerauLevenshteinDistance(source, target), "Method should propagate IndexOutOfBoundsException from CharSequence.charAt");
    }

    @ParameterizedTest
    @MethodSource("lengthOverflowSourceProvider")
    void testLengthOverflowSource(CharSequence source, CharSequence target) {
        assertThrows(NegativeArraySizeException.class, () -> StringUtilities.damerauLevenshteinDistance(source, target), "Length overflow on source should cause NegativeArraySizeException");
    }

    @ParameterizedTest
    @MethodSource("lengthOverflowTargetProvider")
    void testLengthOverflowTarget(CharSequence source, CharSequence target) {
        assertThrows(NegativeArraySizeException.class, () -> StringUtilities.damerauLevenshteinDistance(source, target), "Length overflow on target should cause NegativeArraySizeException");
    }

    @ParameterizedTest
    @MethodSource("negativeLengthProvider")
    void testNegativeLengthCharSequence(CharSequence source, CharSequence target) {
        assertThrows(NegativeArraySizeException.class, () -> StringUtilities.damerauLevenshteinDistance(source, target), "Negative length should cause NegativeArraySizeException");
    }
}
