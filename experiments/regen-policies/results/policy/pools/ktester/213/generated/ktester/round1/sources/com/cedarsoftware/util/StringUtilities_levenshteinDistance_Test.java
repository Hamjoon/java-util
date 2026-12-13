package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.Random;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringUtilities_levenshteinDistance_Test {

    /**
     * CharSequence that throws when {@code length()} is called.
     */
    private static final class ThrowOnLengthCharSequence implements CharSequence {

        private final String delegate;

        ThrowOnLengthCharSequence(String delegate) {
            this.delegate = delegate;
        }

        @Override
        public int length() {
            throw new RuntimeException("length() exception");
        }

        @Override
        public char charAt(int index) {
            return delegate.charAt(index);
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
     * CharSequence that throws when {@code charAt(int)} is called.
     */
    private static final class ThrowOnCharAtCharSequence implements CharSequence {

        private final String delegate;

        ThrowOnCharAtCharSequence(String delegate) {
            this.delegate = delegate;
        }

        @Override
        public int length() {
            return delegate.length();
        }

        @Override
        public char charAt(int index) {
            throw new RuntimeException("charAt() exception");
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

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> basicExamples() {
        return Stream.of(Arguments.of("kitten", "sitting", 3), Arguments.of("flaw", "lawn", 2), Arguments.of("gumbo", "gambol", 2), Arguments.of("book", "back", 2), Arguments.of("test", "test", 0), Arguments.of("a", "", 1), Arguments.of("", "a", 1), // two substitutions needed
        Arguments.of("ab", "ba", 2));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> symmetryPairs() {
        return Stream.of(Arguments.of("abcdef", "azced"), Arguments.of("Saturday", "Sunday"), Arguments.of("distance", "instance"), Arguments.of("12345", "54321"));
    }

    private static String randomAlphanumeric(Random random, int length) {
        StringBuilder sb = new StringBuilder(length);
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> singleEditCases() {
        return Stream.of(// substitution
        Arguments.of("cat", "cut", 1), // insertion
        Arguments.of("cat", "cart", 1), // deletion
        Arguments.of("cart", "cat", 1));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> unicodeCases() {
        return Stream.of(Arguments.of("Résumé", "Resume", 2), Arguments.of("straße", "strasse", 1), // case difference
        Arguments.of("Case", "case", 1), // space deletion
        Arguments.of("a b", "ab", 1), // leading & trailing spaces
        Arguments.of(" hello ", "hello", 2), // different emoji
        Arguments.of("😀", "😁", 1), // Combining diacritic vs precomposed character
        // e + combining acute vs precomposed é
        Arguments.of("e\u0301", "é", 2));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> repeatedPatternCases() {
        return Stream.of(Arguments.of("ababababab", "bababababa", 2), Arguments.of("aaaaaaaaaa", "bbbbbbbbbb", 10));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> prefixSuffixCases() {
        return Stream.of(Arguments.of("test", "testing", 3), Arguments.of("testing", "test", 3));
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> transpositionCases() {
        return Stream.of(Arguments.of("ab", "ba", 2), Arguments.of("abcdef", "abf", 3));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @NullAndEmptySource
    void levenshteinDistance_whenBothNullOrEmpty_returnsZero(CharSequence s) {
        // When both arguments are null or empty the distance must be 0.
        assertEquals(0, StringUtilities.levenshteinDistance(s, s));
    }

    @Test
    void levenshteinDistance_whenFirstIsNullOrEmpty_returnsLengthOfSecond() {
        assertEquals(5, StringUtilities.levenshteinDistance(null, "hello"));
        assertEquals(5, StringUtilities.levenshteinDistance("", "hello"));
        assertEquals(0, StringUtilities.levenshteinDistance("world", null));
        assertEquals(0, StringUtilities.levenshteinDistance("world", ""));
    }

    @ParameterizedTest
    @MethodSource("basicExamples")
    void levenshteinDistance_knownPairs(String s, String t, int expected) {
        assertEquals(expected, StringUtilities.levenshteinDistance(s, t), () -> String.format("Distance between \"%s\" and \"%s\" should be %d", s, t, expected));
    }

    @ParameterizedTest
    @MethodSource("symmetryPairs")
    void levenshteinDistance_symmetry(String s, String t) {
        int d1 = StringUtilities.levenshteinDistance(s, t);
        int d2 = StringUtilities.levenshteinDistance(t, s);
        assertEquals(d1, d2, () -> String.format("Levenshtein distance should be symmetric for \"%s\" and \"%s\"", s, t));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @ValueSource(strings = { "", "a", "abc", "The quick brown fox", "😊🚀🌟" })
    void levenshteinDistance_identity(String s) {
        assertEquals(0, StringUtilities.levenshteinDistance(s, s));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levenshteinDistance_randomLongStrings() {
        Random random = new Random(0);
        String s = randomAlphanumeric(random, 200);
        String t = randomAlphanumeric(random, 200);
        int distance = StringUtilities.levenshteinDistance(s, t);
        // The distance cannot exceed the length of the longer string.
        assertTrue(distance >= 0 && distance <= Math.max(s.length(), t.length()), () -> "Distance out of expected bounds: " + distance);
    }

    @ParameterizedTest
    @MethodSource("singleEditCases")
    void levenshteinDistance_singleEdit(String s, String t, int expected) {
        assertEquals(expected, StringUtilities.levenshteinDistance(s, t));
    }

    @ParameterizedTest
    @MethodSource("unicodeCases")
    void levenshteinDistance_unicodeAndCase(String s, String t, int expected) {
        assertEquals(expected, StringUtilities.levenshteinDistance(s, t));
    }

    @ParameterizedTest
    @MethodSource("repeatedPatternCases")
    void levenshteinDistance_repeatedPatterns(String s, String t, int expected) {
        assertEquals(expected, StringUtilities.levenshteinDistance(s, t));
    }

    @ParameterizedTest
    @MethodSource("prefixSuffixCases")
    void levenshteinDistance_prefixSuffix(String s, String t, int expected) {
        assertEquals(expected, StringUtilities.levenshteinDistance(s, t));
    }

    @ParameterizedTest
    @MethodSource("transpositionCases")
    void levenshteinDistance_transpositionAndDeletions(String s, String t, int expected) {
        assertEquals(expected, StringUtilities.levenshteinDistance(s, t));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levenshteinDistance_classicComplex() {
        assertEquals(5, StringUtilities.levenshteinDistance("intention", "execution"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void levenshteinDistance_largeStrings() {
        String s = "a".repeat(100);
        String t = "a".repeat(99) + "b";
        assertEquals(1, StringUtilities.levenshteinDistance(s, t));
    }

    @Test
    void levenshteinDistance_throwsWhenFirstLengthFails() {
        CharSequence s = new ThrowOnLengthCharSequence("ignored");
        CharSequence t = "normal";
        assertThrows(RuntimeException.class, () -> StringUtilities.levenshteinDistance(s, t));
    }

    @Test
    void levenshteinDistance_throwsWhenSecondLengthFails() {
        CharSequence s = "normal";
        CharSequence t = new ThrowOnLengthCharSequence("ignored");
        assertThrows(RuntimeException.class, () -> StringUtilities.levenshteinDistance(s, t));
    }

    @Test
    void levenshteinDistance_throwsWhenFirstCharAtFails() {
        CharSequence s = new ThrowOnCharAtCharSequence("ignored");
        CharSequence t = "normal";
        assertThrows(RuntimeException.class, () -> StringUtilities.levenshteinDistance(s, t));
    }

    @Test
    void levenshteinDistance_throwsWhenSecondCharAtFails() {
        CharSequence s = "normal";
        CharSequence t = new ThrowOnCharAtCharSequence("ignored");
        assertThrows(RuntimeException.class, () -> StringUtilities.levenshteinDistance(s, t));
    }

    @Test
    void levenshteinDistance_nullFirstAndSecondThrowsOnLength() {
        // handled as empty, so length() of t will be called
        CharSequence s = null;
        CharSequence t = new ThrowOnLengthCharSequence("ignored");
        assertThrows(RuntimeException.class, () -> StringUtilities.levenshteinDistance(s, t));
    }

    @Test
    void levenshteinDistance_emptyFirstAndSecondThrowsOnLength() {
        // treated as empty, triggers early return that calls t.length()
        CharSequence s = "";
        CharSequence t = new ThrowOnLengthCharSequence("ignored");
        assertThrows(RuntimeException.class, () -> StringUtilities.levenshteinDistance(s, t));
    }
}