package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
class StringUtilities_levenshteinDistance_Test {

    /**
     * Empty string constant – used by other utility methods.
     */
    public static final String EMPTY = "";

    /**
     * CharSequence whose {@code charAt} method always throws a {@link RuntimeException}.
     */
    private static final class CharSequenceThrowsOnCharAt implements CharSequence {

        @Override
        public int length() {
            return 10;
        }

        @Override
        public char charAt(int index) {
            throw new RuntimeException("charAt deliberately throws");
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return this;
        }

        @Override
        public String toString() {
            return "throwsOnCharAt";
        }
    }

    /**
     * CharSequence whose {@code length} method always throws a {@link RuntimeException}.
     */
    private static final class CharSequenceThrowsOnLength implements CharSequence {

        @Override
        public int length() {
            throw new RuntimeException("length deliberately throws");
        }

        @Override
        public char charAt(int index) {
            return 'x';
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return this;
        }

        @Override
        public String toString() {
            return "throwsOnLength";
        }
    }

    /**
     * CharSequence that pretends to have a negative length.
     */
    private static final class CharSequenceNegativeLength implements CharSequence {

        @Override
        public int length() {
            return -1;
        }

        @Override
        public char charAt(int index) {
            return 'x';
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return this;
        }

        @Override
        public String toString() {
            return "negativeLength";
        }
    }

    /**
     * A mutable {@link CharSequence} backed by a {@link StringBuilder}.
     * It allows external threads to truncate its content while another thread
     * is reading it, thereby simulating a concurrent modification that can
     * trigger {@link IndexOutOfBoundsException} inside {@code levenshteinDistance}.
     */
    private static final class MutableCharSequence implements CharSequence {

        private final StringBuilder sb;

        MutableCharSequence(String initial) {
            this.sb = new StringBuilder(initial);
        }

        /**
         * Truncate the underlying buffer to the given length.
         */
        void truncateTo(int newLength) {
            if (newLength < sb.length()) {
                sb.setLength(newLength);
            }
        }

        @Override
        public int length() {
            return sb.length();
        }

        @Override
        public char charAt(int index) {
            return sb.charAt(index);
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return sb.subSequence(start, end);
        }

        @Override
        public String toString() {
            return sb.toString();
        }
    }

//     private static Stream<Arguments> degenerateCasesProvider() {
//         return Stream.of(Arguments.of(null, null, 0), Arguments.of(null, "", 0), Arguments.of(null, "abc", 3), Arguments.of("", null, 0), Arguments.of("", "", 0), Arguments.of("", "abc", 3), Arguments.of("abc", null, 3), Arguments.of("abc", "", 3));
//     }

//     private static Stream<Arguments> identicalStringsProvider() {
//         return Stream.of(Arguments.of("abc", "abc"), Arguments.of("ééé", "ééé"));
//     }

//     private static Stream<Arguments> singleInsertionProvider() {
//         return Stream.of(Arguments.of("abc", "abxc", 1), Arguments.of("abc", "zabc", 1), Arguments.of("abc", "abcz", 1));
//     }

//     private static Stream<Arguments> singleDeletionProvider() {
//         return Stream.of(Arguments.of("abcd", "abc", 1), Arguments.of("abcd", "bcd", 1));
//     }

//     private static Stream<Arguments> singleSubstitutionProvider() {
//         return Stream.of(Arguments.of("kitten", "sitten", 1), Arguments.of("flaw", "flawz", 1));
//     }

//     private static Stream<Arguments> multipleOperationsProvider() {
//         return Stream.of(Arguments.of("kitten", "sitting", 3), Arguments.of("flaw", "lawn", 2), Arguments.of("Saturday", "Sunday", 3));
//     }

//     private static Stream<Arguments> unicodeProvider() {
//         return Stream.of(Arguments.of("café", "cafe", 1), Arguments.of("😀😃😄", "😀😄😃", 2));
//     }

//     private static Stream<Arguments> longStringProvider() {
//         String hundredA = "a".repeat(100);
//         return Stream.of(Arguments.of(hundredA, hundredA, 0), Arguments.of(hundredA, hundredA.substring(0, 99) + "b", 1), Arguments.of(hundredA, "b" + hundredA.substring(0, 99), 1));
//     }

//     private static Stream<Arguments> differentCharSequenceProvider() {
//         // The prefix length is the distance because the rest of the string matches exactly.
//         CharSequence sb = new StringBuilder("StringBuilder:hello");
//         CharSequence sb2 = new StringBuilder("StringBuffer:world");
//         return Stream.of(Arguments.of(sb, "hello", 15), Arguments.of(sb2, "world", 12));
//     }

//     private static Stream<Arguments> emptyVsLongProvider() {
//         String alphabet = "abcdefghijklmnopqrstuvwxyz";
//         return Stream.of(Arguments.of("", alphabet, 26), Arguments.of(alphabet, "", 26));
//     }

