package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class TestUtil_assertContainsIgnoreCase_Test {

    static Stream<Arguments> positiveScenarios() {
        return Stream.of(// Simple case‑insensitive match
        arguments("Hello World", new String[] { "hello", "WORLD" }), // Empty var‑args array – should be a no‑op
        arguments("AbcDefGhi", new String[] {}), // Case‑insensitive with mixed case
        arguments("CaseInsensitive", new String[] { "case", "INSENSITIVE" }), // Empty substring is always found at index 0
        arguments("abc", new String[] { "" }), // Empty first substring, then a normal one
        arguments("abc", new String[] { "", "a" }), // Empty source & empty var‑args
        arguments("", new String[] {}), // Empty source & single empty substring
        arguments("", new String[] { "" }), // Leading/trailing spaces
        arguments("   leading and trailing   ", new String[] { "LEADING", "TRAILING" }), // Unicode with diacritics
        arguments("Café Münchner Freiheit", new String[] { "café", "MÜNCHNER" }), // Repeated identical substrings
        arguments("ababab", new String[] { "ab", "ab", "ab" }), // Mixed‑case source with multiple occurrences
        arguments("xyzXYZxyz", new String[] { "XYZ", "xyz" }), // Special characters
        arguments("Special chars !@# $%^ &*()", new String[] { "!@#", "$%^" }), // Overlapping substrings
        arguments("aaabaaa", new String[] { "aaa", "ba" }), // Numeric substrings
        arguments("1234567890", new String[] { "123", "456", "7890" }), // Whitespace substring matches
        arguments("   ", new String[] { " " }));
    }

    static Stream<Arguments> negativeScenarios() {
        return Stream.of(// Substring not present
        arguments("Hello", new String[] { "world" }, "'world' not found in 'hello'"), // Out‑of‑order substrings
        arguments("abcde", new String[] { "de", "bc" }, "'bc' not found in 'de'"), // Reverse order after first match
        arguments("abc", new String[] { "c", "a" }, "'a' not found in 'c'"), // Substring longer than source
        arguments("abc", new String[] { "abcd" }, "'abcd' not found in 'abc'"), // Over‑consumption leading to failure
        arguments("ababa", new String[] { "aba", "ab" }, "'ab' not found in 'aba'"), // Reverse order with different words
        arguments("HelloWorld", new String[] { "world", "hello" }, "'hello' not found in 'world'"), // First consumes whole source, second fails
        arguments("abcde", new String[] { "abcde", "f" }, "'f' not found in 'abcde'"), // German sharp‑s edge case
        arguments("ß", new String[] { "SS" }, "'ss' not found in 'ß'"), // Turkish I edge case
        arguments("İstanbul", new String[] { "i" }, "'i' not found in 'i̇stanbul'"), // Decomposed accent vs composed character
        arguments("àbc", new String[] { "à" }, "'à' not found in 'àbc'"));
    }

    /**
     * Positive test – all fragments are found in the source string (case‑insensitive).
     */
    @Test
    void testAssertContainsIgnoreCaseSuccess() {
        // The method should complete without throwing.
        assertDoesNotThrow(() -> TestUtil.assertContainsIgnoreCase("This is the source string to test.", "Source", "string", "Test"));
    }

    /**
     * Negative test – an {@link AssertionError} is thrown when a fragment is missing.
     */
    @Test
    void testAssertContainsIgnoreCaseFailure_MissingFragment() {
        AssertionError error = assertThrows(AssertionError.class, () -> TestUtil.assertContainsIgnoreCase("This is the source string to test.", "Source", "string", // "Text" is not present
        "Text"));
        // Verify that the error message contains the expected diagnostic parts.
        // Using the utility under test to assert the message content.
        TestUtil.assertContainsIgnoreCase(error.getMessage(), // the generic part of the message
        "not found", // the missing fragment (lower‑cased by the method)
        "text", // the fragment that was successfully found before the failure
        "string");
    }

    /**
     * Negative test – order matters; the first missing fragment should trigger the error.
     */
    @Test
    void testAssertContainsIgnoreCaseFailure_WrongOrder() {
        AssertionError error = assertThrows(AssertionError.class, () -> TestUtil.assertContainsIgnoreCase("This is the source string to test.", "Test", "Source", // "Source" appears after "Test", causing failure
        "string"));
        TestUtil.assertContainsIgnoreCase(error.getMessage(), // the fragment that could not be found in the remaining substring
        "source", "not found", // the fragment that was matched first
        "test");
    }

    @ParameterizedTest(name = "[{index}] source=''{0}'' contains={1}")
    @MethodSource("positiveScenarios")
    void testPositiveScenarios(String source, String[] contains) {
        assertDoesNotThrow(() -> TestUtil.assertContainsIgnoreCase(source, contains));
    }

    @ParameterizedTest(name = "[{index}] source=''{0}'' contains={1}")
    @MethodSource("negativeScenarios")
    void testNegativeScenarios(String source, String[] contains, String expectedMessage) {
        AssertionError error = assertThrows(AssertionError.class, () -> TestUtil.assertContainsIgnoreCase(source, contains));
        assertEquals(expectedMessage, error.getMessage(), () -> "Unexpected assertion error message");
    }

    @Test
    void testNullSourceThrowsNPE() {
        assertThrows(NullPointerException.class, () -> TestUtil.assertContainsIgnoreCase(null, new String[] { "test" }));
    }

    @Test
    void testNullElementInVarargsThrowsNPE() {
        assertThrows(NullPointerException.class, () -> TestUtil.assertContainsIgnoreCase("test", new String[] { null }));
    }

    @Test
    void testNullVarargsArrayThrowsNPE() {
        assertThrows(NullPointerException.class, () -> TestUtil.assertContainsIgnoreCase("sample", null));
    }

    /**
     * When JVM assertions are disabled the {@code assert} statement is ignored.
     * The subsequent {@code substring(-1)} call throws a
     * {@link StringIndexOutOfBoundsException}. This test is disabled by default
     * because most build environments run with assertions disabled; enable it
     * only when you explicitly run the JVM with {@code -ea} to see the opposite
     * behaviour.
     */
    @Disabled("Enable only when running with assertions disabled to verify fallback exception")
    @Test
    void testAssertionsDisabledLeadsToStringIndexOutOfBoundsException() {
        assertThrows(StringIndexOutOfBoundsException.class, () -> TestUtil.assertContainsIgnoreCase("Hello", new String[] { "world" }));
    }
}
