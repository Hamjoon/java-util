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
 * Unit tests for {@link StringUtilities#count(String, char)}.
 *
 * <p>The test suite covers normal usage, edge‑cases (empty / null strings,
 * null characters), and Unicode / special‑character handling. All tests are
 * written with JUnit 5 and use parameterised tests where appropriate.</p>
 */
@ExtendWith(MockitoExtension.class)
class StringUtilities_count_Test {

    /* --------------------------------------------------------------------- */
    /*  Lifecycle hooks – no special resources are required for these tests */
    /* --------------------------------------------------------------------- */
    @BeforeAll
    static void setupBeforeAll() {
        // Nothing to initialise globally
    }

    @BeforeEach
    void setupBeforeEach() {
        // Nothing to initialise per‑test
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nothing to clean up globally
    }

    /* --------------------------------------------------------------------- */
    /*  Parameterised tests – normal, edge and Unicode / special cases      */
    /* --------------------------------------------------------------------- */

    /**
     * Executes the same assertion for a large set of inputs.
     *
     * @param input    the string to be examined
     * @param token    the character whose occurrences are counted
     * @param expected the expected number of occurrences
     */
    @ParameterizedTest(name = "[{index}] count(\"{0}\", ''{1}'') = {2}")
    @MethodSource("countProvider")
    void testCount_returnsExpectedResult(String input, char token, int expected) {
        // WHEN
        int actual = StringUtilities.count(input, token);

        // THEN
        assertEquals(expected, actual,
                () -> String.format("count(%s, %c) expected %d but got %d",
                        input, token, expected, actual));
    }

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
    private static Stream<Arguments> countProvider() {
        return Stream.of(
                /* -------------------- Normal Cases -------------------- */
                Arguments.of("hello",               'l', 2), // "hello" contains 'l' twice
                Arguments.of("aaaa",                'a', 4), // all characters match
                Arguments.of("abcabc",              'b', 2), // non‑adjacent occurrences
                Arguments.of("abc",                 'z', 0), // character absent
                Arguments.of("   ",                 ' ', 3), // only spaces
                Arguments.of("\n\t\n",               '\n', 2), // mixed whitespace, count newlines
                Arguments.of("😀😀",                '\ud83d', 2), // high surrogate of emoji

                /* -------------------- Edge Cases -------------------- */
                Arguments.of("",                    'a', 0), // empty string
                Arguments.of("a\u0000a",            '\u0000', 2), // two null‑character code points
                Arguments.of("abc",                 '\u0000', 0), // null character not present

                /* -------------------- Unicode & Special Characters -------------------- */
                Arguments.of("café",                'é', 1), // accented e
                Arguments.of("caféé",               'é', 2), // multiple accented e
                Arguments.of("mañana",              'ñ', 1), // Spanish ñ
                Arguments.of("𝔘𝔫𝔦𝔠𝔬𝔡𝔢",            '\ud835', 1) // high surrogate of Fraktur capital U
        );
    }

    /* --------------------------------------------------------------------- */
    /*  Null‑string handling – the method should guard against NPE            */
    /* --------------------------------------------------------------------- */

    @Test
    void testCount_nullString_throwsIllegalArgumentException() {
        // GIVEN
        String nullString = null;
        char token = 'x';

        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> StringUtilities.count(nullString, token));

        assertTrue(ex.getMessage().toLowerCase().contains("null"),
                "Exception message should indicate a null argument");
    }

    /* --------------------------------------------------------------------- */
    /*  Explicit test for the null character (U+0000)                         */
    /* --------------------------------------------------------------------- */

    @Test
    void testCount_stringContainingNullChar_isHandledCorrectly() {
        // The char '\0' (null character) can be part of a Java String.
        String input = "a\u0000b\u0000c";
        char token = '\0';

        int actual = StringUtilities.count(input, token);
        assertEquals(2, actual, "Should count occurrences of the null character");
    }
}