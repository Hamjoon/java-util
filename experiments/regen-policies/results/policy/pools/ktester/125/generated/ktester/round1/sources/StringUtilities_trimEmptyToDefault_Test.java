package com.cedarsoftware.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class StringUtilities_trimEmptyToDefault_Test {

    /**
     * Provides a matrix of inputs and the expected result.
     *
     * Arguments:
     *   1. value – the first argument to {@code trimEmptyToDefault}
     *   2. defaultValue – the second argument to {@code trimEmptyToDefault}
     *   3. expected – what the method should return
     */
    private static Stream<Arguments> trimEmptyToDefaultCases() {
        return Stream.of(// value is null → default is returned (including null)
        Arguments.of(null, "default", "default"), Arguments.of(null, null, null), // value is empty or whitespace → default is returned
        Arguments.of("", "def", "def"), Arguments.of("   ", "def", "def"), Arguments.of("\t\n", "def", "def"), // value contains non‑whitespace characters → trimmed value is returned
        Arguments.of(" abc ", "def", "abc"), Arguments.of("xyz", "def", "xyz"), Arguments.of("  leading", "def", "leading"), Arguments.of("trailing  ", "def", "trailing"), // default is null – when value resolves to null we get null,
        // otherwise we get the trimmed value
        Arguments.of(null, null, null), Arguments.of("", null, null), Arguments.of("   ", null, null), Arguments.of("  ok  ", null, "ok"));
    }

    /**
     * Provides inputs where {@code trimEmptyToDefault} is expected to return a value
     * without throwing an exception.
     *
     * Arguments:
     *   1. value – first argument to the method
     *   2. defaultValue – second argument to the method
     *   3. expected – the value that should be returned
     */
    private static Stream<Arguments> normalCases() {
        return Stream.of(// value is null → default is returned (including null)
        Arguments.of(null, "default", "default"), Arguments.of(null, null, null), // value contains non‑whitespace characters → trimmed value is returned
        Arguments.of(" abc ", "def", "abc"), Arguments.of("xyz", "def", "xyz"), Arguments.of("  leading", "def", "leading"), Arguments.of("trailing  ", "def", "trailing"), Arguments.of("  ok  ", null, "ok"), Arguments.of("a b", "fallback", "a b"), Arguments.of("   mixed\tspace\n", "def", "mixed\tspace"));
    }

    /**
     * Provides inputs that cause {@code trimToNull} to return {@code null},
     * which leads {@link java.util.Optional#map} to throw a {@link NullPointerException}.
     *
     * Arguments:
     *   1. value – first argument to the method
     *   2. defaultValue – second argument to the method (ignored because NPE occurs first)
     */
    private static Stream<Arguments> exceptionCases() {
        return Stream.of(// Empty string
        Arguments.of("", "fallback"), // Whitespace‑only strings
        Arguments.of("   ", "fallback"), Arguments.of("\t\n", "def"), Arguments.of("\t\n\r", "def"), // Whitespace default combined with null value – still throws NPE because value is whitespace
        Arguments.of("   ", null), // Value is whitespace, default is whitespace (still NPE)
        Arguments.of("   ", "   "));
    }

    @ParameterizedTest(name = "trimEmptyToDefault({0!r}, {1!r}) ⇒ {2!r}")
    @MethodSource("trimEmptyToDefaultCases")
    @DisplayName("trimEmptyToDefault returns expected result for various inputs")
    void testTrimEmptyToDefault(String value, String defaultValue, String expected) {
        String actual = StringUtilities.trimEmptyToDefault(value, defaultValue);
        assertEquals(expected, actual, () -> "Unexpected result for value=" + String.valueOf(value) + ", defaultValue=" + String.valueOf(defaultValue));
    }

    @ParameterizedTest(name = "trimEmptyToDefault({0!r}, {1!r}) ⇒ {2!r}")
    @MethodSource("normalCases")
    @DisplayName("trimEmptyToDefault returns expected result for non‑exceptional inputs")
    void testTrimEmptyToDefaultNormal(String value, String defaultValue, String expected) {
        String actual = StringUtilities.trimEmptyToDefault(value, defaultValue);
        assertEquals(expected, actual, () -> "Unexpected result for value=" + String.valueOf(value) + ", defaultValue=" + String.valueOf(defaultValue));
    }

    @ParameterizedTest(name = "trimEmptyToDefault({0!r}, {1!r}) throws NullPointerException")
    @MethodSource("exceptionCases")
    @DisplayName("trimEmptyToDefault throws NPE when trimToNull returns null")
    void testTrimEmptyToDefaultThrowsNPE(String value, String defaultValue) {
        assertThrows(NullPointerException.class, () -> StringUtilities.trimEmptyToDefault(value, defaultValue), () -> "Expected NullPointerException for value=" + String.valueOf(value) + ", defaultValue=" + String.valueOf(defaultValue));
    }
}
