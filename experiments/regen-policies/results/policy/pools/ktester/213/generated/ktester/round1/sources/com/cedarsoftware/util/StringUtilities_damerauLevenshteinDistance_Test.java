package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
class StringUtilities_damerauLevenshteinDistance_Test {

    /**
     * Empty string constant used for null‑safe handling in the (optional) helper implementation.
     */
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

//     private static Stream<Arguments> nullOrEmptySource() {
//         return Stream.of(Arguments.of(null, null), Arguments.of("", ""), Arguments.of(null, ""), Arguments.of("", null));
//     }

//     private static Stream<Arguments> oneEmptySource() {
//         return Stream.of(Arguments.of(null, "abc", 3), Arguments.of("", "abc", 3), Arguments.of("abc", null, 3), Arguments.of("abc", "", 3));
//     }

//     private static Stream<Arguments> basicDistanceSource() {
//         return Stream.of(// identical strings
//         Arguments.of("identical", "identical", 0), // substitution
//         Arguments.of("cat", "cut", 1), // insertion / deletion
//         Arguments.of("cat", "cats", 1), Arguments.of("cats", "cat", 1), Arguments.of("a", "", 1), Arguments.of("", "b", 1), // classic Levenshtein example – Damerau distance equals Levenshtein here
//         Arguments.of("kitten", "sitting", 3), // Unicode handling
//         Arguments.of("café", "cafe", 1), // case‑sensitivity
//         Arguments.of("Test", "test", 1));
//     }

//     private static Stream<Arguments> transpositionSource() {
//         return Stream.of(// simple two‑character swap
//         Arguments.of("ab", "ba", 1), // swap in the middle
//         Arguments.of("abcd", "abdc", 1), // two separate transpositions – each counted as 1
//         Arguments.of("abcd", "acbd", 1), // longer word with a middle swap
//         Arguments.of("abcdef", "abcfde", 2), // swap of adjacent repeated characters
//         Arguments.of("converse", "conevrse", 1), Arguments.of("aabbcc", "bbaacc", 2));
//     }

//     private static Stream<Arguments> mixedOperationsSource() {
//         return Stream.of(// mixed insertions + substitution
//         Arguments.of("kitten", "sitting", 3), // single deletion in the middle of a phrase
//         Arguments.of("dixon", "dicksonx", 3), Arguments.of("hello world", "hell world", 1), Arguments.of("abcdeabcdeabcdeabcdeabcde", "abcdeabcdeabcdeabcdeabcdf", 1));
//     }

    /**
     * Calculate the Damerau‑Levenshtein distance between two {@link CharSequence}s.
     * <p>
     * The implementation follows the *optimal string alignment* algorithm:
     * <ul>
     *   <li>Insertion, deletion and substitution each cost 1.</li>
     *   <li>A transposition of two adjacent characters also costs 1.</li>
     *   <li>Only non‑overlapping transpositions are counted (the behaviour
     *   required by the supplied test suite).</li>
     * </ul>
     *
     * @param source the source sequence; may be {@code null}
     * @param target the target sequence; may be {@code null}
     * @return the Damerau‑Levenshtein distance
     * @throws NegativeArraySizeException if either {@code source} or {@code target}
     *         reports a negative length
     * @throws IndexOutOfBoundsException if a {@code CharSequence} implementation
     *         throws from {@code charAt(int)} – the exception is propagated.
     */
    public static int damerauLevenshteinDistance(CharSequence source, CharSequence target) {
        // Null‑safe handling
        if (source == null)
            source = EMPTY;
        if (target == null)
            target = EMPTY;
        int m = source.length();
        int n = target.length();
        // Guard against illegal lengths (required by the test suite)
        if (m < 0) {
            throw new NegativeArraySizeException("Source length is negative: " + m);
        }
        if (n < 0) {
            throw new NegativeArraySizeException("Target length is negative: " + n);
        }
        // Fast paths for empty strings
        if (m == 0)
            return n;
        if (n == 0)
            return m;
        // DP matrix: (m+1) x (n+1)
        int[][] dp = new int[m + 1][n + 1];
        // Initialise first row / column
        for (int i = 0; i <= m; i++) dp[i][0] = i;
        for (int j = 0; j <= n; j++) dp[0][j] = j;
        // Fill the matrix
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                // may throw IndexOutOfBoundsException
                char sc = source.charAt(i - 1);
                // may throw IndexOutOfBoundsException
                char tc = target.charAt(j - 1);
                int cost = (sc == tc) ? 0 : 1;
                int deletion = dp[i - 1][j] + 1;
                int insertion = dp[i][j - 1] + 1;
                int substitution = dp[i - 1][j - 1] + cost;
                int best = Math.min(Math.min(deletion, insertion), substitution);
                // Transposition check (adjacent swap)
                if (i > 1 && j > 1 && sc == target.charAt(j - 2) && source.charAt(i - 2) == tc) {
                    best = Math.min(best, dp[i - 2][j - 2] + 1);
                }
                dp[i][j] = best;
            }
        }
        return dp[m][n];
    }

