package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive tests for {@link StringUtilities#count(String, char)}.
 *
 * The method simply forwards to {@link StringUtilities#count(CharSequence, CharSequence)}.
 * The test suite therefore validates the counting contract for a wide variety of inputs,
 * including normal, boundary, special‑character, surrogate‑pair and large‑input scenarios.
 *
 * The original template's lifecycle hooks are retained unchanged.
 */
@ExtendWith(MockitoExtension.class)
class StringUtilities_count_Test {

    /* --------------------------------------------------------------------- */
    /*  Lifecycle hooks – retained from the supplied template                */
    /* --------------------------------------------------------------------- */

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed.
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialisation needed.
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup needed.
    }

    /* --------------------------------------------------------------------- */
    /*  Parameterised data providers                                         */
    /* --------------------------------------------------------------------- */

    /** Normal, boundary and special‑character cases (combined for brevity). */
    private static Stream<Arguments> normalProvider() {
        return Stream.of(
                // Normal Cases
                Arguments.of("hello", 'l', 2, "String contains the character 'l' twice."),
                Arguments.of("aaaa", 'a', 4, "String consists entirely of the target character."),
                Arguments.of("abc", 'd', 0, "Character not present in the string."),
                Arguments.of("", 'x', 0, "Empty string should yield count zero for any character."),
                Arguments.of("café", 'é', 1, "Unicode character (accented) appears once."),
                Arguments.of("CaseSensitive", 'c', 0, "Method is case‑sensitive; lowercase 'c' does not match uppercase 'C'."),
                Arguments.of("a\nb\nc", '\n', 2, "Count newline characters."),
                Arguments.of("a\tb\tc", '\t', 2, "Count tab characters."),
                Arguments.of("   ", ' ', 3, "String of only spaces; each space should be counted."),
                Arguments.of("a", 'a', 1, "Single‑character string where the character matches."),
                Arguments.of("ab", 'b', 1, "Two‑character string, count of second character."),

                // Boundary Cases
                Arguments.of("a", 'b', 0, "Single‑character string where the character does not match."),
                Arguments.of("ab", 'a', 1, "Target character appears at the start of the string."),
                Arguments.of("ba", 'a', 1, "Target character appears at the end of the string."),
                Arguments.of("abcabc", 'a', 2, "Character occurs multiple times in non‑consecutive positions."),
                Arguments.of("aaabaaa", 'b', 1, "Only one occurrence of the target character among many others."),

                // Special Character Cases
                Arguments.of("\0\0\0", '\0', 3, "String composed of null characters; counting the null character."),
                Arguments.of("line\rline\r", '\r', 2, "Counting carriage‑return characters."),
                Arguments.of("form\ffeed\f", '\f', 2, "Counting form‑feed characters."),
                Arguments.of("tab\tspace ", ' ', 1, "String contains a space among other whitespace; count spaces only."),
                Arguments.of("123!@#", '!', 1, "Counting a punctuation character.")
        );
    }

    /** Surrogate‑pair related test data. */
    private static Stream<Arguments> surrogateProvider() {
        return Stream.of(
                // High surrogate of 😀 (U+1F600) is 0xD83D
                Arguments.of("😀😁😀", '\uD83D', 2,
                        "Counting the high surrogate (0xD83D) of the 😀 emoji; appears twice."),
                // Low surrogate of 😁 (U+1F601) is 0xDE01
                Arguments.of("😀😁😀", '\uDE01', 1,
                        "Counting the low surrogate (0xDE01) of the 😁 emoji; appears once."),
                // Mixed regular char with a surrogate pair
                Arguments.of("a😀b", '\uD83D', 1,
                        "String mixes regular characters with a surrogate pair; count the high surrogate.")
        );
    }

    /** Large‑input scenario – repeat "ab" 1000 times. */
    private static Stream<Arguments> largeInputProvider() {
        StringBuilder sb = new StringBuilder(2000);
        for (int i = 0; i < 1000; i++) {
            sb.append("ab");
        }
        String repeated = sb.toString();
        return Stream.of(
                Arguments.of(repeated, 'a', 1000,
                        "String is \"ab\" repeated 1000 times; count of 'a' should be 1000.")
        );
    }

    /** Null‑input handling – the implementation returns 0 rather than throwing. */
    private static Stream<Arguments> nullInputProvider() {
        return Stream.of(
                Arguments.of(null, 'a', 0, "Null source string should yield count 0.")
        );
    }

    /* --------------------------------------------------------------------- */
    /*  Test methods                                                          */
    /* --------------------------------------------------------------------- */

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("normalProvider")
    void testNormalAndBoundaryCases(String s, char c, int expected, String description) {
        int actual = StringUtilities.count(s, c);
        assertEquals(expected, actual,
                () -> String.format("count(%s, %c) expected %d but got %d – %s",
                        s, c, expected, actual, description));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("surrogateProvider")
    void testSurrogatePairs(String s, char c, int expected, String description) {
        int actual = StringUtilities.count(s, c);
        assertEquals(expected, actual,
                () -> String.format("Surrogate test failed: %s – expected %d, got %d",
                        description, expected, actual));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("largeInputProvider")
    void testLargeInput(String s, char c, int expected, String description) {
        int actual = StringUtilities.count(s, c);
        assertEquals(expected, actual,
                () -> String.format("Large input test failed: %s – expected %d, got %d",
                        description, expected, actual));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nullInputProvider")
    void testNullInput(String s, char c, int expected, String description) {
        // The current implementation returns 0 for a null source string.
        int actual = StringUtilities.count(s, c);
        assertEquals(expected, actual,
                () -> String.format("Null input test failed: %s – expected %d, got %d",
                        description, expected, actual));
    }

    @Test
    void testCountWithWhitespaceAndControlCharacters() {
        String s = " \t\n \t \n";
        assertEquals(4, StringUtilities.count(s, '\t'), "Tab characters should be counted correctly");
        assertEquals(2, StringUtilities.count(s, '\n'), "New‑line characters should be counted correctly");
        assertEquals(0, StringUtilities.count(s, 'x'), "Absent character should return 0");
    }

    @Test
    void testCountWhenTokenIsNullCharacter() {
        // The null character '\0' can be present in a Java String.
        String s = "\0a\0b\0\0c";
        assertEquals(4, StringUtilities.count(s, '\0'), "Null character occurrences should be counted");
    }
}