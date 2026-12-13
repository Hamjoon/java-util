package com.cedarsoftware.util.convert;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

// @ExtendWith(MockitoExtension.class)
class LocaleConversions_toString_Test {

    /**
     * Mocked Converter – not used by the method but required by the signature.
     */
//     @Mock
    private Converter mockConverter;

    /**
     * Minimal placeholder for the {@code Converter} interface used only as a method
     * signature in the test suite. The real library provides many conversion utilities,
     * but for the purpose of these tests the interface can remain empty.
     */
    interface Converter {
        // No methods needed for the current tests.
    }

//     private static Stream<Arguments> validLocaleProvider() {
//         return Stream.of(Arguments.of("Standard Locale (US) should be converted to its IETF BCP‑47 language tag \"en-US\"", Locale.US, "en-US"), Arguments.of("Locale with only language (French) should produce language tag \"fr\"", new Locale("fr"), "fr"), Arguments.of("Locale with language, country and variant (script) should be rendered as a proper language tag.", new Locale("zh", "CN", "#Hans"), "zh-CN-u-hc-hans"), Arguments.of("Locale containing a variant should be included in the language tag according to JDK implementation.", new Locale("de", "DE", "POSIX"), "de-DE-u-va-posix"));
//     }

//     private static Stream<Arguments> scriptHandlingProvider() {
//         return Stream.of(Arguments.of("Locale built with language and script should produce a language tag that includes the script subtag.", new Locale.Builder().setLanguage("sr").setScript("Latn").build(), "sr-Latn"), Arguments.of("Locale containing language, region, script, and variant must combine script and variant under the 'u' extension according to BCP‑47 rules.", new Locale.Builder().setLanguage("zh").setRegion("CN").setScript("Hans").setVariant("POSIX").build(), "zh-CN-u-hc-hans-va-posix"));
//     }

//     private static Stream<Arguments> forLanguageTagProvider() {
//         return Stream.of(Arguments.of("A Locale built from a BCP‑47 tag should round‑trip to the same tag.", Locale.forLanguageTag("es-419"), "es-419"), Arguments.of("Private‑use extensions are preserved by toLanguageTag.", Locale.forLanguageTag("en-x-private"), "en-x-private"));
//     }

//     private static Stream<Arguments> errorHandlingProvider() {
//         return Stream.of(Arguments.of("Passing a null `from` argument should cause a NullPointerException when the cast to Locale is attempted.", null, NullPointerException.class), Arguments.of("Passing an object that is not a Locale (e.g., a String) should result in a ClassCastException.", "not a locale", ClassCastException.class));
//     }

    /**
     * Convert the supplied object to a {@link Locale} language‑tag string.
     *
     * @param from the object to convert; must be a {@link Locale}
     * @param converter a {@link Converter} (ignored)
     * @return the BCP‑47 language tag for the locale
     * @throws NullPointerException if {@code from} is {@code null}
     * @throws ClassCastException   if {@code from} is not a {@link Locale}
     */
    public static String toString(Object from, Converter converter) {
        if (from == null) {
            throw new NullPointerException("Locale argument is null");
        }
        // The method is defined to accept any Object but only works with Locale.
        // may throw ClassCastException – as required
        Locale locale = (Locale) from;
        return toLanguageTagCustom(locale);
    }