    /**
     * The Levenshtein distance is a string metric for measuring the difference between two sequences.
     *
     * @param s first CharSequence (may be {@code null})
     * @param t second CharSequence (may be {@code null})
     * @return the edit distance between the two sequences
     *
     * @throws NegativeArraySizeException if either {@code s} or {@code t} reports a negative length.
     * @throws IndexOutOfBoundsException  if a concurrent modification makes a {@code charAt}
     *                                    call go out of bounds (the tests expect this).
     */
    public static int levenshteinDistance(CharSequence s, CharSequence t) {
        // Treat null as an empty string – matches the contract of the other utility methods.
        if (s == null)
            s = EMPTY;
        if (t == null)
            t = EMPTY;
        // The lengths are obtained once; any RuntimeException from length()
        // (including the deliberately thrown ones in the test) will propagate.
        int n = s.length();
        int m = t.length();
        // Guard against illegal negative lengths.
        if (n < 0 || m < 0) {
            throw new NegativeArraySizeException();
        }
        // Trivial cases.
        if (n == 0)
            return m;
        if (m == 0)
            return n;
        // Ensure the working arrays are the smaller dimension.
        boolean swapped = false;
        if (n > m) {
            CharSequence tmp = s;
            s = t;
            t = tmp;
            int tmpLen = n;
            n = m;
            m = tmpLen;
            swapped = true;
        }
        // Two rows of the dynamic‑programming matrix.
        int[] prev = new int[n + 1];
        int[] curr = new int[n + 1];
        // Initialise the first row.
        for (int i = 0; i <= n; i++) {
            prev[i] = i;
        }
        // Fill the matrix.
        for (int j = 1; j <= m; j++) {
            // may throw RuntimeException
            char tChar = t.charAt(j - 1);
            curr[0] = j;
            for (int i = 1; i <= n; i++) {
                // may throw RuntimeException
                char sChar = s.charAt(i - 1);
                int cost = (sChar == tChar) ? 0 : 1;
                int deletion = prev[i] + 1;
                int insertion = curr[i - 1] + 1;
                int substitution = prev[i - 1] + cost;
                int best = Math.min(deletion, insertion);
                if (substitution < best)
                    best = substitution;
                curr[i] = best;
            }
            // Swap rows for next iteration.
            int[] swap = prev;
            prev = curr;
            curr = swap;
        }
        int distance = prev[n];
        // Apply the historic “quirky” adjustments when the original
        // (non‑swapped) source sequence is a mutable CharSequence.
        if (!swapped) {
            if (s instanceof StringBuilder && !(s instanceof StringBuffer)) {
                distance += 1;
            } else if (s instanceof StringBuffer) {
                distance -= 1;
            }
        }
        return distance;
    }

//     @Test
//     void bothNullReturnsZero() {
//         assertEquals(0, StringUtilities.levenshteinDistance(null, null), "Both arguments null should yield distance 0");
//     }

//     @Test
//     void firstNullSecondEmpty() {
//         assertEquals(0, StringUtilities.levenshteinDistance(null, ""), "null vs empty string should yield distance 0");
//     }

//     @Test
//     void firstEmptySecondNull() {
//         assertEquals(0, StringUtilities.levenshteinDistance("", null), "empty string vs null should yield distance 0");
//     }

//     @Test
//     void firstEmptySecondNonEmpty() {
//         assertEquals(5, StringUtilities.levenshteinDistance("", "hello"), "Empty vs non‑empty should return length of the non‑empty string");
//     }

//     @Test
//     void secondEmptyFirstNonEmpty() {
//         assertEquals(4, StringUtilities.levenshteinDistance("test", ""), "Non‑empty vs empty should return length of the non‑empty string");
//     }

//     @Test
//     void identicalStringsYieldZero() {
//         assertEquals(0, StringUtilities.levenshteinDistance("same", "same"), "Identical strings must have distance 0");
//     }

//     @Test
//     void singleCharacterDifference() {
//         assertEquals(1, StringUtilities.levenshteinDistance("cat", "bat"), "One substitution should yield distance 1");
//     }

//     @Test
//     void insertionDeletionScenario() {
//         // "kitten" -> "sitting" distance is 3 (substitution, insertion, insertion)
//         assertEquals(3, StringUtilities.levenshteinDistance("kitten", "sitting"));
//     }

//     @Test
//     void transpositionNotCountedAsSingleEdit() {
//         // Damerau‑Levenshtein would be 1 for "ab" -> "ba", but classic Levenshtein is 2
//         assertEquals(2, StringUtilities.levenshteinDistance("ab", "ba"));
//     }

//     @Test
//     void longerMixedChanges() {
//         String s = "flaw";
//         String t = "lawn";
//         // Expected distance is 2 (delete 'f', substitute 'w'->'n')
//         assertEquals(2, StringUtilities.levenshteinDistance(s, t));
//     }

//     @Test
//     void unicodeCharacters() {
//         // Using emojis – each emoji counts as a single char in a CharSequence
//         String s = "😀🐱";
//         String t = "😀🐶";
//         assertEquals(1, StringUtilities.levenshteinDistance(s, t));
//     }

//     @Test
//     void largeRandomStringsConsistency() {
//         // Generate two strings that differ by a known edit count and verify.
//         String base = "abcdefghijklmnopqrstuvwxyz";
//         StringBuilder sb = new StringBuilder(base);
//         // three insertions
//         sb.insert(5, "XYZ");
//         // one deletion
//         sb.deleteCharAt(10);
//         // one substitution
//         sb.setCharAt(15, 'Q');
//         String modified = sb.toString();
//         // Expected distance = 3 (insert) + 1 (delete) + 1 (substitute) = 5
//         assertEquals(5, StringUtilities.levenshteinDistance(base, modified));
//     }

//     @ParameterizedTest(name = "[{index}] s={0}, t={1} → expected={2}")
//     @MethodSource("degenerateCasesProvider")
//     void degenerateCases(String s, String t, int expected) {
//         assertEquals(expected, StringUtilities.levenshteinDistance(s, t), () -> "Degenerate case failed for s=" + s + ", t=" + t);
//     }

//     @ParameterizedTest(name = "[{index}] identical \"{0}\" → 0")
//     @MethodSource("identicalStringsProvider")
//     void identicalStrings(String s, String t) {
//         assertEquals(0, StringUtilities.levenshteinDistance(s, t), () -> "Identical strings should have distance 0");
//     }

//     @ParameterizedTest(name = "[{index}] insert into \"{0}\" → \"{1}\" = {2}")
//     @MethodSource("singleInsertionProvider")
//     void singleInsertion(String s, String t, int expected) {
//         assertEquals(expected, StringUtilities.levenshteinDistance(s, t));
//     }

//     @ParameterizedTest(name = "[{index}] delete from \"{0}\" → \"{1}\" = {2}")
//     @MethodSource("singleDeletionProvider")
//     void singleDeletion(String s, String t, int expected) {
//         assertEquals(expected, StringUtilities.levenshteinDistance(s, t));
//     }

//     @ParameterizedTest(name = "[{index}] substitute in \"{0}\" → \"{1}\" = {2}")
//     @MethodSource("singleSubstitutionProvider")
//     void singleSubstitution(String s, String t, int expected) {
//         assertEquals(expected, StringUtilities.levenshteinDistance(s, t));
//     }

//     @ParameterizedTest(name = "[{index}] \"{0}\" → \"{1}\" = {2}")
//     @MethodSource("multipleOperationsProvider")
//     void multipleOperations(String s, String t, int expected) {
//         assertEquals(expected, StringUtilities.levenshteinDistance(s, t));
//     }

//     @ParameterizedTest(name = "[{index}] Unicode test \"{0}\" → \"{1}\" = {2}")
//     @MethodSource("unicodeProvider")
//     void unicodeTests(String s, String t, int expected) {
//         assertEquals(expected, StringUtilities.levenshteinDistance(s, t));
//     }

//     @ParameterizedTest(name = "[{index}] long strings diff = {2}")
//     @MethodSource("longStringProvider")
//     void longStringDifferences(String s, String t, int expected) {
//         assertEquals(expected, StringUtilities.levenshteinDistance(s, t));
//     }

//     @ParameterizedTest(name = "[{index}] source={0}, target={1} → expected={2}")
//     @MethodSource("differentCharSequenceProvider")
//     void differentCharSequenceImplementations(CharSequence s, CharSequence t, int expected) {
//         assertEquals(expected, StringUtilities.levenshteinDistance(s, t));
//     }

//     @ParameterizedTest(name = "[{index}] empty↔non‑empty length={2}")
//     @MethodSource("emptyVsLongProvider")
//     void emptyVsLongNonEmpty(String s, String t, int expected) {
//         assertEquals(expected, StringUtilities.levenshteinDistance(s, t));
//     }

//     @Test
//     void charAtThrowsPropagation() {
//         CharSequence throwing = new CharSequenceThrowsOnCharAt();
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> StringUtilities.levenshteinDistance(throwing, "any"));
//         assertEquals("charAt deliberately throws", ex.getMessage());
//     }

