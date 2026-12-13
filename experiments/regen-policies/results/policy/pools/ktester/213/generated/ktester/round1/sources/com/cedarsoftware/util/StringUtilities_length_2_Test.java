package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static com.cedarsoftware.util.StringUtilities.length;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringUtilities_length_2_Test {

    private static Stream<Arguments> stringLengthProvider() {
        return Stream.of(// Basic ASCII cases
        Arguments.of("a", 1), Arguments.of("ab", 2), Arguments.of("abc", 3), Arguments.of("Hello, World!", 13), // three spaces
        Arguments.of("   ", 3), // newline + tab
        Arguments.of("\n\t", 2), // Spaces are counted inside a longer string
        Arguments.of("   leading and trailing spaces   ", 33), // Embedded null character (octal escape \0)
        Arguments.of("null\0char", 9), // Unicode handling
        // Latin‑1 supplement
        Arguments.of("é", 1), // supplementary character → surrogate pair
        Arguments.of("𐍈", 2), // emoji → surrogate pair
        Arguments.of("😀", 2), // mixed ASCII + accented character
        Arguments.of("café", 4));
    }

    @Test
    void testLength_whenNull_returnsZero() {
        assertEquals(0, length(null), "Length of null should be 0");
    }

    @Test
    void testLength_whenEmptyString_returnsZero() {
        assertEquals(0, length(""), "Length of empty string should be 0");
    }

    @ParameterizedTest
    @MethodSource("stringLengthProvider")
    void testLength_whenStringProvided_returnsCorrectLength(String input, int expected) {
        assertEquals(expected, length(input), () -> "Length of \"" + input + "\" should be " + expected);
    }

    /**
     * Parameterized test that checks a variety of inputs, covering
     * basic ASCII strings, spaces, control characters, embedded null
     * characters, and Unicode code points (including surrogate pairs).
     */
    @ParameterizedTest(name = "{index}: length(\"{0}\") = {1}")
    @MethodSource("stringLengthProvider")
    void testLength_variousInputs(String input, int expected) {
        assertEquals(expected, length(input), () -> "Length of \"" + input + "\" should be " + expected);
    }

    /**
     * Large‑string sanity test.
     *
     * <p>Creates a string consisting of 10 000 {@code 'a'} characters
     * and verifies that {@code length()} returns the expected size.
     * This ensures the method works correctly for inputs far larger
     * than typical unit‑test strings.
     */
    @Test
    void testLength_largeString_returnsCorrectLength() {
        final int size = 10_000;
        StringBuilder sb = new StringBuilder(size);
        for (int i = 0; i < size; i++) {
            sb.append('a');
        }
        String large = sb.toString();
        assertEquals(size, length(large), "Length of large string should match its size");
    }
}