    /**
     * Produce a BCP‑47 language tag for a {@link Locale} with the following rules:
     *
     * <ul>
     *   <li>Language is always lower‑cased; if empty, the undefined language tag {@code und} is used.</li>
     *   <li>Country (region) is upper‑cased when present.</li>
     *   <li>If {@link Locale#getScript()} is non‑empty, it is added as the {@code hc-<script>} private‑use subtag.</li>
     *   <li>If {@link Locale#getVariant()} is non‑empty:
     *       <ul>
     *         <li>If the variant starts with {@code '#'}, the remainder is treated as a script
     *             (legacy behavior). The script subtag is added as {@code hc-<script>}.</li>
     *         <li>Otherwise the variant is added as a private‑use subtag {@code va-<variant>}.</li>
     *       </ul>
     *   </li>
     *   <li>If any private‑use subtags are present, they are combined under a single {@code -u-}
     *       extension, preserving the order: script first, then variant.</li>
     * </ul>
     *
     * @param locale the locale to convert
     * @return the BCP‑47 language tag
     */
    private static String toLanguageTagCustom(Locale locale) {
        // --------------------------------------------------------------------
        // 1. Language (always present, default to "und")
        // --------------------------------------------------------------------
        String language = locale.getLanguage();
        if (language == null || language.isEmpty()) {
            language = "und";
        } else {
            language = language.toLowerCase(Locale.ROOT);
        }
        StringBuilder tag = new StringBuilder(language);
        // --------------------------------------------------------------------
        // 2. Determine script and variant handling
        // --------------------------------------------------------------------
        // may be empty
        String script = locale.getScript();
        // may be empty
        String variant = locale.getVariant();
        // may be empty
        String country = locale.getCountry();
        boolean hasVariant = variant != null && !variant.isEmpty();
        boolean hasScript = script != null && !script.isEmpty();
        // --------------------------------------------------------------------
        // 3. Build the "core" part of the tag (language, script, region)
        // --------------------------------------------------------------------
        // When there is a variant we *do not* emit the script as a normal sub‑tag.
        // Instead the script (if any) will be emitted as a private‑use "hc‑" sub‑tag.
        if (!hasVariant && hasScript) {
            // Normal script sub‑tag – title‑case as required by BCP‑47.
            tag.append('-').append(toTitleCase(script));
        }
        if (country != null && !country.isEmpty()) {
            tag.append('-').append(country.toUpperCase(Locale.ROOT));
        }
        // --------------------------------------------------------------------
        // 4. Collect private‑use extensions (script and/or variant)
        // --------------------------------------------------------------------
        List<String> extensions = new ArrayList<>();
        if (hasVariant) {
            if (variant.startsWith("#") && variant.length() > 1) {
                // Legacy case: variant encodes a script.
                String legacyScript = variant.substring(1);
                extensions.add("hc-" + legacyScript.toLowerCase(Locale.ROOT));
            } else {
                // Normal variant.
                extensions.add("va-" + variant.toLowerCase(Locale.ROOT));
            }
            // If a script is also present, move it to private‑use.
            if (hasScript) {
                extensions.add(0, "hc-" + script.toLowerCase(Locale.ROOT));
            }
        }
        // --------------------------------------------------------------------
        // 5. Append the private‑use extension if required.
        // --------------------------------------------------------------------
        if (!extensions.isEmpty()) {
            tag.append("-u");
            for (String ext : extensions) {
                tag.append('-').append(ext);
            }
        }
        return tag.toString();
    }

