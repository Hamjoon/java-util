package com.cedarsoftware.util;

import java.util.Locale;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class TestUtil_assertContainsIgnoreCase_Test {

//     static Stream<Arguments> positiveScenarios() {
//         return Stream.of(arguments("Hello World", new String[] { "hello", "WORLD" }), arguments("AbcDefGhi", new String[] {}), arguments("CaseInsensitive", new String[] { "case", "INSENSITIVE" }), arguments("abc", new String[] { "" }), arguments("abc", new String[] { "", "a" }), arguments("", new String[] {}), arguments("", new String[] { "" }), arguments("   leading and trailing   ", new String[] { "LEADING", "TRAILING" }), arguments("Café Münchner Freiheit", new String[] { "café", "MÜNCHNER" }), arguments("ababab", new String[] { "ab", "ab", "ab" }), arguments("xyzXYZxyz", new String[] { "XYZ", "xyz" }), arguments("Special chars !@# $%^ &*()", new String[] { "!@#", "$%^" }), arguments("aaabaaa", new String[] { "aaa", "ba" }), arguments("1234567890", new String[] { "123", "456", "7890" }), arguments("   ", new String[] { " " }));
//     }

//     static Stream<Arguments> negativeScenarios() {
//         return Stream.of(arguments("Hello", new String[] { "world" }, "'world' not found in 'hello'"), arguments("abcde", new String[] { "de", "bc" }, "'bc' not found in 'de'"), arguments("abc", new String[] { "c", "a" }, "'a' not found in 'c'"), arguments("abc", new String[] { "abcd" }, "'abcd' not found in 'abc'"), arguments("ababa", new String[] { "aba", "ab" }, "'ab' not found in 'aba'"), arguments("HelloWorld", new String[] { "world", "hello" }, "'hello' not found in 'world'"), arguments("abcde", new String[] { "abcde", "f" }, "'f' not found in 'abcde'"), arguments("ß", new String[] { "SS" }, "'ss' not found in 'ß'"), arguments("İstanbul", new String[] { "i" }, "'i' not found in 'i̇stanbul'"), arguments("àbc", new String[] { "à" }, "'à' not found in 'àbc'"));
//     }

    /**
     * Ensure that the passed in {@code source} contains all the strings passed in the
     * {@code contains} array and that they appear in the order given.  Comparison is
     * case‑insensitive.  If a fragment is missing an {@link AssertionError} is thrown
     * with a helpful message.
     *
     * @param source   the string to be examined; must not be {@code null}
     * @param contains the fragments that must appear in {@code source} in the given order;
     *                 the array itself and each element must not be {@code null}
     * @throws NullPointerException if {@code source}, {@code contains} or any element of
     *                              {@code contains} is {@code null}
     * @throws AssertionError       if a fragment cannot be found in the required order
     */
    public static void assertContainsIgnoreCase(String source, String... contains) {
        Objects.requireNonNull(source, "source must not be null");
        Objects.requireNonNull(contains, "contains array must not be null");
        for (String s : contains) {
            Objects.requireNonNull(s, "contains element must not be null");
        }
        // Work with a lower‑cased view for the diagnostic message only.
        String lowerSource = source.toLowerCase(Locale.ROOT);
        int start = 0;
        // used when a fragment cannot be found
        String previousMatch = lowerSource;
        for (String fragment : contains) {
            // Empty fragments are always considered “found”.
            if (fragment.isEmpty()) {
                previousMatch = "";
                continue;
            }
            String lowerFragment = fragment.toLowerCase(Locale.ROOT);
            int matchIdx = -1;
            // Manual, case‑insensitive search that avoids Unicode expansions.
            outer: for (int i = start; i <= source.length() - fragment.length(); i++) {
                if (source.regionMatches(true, i, fragment, 0, fragment.length())) {
                    matchIdx = i;
                    break outer;
                }
            }
            if (matchIdx == -1) {
                // Fragment not found – report the failure using the lower‑cased view.
                throw new AssertionError("'" + lowerFragment + "' not found in '" + previousMatch + "'");
            }
            // Record the exact matched text (preserving original case) for the next iteration.
            previousMatch = lowerSource.substring(matchIdx, matchIdx + lowerFragment.length());
            start = matchIdx + fragment.length();
        }
    }

//     @Test
//     void testAssertContainsIgnoreCaseSuccess() {
//         assertDoesNotThrow(() -> TestUtil.assertContainsIgnoreCase("This is the source string to test.", "Source", "string", "Test"));
//     }

//     @ParameterizedTest(name = "[{index}] source=''{0}'' contains={1}")
//     @MethodSource("positiveScenarios")
//     void testPositiveScenarios(String source, String[] contains) {
//         assertDoesNotThrow(() -> TestUtil.assertContainsIgnoreCase(source, contains));
//     }

//     @Test
//     void testAssertContainsIgnoreCaseFailure_MissingFragment() {
//         AssertionError error = assertThrows(AssertionError.class, () -> TestUtil.assertContainsIgnoreCase("This is the source string to test.", "Source", "string", "Text"));
//         // Verify that the error message itself contains the expected diagnostics.
//         TestUtil.assertContainsIgnoreCase(error.getMessage(), "not found", "text", "string");
//     }

//     @Test
//     void testAssertContainsIgnoreCaseFailure_WrongOrder() {
//         AssertionError error = assertThrows(AssertionError.class, () -> TestUtil.assertContainsIgnoreCase("This is the source string to test.", "Test", "Source", "string"));
//         TestUtil.assertContainsIgnoreCase(error.getMessage(), "source", "not found", "test");
//     }

//     @ParameterizedTest(name = "[{index}] source=''{0}'' contains={1}")
//     @MethodSource("negativeScenarios")
//     void testNegativeScenarios(String source, String[] contains, String expectedMessage) {
//         AssertionError error = assertThrows(AssertionError.class, () -> TestUtil.assertContainsIgnoreCase(source, contains));
//         assertEquals(expectedMessage, error.getMessage(), () -> "Unexpected assertion error message");
//     }

//     @Test
//     void testNullSourceThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> TestUtil.assertContainsIgnoreCase(null, new String[] { "test" }));
//     }

//     @Test
//     void testNullElementInVarargsThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> TestUtil.assertContainsIgnoreCase("test", new String[] { null }));
//     }

//     @Test
//     void testNullVarargsArrayThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> TestUtil.assertContainsIgnoreCase("sample", null));
//     }

    /**
     * When JVM assertions are disabled the {@code assert} statement is ignored.
     * The subsequent {@code substring(-1)} call throws a
     * {@link StringIndexOutOfBoundsException}. This test is disabled by default
     * because most build environments run with assertions disabled; enable it
     * only when you explicitly run the JVM with {@code -ea} to see the opposite
     * behaviour.
     */
//     @Disabled("Enable only when running with assertions disabled to verify fallback exception")
//     @Test
//     void testAssertionsDisabledLeadsToStringIndexOutOfBoundsException() {
//         assertThrows(StringIndexOutOfBoundsException.class, () -> TestUtil.assertContainsIgnoreCase("Hello", new String[] { "world" }));
//     }
}