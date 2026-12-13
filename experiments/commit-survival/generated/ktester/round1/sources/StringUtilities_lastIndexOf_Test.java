package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringUtilities_lastIndexOf_Test {

    // Sample data that can be reused across tests
    private static String samplePath;

    private static char sampleChar;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise static test data once for the whole test suite
        samplePath = "folder/subfolder/file.txt";
        sampleChar = '/';
    }

    /**
     * Supplies the arguments for {@link #lastIndexOf_parameterised(String, char, int, String)}.
     *
     * @return a stream of arguments, each representing one JSON test case.
     */
    private static Stream<Arguments> lastIndexOfProvider() {
        return Stream.of(// NullPath
        Arguments.of(null, 'a', -1, "When the input string is null the method should return -1 regardless of the character."), // EmptyString
        Arguments.of("", 'a', -1, "An empty string contains no characters, so any search character should return -1."), // CharNotFound
        Arguments.of("hello", 'z', -1, "The character 'z' does not appear in \"hello\", therefore the method should return -1."), // CharAtStart
        Arguments.of("abcde", 'a', 0, "The character appears at the very beginning of the string; lastIndexOf should return index 0."), // CharAtEnd
        Arguments.of("abcde", 'e', 4, "The character appears at the very end of the string; lastIndexOf should return the last index."), // MultipleOccurrences
        Arguments.of("abcaabca", 'a', 7, "The character 'a' occurs several times; the method must return the index of the final occurrence."), // UnicodeChar
        Arguments.of("café", 'é', 3, "Unicode characters are handled like any other char; 'é' is at index 3."), // SurrogatePairHigh
        Arguments.of("test😀end", '\uD83D', 4, "When searching for the high surrogate of an emoji, lastIndexOf should locate the high surrogate code unit at index 4."), // SurrogatePairLow
        Arguments.of("test😀end", '\uDE00', 5, "When searching for the low surrogate of an emoji, lastIndexOf should locate the low surrogate code unit at index 5."), // SingleCharStringMatch
        Arguments.of("x", 'x', 0, "A single‑character string that matches the search character should return index 0."), // SingleCharStringNoMatch
        Arguments.of("x", 'y', -1, "A single‑character string that does not contain the search character should return -1."), // PathWithRepeatedChar
        Arguments.of("aaaa", 'a', 3, "All characters are the same; the last occurrence is at the final index."), // PathWithSpecialChar
        Arguments.of("/home/user/", '/', 10, "Search for the folder separator '/' which appears multiple times; the method should return the index of the last '/' character."));
    }

    @Test
    void lastIndexOf_nullPath_returnsMinusOne() {
        assertEquals(-1, StringUtilities.lastIndexOf(null, 'a'), "When the input string is null the method should return -1");
    }

    @Test
    void lastIndexOf_emptyString_returnsMinusOne() {
        assertEquals(-1, StringUtilities.lastIndexOf("", 'x'), "An empty string never contains any character, so -1 is expected");
    }

    @Test
    void lastIndexOf_charPresent_returnsCorrectIndex() {
        String path = "abcde";
        assertEquals(2, StringUtilities.lastIndexOf(path, 'c'), "The last (and only) occurrence of 'c' in \"abcde\" is at index 2");
    }

    @Test
    void lastIndexOf_charNotPresent_returnsMinusOne() {
        String path = "hello world";
        assertEquals(-1, StringUtilities.lastIndexOf(path, 'z'), "Character 'z' does not occur in the string, so -1 should be returned");
    }

    @Test
    void lastIndexOf_multipleOccurrences_returnsLastIndex() {
        String path = "abcaabcda";
        // The last occurrence of 'a' is at index 9 (0‑based)
        assertEquals(9, StringUtilities.lastIndexOf(path, 'a'));
    }

    @Test
    void lastIndexOf_charAtEnd_returnsLastIndex() {
        String path = "path/to/file/";
        assertEquals(path.length() - 1, StringUtilities.lastIndexOf(path, '/'), "When the character is the final one, its index should be length‑1");
    }

    @Test
    void lastIndexOf_unicodeCharacter_returnsCorrectIndex() {
        String path = "αβγδβ";
        // The last occurrence of the Greek small letter beta (β) is at index 4
        assertEquals(4, StringUtilities.lastIndexOf(path, 'β'));
    }

    @Test
    void lastIndexOf_usingStaticSampleData_matchesJavaImplementation() {
        // Verify that the utility method behaves exactly like String.lastIndexOf
        int expected = samplePath.lastIndexOf(sampleChar);
        int actual = StringUtilities.lastIndexOf(samplePath, sampleChar);
        assertEquals(expected, actual, "The utility method should delegate to String.lastIndexOf for normal inputs");
    }

    /**
     * Parameterised test that iterates over all JSON defined scenarios.
     *
     * @param path        the string to search
     * @param ch          the character to look for
     * @param expected    the expected index result
     * @param description textual description of the scenario (used in the assertion message)
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("lastIndexOfProvider")
    void lastIndexOf_parameterised(String path, char ch, int expected, String description) {
        int actual = StringUtilities.lastIndexOf(path, ch);
        assertEquals(expected, actual, () -> String.format("Failed case: %s – path=\"%s\", ch='%s' (code %d)", description, path, ch, (int) ch));
    }
}