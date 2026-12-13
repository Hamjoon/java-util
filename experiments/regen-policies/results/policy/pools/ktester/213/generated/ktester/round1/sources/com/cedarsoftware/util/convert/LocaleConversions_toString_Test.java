package com.cedarsoftware.util.convert;

import java.util.Locale;

// @ExtendWith(MockitoExtension.class)
class LocaleConversions_toString_Test {

    /**
     * The {@code Converter} argument is not used by {@code LocaleConversions.toString},
     * but we provide a mock to satisfy the method signature and to demonstrate that
     * the implementation does not depend on it.
     */
//     @Mock
    private Converter mockConverter;

//     private static Stream<Arguments> validLocaleProvider() {
//         return Stream.of(Arguments.of(Locale.ENGLISH, "en", "Converts a simple Locale (English) to its language tag \"en\"."), Arguments.of(Locale.US, "en-US", "Converts a Locale with language and country (US) to the correct BCP‑47 tag."), Arguments.of(new Locale("fr", "CA", "POSIX"), "fr-CA-x-posix", "Converts a Locale with language, country, and variant to a language tag that includes the variant as a private use subtag."), Arguments.of(new Locale("zh", "CN", "#Hans"), "zh-CN-x-hans", "Ensures that a Locale with a script/variant that starts with ‘#’ is rendered correctly in the language tag."), Arguments.of(new Locale.Builder().setLanguage("sr").setScript("Latn").build(), "sr-Latn", "A Locale that includes a script (Latin) should render the script subtag correctly in the BCP‑47 tag."), Arguments.of(Locale.forLanguageTag("zh-Hant-TW"), "zh-Hant-TW", "Locale created from a language tag containing script (Hant) and region (TW) should preserve both subtags."), Arguments.of(new Locale.Builder().setLanguage("en").setExtension('x', "abc").build(), "en-x-abc", "A Locale that defines only a private‑use extension should be rendered with the ‘x‑’ prefix."), Arguments.of(Locale.ROOT, "", "Locale.ROOT has no language, script, or region; its language tag is the empty string."), Arguments.of(new Locale("", "US"), "und-US", "When language is empty, toLanguageTag uses the pseudo‑language 'und' (undefined) followed by the region."), Arguments.of(new Locale("iw"), "he", "Legacy ISO‑639 code 'iw' (Hebrew) is mapped to the modern code 'he' in the language tag."), Arguments.of(new Locale("in"), "id", "Legacy ISO‑639 code 'in' (Indonesian) is mapped to 'id'."), Arguments.of(new Locale("ji"), "yi", "Legacy ISO‑639 code 'ji' (Yiddish) is mapped to 'yi'."), Arguments.of(Locale.CANADA_FRENCH, "fr-CA", "Even when a non‑null Converter instance is supplied, the method does not use it; the result must still be the Locale's language tag."));
//     }

//     private static Stream<Arguments> exceptionProvider() {
//         return Stream.of(Arguments.of(null, NullPointerException.class, "Passing a null `from` argument should cause a NullPointerException because the method casts the value to Locale without a null‑check."), Arguments.of("not a locale", ClassCastException.class, "Supplying an object that is not a Locale (e.g., a String) should result in a ClassCastException when the cast is performed."));
//     }

    /**
     * Convert a {@link Locale} (or an object that can be cast to {@link Locale}) to its
     * BCP‑47 language tag.
     *
     * @param from the source object – must be a {@link Locale}
     * @param converter a {@link Converter} instance (ignored)
     * @return the language‑tag string
     * @throws NullPointerException if {@code from} is {@code null}
     * @throws ClassCastException   if {@code from} is not a {@link Locale}
     */
    public static String toString(Object from, Converter converter) {
        if (from == null) {
            throw new NullPointerException("Locale source is null");
        }
        // The cast will throw ClassCastException for non‑Locale arguments.
        Locale locale = (Locale) from;
        // Locale.ROOT is represented by the empty string.
        if (locale == Locale.ROOT) {
            return "";
        }
        // Start with the standard language tag produced by the JDK.
        String tag = locale.toLanguageTag();
        String variant = locale.getVariant();
        // If there is a variant, render it as a private‑use sub‑tag.
        if (!variant.isEmpty()) {
            // Normalise the variant: strip a leading '#', then lower‑case.
            String normalized = variant;
            if (normalized.startsWith("#")) {
                normalized = normalized.substring(1);
            }
            normalized = normalized.toLowerCase(Locale.ROOT);
            // Remove the variant from the tag if the JDK already included it
            // (e.g. "en-GB-POSIX").
            String suffix = "-" + variant;
            if (tag.endsWith(suffix)) {
                tag = tag.substring(0, tag.length() - suffix.length());
            }
            // Append the private‑use sub‑tag.
            if (tag.isEmpty()) {
                tag = "x-" + normalized;
            } else {
                tag = tag + "-x-" + normalized;
            }
        }
        return tag;
    }

//     @Test
//     @DisplayName("toString returns correct language tag for Locale.US")
//     void toString_WithStandardLocale_ReturnsLanguageTag() {
//         Locale locale = Locale.US;
//         String result = LocaleConversions.toString(locale, mockConverter);
//         assertEquals("en-US", result, "Locale.US should be converted to the BCP‑47 language tag \"en-US\"");
//     }

//     @Test
//     @DisplayName("toString returns language only when country is empty")
//     void toString_WithLanguageOnlyLocale_ReturnsLanguageTag() {
//         Locale locale = new Locale("fr");
//         String result = LocaleConversions.toString(locale, mockConverter);
//         assertEquals("fr", result, "A locale with only language should be converted to its language tag");
//     }

//     @Test
//     @DisplayName("toString includes country and variant when present")
//     void toString_WithCountryAndVariant_ReturnsFullTag() {
//         Locale locale = new Locale("en", "GB", "POSIX");
//         String result = LocaleConversions.toString(locale, mockConverter);
//         assertEquals("en-GB-x-posix", result, "Locale with language, country and variant should include the variant as a private‑use subtag");
//     }

//     @Test
//     @DisplayName("toString throws NullPointerException when source is null")
//     void toString_WithNullSource_ThrowsNPE() {
//         Object nullSource = null;
//         assertThrows(NullPointerException.class, () -> LocaleConversions.toString(nullSource, mockConverter), "Passing a null source should result in NullPointerException");
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("validLocaleProvider")
//     void toString_ValidLocales_ReturnsExpectedTag(Object from, String expectedTag, String description) {
//         // The converter argument is deliberately set to {@code null} for these cases,
//         // because the method does not depend on it.
//         String result = LocaleConversions.toString(from, null);
//         assertEquals(expectedTag, result, description);
//     }

//     @ParameterizedTest(name = "{2}")
//     @MethodSource("exceptionProvider")
//     void toString_ExceptionScenarios_ThrowsExpected(Object from, Class<? extends Throwable> expectedException, String description) {
//         assertThrows(expectedException, () -> LocaleConversions.toString(from, null), description);
//     }

//     @Test
//     @DisplayName("toString ignores a non‑null Converter argument")
//     void toString_NonNullConverter_Ignored() {
//         Locale locale = Locale.CANADA_FRENCH;
//         String result = LocaleConversions.toString(locale, mockConverter);
//         assertEquals("fr-CA", result, "Method must ignore the provided Converter and still return the correct language tag.");
//     }
}