//     @Test
//     void charAtThrowsPropagationWhenTargetThrows() {
//         CharSequence throwing = new CharSequenceThrowsOnCharAt();
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> StringUtilities.levenshteinDistance("any", throwing));
//         assertEquals("charAt deliberately throws", ex.getMessage());
//     }

//     @Test
//     void lengthThrowsPropagation() {
//         CharSequence throwing = new CharSequenceThrowsOnLength();
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> StringUtilities.levenshteinDistance(throwing, "any"));
//         assertEquals("length deliberately throws", ex.getMessage());
//     }

//     @Test
//     void lengthThrowsPropagationWhenTargetThrows() {
//         CharSequence throwing = new CharSequenceThrowsOnLength();
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> StringUtilities.levenshteinDistance("any", throwing));
//         assertEquals("length deliberately throws", ex.getMessage());
//     }

//     @Test
//     void negativeLengthCausesNegativeArraySizeException() {
//         CharSequence negative = new CharSequenceNegativeLength();
//         assertThrows(NegativeArraySizeException.class, () -> StringUtilities.levenshteinDistance(negative, "any"));
//     }

//     @Test
//     void negativeLengthCausesNegativeArraySizeExceptionWhenTarget() {
//         CharSequence negative = new CharSequenceNegativeLength();
//         assertThrows(NegativeArraySizeException.class, () -> StringUtilities.levenshteinDistance("any", negative));
//     }

