package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringUtilities_trimLength_Test {

    private static Stream<Arguments> trimLengthProvider() {
        return Stream.of(// ---- group: trimLength -------------------------------------------------
        // null → empty string → length 0
        Arguments.of(null, 0, "When the input string is null, trimToEmpty should return an empty string, so trimLength returns 0."), // empty string → length 0
        Arguments.of("", 0, "An empty string has no characters to trim; length remains 0."), // only whitespace (space, tab, newline) → trimmed to empty → length 0
        Arguments.of("   ", 0, "A string consisting only of whitespace is trimmed to an empty string, length is 0."), Arguments.of("\t\t", 0, "Only tab characters – trimmed to empty."), Arguments.of("\n\r", 0, "Newline + carriage‑return – trimmed to empty."), Arguments.of(" \t \n ", 0, "Mixed whitespace – trimmed to empty."), // normal strings without surrounding whitespace
        Arguments.of("abc", 3, "Simple non‑whitespace string."), Arguments.of("noSpaces", 8, "String without any surrounding whitespace is unchanged; length equals original length 8."), // strings with leading/trailing whitespace
        Arguments.of("  abc", 3, "Leading spaces trimmed."), Arguments.of("abc   ", 3, "Trailing spaces trimmed."), Arguments.of("  abc   ", 3, "Both leading and trailing spaces trimmed."), Arguments.of("  hello world  ", 11, "String with leading and trailing spaces is trimmed; the resulting string \"hello world\" has length 11."), // strings containing internal whitespace (should be preserved)
        Arguments.of("a b c", 5, "Internal spaces are preserved."), Arguments.of(" a\tb c ", 5, "Only leading/trailing spaces are trimmed. Internal tab and spaces remain, yielding \"a\\tb c\" whose length is 5."), // Mixed whitespace and characters
        Arguments.of("\t  hello world  \n", 11, "Mixed leading/trailing whitespace trimmed correctly."), // ---- group: trimLengthAdditional ---------------------------------------
        // Non‑breaking spaces (U+00A0) are NOT trimmed by String.trim()
        Arguments.of("\u00A0non-breaking\u00A0space", 22, "Non‑breaking spaces (U+00A0) are not trimmed, length equals original string length (22 characters)."), // Figure spaces (U+2007) are also not considered whitespace by trim()
        Arguments.of("\u2007\u2007trim\u2007\u2007", 8, "Figure spaces (U+2007) are not considered whitespace by trim, therefore the string is unchanged and its length is 8."), // Null characters (U+0000) are <= ' ' and thus trimmed away
        Arguments.of("\u0000\u0000test\u0000", 4, "Null characters (U+0000) are trimmed because they are <= ' ', leaving \"test\" whose length is 4."), // Emoji (surrogate pair) with surrounding spaces
        Arguments.of("  emoji 😊 test  ", 13, "Leading and trailing spaces are removed; the emoji is represented by a surrogate pair (2 char units). The trimmed string \"emoji 😊 test\" has a length of 13 code units."), // Unicode whitespace that *is* trimmed (e.g., em space U+2003)
        Arguments.of("\u2003\u2003unicode\u2003", 7, "Em space (U+2003) is <= ' ', so it is trimmed; resulting length is 7."));
    }

    @ParameterizedTest
    @MethodSource("trimLengthProvider")
    void trimLength_returnsExpectedLength(String input, int expectedLength) {
        // GIVEN – the input string (may be null)
        // WHEN – invoke the method under test
        int actual = StringUtilities.trimLength(input);
        // THEN – verify the length matches expectation
        assertEquals(expectedLength, actual, () -> "trimLength(\"" + input + "\") expected " + expectedLength + " but got " + actual);
    }

    @Test
    void trimLength_isConsistentWithTrimToEmpty() {
        // Random sample of strings to verify that trimLength == trimToEmpty(...).length()
        String[] samples = { null, "", "   ", "foo", "  foo  ", "\tbar\n", "a b c", "\u2003\u2003unicode\u2003", "\u00A0non-breaking\u00A0space", "\u0000\u0000test\u0000" };
        for (String s : samples) {
            int lenViaTrimLength = StringUtilities.trimLength(s);
            int lenViaTrimToEmpty = StringUtilities.trimToEmpty(s).length();
            assertThat(lenViaTrimLength).as("Length mismatch for input: %s", s).isEqualTo(lenViaTrimToEmpty);
        }
    }
}