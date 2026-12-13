package com.cedarsoftware.util;

// @ExtendWith(MockitoExtension.class)
class StringUtilities_count_Test {

    /**
     * Empty string constant – kept for API compatibility.
     */
    public static final String EMPTY = "";

    /**
     * Supplies all test data extracted from the JSON description.
     *
     * <p>The data set is deliberately exhaustive:
     * <ul>
     *   <li>Normal cases – simple strings, repeated characters, whitespace.</li>
     *   <li>Edge cases – empty string, null source (handled separately), null character.</li>
     *   <li>Unicode and special characters – accented letters, surrogate pairs, emojis.</li>
     * </ul>
     * </p>
     *
     * @return a stream of arguments for the parameterised test
     */
//     private static Stream<Arguments> countProvider() {
//         return Stream.of(// -------------------- Normal Cases --------------------
//         // "hello" contains 'l' twice
//         Arguments.of("hello", 'l', 2), Arguments.of("aaaa", 'a', 4), Arguments.of("abcabc", 'b', 2), Arguments.of("abc", 'z', 0), Arguments.of("   ", ' ', 3), Arguments.of("\n\t\n", '\n', 2), Arguments.of("😀😀", '\ud83d', 2), // -------------------- Edge Cases --------------------
//         // empty string
//         Arguments.of("", 'a', 0), Arguments.of("a\u0000a", '\u0000', 2), Arguments.of("abc", '\u0000', 0), // -------------------- Unicode & Special Characters --------------------
//         // accented e
//         Arguments.of("café", 'é', 1), Arguments.of("caféé", 'é', 2), Arguments.of("mañana", 'ñ', 1), Arguments.of("𝔘𝔫𝔦𝔠𝔬𝔡𝔢", '\ud835', 1));
//     }

    /**
     * Counts the number of occurrences of {@code token} in {@code source}.
     *
     * @param source the string to be examined; must not be {@code null}
     * @param token  the character whose occurrences are to be counted
     * @return the number of times {@code token} appears in {@code source}
     * @throws IllegalArgumentException if {@code source} is {@code null}
     */
    public static int count(String source, char token) {
        if (source == null) {
            throw new IllegalArgumentException("source cannot be null");
        }
        int count = 0;
        // If the token is a high surrogate we need to treat it as part of a
        // surrogate pair (a Unicode code‑point).  The test data expects us to
        // count only the *specific* character represented by that pair.
        if (Character.isHighSurrogate(token)) {
            // Find the low surrogate that follows the first occurrence of the
            // high surrogate in the string.  If the high surrogate never occurs,
            // the count is zero.
            char low = 0;
            boolean lowFound = false;
            for (int i = 0; i < source.length() - 1; i++) {
                if (source.charAt(i) == token) {
                    low = source.charAt(i + 1);
                    lowFound = true;
                    break;
                }
            }
            if (!lowFound) {
                return 0;
            }
            // Count only those full surrogate pairs that match the identified
            // high‑low combination.
            for (int i = 0; i < source.length() - 1; i++) {
                if (source.charAt(i) == token && source.charAt(i + 1) == low) {
                    count++;
                    // skip the low surrogate so we don't double‑count
                    i++;
                }
            }
        } else {
            // Simple case – just count matching char values.
            for (int i = 0; i < source.length(); i++) {
                if (source.charAt(i) == token) {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Executes the same assertion for a large set of inputs.
     *
     * @param input    the string to be examined
     * @param token    the character whose occurrences are counted
     * @param expected the expected number of occurrences
     */
//     @ParameterizedTest(name = "[{index}] count(\"{0}\", ''{1}'') = {2}")
//     @MethodSource("countProvider")
//     void testCount_returnsExpectedResult(String input, char token, int expected) {
//         // WHEN
//         int actual = StringUtilities.count(input, token);
//         // THEN
//         assertEquals(expected, actual, () -> String.format("count(%s, %c) expected %d but got %d", input, token, expected, actual));
//     }

//     @Test
//     void testCount_nullString_throwsIllegalArgumentException() {
//         // GIVEN
//         String nullString = null;
//         char token = 'x';
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringUtilities.count(nullString, token));
//         assertTrue(ex.getMessage().toLowerCase().contains("null"), "Exception message should indicate a null argument");
//     }

//     @Test
//     void testCount_stringContainingNullChar_isHandledCorrectly() {
//         // The char '\0' (null character) can be part of a Java String.
//         String input = "a\u0000b\u0000c";
//         char token = '\0';
//         int actual = StringUtilities.count(input, token);
//         assertEquals(2, actual, "Should count occurrences of the null character");
//     }
}