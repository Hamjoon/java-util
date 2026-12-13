package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

// No mocks needed but kept for consistency with template
@ExtendWith(MockitoExtension.class)
class StringUtilities_lastIndexOf_Test {

    private static Stream<Arguments> provideStringsWithExpectedLastIndex() {
        return Stream.of(Arguments.of("abcde", 'a', 0), Arguments.of("abcde", 'e', 4), Arguments.of("abca", 'a', 3), Arguments.of("abca", 'b', 1), Arguments.of("abca", 'c', 2), Arguments.of("a", 'a', 0), Arguments.of("", 'a', -1), Arguments.of("aaaa", 'a', 3), Arguments.of("xyz", 'z', 2), Arguments.of("xyz", 'x', 0));
    }

    private static Stream<Arguments> provideStringsWithoutChar() {
        return Stream.of(Arguments.of("abcde", 'z'), Arguments.of("Hello World", 'x'), Arguments.of("12345", '0'), // empty string
        Arguments.of("", 'a'), // whitespace only
        Arguments.of(" ", 'a'));
    }

    private static Stream<Arguments> provideRandomStringsAndChars() {
        return Stream.of(Arguments.of("The quick brown fox", 'o'), Arguments.of("The quick brown fox", 'z'), Arguments.of("Lorem ipsum dolor sit amet", 'm'), Arguments.of("Lorem ipsum dolor sit amet", 'L'), Arguments.of("1234567890", '5'), Arguments.of("1234567890", '9'), // null case already covered, but kept for completeness
        Arguments.of(null, 'x'));
    }

    private static Stream<Arguments> provideAllJsonCases() {
        return Stream.of(// Null path handling
        Arguments.of(null, 'a', -1, "Null path handling"), // Empty string handling
        Arguments.of("", 'a', -1, "Empty string – non‑space char"), Arguments.of("", ' ', -1, "Empty string – space char"), // Single character string
        Arguments.of("a", 'a', 0, "Single character matches"), Arguments.of("a", 'b', -1, "Single character does not match"), Arguments.of(" ", ' ', 0, "Single whitespace matches"), // Multiple occurrences
        Arguments.of("abcaabca", 'a', 7, "Multiple 'a's, last at 7"), Arguments.of("!!@@##!!", '@', 3, "Two '@' characters, last at 3"), // Character not present
        Arguments.of("hello", 'z', -1, "Char not present in 'hello'"), Arguments.of("abcde", 'x', -1, "Char not present in 'abcde'"), // Character at start only
        Arguments.of("abcde", 'a', 0, "Char only at start"), // Character at end only
        Arguments.of("abcde", 'e', 4, "Char only at end"), // Whitespace and special characters
        Arguments.of(" a b c ", ' ', 6, "Multiple spaces, last at 6"), Arguments.of("\t\n\r", '\n', 1, "Newline in control chars"), // Unicode surrogate handling
        Arguments.of("𝄞𝄞", '\uD834', 2, "High surrogate last at 2"), Arguments.of("𝄞𝄞", '\uDD1E', 3, "Low surrogate last at 3"), // Null character handling
        Arguments.of("a\u0000b\u0000", '\u0000', 3, "Embedded null char, last at 3"));
    }

    /**
     * Normal usage – the character occurs one or more times.
     */
    @ParameterizedTest
    @MethodSource("provideStringsWithExpectedLastIndex")
    void testLastIndexOf_returnsExpected(String path, char ch, int expected) {
        int actual = StringUtilities.lastIndexOf(path, ch);
        assertEquals(expected, actual, () -> String.format("lastIndexOf(%s, %c) should be %d but was %d", path, ch, expected, actual));
    }

    /**
     * Character does not occur in the string – should return -1.
     */
    @ParameterizedTest
    @MethodSource("provideStringsWithoutChar")
    void testLastIndexOf_charNotPresent_returnsMinusOne(String path, char ch) {
        int actual = StringUtilities.lastIndexOf(path, ch);
        assertEquals(-1, actual, () -> String.format("lastIndexOf(%s, %c) expected -1 but was %d", path, ch, actual));
    }

    /**
     * Null input – contract specifies -1.
     */
    @Test
    void testLastIndexOf_nullPath_returnsMinusOne() {
        assertEquals(-1, StringUtilities.lastIndexOf(null, 'a'));
    }

    /**
     * Verify that the method delegates to {@link String#lastIndexOf(char)}.
     * This is a behavioural check – we compare the result with the JDK implementation.
     */
    @ParameterizedTest
    @MethodSource("provideRandomStringsAndChars")
    void testLastIndexOf_behaviourMatchesStringMethod(String path, char ch) {
        int expected = (path == null) ? -1 : path.lastIndexOf(ch);
        int actual = StringUtilities.lastIndexOf(path, ch);
        assertEquals(expected, actual);
    }

    /**
     * Exhaustive test matrix derived from the provided JSON specification.
     *
     * <p>Each argument set contains:
     * <ul>
     *   <li>the input string {@code path}</li>
     *   <li>the character to search {@code ch}</li>
     *   <li>the expected last index {@code expected}</li>
     *   <li>a short description (used only for readability in the test name)</li>
     * </ul>
     * </p>
     */
    @ParameterizedTest(name = "[{3}] lastIndexOf(''{0}'', ''{1}'') → {2}")
    @MethodSource("provideAllJsonCases")
    void testLastIndexOf_jsonBased(String path, char ch, int expected, String description) {
        int actual = StringUtilities.lastIndexOf(path, ch);
        assertEquals(expected, actual, () -> String.format("%s: lastIndexOf(%s, %c) expected %d but got %d", description, path, ch, expected, actual));
    }
}
