package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class StringUtilities_isEmpty_2_Test {

    private static Stream<Arguments> nullAndEmptyProvider() {
        return Stream.of(// null input should be considered empty
        Arguments.of(null, true), // empty string should be considered empty
        Arguments.of("", true));
    }

    private static Stream<Arguments> whitespaceOnlyProvider() {
        return Stream.of(// spaces only
        Arguments.of("   ", true), // tab, newline, carriage‑return
        Arguments.of("\t\n\r", true));
    }

    private static Stream<Arguments> nonWhitespaceProvider() {
        return Stream.of(// plain letters – not empty
        Arguments.of("abc", false), // letters surrounded by spaces – not empty
        Arguments.of(" abc ", false), // Unicode Ideographic Space (U+3000) is defined as whitespace → empty
        Arguments.of("\u3000", true));
    }

    private static Stream<Arguments> additionalUnicodeWhitespaceProvider() {
        return Stream.of(// Non‑breaking space (U+00A0)
        Arguments.of("\u00A0", true), // Em space (U+2003)
        Arguments.of("\u2003", true), // Thin space (U+2009)
        Arguments.of("\u2009", true), // Line separator (U+2028)
        Arguments.of("\u2028", true), // Paragraph separator (U+2029)
        Arguments.of("\u2029", true));
    }

    @Test
    void givenNullString_whenIsEmpty_thenTrue() {
        assertTrue(StringUtilities.isEmpty((String) null));
    }

    @Test
    void givenEmptyString_whenIsEmpty_thenTrue() {
        assertTrue(StringUtilities.isEmpty(""));
    }

    @Test
    void givenWhitespaceString_whenIsEmpty_thenTrue() {
        assertTrue(StringUtilities.isEmpty("   \t\n"));
    }

    @Test
    void givenNonEmptyString_whenIsEmpty_thenFalse() {
        assertFalse(StringUtilities.isEmpty("abc"));
        assertFalse(StringUtilities.isEmpty(" abc "));
    }

    /**
     * Group: isEmpty(String) - null and empty handling
     */
    @ParameterizedTest(name = "[{index}] isEmpty(null/empty) => expected={1}")
    @MethodSource("nullAndEmptyProvider")
    void isEmpty_nullAndEmptyHandling(String input, boolean expected) {
        // Act
        boolean result = StringUtilities.isEmpty(input);
        // Assert
        assertEquals(expected, result);
    }

    /**
     * Group: isEmpty(String) - whitespace only
     */
    @ParameterizedTest(name = "[{index}] isEmpty(whitespace) => expected={1}")
    @MethodSource("whitespaceOnlyProvider")
    void isEmpty_whitespaceOnly(String input, boolean expected) {
        boolean result = StringUtilities.isEmpty(input);
        assertEquals(expected, result);
    }

    /**
     * Group: isEmpty(String) - non‑whitespace content
     */
    @ParameterizedTest(name = "[{index}] isEmpty(non‑whitespace) => expected={1}")
    @MethodSource("nonWhitespaceProvider")
    void isEmpty_nonWhitespaceContent(String input, boolean expected) {
        boolean result = StringUtilities.isEmpty(input);
        assertEquals(expected, result);
    }

    /**
     * Group: isEmpty(String) - additional Unicode whitespace
     */
    @ParameterizedTest(name = "[{index}] isEmpty(unicodeWhitespace) => expected={1}")
    @MethodSource("additionalUnicodeWhitespaceProvider")
    void isEmpty_additionalUnicodeWhitespace(String input, boolean expected) {
        boolean result = StringUtilities.isEmpty(input);
        assertEquals(expected, result);
    }
}
