package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toLocale_Test {

    /**
     * The mock Converter is not used by {@code StringConversions.toLocale},
     *  but it is required by the method signature.
     */
    @Mock
    private Converter mockConverter;

    static Stream<Arguments> nullOrEmptyProvider() {
        return Stream.of(Arguments.of(null), // empty string
        Arguments.of(""));
    }

    static Stream<Arguments> validTagProvider() {
        return Stream.of(// simple language‑country
        Arguments.of("en-US", Locale.forLanguageTag("en-US")), // simple language only
        Arguments.of("fr", Locale.forLanguageTag("fr")), // complex language‑region
        Arguments.of("zh-CN", Locale.forLanguageTag("zh-CN")), // script + region
        Arguments.of("zh-Hant-TW", Locale.forLanguageTag("zh-Hant-TW")), // language + variant
        Arguments.of("sl-rozaj", Locale.forLanguageTag("sl-rozaj")), // Unicode locale extension
        Arguments.of("en-US-u-ca-buddhist", Locale.forLanguageTag("en-US-u-ca-buddhist")), // private‑use subtag
        Arguments.of("en-x-private", Locale.forLanguageTag("en-x-private")), // mixed case (normalized by Locale)
        Arguments.of("EN-us", Locale.forLanguageTag("EN-us")), // underscore (treated as part of language)
        Arguments.of("en_US", Locale.forLanguageTag("en_US")), // leading/trailing whitespace (trimmed by Locale.forLanguageTag)
        Arguments.of("   en-GB   ", Locale.forLanguageTag("   en-GB   ")));
    }

    static Stream<Arguments> nonStringProvider() {
        return Stream.of(Arguments.of(new Object()), Arguments.of(12345), Arguments.of(Boolean.TRUE), Arguments.of(new String[] { "en", "US" }), Arguments.of(new StringBuilder("en-US")));
    }

    @Test
    void toLocale_NullInput_ReturnsNull() {
        Locale result = StringConversions.toLocale(null, mockConverter);
        assertNull(result, "Converting a null source should return null");
    }

    @Test
    void toLocale_EmptyString_ReturnsNull() {
        Locale result = StringConversions.toLocale("", mockConverter);
        assertNull(result, "Converting an empty string should return null");
    }

    @Test
    void toLocale_ValidLanguageTag_ReturnsLocale() {
        String tag = "en-US";
        Locale expected = Locale.forLanguageTag(tag);
        Locale actual = StringConversions.toLocale(tag, mockConverter);
        assertEquals(expected, actual, "Locale should be created from a valid language tag");
    }

    @Test
    void toLocale_ValidSimpleTag_ReturnsLocale() {
        String tag = "fr";
        Locale expected = Locale.forLanguageTag(tag);
        Locale actual = StringConversions.toLocale(tag, mockConverter);
        assertEquals(expected, actual, "Locale should be created from a simple language tag");
    }

    @Test
    void toLocale_ValidComplexTag_ReturnsLocale() {
        String tag = "zh-CN";
        Locale expected = Locale.forLanguageTag(tag);
        Locale actual = StringConversions.toLocale(tag, mockConverter);
        assertEquals(expected, actual, "Locale should be created from a complex language‑region tag");
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("nullOrEmptyProvider")
    void toLocale_NullOrEmpty_ReturnsNull(Object input) {
        Locale result = StringConversions.toLocale(input, mockConverter);
        assertNull(result, "Converting a null or empty source should return null");
    }

    @Test
    void toLocale_WhitespaceString_ReturnsLocaleWithWhitespaceTag() {
        String whitespace = "   ";
        Locale expected = Locale.forLanguageTag(whitespace);
        Locale actual = StringConversions.toLocale(whitespace, mockConverter);
        assertEquals(expected, actual, "A string containing only whitespace is not considered empty; it should be passed to Locale.forLanguageTag");
    }

    @ParameterizedTest(name = "[{index}] tag=\"{0}\"")
    @MethodSource("validTagProvider")
    void toLocale_ValidTag_ReturnsLocale(String tag, Locale expected) {
        Locale actual = StringConversions.toLocale(tag, mockConverter);
        assertEquals(expected, actual, () -> "Locale should be created from tag: " + tag);
    }

    @Test
    void toLocale_WithNonNullConverter_IgnoredByImplementation() {
        String tag = "fr-CA";
        Locale expected = Locale.forLanguageTag(tag);
        // Pass a freshly created mock (different from the field mock) to prove it is ignored.
        Converter anotherMock = org.mockito.Mockito.mock(Converter.class);
        Locale actual = StringConversions.toLocale(tag, anotherMock);
        assertEquals(expected, actual, "Conversion should rely solely on the string; the provided Converter is not used.");
    }

    @Test
    void toLocale_InvalidTag_ReturnsLocaleWithRawLanguage() {
        String tag = "invalid-tag";
        Locale expected = Locale.forLanguageTag(tag);
        Locale actual = StringConversions.toLocale(tag, mockConverter);
        assertEquals(expected, actual, "Even an unrecognised tag is accepted; Locale.forLanguageTag returns a Locale with the raw tag as language.");
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("nonStringProvider")
    void toLocale_NonStringInput_ThrowsClassCastException(Object nonString) {
        assertThrows(ClassCastException.class, () -> StringConversions.toLocale(nonString, mockConverter), () -> "Passing a non‑String value (" + nonString + ") should cause a ClassCastException.");
    }
}
