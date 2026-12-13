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
 * The {@code count} overload delegates to {@link StringUtilities#count(CharSequence, CharSequence)},
 * therefore these tests verify that the delegation works correctly for a wide range of inputs.
 */
@ExtendWith(MockitoExtension.class)
class StringUtilities_count_Test {

    /* ---------------------------------------------------------------------- */
    /*  Lifecycle methods – no external resources are required for these tests */
    /* ---------------------------------------------------------------------- */

    @BeforeAll
    static void setupBeforeAll() {
        // No global initialisation required
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialisation required
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required
    }

    /* ---------------------------------------------------------------------- */
    /*  Individual test cases (original examples)                           */
    /* ---------------------------------------------------------------------- */

    @Test
    void count_whenCharAppearsMultipleTimes_returnsCorrectCount() {
        String input = "abracadabra";
        char target = 'a';
        int expected = 5; // 'a' appears 5 times in the string above
        assertEquals(expected, StringUtilities.count(input, target),
                "The count of 'a' should be 5");
    }

    @Test
    void count_whenCharDoesNotAppear_returnsZero() {
        String input = "hello world";
        char target = 'z';
        assertEquals(0, StringUtilities.count(input, target),
                "The count of 'z' should be 0");
    }

    @Test
    void count_whenStringIsEmpty_returnsZero() {
        assertEquals(0, StringUtilities.count("", 'x'),
                "Counting any character in an empty string must return 0");
    }

    /**
     * According to the utility contract a {@code null} source string is treated as empty,
     * therefore the count should be {@code 0} rather than throwing an exception.
     */
    @Test
    void count_whenStringIsNull_returnsZero() {
        assertEquals(0, StringUtilities.count(null, 'a'),
                "Calling count with a null string should return 0");
    }

    @Test
    void count_withSpecialUnicodeCharacter_returnsCorrectCount() {
        // The emoji "😀" is represented by a surrogate pair (two char values).
        // Counting the high‑surrogate character will locate each emoji occurrence.
        String input = "😀 smile 😀 grin 😀";
        char highSurrogate = "😀".charAt(0);
        int expected = 3;
        assertEquals(expected, StringUtilities.count(input, highSurrogate),
                "The count of the emoji high‑surrogate should be 3");
    }

    @Test
    void count_whenCharIsWhitespace_returnsCorrectCount() {
        String input = "a b c d e";
        char target = ' ';
        assertEquals(4, StringUtilities.count(input, target),
                "There are four spaces in the input string");
    }

    @Test
    void count_whenCharIsDigit_returnsCorrectCount() {
        String input = "123-456-7890";
        char target = '-';
        assertEquals(2, StringUtilities.count(input, target),
                "The hyphen '-' appears twice in the phone number string");
    }

    /* ---------------------------------------------------------------------- */
    /*  Parameterized test groups derived from the supplied JSON test cases */
    /* ---------------------------------------------------------------------- */

    // ----------------------------------------------------------------------
    // Null and Empty Handling
    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] null/empty → expected={2}")
    @MethodSource("nullAndEmptyProvider")
    void count_nullAndEmptyHandling(String s, char c, int expected) {
        assertEquals(expected, StringUtilities.count(s, c),
                "Null or empty handling failed");
    }

    static Stream<Arguments> nullAndEmptyProvider() {
        return Stream.of(
                // null source string – expected 0 according to the utility's contract
                Arguments.of(null, 'a', 0),
                // empty source string – expected 0
                Arguments.of("", 'a', 0)
        );
    }

    // ----------------------------------------------------------------------
    // Standard Counting
    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] \"{0}\" count ''{1}'' → {2}")
    @MethodSource("standardCountingProvider")
    void count_standardCounting(String s, char c, int expected) {
        assertEquals(expected, StringUtilities.count(s, c),
                "Standard counting failed for input: \"" + s + "\" and char: '" + c + "'");
    }

    static Stream<Arguments> standardCountingProvider() {
        return Stream.of(
                Arguments.of("abcabc", 'a', 2),
                Arguments.of("abcabc", 'd', 0),
                Arguments.of("a", 'a', 1),
                Arguments.of("a", 'b', 0),
                Arguments.of("aaaaa", 'a', 5)
        );
    }

    // ----------------------------------------------------------------------
    // Unicode and Special Characters
    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] \"{0}\" count ''{1}'' → {2}")
    @MethodSource("unicodeSpecialProvider")
    void count_unicodeAndSpecial(String s, char c, int expected) {
        assertEquals(expected, StringUtilities.count(s, c),
                "Unicode/special character counting failed");
    }

    static Stream<Arguments> unicodeSpecialProvider() {
        return Stream.of(
                // non‑ASCII accented character
                Arguments.of("café naïve", 'é', 1),
                // Greek capital omega (BMP character)
                Arguments.of("ΩΩΩ", 'Ω', 3),
                // newline control character
                Arguments.of("line1\nline2\n", '\n', 2),
                // embedded null character (U+0000)
                Arguments.of("null\u0000char", '\u0000', 1)
        );
    }

    // ----------------------------------------------------------------------
    // Large Input
    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] large string count ''{1}'' → {2}")
    @MethodSource("largeInputProvider")
    void count_largeInput(String s, char c, int expected) {
        assertEquals(expected, StringUtilities.count(s, c),
                "Large input counting failed");
    }

    static Stream<Arguments> largeInputProvider() {
        String hundredX = "x".repeat(100);
        String hundredA = "a".repeat(100);
        return Stream.of(
                Arguments.of(hundredX, 'x', 100),
                Arguments.of(hundredA, 'a', 100)
        );
    }

    // ----------------------------------------------------------------------
    // Boundary Positions
    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] \"{0}\" count ''{1}'' → {2}")
    @MethodSource("boundaryPositionsProvider")
    void count_boundaryPositions(String s, char c, int expected) {
        assertEquals(expected, StringUtilities.count(s, c),
                "Boundary position counting failed");
    }

    static Stream<Arguments> boundaryPositionsProvider() {
        return Stream.of(
                Arguments.of("aXYZa", 'a', 2)
        );
    }

    // ----------------------------------------------------------------------
    // Case Sensitivity
    // ----------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] \"{0}\" count ''{1}'' → {2}")
    @MethodSource("caseSensitivityProvider")
    void count_caseSensitivity(String s, char c, int expected) {
        assertEquals(expected, StringUtilities.count(s, c),
                "Case‑sensitive counting failed");
    }

    static Stream<Arguments> caseSensitivityProvider() {
        return Stream.of(
                Arguments.of("AaAa", 'a', 2), // only lowercase matches
                Arguments.of("AaAa", 'A', 2)  // only uppercase matches
        );
    }
}