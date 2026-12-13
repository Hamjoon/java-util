package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringUtilities_trimEmptyToDefault_Test {

    private static Stream<Arguments> nullValueHandlingProvider() {
        return Stream.of(// When the first argument is null the method should return the supplied default value.
        Arguments.of(null, "fallback", "fallback"), // Both arguments are null – the method should propagate the null default.
        Arguments.of(null, null, null));
    }

    private static Stream<Arguments> nonNullValueHandlingProvider() {
        return Stream.of(// A value with surrounding whitespace is trimmed; the trimmed string is returned instead of the default.
        Arguments.of("  hello  ", "fallback", "hello"), // A value without surrounding whitespace is returned unchanged; default is ignored.
        Arguments.of("world", "fallback", "world"), // An empty string is treated as null after trimToNull, so the default value is returned.
        Arguments.of("", "fallback", "fallback"), // A whitespace‑only string becomes null after trimToNull; the method returns the default.
        Arguments.of("   ", "fallback", "fallback"), // When defaultValue is null, a non‑empty trimmed value is still returned.
        Arguments.of("  test", null, "test"), // Whitespace‑only value becomes null and defaultValue is also null, so the result is null.
        Arguments.of("   ", null, null));
    }

    private static Stream<Arguments> defaultValueEdgeCasesProvider() {
        return Stream.of(// Null value with an empty‑string default returns the empty string.
        Arguments.of(null, "", ""), // Whitespace‑only value falls back to an empty‑string default.
        Arguments.of("   ", "", ""), // A trimmed non‑empty value overrides an empty‑string default.
        Arguments.of("   abc   ", "", "abc"));
    }

    private static Stream<Arguments> mixedWhitespaceProvider() {
        return Stream.of(// String containing various whitespace characters is trimmed to the core word.
        Arguments.of("\t\n  mixed \r\n", "default", "mixed"), // String consisting solely of mixed whitespace characters becomes null; default is returned.
        Arguments.of("\t\n  \r\n", "default", "default"));
    }

    @Test
    void returnsDefaultWhenValueIsNull() {
        // given
        String value = null;
        String defaultValue = "default";
        // when
        String result = StringUtilities.trimEmptyToDefault(value, defaultValue);
        // then
        assertEquals(defaultValue, result, "When the input value is null the method should return the supplied default value.");
    }

    @Test
    void returnsDefaultWhenValueIsEmptyString() {
        // given
        String value = "";
        String defaultValue = "default";
        // when
        String result = StringUtilities.trimEmptyToDefault(value, defaultValue);
        // then
        assertEquals(defaultValue, result, "An empty string should be treated as null by trimToNull, causing the default to be returned.");
    }

    @Test
    void returnsDefaultWhenValueIsWhitespaceOnly() {
        // given
        String value = "   \t\n";
        String defaultValue = "default";
        // when
        String result = StringUtilities.trimEmptyToDefault(value, defaultValue);
        // then
        assertEquals(defaultValue, result, "A whitespace‑only string should be trimmed to null, so the default value is returned.");
    }

    @Test
    void returnsTrimmedValueWhenNonEmptyAfterTrim() {
        // given
        String value = "   actual value   ";
        String defaultValue = "default";
        // when
        String result = StringUtilities.trimEmptyToDefault(value, defaultValue);
        // then
        assertEquals("actual value", result, "A non‑empty string after trimming should be returned, not the default.");
    }

    @Test
    void returnsNullDefaultWhenDefaultIsNullAndValueIsNull() {
        // given
        String value = null;
        String defaultValue = null;
        // when
        String result = StringUtilities.trimEmptyToDefault(value, defaultValue);
        // then
        assertNull(result, "If both the input value and the default are null, the method should return null.");
    }

    @Test
    void returnsDefaultWhenValueIsNonNullButTrimToNullYieldsNull() {
        // given
        // after trim becomes empty -> null
        String value = "   ";
        String defaultValue = "fallback";
        // when
        String result = StringUtilities.trimEmptyToDefault(value, defaultValue);
        // then
        assertEquals(defaultValue, result, "Even though the original value is non‑null, trimToNull turns it into null, so default is used.");
    }

    /**
     * Group: Null value handling
     */
    @ParameterizedTest(name = "{index} => value={0}, default={1}, expected={2}")
    @MethodSource("nullValueHandlingProvider")
    @DisplayName("Null value handling")
    void testNullValueHandling(String value, String defaultValue, String expected) {
        // when
        String result = StringUtilities.trimEmptyToDefault(value, defaultValue);
        // then
        assertEquals(expected, result);
    }

    /**
     * Group: Non‑null value handling
     */
    @ParameterizedTest(name = "{index} => value=\"{0}\", default=\"{1}\", expected=\"{2}\"")
    @MethodSource("nonNullValueHandlingProvider")
    @DisplayName("Non‑null value handling")
    void testNonNullValueHandling(String value, String defaultValue, String expected) {
        // when
        String result = StringUtilities.trimEmptyToDefault(value, defaultValue);
        // then
        assertEquals(expected, result);
    }

    /**
     * Group: Default value edge cases
     */
    @ParameterizedTest(name = "{index} => value={0}, default={1}, expected={2}")
    @MethodSource("defaultValueEdgeCasesProvider")
    @DisplayName("Default value edge cases")
    void testDefaultValueEdgeCases(String value, String defaultValue, String expected) {
        // when
        String result = StringUtilities.trimEmptyToDefault(value, defaultValue);
        // then
        assertEquals(expected, result);
    }

    /**
     * Group: Mixed whitespace and content
     */
    @ParameterizedTest(name = "{index} => value=\"{0}\", default=\"{1}\", expected=\"{2}\"")
    @MethodSource("mixedWhitespaceProvider")
    @DisplayName("Mixed whitespace and content")
    void testMixedWhitespaceAndContent(String value, String defaultValue, String expected) {
        // when
        String result = StringUtilities.trimEmptyToDefault(value, defaultValue);
        // then
        assertEquals(expected, result);
    }
}
