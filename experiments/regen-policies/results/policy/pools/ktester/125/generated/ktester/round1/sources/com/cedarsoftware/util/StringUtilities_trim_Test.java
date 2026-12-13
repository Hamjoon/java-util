package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static com.cedarsoftware.util.StringUtilities.trim;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StringUtilities_trim_Test {

    private static Stream<Arguments> trimCases() {
        return Stream.of(// Basic behaviour
        Arguments.of("abc", "abc"), Arguments.of(" abc", "abc"), Arguments.of("abc ", "abc"), Arguments.of(" abc ", "abc"), Arguments.of("\tabc\n", "abc"), Arguments.of("\n\t abc \r", "abc"), // Whitespace‑only strings
        Arguments.of("   ", ""), // Unicode whitespace that String.trim() does recognise (EM SPACE, U+2003)
        Arguments.of("\u2003\u2003test\u2003", "test"));
    }

    /**
     * Supplies the edge‑case test data.
     *
     * <p>The {@code expected} element can be either a {@link String} (content comparison)
     * or the literal {@code "same instance"} to indicate that {@link Assertions#assertSame}
     * should be used.</p>
     */
    private static Stream<Arguments> edgeCases() {
        return Stream.of(// Leading only
        Arguments.of("  abc", "abc", "String with only leading spaces should be trimmed to remove those spaces."), // Trailing only
        Arguments.of("abc  ", "abc", "String with only trailing spaces should be trimmed to remove those spaces."), // Internal spaces – should stay untouched
        Arguments.of("a b c", "a b c", "String containing internal spaces but no leading/trailing whitespace should be returned unchanged."), // Non‑breaking space (U+00A0) – not trimmed by String.trim()
        Arguments.of("\u00A0abc\u00A0", "\u00A0abc\u00A0", "Non‑breaking space (U+00A0) is not considered whitespace by String.trim(); the string should be returned unchanged."), // Figure space (U+2007) – not trimmed
        Arguments.of("\u2007abc\u2007", "\u2007abc\u2007", "Unicode figure space (U+2007) is not trimmed by String.trim(); the method should leave the string as‑is."), // Single newline – trimmed to empty
        Arguments.of("\n", "", "A single newline character is trimmed away, resulting in an empty string."), // Single carriage return – trimmed to empty
        Arguments.of("\r", "", "A single carriage‑return character is trimmed away, resulting in an empty string."), // Multiple tabs – trimmed to empty
        Arguments.of("\t\t", "", "Only tab characters constitute whitespace; they should be removed, yielding an empty string."), // No whitespace – verify same instance (reference equality)
        Arguments.of("xyz", "same instance", "When no leading or trailing whitespace exists, String.trim returns the original string object; the test should verify reference equality."));
    }

    @Test
    void trim_nullInput_returnsNull() {
        assertNull(trim(null), "trim(null) should return null");
    }

    @Test
    void trim_emptyString_returnsEmptyString() {
        assertEquals("", trim(""), "trim(\"\") should return an empty string");
    }

    @Test
    void trim_stringWithOnlyWhitespace_returnsEmptyString() {
        assertEquals("", trim("   \t\n\r"), "trim of whitespace‑only string should be empty");
    }

    @Test
    void trim_stringWithLeadingAndTrailingWhitespace_isTrimmed() {
        String original = "   hello world   ";
        String expected = "hello world";
        assertEquals(expected, trim(original));
    }

    @Test
    void trim_stringWithoutWhitespace_isUnchanged() {
        String original = "NoSpaces";
        assertEquals(original, trim(original));
    }

    @ParameterizedTest
    @MethodSource("trimCases")
    void trim_variousInputs_returnsExpected(String input, String expected) {
        assertEquals(expected, trim(input));
    }

    @ParameterizedTest(name = "[{index}] edge case trim(\"{0}\") → \"{1}\"")
    @MethodSource("edgeCases")
    void trim_additionalEdgeCases(String input, Object expected, String description) {
        String result = trim(input);
        if ("same instance".equals(expected)) {
            // Verify reference equality when no trimming occurs
            assertSame(input, result, description);
        } else {
            assertEquals(expected, result, description);
        }
    }

    @Test
    void trim_whenNoWhitespace_returnsSameInstance() {
        String original = "referenceCheck";
        String trimmed = trim(original);
        // String.trim() returns the same object when nothing is trimmed
        assertSame(original, trimmed, "trim should return the same String instance when no whitespace is present");
    }
}