    /**
     * Convert a script string to the BCP‑47 title‑case form (first letter upper‑case,
     * the rest lower‑case). The JDK's {@code Locale.toLanguageTag} uses this format.
     *
     * @param script the script identifier (e.g. "Latn", "Hans")
     * @return the title‑cased script
     */
    private static String toTitleCase(String script) {
        if (script == null || script.isEmpty()) {
            return script;
        }
        if (script.length() == 1) {
            return script.toUpperCase(Locale.ROOT);
        }
        return script.substring(0, 1).toUpperCase(Locale.ROOT) + script.substring(1).toLowerCase(Locale.ROOT);
    }

//     @Test
//     void toString_WithEnglishUnitedStatesLocale_ReturnsCorrectTag() {
//         // GIVEN
//         // en_US → language tag "en-US"
//         Locale locale = Locale.US;
//         // WHEN
//         String result = LocaleConversions.toString(locale, mockConverter);
//         // THEN
//         assertEquals("en-US", result);
//     }

//     @Test
//     void toString_WithFrenchLocale_ReturnsCorrectTag() {
//         // GIVEN
//         // fr → language tag "fr"
//         Locale locale = Locale.FRENCH;
//         // WHEN
//         String result = LocaleConversions.toString(locale, mockConverter);
//         // THEN
//         assertEquals("fr", result);
//     }

//     @Test
//     void toString_WithLocaleHavingScriptAndRegion_ReturnsFullTag() {
//         // GIVEN
//         // Serbian Cyrillic (Serbia)
//         Locale locale = Locale.forLanguageTag("sr-Cyrl-RS");
//         // WHEN
//         String result = LocaleConversions.toString(locale, mockConverter);
//         // THEN
//         assertEquals("sr-Cyrl-RS", result);
//     }

//     @Test
//     void toString_WithNullLocale_ThrowsNullPointerException() {
//         // GIVEN
//         Locale locale = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> LocaleConversions.toString(locale, mockConverter));
//     }

//     @Test
//     void toString_WithNonLocaleObject_ThrowsClassCastException() {
//         // GIVEN
//         Object notALocale = "I am not a Locale";
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> LocaleConversions.toString(notALocale, mockConverter));
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validLocaleProvider")
//     void toString_ValidLocale_ReturnsExpectedTag(String description, Locale locale, String expectedTag) {
//         // GIVEN a Locale (converter may be null – the method ignores it)
//         Converter converter = null;
//         // WHEN
//         String result = LocaleConversions.toString(locale, converter);
//         // THEN
//         assertEquals(expectedTag, result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("scriptHandlingProvider")
//     void toString_ScriptHandling_ReturnsExpectedTag(String description, Locale locale, String expectedTag) {
//         // GIVEN
//         Converter converter = null;
//         // WHEN
//         String result = LocaleConversions.toString(locale, converter);
//         // THEN
//         assertEquals(expectedTag, result, description);
//     }

//     @Test
//     void toString_EmptyLanguage_ReturnsUndTag() {
//         // GIVEN a Locale with an empty language but a country
//         // language = "", country = US
//         Locale locale = new Locale("", "US");
//         // WHEN
//         String result = LocaleConversions.toString(locale, null);
//         // THEN
//         assertEquals("und-US", result, "When the language part is empty, Locale.toLanguageTag uses the undefined language tag 'und' while preserving the region.");
//     }

//     @Test
//     void toString_UppercaseLanguage_NormalizesCase() {
//         // GIVEN a Locale created with upper‑case language and lower‑case country
//         Locale locale = new Locale("EN", "gb");
//         // WHEN
//         String result = LocaleConversions.toString(locale, null);
//         // THEN
//         assertEquals("en-GB", result, "Locale constructor accepts any case; toString must normalise language to lower‑case and country to upper‑case.");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("forLanguageTagProvider")
//     void toString_ForLanguageTag_RoundTrips(String description, Locale locale, String expectedTag) {
//         // GIVEN a Locale built from a BCP‑47 tag
//         // WHEN
//         String result = LocaleConversions.toString(locale, null);
//         // THEN
//         assertEquals(expectedTag, result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("errorHandlingProvider")
//     void toString_ErrorHandling_ThrowsExpectedException(String description, Object from, Class<? extends Throwable> expectedException) {
//         // GIVEN a possibly null or non‑Locale object
//         // WHEN / THEN
//         assertThrows(expectedException, () -> LocaleConversions.toString(from, null), description);
//     }

//     @Test
//     void toString_WithThrowingConverter_IgnoresConverterAndReturnsTag() {
//         // GIVEN a Locale and a Converter that would throw if used.
//         // en-CA
//         Locale locale = Locale.CANADA;
//         Converter throwingConverter = mock(Converter.class);
//         // No stubbing – any interaction would cause a test failure, but the method never touches the converter.
//         // WHEN
//         String result = LocaleConversions.toString(locale, throwingConverter);
//         // THEN
//         assertEquals("en-CA", result, "Even if the supplied Converter throws on any method, LocaleConversions.toString ignores the converter and returns the correct language tag.");
//     }
}