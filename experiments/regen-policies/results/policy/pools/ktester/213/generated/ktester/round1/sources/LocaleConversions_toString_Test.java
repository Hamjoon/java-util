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

@ExtendWith(MockitoExtension.class)
class LocaleConversions_toString_Test {

    /**
     * The {@code Converter} argument is not used by {@code LocaleConversions.toString},
     * but we provide a mock to satisfy the method signature and to demonstrate that
     * the implementation does not depend on it.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> validLocaleProvider() {
        return Stream.of(// Valid Locale conversion group
        Arguments.of(Locale.ENGLISH, "en", "Converts a simple Locale (English) to its language tag \"en\"."), Arguments.of(Locale.US, "en-US", "Converts a Locale with language and country (US) to the correct BCP‑47 tag."), Arguments.of(new Locale("fr", "CA", "POSIX"), "fr-CA-x-posix", "Converts a Locale with language, country, and variant to a language tag that includes the variant as a private use subtag."), Arguments.of(new Locale("zh", "CN", "#Hans"), "zh-CN-x-hans", "Ensures that a Locale with a script/variant that starts with ‘#’ is rendered correctly in the language tag."), // Locale with script subtag
        Arguments.of(new Locale.Builder().setLanguage("sr").setScript("Latn").build(), "sr-Latn", "A Locale that includes a script (Latin) should render the script subtag correctly in the BCP‑47 tag."), // Locale with script and region
        Arguments.of(Locale.forLanguageTag("zh-Hant-TW"), "zh-Hant-TW", "Locale created from a language tag containing script (Hant) and region (TW) should preserve both subtags."), // Locale with private‑use extension only
        Arguments.of(new Locale.Builder().setLanguage("en").setExtension('x', "abc").build(), "en-x-abc", "A Locale that defines only a private‑use extension should be rendered with the ‘x‑’ prefix."), // Locale.ROOT handling
        Arguments.of(Locale.ROOT, "", "Locale.ROOT has no language, script, or region; its language tag is the empty string."), // Locale with empty language but defined region
        Arguments.of(new Locale("", "US"), "und-US", "When language is empty, toLanguageTag uses the pseudo‑language 'und' (undefined) followed by the region."), // Deprecated language codes conversion
        Arguments.of(new Locale("iw"), "he", "Legacy ISO‑639 code 'iw' (Hebrew) is mapped to the modern code 'he' in the language tag."), Arguments.of(new Locale("in"), "id", "Legacy ISO‑639 code 'in' (Indonesian) is mapped to 'id'."), Arguments.of(new Locale("ji"), "yi", "Legacy ISO‑639 code 'ji' (Yiddish) is mapped to 'yi'."), // Converter argument ignored (non‑null)
        Arguments.of(Locale.CANADA_FRENCH, "fr-CA", "Even when a non‑null Converter instance is supplied, the method does not use it; the result must still be the Locale's language tag."));
    }

    private static Stream<Arguments> exceptionProvider() {
        return Stream.of(// Null input handling
        Arguments.of(null, NullPointerException.class, "Passing a null `from` argument should cause a NullPointerException because the method casts the value to Locale without a null‑check."), // Invalid type handling
        Arguments.of("not a locale", ClassCastException.class, "Supplying an object that is not a Locale (e.g., a String) should result in a ClassCastException when the cast is performed."));
    }

    @Test
    @DisplayName("toString returns correct language tag for Locale.US")
    void toString_WithStandardLocale_ReturnsLanguageTag() {
        // given
        // en_US
        Locale locale = Locale.US;
        // when
        String result = LocaleConversions.toString(locale, mockConverter);
        // then
        assertEquals("en-US", result, "Locale.US should be converted to the BCP‑47 language tag \"en-US\"");
    }

    @Test
    @DisplayName("toString returns language only when country is empty")
    void toString_WithLanguageOnlyLocale_ReturnsLanguageTag() {
        // given
        // French, no country
        Locale locale = new Locale("fr");
        // when
        String result = LocaleConversions.toString(locale, mockConverter);
        // then
        assertEquals("fr", result, "A locale with only language should be converted to its language tag");
    }

    @Test
    @DisplayName("toString includes country and variant when present")
    void toString_WithCountryAndVariant_ReturnsFullTag() {
        // given
        // en-GB-POSIX
        Locale locale = new Locale("en", "GB", "POSIX");
        // when
        String result = LocaleConversions.toString(locale, mockConverter);
        // then
        // The variant part is appended after the country according to Locale.toLanguageTag()
        assertEquals("en-GB-POSIX", result, "Locale with language, country and variant should include all parts in the tag");
    }

    @Test
    @DisplayName("toString throws NullPointerException when source is null")
    void toString_WithNullSource_ThrowsNPE() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> LocaleConversions.toString(nullSource, mockConverter), "Passing a null source should result in NullPointerException");
    }

    /**
     * Successful conversions – each argument consists of:
     * <ul>
     *   <li>the {@code from} object (a {@link Locale})</li>
     *   <li>the expected language tag string</li>
     *   <li>a description for readability</li>
     * </ul>
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("validLocaleProvider")
    void toString_ValidLocales_ReturnsExpectedTag(Object from, String expectedTag, String description) {
        // The converter argument is deliberately set to {@code null} for these cases,
        // because the method does not depend on it.
        String result = LocaleConversions.toString(from, null);
        assertEquals(expectedTag, result, description);
    }

    /**
     * Cases that should result in an exception – each argument consists of:
     * <ul>
     *   <li>the {@code from} object (may be {@code null} or of the wrong type)</li>
     *   <li>the expected exception class</li>
     *   <li>a description for readability</li>
     * </ul>
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("exceptionProvider")
    void toString_ExceptionScenarios_ThrowsExpected(Object from, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> LocaleConversions.toString(from, null), description);
    }

    /**
     * Additional test verifying that a non‑null {@link Converter} does not affect the outcome.
     * This test uses the {@code mockConverter} created by Mockito.
     */
    @Test
    @DisplayName("toString ignores a non‑null Converter argument")
    void toString_NonNullConverter_Ignored() {
        // given
        // fr_CA
        Locale locale = Locale.CANADA_FRENCH;
        // when
        String result = LocaleConversions.toString(locale, mockConverter);
        // then
        assertEquals("fr-CA", result, "Method must ignore the provided Converter and still return the correct language tag.");
    }
}
