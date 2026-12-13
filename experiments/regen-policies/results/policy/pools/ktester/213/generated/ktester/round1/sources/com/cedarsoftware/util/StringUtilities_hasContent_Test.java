package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static com.cedarsoftware.util.StringUtilities.hasContent;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringUtilities_hasContent_Test {

    private static Stream<Arguments> stringsWithContent() {
        return Stream.of(Arguments.of("a"), Arguments.of(" abc "), Arguments.of("\ttext\n"), Arguments.of("0"), Arguments.of("!@#$%^&*()"), // non‑ASCII characters
        Arguments.of("中文"), Arguments.of("   a   "), // EM SPACE + letter
        Arguments.of(" \u2003\u2003b"));
    }

    private static Stream<Arguments> stringsWithOnlyWhitespace() {
        return Stream.of(Arguments.of(" "), Arguments.of("\t"), Arguments.of("\n"), Arguments.of("\r\n"), Arguments.of("   "), Arguments.of("\t \n\r"), // EM SPACE + EN SPACE
        Arguments.of("\u2003\u2002"), // IDEOGRAPHIC SPACE
        Arguments.of("\u3000"));
    }

    private static Stream<Arguments> extraCases() {
        return Stream.of(// Non‑breaking space (U+00A0) is NOT considered whitespace by Character.isWhitespace
        Arguments.of("\u00A0", true), // Zero‑width space (U+200B) is NOT classified as whitespace
        Arguments.of("\u200B", true), // Line separator (U+2028) IS whitespace
        Arguments.of("\u2028", false), // Paragraph separator (U+2029) IS whitespace
        Arguments.of("\u2029", false), // Ideographic space (U+3000) IS whitespace
        Arguments.of("\u3000", false), // Null character (U+0000) is NOT whitespace
        Arguments.of("\u0000", true), // Emoji (surrogate pair) – non‑whitespace
        Arguments.of("\uD83D\uDE00", true), // Mixed whitespace surrounding a visible character
        Arguments.of("\n\t abc \r\n", true));
    }

    /* --------------------------------------------------------------------- *
     *  Positive cases – strings that contain at least one non‑whitespace char *
     * --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("stringsWithContent")
    void hasContent_returnsTrue_whenStringHasNonWhitespace(String candidate) {
        assertTrue(hasContent(candidate), () -> "Expected true for string with content: [" + candidate + "]");
    }

    /* --------------------------------------------------------------------- *
     *  Negative cases – null, empty or whitespace‑only strings               *
     * --------------------------------------------------------------------- */
    @ParameterizedTest
    @NullAndEmptySource
    void hasContent_returnsFalse_whenNullOrEmpty(String candidate) {
        assertFalse(hasContent(candidate), () -> "Expected false for null or empty string: [" + candidate + "]");
    }

    @ParameterizedTest
    @MethodSource("stringsWithOnlyWhitespace")
    void hasContent_returnsFalse_whenStringIsOnlyWhitespace(String candidate) {
        assertFalse(hasContent(candidate), () -> "Expected false for whitespace‑only string: [" + candidate + "]");
    }

    /* --------------------------------------------------------------------- *
     *  Edge case – verify that a string containing only Unicode whitespace   *
     *  characters is treated as having no content.                           *
     * --------------------------------------------------------------------- */
    @Test
    void hasContent_considersUnicodeWhitespaceAsEmpty() {
        String unicodeWhitespace = "\u2000\u2001\u2002\u2003\u2004\u2005\u2006\u2007\u2008\u2009\u200A\u202F\u205F\u3000";
        assertFalse(hasContent(unicodeWhitespace), "Unicode whitespace should be treated as having no content");
    }

    /* --------------------------------------------------------------------- *
     *  Extra cases from the specification – mixed whitespace handling,      *
     *  special Unicode characters, and characters that Java does NOT treat   *
     *  as whitespace.                                                       *
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "hasContent(\"{0}\") => {1}")
    @MethodSource("extraCases")
    void hasContent_extraCases(String candidate, boolean expected) {
        assertEquals(expected, hasContent(candidate), () -> "Unexpected result for candidate [" + candidate + "]");
    }
}
