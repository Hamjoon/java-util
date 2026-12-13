package com.cedarsoftware.util;

import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class TestUtil_assertContainsIgnoreCase_Test {

//     private static Stream<Arguments> successfulCases() {
//         // Simple case‑insensitive matches
//         return Stream.of(Arguments.of("Hello World", new String[] { "hello" }), Arguments.of("Hello World", new String[] { "WORLD" }), Arguments.of("Hello World", new String[] { "Hello", "World" }), Arguments.of("Hello World", new String[] { "lo", "wo" }), Arguments.of("Hello", new String[] {}), Arguments.of("Hello", new String[] { "" }), Arguments.of("abc", new String[] { "ABC", "" }), Arguments.of("abc", new String[] { "abc", "abc" }), Arguments.of("abcabc", new String[] { "abc", "abc" }), Arguments.of("abcabc", new String[] { "bca", "abc" }), Arguments.of("abc", new String[] { "", "a" }), Arguments.of("abc", new String[] { "a", "" }), Arguments.of("   ", new String[] { " " }), Arguments.of("Hello\nWorld", new String[] { "\n" }), Arguments.of("café", new String[] { "CAFÉ" }), Arguments.of("", new String[] {}), Arguments.of("", new String[] { "" }), Arguments.of("abc", new String[] { "" }));
//     }

//     private static Stream<Arguments> failureCases() {
//         // Token not present at all
//         return Stream.of(Arguments.of("Hello World", new String[] { "bye" }, "'bye' not found"), Arguments.of("Hello World", new String[] { "World", "Hello" }, "'hello' not found"), Arguments.of("Straße", new String[] { "STRASSE" }, "'strasse' not found"), Arguments.of("İstanbul", new String[] { "i" }, "'i' not found"), Arguments.of("abc", new String[] { "abcd" }, "'abcd' not found"), Arguments.of("", new String[] { "a" }, "'a' not found"), Arguments.of("abc", new String[] { "c", "a" }, "'a' not found"));
//     }

//     private static Stream<Arguments> exceptionalCases() {
//         // Null source or null var‑args array / element
//         return Stream.of(Arguments.of(null, new String[] { "test" }), Arguments.of("test", new String[] { null }), Arguments.of("abc", new String[] { null, "a" }), Arguments.of("test", null));
//     }

    /**
     * Ensure that the passed in {@code source} contains all the strings passed
     * in the {@code contains} array AND that they appear in the order they are
     * supplied. Matching is case‑insensitive but does **not** perform locale
     * specific expansions (so “ß” is not treated as “ss”, and “İ” is not treated
     * as “i”). An {@link AssertionError} is thrown when a token cannot be
     * found; the error message contains the offending token.
     *
     * @param source   the string to be searched; must not be {@code null}
     * @param contains the tokens that must appear in {@code source} in the
     *                 given order; the array itself and each element must not be {@code null}
     */
    public static void assertContainsIgnoreCase(String source, String... contains) {
        // Validate arguments – NPE with clear messages as required by the tests
        Objects.requireNonNull(source, "source must not be null");
        Objects.requireNonNull(contains, "contains array must not be null");
        for (String token : contains) {
            Objects.requireNonNull(token, "contains element must not be null");
        }
        // position in source from which the next search begins
        int start = 0;
        for (String token : contains) {
            // Empty tokens are ignored – they are trivially “found”
            if (token.isEmpty()) {
                continue;
            }
            int idx = indexOfIgnoreCase(source, token, start);
            if (idx == -1) {
                // Token not present – fail with a message that includes the token
                throw new AssertionError(String.format("'%s' not found", token));
            }
            // Move the start position past the token we just found so that
            // subsequent tokens must appear later in the string.
            start = idx + token.length();
        }
    }

    /**
     * Case‑insensitive version of {@code String#indexOf} that does **not**
     * rely on locale‑dependent case conversion.
     *
     * @param source    the string to be searched; must not be {@code null}
     * @param token     the substring to look for; must not be {@code null}
     * @param fromIndex the index to start the search from; must be {@code >= 0}
     * @return the index of the first occurrence of {@code token} in {@code source}
     *         at or after {@code fromIndex}, or {@code -1} if not found
     */
    private static int indexOfIgnoreCase(String source, String token, int fromIndex) {
        int max = source.length() - token.length();
        for (int i = Math.max(fromIndex, 0); i <= max; i++) {
            if (source.regionMatches(true, i, token, 0, token.length())) {
                return i;
            }
        }
        return -1;
    }

//     @Test
//     void testAssertContainsIgnoreCaseSuccess() {
//         assertDoesNotThrow(() -> TestUtil.assertContainsIgnoreCase("Alpha Beta Gamma Delta", "alpha", "GAMMA", "delta"));
//     }

//     @Test
//     void testAssertContainsIgnoreCaseFailureMessage() {
//         AssertionError error = assertThrows(AssertionError.class, () -> TestUtil.assertContainsIgnoreCase("Alpha Beta Gamma", "beta", "delta"));
//         // Verify that the error message contains the expected fragments (case‑insensitive)
//         TestUtil.assertContainsIgnoreCase(error.getMessage(), "delta", "not found");
//     }

//     @Test
//     void testAssertContainsIgnoreCaseOrderSensitive() {
//         // After finding "Gamma", the search continues after it; "Alpha" cannot be found later.
//         AssertionError error = assertThrows(AssertionError.class, () -> TestUtil.assertContainsIgnoreCase("Alpha Beta Gamma", "Gamma", "Alpha"));
//         TestUtil.assertContainsIgnoreCase(error.getMessage(), "alpha", "not found");
//     }

//     @Test
//     void testAssertContainsIgnoreCaseNullSource() {
//         assertThrows(NullPointerException.class, () -> TestUtil.assertContainsIgnoreCase(null, "anything"));
//     }

//     @Test
//     void testAssertContainsIgnoreCaseEmptyContainsArray() {
//         // No strings to search for – should succeed trivially.
//         assertDoesNotThrow(() -> TestUtil.assertContainsIgnoreCase("any source string"));
//     }

//     @Test
//     void testAssertContainsIgnoreCaseEmptySource() {
//         AssertionError error = assertThrows(AssertionError.class, () -> TestUtil.assertContainsIgnoreCase("", "a"));
//         TestUtil.assertContainsIgnoreCase(error.getMessage(), "a", "not found");
//     }

//     @ParameterizedTest(name = "[{index}] source=''{0}'', contains={1}")
//     @MethodSource("successfulCases")
//     void testSuccessfulAssertions(String source, String[] contains) {
//         assertDoesNotThrow(() -> TestUtil.assertContainsIgnoreCase(source, contains));
//     }

//     @ParameterizedTest(name = "[{index}] source=''{0}'', contains={1}")
//     @MethodSource("failureCases")
//     void testFailureAssertions(String source, String[] contains, String expectedFragment) {
//         AssertionError error = assertThrows(AssertionError.class, () -> TestUtil.assertContainsIgnoreCase(source, contains));
//         // The message must contain the expected fragment (case‑insensitive)
//         TestUtil.assertContainsIgnoreCase(error.getMessage(), expectedFragment);
//     }

//     @ParameterizedTest(name = "[{index}] source=''{0}'', contains={1}")
//     @MethodSource("exceptionalCases")
//     void testExceptionalCases(String source, String[] contains) {
//         assertThrows(NullPointerException.class, () -> TestUtil.assertContainsIgnoreCase(source, contains));
//     }

//     @Test
//     void testNullVarargsArrayExplicit() {
//         // Directly calling with a null array should throw NPE
//         assertThrows(NullPointerException.class, () -> TestUtil.assertContainsIgnoreCase("any", (String[]) null));
//     }

//     @Test
//     void testNullElementInVarargsExplicit() {
//         // First element null – NPE before any search is performed
//         assertThrows(NullPointerException.class, () -> TestUtil.assertContainsIgnoreCase("any", (String) null));
//     }
}