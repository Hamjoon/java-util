package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link StringUtilities#length(String)}.
 *
 * The {@code length(String)} method is a very small, null‑safe utility that
 * returns {@code 0} for a {@code null} argument and otherwise forwards to
 * {@link String#length()}.  The tests below verify the expected behaviour for
 * a variety of inputs, including {@code null}, empty strings, ordinary strings,
 * strings containing whitespace and Unicode characters, and a long string.
 *
 * No external resources or collaborators are required, therefore the
 * {@code @BeforeAll}, {@code @BeforeEach}, {@code @AfterEach} and
 * {@code @AfterAll} methods are left empty but kept for consistency with the
 * provided template.
 */
@ExtendWith(MockitoExtension.class)
class StringUtilities_length_2_Test{

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise.
    }

    @BeforeEach
    void setupBeforeEach() {
        // No per‑test initialisation required.
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    @Test
    @DisplayName("length(null) should return 0")
    void length_nullInput_returnsZero() {
        assertEquals(0, StringUtilities.length(null),
                "When the input string is null the method should return 0");
    }

    @Test
    @DisplayName("length(\"\") should return 0")
    void length_emptyString_returnsZero() {
        assertEquals(0, StringUtilities.length(""),
                "An empty string has length 0");
    }

    @Test
    @DisplayName("length of a regular non‑empty string")
    void length_regularString_returnsCorrectLength() {
        String s = "Hello, World!";
        assertEquals(s.length(), StringUtilities.length(s),
                "The method should return the same length as String.length()");
    }

    @Test
    @DisplayName("length of a string containing only whitespace")
    void length_whitespaceString_returnsCorrectLength() {
        String s = "   \t\n  ";
        assertEquals(s.length(), StringUtilities.length(s),
                "Whitespace characters count towards the length");
    }

    @Test
    @DisplayName("length of a string with Unicode characters")
    void length_unicodeString_returnsCorrectLength() {
        // The string contains emojis (each counts as a single char in Java's UTF‑16 code unit view)
        String s = "Café ☕️ 🚀";
        assertEquals(s.length(), StringUtilities.length(s),
                "Unicode characters should be counted correctly");
    }

    @Test
    @DisplayName("length of a long string")
    void length_longString_returnsCorrectLength() {
        // Build a string of 10 000 'a' characters
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();

        assertEquals(10_000, StringUtilities.length(longString),
                "The method should correctly handle long inputs");
    }
}