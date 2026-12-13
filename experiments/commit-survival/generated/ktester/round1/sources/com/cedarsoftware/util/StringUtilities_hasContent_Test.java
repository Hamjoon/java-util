package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class StringUtilities_hasContent_Test {

    /**
     * Supplies the full set of test cases for {@link StringUtilities#hasContent(String)}.
     *
     * @return a stream of arguments: input string, expected boolean, description
     */
    private static Stream<Arguments> provideHasContentCases() {
        return Stream.of(// null and empty
        arguments(null, false, "null input should be considered whitespace, thus hasContent returns false"), arguments("", false, "empty string has no content"), // whitespace‑only (ASCII)
        arguments("   ", false, "string containing only space characters is whitespace only"), arguments("\t\n\r", false, "string containing only tab, line‑feed and carriage‑return characters is whitespace only"), // non‑whitespace single character
        arguments("a", true, "single non‑whitespace character should make hasContent return true"), arguments(" a ", true, "string with surrounding whitespace but containing a non‑whitespace character"), // Unicode whitespace recognised by Character.isWhitespace
        arguments("\u2003", false, "Unicode EM SPACE (U+2003) is recognised as whitespace, so hasContent returns false"), arguments("\u00A0", false, "Non‑breaking space (U+00A0) is treated as whitespace"), arguments("\u2028", false, "String containing only LINE SEPARATOR (U+2028) should be treated as whitespace"), arguments("\u2029", false, "String containing only PARAGRAPH SEPARATOR (U+2029) should be treated as whitespace"), arguments("\u2009\u200A", false, "String containing only THIN SPACE (U+2009) and HAIR SPACE (U+200A) – both are whitespace"), arguments("\u3000", false, "IDEOGRAPHIC SPACE (U+3000) is a whitespace character"), arguments("\f", false, "Form feed (\\f) is considered whitespace"), arguments("\u000B", false, "Vertical tab (U+000B) is recognised as whitespace"), arguments(" \u2003\t\n", false, "Mixed whitespace (regular space, EM SPACE, tab, newline) contains no non‑whitespace characters"), arguments(" \u00A0 ", false, "String composed only of regular spaces and a non‑breaking space should be considered whitespace"), // Unicode characters that are NOT whitespace according to Character.isWhitespace
        arguments("\u200B", true, "ZERO WIDTH SPACE (U+200B) is *not* recognised by Character.isWhitespace, so hasContent should return true"), arguments("\u200C", true, "ZERO WIDTH NON‑JOINER (U+200C) is not whitespace, so hasContent returns true"), arguments("\u0000", true, "Null character (U+0000) is not whitespace, therefore hasContent returns true"), arguments("😀", true, "Emoji character is non‑whitespace, should yield true"), arguments("测试", true, "string with only non‑ASCII characters (Chinese) should be considered having content"), arguments("test\u00A0", true, "string ending with a non‑breaking space still contains non‑whitespace characters, so hasContent returns true"));
    }

    /**
     * Helper to make invisible characters visible in failure messages.
     *
     * @param s the string to represent
     * @return a printable representation
     */
    private static String repr(String s) {
        if (s == null) {
            return "null";
        }
        // Replace control characters with their escaped forms for readability
        return s.replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t").replace("\f", "\\f").replace("\b", "\\b");
    }

    @Test
    @DisplayName("hasContent should return false for null")
    void hasContent_null_returnsFalse() {
        assertFalse(StringUtilities.hasContent(null), "hasContent(null) should be false because a null string has no content");
    }

    @Test
    @DisplayName("hasContent should return false for empty string")
    void hasContent_emptyString_returnsFalse() {
        assertFalse(StringUtilities.hasContent(""), "hasContent(\"\") should be false because an empty string has no content");
    }

    @Test
    @DisplayName("hasContent should return false for whitespace‑only strings")
    void hasContent_whitespaceOnly_returnsFalse() {
        assertFalse(StringUtilities.hasContent("   "), "String with only spaces should be considered without content");
        assertFalse(StringUtilities.hasContent("\t\n\r"), "String with only tab/line‑feed/carriage‑return should be considered without content");
        // EM SPACE & THIN SPACE
        assertFalse(// EM SPACE & THIN SPACE
        StringUtilities.hasContent("\u2003\u2009"), "String with only Unicode whitespace should be considered without content");
    }

    @Test
    @DisplayName("hasContent should return true for strings containing non‑whitespace characters")
    void hasContent_nonWhitespace_returnsTrue() {
        assertTrue(StringUtilities.hasContent("a"), "A single non‑whitespace character should be considered as having content");
        assertTrue(StringUtilities.hasContent(" abc "), "String with leading/trailing whitespace but containing a non‑whitespace character should have content");
        // NO‑BREAK SPACE + character
        assertTrue(// NO‑BREAK SPACE + character
        StringUtilities.hasContent("\u00A0x"), "String containing a non‑whitespace character after a Unicode space should have content");
    }

    /**
     * Parameterized test that iterates over every scenario described in the
     * provided JSON test matrix.
     *
     * @param input       the string to evaluate
     * @param expected    the expected result of {@code hasContent}
     * @param description a short description used as the test name
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideHasContentCases")
    void hasContent_variousInputs_returnsExpected(String input, boolean expected, String description) {
        // Act
        boolean actual = StringUtilities.hasContent(input);
        // Assert
        assertEquals(expected, actual, () -> String.format("hasContent(%s) expected %s but got %s – %s", repr(input), expected, actual, description));
    }
}
