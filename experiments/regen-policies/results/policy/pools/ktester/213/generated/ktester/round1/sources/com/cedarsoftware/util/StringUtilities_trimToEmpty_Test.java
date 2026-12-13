package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringUtilities_trimToEmpty_Test {

    private static Stream<Arguments> whitespaceOnlyProvider() {
        return Stream.of(arguments(" "), arguments("\t"), arguments("\n"), arguments("\r\n"), arguments(" \t \n "), // EM SPACE – still whitespace according to String.trim()
        arguments("\u2003"));
    }

    private static Stream<Arguments> trimmedStringProvider() {
        return Stream.of(arguments("foo", "foo"), arguments(" foo", "foo"), arguments("foo ", "foo"), arguments("  foo  ", "foo"), arguments("\tfoo\n", "foo"), arguments("\n\t  bar baz  \r", "bar baz"));
    }

    /**
     * Provides the extra test cases described in the JSON payload.
     * The strings are expressed using Unicode escape sequences where necessary
     * to keep the source file readable.
     */
    private static Stream<Arguments> additionalCasesProvider() {
        return Stream.of(// control whitespace characters only (tab, newline, carriage‑return)
        arguments("\t\n\r", ""), // leading & trailing spaces removed, internal space kept
        arguments("  a b  ", "a b"), // regular space trimmed, non‑breaking space (U+00A0) stays
        arguments(" \u00A0 ", "\u00A0"), // EM SPACE (U+2003) is not trimmed by String.trim()
        arguments(" \u2003test\u2003 ", "\u2003test\u2003"), // Null character (U+0000) is <= 0x20 and therefore trimmed
        arguments("\u0000abc\u0000", "abc"), // Zero‑width space (U+200B) is not trimmed
        arguments(" \u200Btest\u200B ", "\u200Btest\u200B"), // Multiple non‑breaking spaces remain after trimming surrounding regular spaces
        arguments(" \u00A0\u00A0 ", "\u00A0\u00A0"));
    }

    /**
     * Utility to make invisible characters visible in assertion messages.
     */
    private static String escapeVisible(String s) {
        return s.replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t").replace("\u0000", "\\0").replace("\u00A0", "\\u00A0").replace("\u2003", "\\u2003").replace("\u200B", "\\u200B");
    }

    /* --------------------------------------------------------------------- *
     * 1️⃣  Null input – should return the constant EMPTY ("")
     * --------------------------------------------------------------------- */
    @Test
    void trimToEmpty_givenNull_returnsEmptyString() {
        String result = StringUtilities.trimToEmpty(null);
        assertEquals(StringUtilities.EMPTY, result, "When the input is null the method must return the EMPTY constant");
    }

    /* --------------------------------------------------------------------- *
     * 2️⃣  Empty string – already empty, should stay empty
     * --------------------------------------------------------------------- */
    @Test
    void trimToEmpty_givenEmptyString_returnsEmptyString() {
        String result = StringUtilities.trimToEmpty("");
        assertEquals("", result, "Empty string should stay empty after trimming");
    }

    /* --------------------------------------------------------------------- *
     * 3️⃣  Whitespace only – trim removes all whitespace, resulting in EMPTY
     * --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("whitespaceOnlyProvider")
    void trimToEmpty_givenOnlyWhitespace_returnsEmptyString(String input) {
        String result = StringUtilities.trimToEmpty(input);
        assertEquals(StringUtilities.EMPTY, result, () -> "Input \"" + input + "\" should be trimmed to EMPTY");
    }

    /* --------------------------------------------------------------------- *
     * 4️⃣  Normal strings with surrounding whitespace – should be trimmed
     * --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("trimmedStringProvider")
    void trimToEmpty_givenStringWithSurroundingWhitespace_trimsCorrectly(String input, String expected) {
        String result = StringUtilities.trimToEmpty(input);
        assertEquals(expected, result, () -> "Input \"" + input + "\" should be trimmed to \"" + expected + "\"");
    }

    /* --------------------------------------------------------------------- *
     * 5️⃣  Verify that the returned instance is not the same as the original
     *      when trimming actually occurs (i.e., a new String is produced).
     * --------------------------------------------------------------------- */
    @Test
    void trimToEmpty_whenTrimmingOccurs_returnsNewStringInstance() {
        String original = "  hello  ";
        String trimmed = StringUtilities.trimToEmpty(original);
        // The content is equal but the reference should differ because trim creates a new String.
        assertEquals("hello", trimmed);
        assertNotSame(original, trimmed, "When whitespace is removed a new String instance should be returned");
    }

    /* --------------------------------------------------------------------- *
     * 6️⃣  Integration sanity check – used by other utilities (e.g., trimLength)
     * --------------------------------------------------------------------- */
    @Test
    void trimLength_usesTrimToEmpty_correctly() {
        // trimLength is defined as: return trimToEmpty(s).length();
        int length = StringUtilities.trimLength("  abc  ");
        assertEquals(3, length, "trimLength should reflect the length after trimToEmpty");
    }

    /* --------------------------------------------------------------------- *
     * 7️⃣  Additional edge‑case scenarios from the supplied JSON test data
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] \"{0}\" → \"{1}\"")
    @MethodSource("additionalCasesProvider")
    void trimToEmpty_additionalScenarios(String input, String expected) {
        String result = StringUtilities.trimToEmpty(input);
        assertEquals(expected, result, () -> "Input \"" + escapeVisible(input) + "\" should be trimmed to \"" + escapeVisible(expected) + "\"");
    }
}