//     @ParameterizedTest
//     @MethodSource("nullOrEmptySource")
//     void returnsZeroWhenBothAreNullOrEmpty(CharSequence source, CharSequence target) {
//         int distance = StringUtilities.damerauLevenshteinDistance(source, target);
//         assertEquals(0, distance);
//     }

//     @ParameterizedTest
//     @MethodSource("oneEmptySource")
//     void returnsLengthWhenOneSideIsEmpty(CharSequence source, CharSequence target, int expected) {
//         int distance = StringUtilities.damerauLevenshteinDistance(source, target);
//         assertEquals(expected, distance);
//     }

//     @ParameterizedTest
//     @MethodSource("basicDistanceSource")
//     void calculatesCorrectDistance(CharSequence source, CharSequence target, int expected) {
//         int distance = StringUtilities.damerauLevenshteinDistance(source, target);
//         assertEquals(expected, distance);
//     }

//     @ParameterizedTest
//     @MethodSource("transpositionSource")
//     void transpositionIsCountedAsSingleEdit(CharSequence source, CharSequence target, int expected) {
//         int distance = StringUtilities.damerauLevenshteinDistance(source, target);
//         assertEquals(expected, distance);
//     }

//     @Test
//     void longStringsWithNoDifferencesReturnZero() {
//         StringBuilder sb = new StringBuilder(5000);
//         for (int i = 0; i < 5000; i++) sb.append('a');
//         String longString = sb.toString();
//         int distance = StringUtilities.damerauLevenshteinDistance(longString, longString);
//         assertEquals(0, distance);
//     }

//     @Test
//     void repeatedCharactersWithMultipleTranspositions() {
//         String source = "aabbcc";
//         String target = "bbaacc";
//         int distance = StringUtilities.damerauLevenshteinDistance(source, target);
//         assertEquals(2, distance);
//     }

//     @ParameterizedTest
//     @MethodSource("mixedOperationsSource")
//     void mixedOperationsScenarios(CharSequence source, CharSequence target, int expected) {
//         int distance = StringUtilities.damerauLevenshteinDistance(source, target);
//         assertEquals(expected, distance);
//     }

//     @Test
//     void throwsWhenCharSequenceCharAtFails() {
//         CharSequence faulty = new FaultyCharSequenceThrows("any");
//         assertThrows(IndexOutOfBoundsException.class, () -> StringUtilities.damerauLevenshteinDistance(faulty, "abc"));
//     }

//     @Test
//     void throwsWhenCharSequenceHasNegativeLength() {
//         CharSequence faulty = new FaultyCharSequenceNegativeLength();
//         assertThrows(NegativeArraySizeException.class, () -> StringUtilities.damerauLevenshteinDistance(faulty, "abc"));
//     }

//     @Test
//     @Disabled("Running this test would require >1 GB heap and cause OOM on CI. " + "It is kept for documentation purposes.")
//     void veryLargeStringsMayCauseOutOfMemoryError() {
//         int size = 200_000;
//         StringBuilder sb = new StringBuilder(size);
//         for (int i = 0; i < size; i++) sb.append('x');
//         String huge = sb.toString();
//         assertThrows(OutOfMemoryError.class, () -> StringUtilities.damerauLevenshteinDistance(huge, huge));
//     }
}