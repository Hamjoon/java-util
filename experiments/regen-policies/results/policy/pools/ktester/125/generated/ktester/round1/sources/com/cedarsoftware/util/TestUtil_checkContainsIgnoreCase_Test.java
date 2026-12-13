package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TestUtil_checkContainsIgnoreCase_Test {

    static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// Single element present (case‑insensitive)
        Arguments.of("Single element present – should return true", "HelloWorld", new String[] { "hello" }, true), // Single element present at the end
        Arguments.of("Single element present at the end – should return true", "HelloWorld", new String[] { "world" }, true), // Two elements in correct order
        Arguments.of("Two elements in correct order – should return true", "HelloWorld", new String[] { "hello", "world" }, true), // Two elements in reverse order
        Arguments.of("Two elements in reverse order – should return false", "HelloWorld", new String[] { "world", "hello" }, false), // Empty var‑args array
        Arguments.of("Empty var‑args array – should return true", "abc", new String[] {}, true), // Element not present
        Arguments.of("Element not present – should return false", "abc", new String[] { "d" }, false), // Empty string as token
        Arguments.of("Empty token – should return true", "abc", new String[] { "" }, true), // Tokens overlapping
        Arguments.of("Overlapping tokens – should return true", "ababa", new String[] { "aba", "ba" }, true), // Whitespace handling
        Arguments.of("Whitespace tokens – should return true", "  hello  world ", new String[] { "hello", "world" }, true), // Punctuation handling
        Arguments.of("Special characters – should return true", "Hello-World!", new String[] { "-", "!" }, true), // Token longer than source
        Arguments.of("Token longer than source – should return false", "HelloWorld", new String[] { "HelloWorldExtra" }, false), // Substring shift edge case – first token found, second not after trim
        Arguments.of("Shift edge – first token found, second missing after trim – should return false", "abcde", new String[] { "bc", "ab" }, false), // Empty token followed by a normal token
        Arguments.of("Empty token then normal token – should return true", "abc", new String[] { "", "b" }, true), // Empty source with empty var‑args
        Arguments.of("Empty source & empty var‑args – should return true", "", new String[] {}, true), // Empty source with empty token
        Arguments.of("Empty source & empty token – should return true", "", new String[] { "" }, true), // Empty source with non‑empty token
        Arguments.of("Empty source & non‑empty token – should return false", "", new String[] { "a" }, false));
    }

    @Test
    @DisplayName("All substrings present – should return true")
    void testAllSubstringsPresent() {
        boolean result = TestUtil.checkContainsIgnoreCase("This is the source string to test.", "Source", "string", "Test");
        assertTrue(result, "Expected all substrings to be found ignoring case");
    }

    @Test
    @DisplayName("Missing substring – should return false")
    void testMissingSubstring() {
        boolean result = TestUtil.checkContainsIgnoreCase("This is the source string to test.", "Source", "string", "Text");
        assertFalse(result, "Expected false because 'Text' is not present");
    }

    @Test
    @DisplayName("Wrong order – should return false")
    void testWrongOrder() {
        boolean result = TestUtil.checkContainsIgnoreCase("This is the source string to test.", "Test", "Source", "string");
        assertFalse(result, "Expected false because the required order is not respected");
    }

    @Test
    @DisplayName("Empty var‑args – should return true")
    void testEmptyContainsArray() {
        boolean result = TestUtil.checkContainsIgnoreCase("Any source string");
        assertTrue(result, "When no substrings are supplied the method should return true");
    }

    @Test
    @DisplayName("Empty source string with non‑empty contains – should return false")
    void testEmptySourceNonEmptyContains() {
        boolean result = TestUtil.checkContainsIgnoreCase("", "anything");
        assertFalse(result, "Empty source cannot contain a non‑empty substring");
    }

    @Test
    @DisplayName("Source and contains strings differ only by case")
    void testCaseInsensitiveMatching() {
        assertTrue(TestUtil.checkContainsIgnoreCase("ABCdefGHI", "abc", "DEF", "ghi"));
    }

    @Test
    @DisplayName("Null source should throw NullPointerException")
    void testNullSource() {
        assertThrows(NullPointerException.class, () -> TestUtil.checkContainsIgnoreCase(null, "anything"));
    }

    @Test
    @DisplayName("Null element inside var‑args should throw NullPointerException")
    void testNullElementInContains() {
        assertThrows(NullPointerException.class, () -> TestUtil.checkContainsIgnoreCase("some source", (String) null));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicFunctionalityProvider")
    void testBasicFunctionality(String description, String source, String[] contains, boolean expected) {
        boolean result = TestUtil.checkContainsIgnoreCase(source, contains);
        assertEquals(expected, result, description);
    }

    @Test
    @DisplayName("Null var‑args array should throw NullPointerException")
    void testNullVarArgsArray() {
        assertThrows(NullPointerException.class, () -> TestUtil.checkContainsIgnoreCase("test", (String[]) null));
    }

    @Test
    @DisplayName("Both source and var‑args null – source NPE takes precedence")
    void testBothNull() {
        assertThrows(NullPointerException.class, () -> TestUtil.checkContainsIgnoreCase(null, (String[]) null));
    }

    @Test
    @DisplayName("Very long source with many tokens – should return true")
    void testLargeInputPerformance() {
        // Build a long source by repeating a short pattern many times.
        String pattern = "aabbccddeeffgghhiijjkkllmmnnooppqqrrssttuuvvwwxxyyzz";
        StringBuilder sb = new StringBuilder(pattern.length() * 1000);
        for (int i = 0; i < 1000; i++) {
            sb.append(pattern);
        }
        String longSource = sb.toString();
        // Tokens that appear in order inside the repeated pattern.
        String[] tokens = { "mm", "nn", "oo", "pp", "qq", "rr", "ss" };
        assertTrue(TestUtil.checkContainsIgnoreCase(longSource, tokens), "Method should handle large inputs without error");
    }
}