package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TestUtil_assertContainsIgnoreCase_Test {

    private static Stream<Arguments> successfulCases() {
        return Stream.of(// Simple case‑insensitive matches
        Arguments.of("Hello World", new String[] { "hello" }), Arguments.of("Hello World", new String[] { "WORLD" }), Arguments.of("Hello World", new String[] { "Hello", "World" }), // Overlapping substrings – the search continues from the found index
        Arguments.of("Hello World", new String[] { "lo", "wo" }), // Empty var‑args array – loop never entered
        Arguments.of("Hello", new String[] {}), // Empty token – indexOf("") returns 0
        Arguments.of("Hello", new String[] { "" }), Arguments.of("abc", new String[] { "ABC", "" }), Arguments.of("abc", new String[] { "abc", "abc" }), // Repeated token on a longer source
        Arguments.of("abcabc", new String[] { "abc", "abc" }), // Overlapping token that starts later
        Arguments.of("abcabc", new String[] { "bca", "abc" }), // Empty token first, then normal token
        Arguments.of("abc", new String[] { "", "a" }), Arguments.of("abc", new String[] { "a", "" }), // Whitespace handling
        Arguments.of("   ", new String[] { " " }), Arguments.of("Hello\nWorld", new String[] { "\n" }), // Unicode handling – case‑insensitive match
        Arguments.of("café", new String[] { "CAFÉ" }), // Empty source with empty var‑args / empty token
        Arguments.of("", new String[] {}), Arguments.of("", new String[] { "" }), // Empty token on non‑empty source
        Arguments.of("abc", new String[] { "" }));
    }

    private static Stream<Arguments> failureCases() {
        return Stream.of(// Token not present at all
        Arguments.of("Hello World", new String[] { "bye" }, "'bye' not found"), // Wrong order – second token cannot be found after first match
        Arguments.of("Hello World", new String[] { "World", "Hello" }, "'hello' not found"), // German sharp‑s does not equal "ss"
        Arguments.of("Straße", new String[] { "STRASSE" }, "'strasse' not found"), // Turkish dotted I – lower‑casing produces a different character
        Arguments.of("İstanbul", new String[] { "i" }, "'i' not found"), // Token longer than source
        Arguments.of("abc", new String[] { "abcd" }, "'abcd' not found"), // Empty source with a non‑empty token
        Arguments.of("", new String[] { "a" }, "'a' not found"), // Reverse order on short source
        Arguments.of("abc", new String[] { "c", "a" }, "'a' not found"));
    }

    private static Stream<Arguments> exceptionalCases() {
        return Stream.of(// Null source
        Arguments.of(null, new String[] { "test" }), // Null element inside var‑args
        Arguments.of("test", new String[] { null }), Arguments.of("abc", new String[] { null, "a" }), // Null var‑args array itself
        Arguments.of("test", null));
    }

    @Test
    void testAssertContainsIgnoreCaseSuccess() {
        assertDoesNotThrow(() -> TestUtil.assertContainsIgnoreCase("Alpha Beta Gamma Delta", "alpha", "GAMMA", "delta"));
    }

    @Test
    void testAssertContainsIgnoreCaseFailureMessage() {
        AssertionError error = assertThrows(AssertionError.class, () -> TestUtil.assertContainsIgnoreCase("Alpha Beta Gamma", "beta", // "delta" is not present
        "delta"));
        // Verify that the error message contains the expected fragments (case‑insensitive)
        TestUtil.assertContainsIgnoreCase(error.getMessage(), "delta", "not found");
    }

    @Test
    void testAssertContainsIgnoreCaseOrderSensitive() {
        // The method searches sequentially; after finding "Gamma" the remaining
        // source becomes "gamma", so a later search for "Alpha" must fail.
        AssertionError error = assertThrows(AssertionError.class, () -> TestUtil.assertContainsIgnoreCase("Alpha Beta Gamma", "Gamma", "Alpha"));
        TestUtil.assertContainsIgnoreCase(error.getMessage(), "alpha", "not found");
    }

    @Test
    void testAssertContainsIgnoreCaseNullSource() {
        assertThrows(NullPointerException.class, () -> TestUtil.assertContainsIgnoreCase(null, "anything"));
    }

    @Test
    void testAssertContainsIgnoreCaseEmptyContainsArray() {
        // No strings to search for – should succeed trivially.
        assertDoesNotThrow(() -> TestUtil.assertContainsIgnoreCase("any source string"));
    }

    @Test
    void testAssertContainsIgnoreCaseEmptySource() {
        AssertionError error = assertThrows(AssertionError.class, () -> TestUtil.assertContainsIgnoreCase("", "a"));
        TestUtil.assertContainsIgnoreCase(error.getMessage(), "a", "not found");
    }

    @ParameterizedTest(name = "[{index}] source=''{0}'', contains={1}")
    @MethodSource("successfulCases")
    void testSuccessfulAssertions(String source, String[] contains) {
        assertDoesNotThrow(() -> TestUtil.assertContainsIgnoreCase(source, contains));
    }

    @ParameterizedTest(name = "[{index}] source=''{0}'', contains={1}")
    @MethodSource("failureCases")
    void testFailureAssertions(String source, String[] contains, String expectedFragment) {
        AssertionError error = assertThrows(AssertionError.class, () -> TestUtil.assertContainsIgnoreCase(source, contains));
        // The message must contain the expected fragment (case‑insensitive)
        TestUtil.assertContainsIgnoreCase(error.getMessage(), expectedFragment);
    }

    @ParameterizedTest(name = "[{index}] source=''{0}'', contains={1}")
    @MethodSource("exceptionalCases")
    void testExceptionalCases(String source, String[] contains) {
        assertThrows(NullPointerException.class, () -> TestUtil.assertContainsIgnoreCase(source, contains));
    }

    @Test
    void testNullVarargsArrayExplicit() {
        // Directly calling with a null array should throw NPE
        assertThrows(NullPointerException.class, () -> TestUtil.assertContainsIgnoreCase("any", (String[]) null));
    }

    @Test
    void testNullElementInVarargsExplicit() {
        // First element null – NPE before any search is performed
        assertThrows(NullPointerException.class, () -> TestUtil.assertContainsIgnoreCase("any", (String) null));
    }
}
