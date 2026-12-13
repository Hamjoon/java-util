package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringUtilities_trim_Test {

    /**
     * Supplies all test cases from the JSON document.
     */
    private static Stream<Arguments> trimTestCases() {
        return Stream.of(// group: trim method
        Arguments.of(null, null, "When the input is null, the method should return null.", false), Arguments.of("", "", "An empty string has no surrounding whitespace, so the result should be the same empty string.", false), Arguments.of("   ", "", "A string consisting only of spaces should be trimmed to an empty string.", false), Arguments.of("  abc  ", "abc", "Leading and trailing spaces are removed, leaving the core content.", false), Arguments.of("\n\tabc\r\n", "abc", "Various whitespace characters (newline, tab, carriage return) at both ends are trimmed.", false), // identity test
        Arguments.of("abc", "abc", "A string without surrounding whitespace should be returned unchanged.", true), Arguments.of("a b c", "a b c", "Internal spaces are not removed; only leading/trailing whitespace is trimmed.", false), Arguments.of("\u00A0abc\u00A0", "\u00A0abc\u00A0", "Non‑breaking space (U+00A0) is not considered whitespace by String.trim(), so it remains.", false), Arguments.of("\fabc\f", "abc", "Form feed characters at the start and end are trimmed.", false), // duplicate case for identity (already covered above)
        // group: trim method additional cases
        Arguments.of("   abc", "abc", "String with leading spaces only should have those spaces removed.", false), Arguments.of("abc   ", "abc", "String with trailing spaces only should have those spaces removed.", false), Arguments.of("\t abc \n", "abc", "Mixed whitespace characters (tab, space, newline) at both ends are trimmed.", false), Arguments.of("\u2000abc\u2000", "\u2000abc\u2000", "Unicode EN SPACE (U+2000) is not trimmed because String.trim() only removes characters <= U+0020.", false), Arguments.of("\0abc\0", "abc", "Null character (U+0000) is within the trim range and should be removed from both ends.", false), Arguments.of("\0\u00A0abc\u00A0\0", "\u00A0abc\u00A0", "Combination of trim‑able (U+0000) and non‑trim‑able (NBSP U+00A0) characters; only the trim‑able ones are removed.", false), Arguments.of("\u200Babc\u200B", "\u200Babc\u200B", "Zero‑width space (U+200B) is not trimmed because it is greater than U+0020.", false), Arguments.of("\0 \u2000", "\u2000", "String contains both trim‑able (U+0000, space) and non‑trim‑able (EN SPACE) characters; after trimming only the EN SPACE remains.", false));
    }

    @Test
    void trim_NullInput_ReturnsNull() {
        // given
        String input = null;
        // when
        String result = StringUtilities.trim(input);
        // then
        assertNull(result, "trim(null) should return null");
    }

    @Test
    void trim_EmptyString_ReturnsEmptyString() {
        // given
        String input = "";
        // when
        String result = StringUtilities.trim(input);
        // then
        assertEquals("", result, "trim(\"\") should return an empty string");
    }

    @Test
    void trim_StringWithLeadingAndTrailingWhitespace_IsTrimmed() {
        // given
        String input = "   hello world   ";
        // when
        String result = StringUtilities.trim(input);
        // then
        assertEquals("hello world", result, "trim should remove leading and trailing whitespace");
    }

    @Test
    void trim_StringWithoutWhitespace_IsUnchanged() {
        // given
        String input = "noSpaces";
        // when
        String result = StringUtilities.trim(input);
        // then
        assertEquals("noSpaces", result, "trim should leave a string without surrounding whitespace unchanged");
    }

    @Test
    void trim_StringWithOnlyWhitespace_ReturnsEmptyString() {
        // given
        String input = " \t\n\r ";
        // when
        String result = StringUtilities.trim(input);
        // then
        assertEquals("", result, "trim should convert a string that contains only whitespace to an empty string");
    }

    /**
     * Parameterized test that covers the exhaustive list of cases supplied in the JSON.
     *
     * <p>Each {@code Arguments} entry contains:
     * <ul>
     *   <li>the input string</li>
     *   <li>the expected trimmed result (or {@code null})</li>
     *   <li>a description used only for readability in the test report</li>
     *   <li>a flag indicating whether the returned instance should be the same as the input</li>
     * </ul>
     * </p>
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("trimTestCases")
    void trim_VariousScenarios(String input, String expected, String description, boolean expectSameInstance) {
        // when
        String result = StringUtilities.trim(input);
        // then
        if (expected == null) {
            assertNull(result, description);
        } else {
            assertEquals(expected, result, description);
        }
        // For the special identity‑preservation case we assert that the same object is returned.
        if (expectSameInstance) {
            assertSame(input, result, "Expected the same instance for input: " + description);
        } else {
            // When trimming occurs the returned instance may be a new object; we only care that it is not the same
            // if the expected value differs from the original.
            if (input != null && !input.equals(expected)) {
                assertNotSame(input, result, "Expected a different instance after trimming for: " + description);
            }
        }
    }
}