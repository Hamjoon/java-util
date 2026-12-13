package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// kept to match the provided template
@ExtendWith(MockitoExtension.class)
class StringUtilities_trimEmptyToDefault_Test {

    private static Stream<Arguments> nullOrBlankProvider() {
        return Stream.of(// value is null
        Arguments.of(null, "def", "def"), Arguments.of(null, null, null), // empty string
        Arguments.of("", "def", "def"), Arguments.of("", "", ""), // whitespace only
        Arguments.of("   ", "def", "def"), Arguments.of("\t\n\r", "", ""), // default is whitespace – should be returned unchanged
        Arguments.of(null, "   ", "   "), Arguments.of("", "   ", "   "));
    }

    private static Stream<Arguments> nonBlankProvider() {
        return Stream.of(// simple trimming
        Arguments.of("  hello  ", "default", "hello"), // internal whitespace must be preserved
        Arguments.of("  a b c  ", "fallback", "a b c"), // default is null – still returns trimmed value
        Arguments.of("  xyz  ", null, "xyz"), // default is empty string – still returns trimmed value
        Arguments.of("  data  ", "", "data"), // value with internal whitespace
        Arguments.of("  a b  ", "ignored", "a b"));
    }

    private static Stream<Arguments> specialEdgeCaseProvider() {
        String longDefault = "x".repeat(100);
        return Stream.of(// NBSP is not considered whitespace by trimToNull
        Arguments.of("\u00A0", "fallback", "\u00A0"), // large default string when value is null
        Arguments.of(null, longDefault, longDefault), // both value and default are whitespace – default returned unchanged
        Arguments.of("   ", "   ", "   "), // value non‑null with whitespace default – default ignored
        Arguments.of("content", "   ", "content"));
    }

    private static Stream<Arguments> emptyDefaultProvider() {
        return Stream.of(Arguments.of(null, "", ""), Arguments.of("", "", ""));
    }

    private static Stream<Arguments> whitespaceDefaultProvider() {
        return Stream.of(Arguments.of(null, "   ", "   "), Arguments.of("", "   ", "   "));
    }

    @Test
    void whenValueIsNull_returnsDefault() {
        String defaultValue = "fallback";
        assertEquals(defaultValue, StringUtilities.trimEmptyToDefault(null, defaultValue));
    }

    @Test
    void whenValueIsNull_andDefaultIsNull_returnsNull() {
        assertNull(StringUtilities.trimEmptyToDefault(null, null));
    }

    @Test
    void whenValueIsEmptyString_returnsDefault() {
        String defaultValue = "default";
        assertEquals(defaultValue, StringUtilities.trimEmptyToDefault("", defaultValue));
    }

    @Test
    void whenValueIsWhitespaceOnly_returnsDefault() {
        String defaultValue = "default";
        assertEquals(defaultValue, StringUtilities.trimEmptyToDefault("   \t\n", defaultValue));
    }

    @Test
    void whenValueHasContent_returnsTrimmedValue() {
        String defaultValue = "default";
        assertEquals("abc", StringUtilities.trimEmptyToDefault("  abc  ", defaultValue));
    }

    @Test
    void whenValueHasContent_andDefaultIsNull_returnsTrimmedValue() {
        assertEquals("xyz", StringUtilities.trimEmptyToDefault("  xyz  ", null));
    }

    @ParameterizedTest
    @MethodSource("nullOrBlankProvider")
    void whenValueIsNullOrBlank_returnsDefault(String value, String defaultValue, String expected) {
        assertEquals(expected, StringUtilities.trimEmptyToDefault(value, defaultValue));
    }

    @ParameterizedTest
    @MethodSource("nonBlankProvider")
    void whenValueHasNonBlankContent_returnsTrimmedValue(String value, String defaultValue, String expected) {
        assertEquals(expected, StringUtilities.trimEmptyToDefault(value, defaultValue));
    }

    /**
     * Specific edge‑cases that were not covered by the two generic providers:
     * <ul>
     *   <li>Non‑breaking space (U+00A0) – {@code trimToNull} does **not** treat it as whitespace.</li>
     *   <li>Very long default strings – ensure no truncation occurs.</li>
     *   <li>Both value and default are whitespace strings – default should be returned unchanged.</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] value=''{0}'' default=''{1}'' → expected=''{2}''")
    @MethodSource("specialEdgeCaseProvider")
    void specialEdgeCases(String value, String defaultValue, String expected) {
        assertEquals(expected, StringUtilities.trimEmptyToDefault(value, defaultValue));
    }

    /**
     * Tests where the default value itself is an empty string.
     * The method should return the empty string when the input value becomes {@code null}
     * after trimming.
     */
    @ParameterizedTest(name = "[{index}] value=''{0}'' default=''{1}'' → expected=''{2}''")
    @MethodSource("emptyDefaultProvider")
    void whenDefaultIsEmptyString(String value, String defaultValue, String expected) {
        assertEquals(expected, StringUtilities.trimEmptyToDefault(value, defaultValue));
    }

    /**
     * Tests where the default value consists only of whitespace.
     * The method must return the whitespace default unchanged when the input value
     * is {@code null} or becomes {@code null} after trimming.
     */
    @ParameterizedTest(name = "[{index}] value=''{0}'' default=''{1}'' → expected=''{2}''")
    @MethodSource("whitespaceDefaultProvider")
    void whenDefaultIsWhitespaceString(String value, String defaultValue, String expected) {
        assertEquals(expected, StringUtilities.trimEmptyToDefault(value, defaultValue));
    }

    /**
     * Verifies that when both value and default are empty strings, the empty default
     * is returned (the value is trimmed to {@code null} first).
     */
    @Test
    void bothValueAndDefaultEmptyStrings_returnEmptyDefault() {
        assertEquals("", StringUtilities.trimEmptyToDefault("", ""));
    }

    /**
     * Verifies that when both value and default are whitespace strings, the whitespace
     * default is returned unchanged.
     */
    @Test
    void bothValueAndDefaultWhitespaceStrings_returnWhitespaceDefault() {
        assertEquals("   ", StringUtilities.trimEmptyToDefault("   ", "   "));
    }
}