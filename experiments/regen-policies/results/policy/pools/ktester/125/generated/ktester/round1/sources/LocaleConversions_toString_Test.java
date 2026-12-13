package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Locale;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class LocaleConversions_toString_Test {

    /**
     * Converter instance – the method under test does not use it, but it must be supplied.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The tests do not require a real Converter instance; null is sufficient.
        // If a non‑null instance is needed for specific cases it is created locally in the provider.
        converter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – helps GC in large test suites.
        converter = null;
    }

    /**
     * Provides error‑handling cases from the JSON description.
     */
    private static Stream<Arguments> errorHandlingProvider() {
        return Stream.of(// Null source → NPE
        arguments(null, null, NullPointerException.class, "Passing a null 'from' argument should cause a NullPointerException when casting to Locale."), // Wrong type → ClassCastException
        arguments("not a locale", null, ClassCastException.class, "Passing an object that is not a Locale should trigger a ClassCastException during the cast."));
    }

    /**
     * Provides all successful conversion cases from the JSON description.
     */
//     private static Stream<Arguments> validLocaleProvider() {
//         // Helper converter – can be reused for all cases that need a non‑null instance.
//         Converter nonNullConverter = new Converter();
//         return Stream.of(// Simple locale with only language
//         arguments(Locale.ENGLISH, null, "en", "Simple locale with only language; toLanguageTag() should return the lower‑case language code."), // Locale with language and country
//         arguments(Locale.US, null, "en-US", "Locale with language and country; toLanguageTag() should combine them with a hyphen."), // Locale with language, script (Latin) and country
//         arguments(new Locale.Builder().setLanguage("sr").setScript("Latn").setRegion("RS").build(), null, "sr-Latn-RS", "Locale with language, script (Latin) and country; toLanguageTag() should include script before country."), // Locale with language, script, country, and variant
//         arguments(new Locale.Builder().setLanguage("zh").setScript("Hans").setRegion("CN").setVariant("POSIX").build(), null, "zh-Hans-CN-POSIX", "Locale with language, script, country, and variant; toString() should include all components in order."), // Non‑null converter (dummy) – method should ignore it
//         arguments(Locale.FRANCE, nonNullConverter, "fr-FR", "Converter argument is non‑null but unused; method should still return the correct language tag."), // Locale.ROOT – no language, country or variant
//         arguments(Locale.ROOT, null, "", "Locale.ROOT has no language, country, or variant; toString() should return an empty string."), // Empty language, non‑empty country
//         arguments(new Locale("", "US"), null, "und-US", "Locale with empty language and a country; toString() uses 'und' for undefined language."), // Language + variant only
//         arguments(new Locale("en", "", "POSIX"), null, "en-POSIX", "Locale with language and variant only; variant should be appended after the language."), // Builder with language and country only
//         arguments(new Locale.Builder().setLanguage("fr").setRegion("CA").build(), null, "fr-CA", "Locale built with language and country (region) only; should produce language‑country tag."), // Language + script only
//         arguments(new Locale.Builder().setLanguage("sr").setScript("Cyrl").build(), null, "sr-Cyrl", "Locale with language and script only; script appears after language."), // Language, script, empty region, variant
//         arguments(new Locale.Builder().setLanguage("en").setScript("Latn").setRegion("").setVariant("POSIX").build(), null, "en-Latn-POSIX", "Locale with language, script, empty region, and variant; empty region is omitted, leaving language‑script‑variant."), // Even when a non‑null Converter is supplied, the method ignores it
//         arguments(Locale.CANADA_FRENCH, nonNullConverter, "fr-CA", "Even when a non‑null Converter is supplied, the method ignores it and returns the correct language tag."));
//     }

    /**
     * Verify that a simple Locale is converted to its IETF BCP‑47 language tag.
     */
    @Test
    void toString_returnsLanguageTag_forSimpleLocale() {
        // given
        Locale locale = Locale.US;
        // when
        String result = LocaleConversions.toString(locale, converter);
        // then
        assertEquals("en-US", result, "Locale.US should be converted to the tag \"en-US\"");
    }

    /**
     * Verify that a Locale with language, script, country and variant yields the full tag.
     */
    @Test
    void toString_returnsFullTag_forComplexLocale() {
        // given – variant must be at least 5 characters to satisfy Locale.Builder validation
        Locale locale = new Locale.Builder().setLanguage("sr").setScript("Latn").setRegion("RS").setVariant(// valid variant (5 characters)
        "EUROX").build();
        // when
        String result = LocaleConversions.toString(locale, converter);
        // then
        assertEquals("sr-Latn-RS-EUROX", result);
    }

    /**
     * Verify that passing {@code null} as the source object results in a {@link NullPointerException}.
     * The method does not guard against null, so the exception is expected.
     */
    @Test
    void toString_throwsNPE_whenSourceIsNull() {
        // given
        Object nullLocale = null;
        // when / then
        assertThrows(NullPointerException.class, () -> LocaleConversions.toString(nullLocale, converter));
    }

    /**
     * All valid locale → language‑tag conversions.
     *
     * The {@code converter} argument may be {@code null} or a real instance;
     * the method under test ignores it.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("validLocaleProvider")
    void toString_validLocales(Locale locale, Converter conv, String expectedTag, String description) {
        // when
        String actual = LocaleConversions.toString(locale, conv);
        // then
        assertEquals(expectedTag, actual, description);
    }

    /**
     * Error handling – null source or wrong type.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("errorHandlingProvider")
    void toString_errorHandling(Object from, Converter conv, Class<? extends Throwable> expectedException, String description) {
        // when / then
        assertThrows(expectedException, () -> LocaleConversions.toString(from, conv), description);
    }

    /**
     * Verify that the {@code Converter} argument is ignored – any instance works.
     */
//     @Test
//     void toString_ignoresConverterArgument() {
//         // given
//         Locale locale = Locale.CANADA_FRENCH;
//         // a fresh instance
//         Converter dummyConverter = new Converter();
//         // when
//         String result = LocaleConversions.toString(locale, dummyConverter);
//         // then
//         assertEquals("fr-CA", result);
//     }
}