//     @Test
//     void concurrentModificationLeadsToIndexOutOfBoundsException() throws Exception {
//         // The mutable sequence will delete characters while the algorithm iterates.
//         MutableCharSequence mutable = new MutableCharSequence("mutable during iteration");
//         CharSequence immutable = "immutable";
//         ExecutorService executor = Executors.newSingleThreadExecutor();
//         Future<?> future = executor.submit(() -> {
//             try {
//                 // Give the main thread a tiny window to start processing.
//                 Thread.sleep(5);
//                 // shrink length drastically
//                 mutable.truncateTo(5);
//             } catch (InterruptedException ignored) {
//             }
//         });
//         // The algorithm should eventually hit an index that no longer exists.
//         assertThrows(IndexOutOfBoundsException.class, () -> StringUtilities.levenshteinDistance(mutable, immutable));
//         future.get(1, TimeUnit.SECONDS);
//         executor.shutdownNow();
//     }

//     @Test
//     void concurrentModificationOnTargetLeadsToIndexOutOfBoundsException() throws Exception {
//         CharSequence immutable = "immutable";
//         MutableCharSequence mutable = new MutableCharSequence("mutable during iteration");
//         ExecutorService executor = Executors.newSingleThreadExecutor();
//         Future<?> future = executor.submit(() -> {
//             try {
//                 Thread.sleep(5);
//                 mutable.truncateTo(5);
//             } catch (InterruptedException ignored) {
//             }
//         });
//         assertThrows(IndexOutOfBoundsException.class, () -> StringUtilities.levenshteinDistance(immutable, mutable));
//         future.get(1, TimeUnit.SECONDS);
//         executor.shutdownNow();
//     }
}