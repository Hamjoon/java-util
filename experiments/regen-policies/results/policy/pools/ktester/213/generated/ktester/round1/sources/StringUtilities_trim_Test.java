package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringUtilities_trim_Test {

    private static Stream<Arguments> basicTrimProvider() {
        // Simple sanity‑check values – the JDK's trim() is used as the oracle.
        return Stream.of(Arguments.of("a", "a"), Arguments.of(" a", "a"), Arguments.of("a ", "a"), Arguments.of(" a ", "a"));
    }

    /**
     * Supplies all test cases from the supplied JSON structure.
     */
    private static Stream<Arguments> trimCasesProvider() {
        return Stream.of(// Group: StringUtilities.trim(String) tests
        Arguments.of(null, null, "When the input is null, the method should return null (null‑branch)."), Arguments.of("", "", "Empty string has no whitespace to trim; should be returned unchanged."), Arguments.of("abc", "abc", "String without any leading/trailing whitespace should be returned unchanged."), Arguments.of("  abc", "abc", "String with leading spaces should have those spaces removed."), Arguments.of("abc   ", "abc", "String with trailing spaces should have those spaces removed."), Arguments.of("\t abc \n", "abc", "String with mixed leading/trailing whitespace (tab, space, newline) should be trimmed to the core content."), Arguments.of("   \t\n", "", "String consisting solely of whitespace characters should be trimmed to an empty string."), Arguments.of("\u00a0abc\u00a0", "\u00a0abc\u00a0", "Non‑breaking space (U+00A0) is not considered whitespace by String.trim(); the method should leave the string unchanged."), // Group: StringUtilities.trim(String) additional tests
        Arguments.of("  a b  ", "a b", "String with leading and trailing spaces should be trimmed while internal spaces remain unchanged."), Arguments.of("\u000babc\u000b", "abc", "Vertical tab (U+000B) is considered whitespace by String.trim() and should be removed from both ends."), Arguments.of("\u000cabc\u000c", "abc", "Form feed (U+000C) is trimmed from both ends."), Arguments.of("\u2007abc\u2007", "\u2007abc\u2007", "Figure space (U+2007) is not within the range trimmed by String.trim(); the string should be returned unchanged."), Arguments.of("\u00a0 abc \u00a0", "\u00a0 abc \u00a0", "Non‑breaking space (U+00A0) at both ends prevents trimming; the method should leave the string unchanged."), // Duplicate case from JSON (kept for completeness)
        Arguments.of("\u00a0 abc \u00a0", "\u00a0 abc \u00a0", "Combination of NBSP (U+00A0) and regular space (U+0020); because the first character is NBSP, no trimming occurs."), Arguments.of("\u2000\u2000abc\u2000\u2000", "\u2000\u2000abc\u2000\u2000", "En quad (U+2000) is not trimmed; the original string should be returned."), Arguments.of("abc\u2000", "abc\u2000", "Trailing Unicode whitespace (U+2000) is not removed by String.trim()."), Arguments.of(" \t\r\nabc\r\n\t ", "abc", "String containing a mixture of space, tab, carriage return and newline characters should be trimmed to the core content."), Arguments.of("                    x                    ", "x", "Long string with many leading and trailing spaces (20 spaces on each side) should be trimmed down to the single character 'x'."));
    }

    @Test
    void trim_NullInput_ReturnsNull() {
        assertNull(StringUtilities.trim(null), "trim(null) should return null");
    }

    @Test
    void trim_EmptyString_ReturnsSameEmptyString() {
        String empty = "";
        String result = StringUtilities.trim(empty);
        assertEquals("", result, "trim(\"\") should return an empty string");
        // For an empty string Java returns the same instance; we can verify identity
        assertSame(empty, result, "trim(\"\") should return the same instance");
    }

    @Test
    void trim_WhitespaceOnly_ReturnsEmptyString() {
        String ws = "   \t\n\r  ";
        String result = StringUtilities.trim(ws);
        assertEquals("", result, "trim(whitespace only) should return empty string");
    }

    @Test
    void trim_StringWithLeadingAndTrailingWhitespace_ReturnsTrimmedString() {
        String original = "   hello world   ";
        String expected = "hello world";
        String result = StringUtilities.trim(original);
        assertEquals(expected, result, "trim should remove leading and trailing whitespace");
    }

    @Test
    void trim_StringWithoutWhitespace_ReturnsSameInstance() {
        String original = "noSpaces";
        String result = StringUtilities.trim(original);
        assertEquals(original, result, "trim should not modify a string without surrounding whitespace");
        assertSame(original, result, "trim should return the same instance when no trimming is needed");
    }

    @ParameterizedTest
    @ValueSource(strings = { "a", " a", "a ", " a " })
    void trim_ParameterizedVariousInputs(String input) {
        // Expected result according to the JDK's trim()
        String expected = input.trim();
        String actual = StringUtilities.trim(input);
        assertEquals(expected, actual, "trim should behave like String.trim() for input: [" + input + "]");
        // When no trimming occurs, the same instance should be returned.
        if (input.equals(expected)) {
            assertSame(input, actual, "When input is already trimmed, the same String instance should be returned");
        }
    }

    /**
     * Executes the full set of test cases described in the JSON payload.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the input string (may be {@code null})</li>
     *   <li>the expected result after trimming</li>
     *   <li>a description useful for debugging failures</li>
     * </ul>
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("trimCasesProvider")
    void trim_AllJsonCases(String input, String expected, String description) {
        String actual = StringUtilities.trim(input);
        assertEquals(expected, actual, description);
        // Verify identity semantics when no trimming is expected.
        if (input != null && input.equals(expected)) {
            assertSame(input, actual, "When no characters are trimmed, the same String instance should be returned");
        }
    }
}
