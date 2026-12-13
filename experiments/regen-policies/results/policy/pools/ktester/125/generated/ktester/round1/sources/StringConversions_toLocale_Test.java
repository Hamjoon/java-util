package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Locale;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class StringConversions_toLocale_Test {

    @Mock
    private Converter // Converter is not used by the method but required for the signature
    mockConverter;

    private static Stream<Arguments> validLanguageTagProvider() {
        return Stream.of(// simple language
        arguments("en", Locale.forLanguageTag("en")), // language + country
        arguments("en-US", Locale.forLanguageTag("en-US")), // language + country (different)
        arguments("fr-CA", Locale.forLanguageTag("fr-CA")), // language + script + country
        arguments("zh-Hans-CN", Locale.forLanguageTag("zh-Hans-CN")), // language + country + variant (Java adds a generated variant)
        arguments("de-DE-1996", Locale.forLanguageTag("de-DE-1996")));
    }

    private static Stream<Arguments> invalidLanguageTagProvider() {
        return Stream.of(arguments("invalid-tag"), arguments("12345"));
    }

    private static Stream<Arguments> whitespaceTagProvider() {
        return Stream.of(arguments("   en   ", Locale.forLanguageTag("en")), arguments("\tfr-CH\n", Locale.forLanguageTag("fr-CH")));
    }

    private static Stream<Arguments> nonStringProvider() {
        return Stream.of(arguments(123), arguments(true));
    }

    @Test
    @DisplayName("toLocale returns null for null input")
    void toLocale_NullInput_ReturnsNull() {
        assertNull(StringConversions.toLocale(null, mockConverter), "When the source object is null the method should return null");
    }

    @Test
    @DisplayName("toLocale returns null for empty string")
    void toLocale_EmptyString_ReturnsNull() {
        assertNull(StringConversions.toLocale("", mockConverter), "When the source string is empty the method should return null");
    }

    @Test
    @DisplayName("toLocale converts a valid language tag to Locale")
    void toLocale_ValidLanguageTag_ReturnsLocale() {
        String tag = "en-US";
        Locale expected = Locale.forLanguageTag(tag);
        Locale actual = StringConversions.toLocale(tag, mockConverter);
        assertEquals(expected, actual, "Locale should be created from the language tag");
    }

    @Test
    @DisplayName("toLocale works with a simple language code")
    void toLocale_SimpleLanguageCode_ReturnsLocale() {
        String tag = "fr";
        Locale expected = Locale.forLanguageTag(tag);
        Locale actual = StringConversions.toLocale(tag, mockConverter);
        assertEquals(expected, actual, "Locale should be created from a simple language code");
    }

    @Test
    @DisplayName("toLocale ignores the Converter argument")
    void toLocale_IgnoresConverterArgument() {
        // The method does not interact with the Converter; we verify that no exception is thrown
        String tag = "de-DE";
        Locale locale = StringConversions.toLocale(tag, mockConverter);
        assertNotNull(locale, "Locale should be returned even when a mock Converter is supplied");
    }

    @ParameterizedTest(name = "[{index}] tag=''{0}'' → expected Locale={1}")
    @MethodSource("validLanguageTagProvider")
    @DisplayName("toLocale converts various valid language tags")
    void toLocale_ValidTags_ReturnsExpectedLocale(Object from, Locale expected) {
        Locale actual = StringConversions.toLocale(from, mockConverter);
        assertEquals(expected, actual, () -> "Locale for tag '" + from + "' should be " + expected);
    }

    @ParameterizedTest(name = "[{index}] invalid tag=''{0}'' → empty language")
    @MethodSource("invalidLanguageTagProvider")
    @DisplayName("toLocale returns a Locale with empty language for unrecognised tags")
    void toLocale_InvalidTags_ReturnsLocaleWithEmptyLanguage(Object from) {
        Locale locale = StringConversions.toLocale(from, mockConverter);
        assertNotNull(locale, "Locale object must never be null");
        assertTrue(locale.getLanguage().isEmpty(), () -> "Locale language should be empty for tag '" + from + "'");
    }

    @ParameterizedTest(name = "[{index}] tag with whitespace=''{0}'' → expected Locale={1}")
    @MethodSource("whitespaceTagProvider")
    @DisplayName("toLocale trims surrounding whitespace before parsing")
    void toLocale_WhitespaceTag_ReturnsTrimmedLocale(Object from, Locale expected) {
        Locale actual = StringConversions.toLocale(from, mockConverter);
        assertEquals(expected, actual, () -> "Whitespace should be ignored for tag '" + from + "'");
    }

    @ParameterizedTest(name = "[{index}] non‑String input=''{0}'' → ClassCastException")
    @MethodSource("nonStringProvider")
    @DisplayName("toLocale throws ClassCastException for non‑String inputs")
    void toLocale_NonStringInput_ThrowsClassCastException(Object from) {
        assertThrows(ClassCastException.class, () -> StringConversions.toLocale(from, mockConverter), () -> "Expected ClassCastException for input: " + from);
    }
}
