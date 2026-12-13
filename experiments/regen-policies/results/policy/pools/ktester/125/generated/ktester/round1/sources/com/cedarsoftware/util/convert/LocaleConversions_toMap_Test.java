package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Locale;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocaleConversions_toMap_Test {

    /**
     * Shared Converter instance – the method under test does not use it, but we provide a real one
     *  to avoid dealing with nulls or mocks.
     */
    private static Converter sharedConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a Converter with default options.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        sharedConverter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the shared Converter reference.
        sharedConverter = null;
    }

    /**
     * Supplies the normal conversion test data.
     *
     * @return a stream of arguments: {@link Locale} and the expected map content
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideLocalesForNormalConversion() {
        return Stream.of(// All components present
        org.junit.jupiter.params.provider.Arguments.of(new Locale.Builder().setLanguage("en").setRegion("US").setScript("Latn").setVariant("POSIX").build(), Map.of(LANGUAGE, "en", COUNTRY, "US", SCRIPT, "Latn", VARIANT, "POSIX")), // Only language
        org.junit.jupiter.params.provider.Arguments.of(new Locale("en"), Map.of(LANGUAGE, "en")), // Language + country
        org.junit.jupiter.params.provider.Arguments.of(new Locale("en", "GB"), Map.of(LANGUAGE, "en", COUNTRY, "GB")), // Language + script
        org.junit.jupiter.params.provider.Arguments.of(new Locale.Builder().setLanguage("fr").setScript("Latn").build(), Map.of(LANGUAGE, "fr", SCRIPT, "Latn")), // Language + variant
        org.junit.jupiter.params.provider.Arguments.of(new Locale.Builder().setLanguage("de").setVariant("1901").build(), Map.of(LANGUAGE, "de", VARIANT, "1901")), // Language + country + script
        org.junit.jupiter.params.provider.Arguments.of(new Locale.Builder().setLanguage("es").setRegion("MX").setScript("Latn").build(), Map.of(LANGUAGE, "es", COUNTRY, "MX", SCRIPT, "Latn")), // Language + country + variant
        org.junit.jupiter.params.provider.Arguments.of(new Locale.Builder().setLanguage("pt").setRegion("BR").setVariant("1990").build(), Map.of(LANGUAGE, "pt", COUNTRY, "BR", VARIANT, "1990")), // Language + script + variant
        org.junit.jupiter.params.provider.Arguments.of(new Locale.Builder().setLanguage("ja").setScript("Jpan").setVariant("JP").build(), Map.of(LANGUAGE, "ja", SCRIPT, "Jpan", VARIANT, "JP")), // Empty optional fields (empty strings) – only language should appear
        org.junit.jupiter.params.provider.Arguments.of(new Locale.Builder().setLanguage("zh").setRegion("").setScript("").setVariant("").build(), Map.of(LANGUAGE, "zh")));
    }

    private static Stream<Object> provideInvalidSources() {
        return Stream.of(new Object(), "just a string", Integer.valueOf(42));
    }

    @Test
    void toMap_languageOnly() {
        // language = "en", no country/script/variant
        Locale locale = new Locale("en");
        Map<?, ?> result = LocaleConversions.toMap(locale, sharedConverter);
        assertEquals(1, result.size(), "Map should contain only the language entry");
        assertEquals("en", result.get(LANGUAGE), "Language should be present");
        assertFalse(result.containsKey(COUNTRY), "Country should not be present");
        assertFalse(result.containsKey(SCRIPT), "Script should not be present");
        assertFalse(result.containsKey(VARIANT), "Variant should not be present");
    }

    @Test
    void toMap_languageAndCountry() {
        // language = "en", country = "US"
        Locale locale = new Locale("en", "US");
        Map<?, ?> result = LocaleConversions.toMap(locale, sharedConverter);
        assertEquals(2, result.size(), "Map should contain language and country");
        assertEquals("en", result.get(LANGUAGE));
        assertEquals("US", result.get(COUNTRY));
        assertFalse(result.containsKey(SCRIPT));
        assertFalse(result.containsKey(VARIANT));
    }

    @Test
    void toMap_languageAndScript() {
        Locale locale = new Locale.Builder().setLanguage("sr").setScript("Latn").build();
        Map<?, ?> result = LocaleConversions.toMap(locale, sharedConverter);
        assertEquals(2, result.size(), "Map should contain language and script");
        assertEquals("sr", result.get(LANGUAGE));
        assertEquals("Latn", result.get(SCRIPT));
        assertFalse(result.containsKey(COUNTRY));
        assertFalse(result.containsKey(VARIANT));
    }

    @Test
    void toMap_languageCountryVariant() {
        // language, country, variant
        Locale locale = new Locale("en", "GB", "POSIX");
        Map<?, ?> result = LocaleConversions.toMap(locale, sharedConverter);
        assertEquals(3, result.size(), "Map should contain language, country and variant");
        assertEquals("en", result.get(LANGUAGE));
        assertEquals("GB", result.get(COUNTRY));
        assertEquals("POSIX", result.get(VARIANT));
        assertFalse(result.containsKey(SCRIPT));
    }

    @Test
    void toMap_allFields() {
        Locale locale = new Locale.Builder().setLanguage("zh").setRegion("CN").setScript("Hans").setVariant("POSIX").build();
        Map<?, ?> result = LocaleConversions.toMap(locale, sharedConverter);
        assertEquals(4, result.size(), "Map should contain all four keys");
        assertEquals("zh", result.get(LANGUAGE));
        assertEquals("CN", result.get(COUNTRY));
        assertEquals("Hans", result.get(SCRIPT));
        assertEquals("POSIX", result.get(VARIANT));
    }

    /**
     * Tests that {@code LocaleConversions.toMap} correctly extracts the non‑empty
     * components of a {@link Locale} into a map.  The test data mirrors the JSON
     * cases under the group {@code "LocaleConversions.toMap"}.
     *
     * @param locale   the source Locale instance
     * @param expected a map containing the expected key/value pairs
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideLocalesForNormalConversion")
    void toMap_normalConversions(Locale locale, Map<String, String> expected) {
        // Act
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) LocaleConversions.toMap(locale, sharedConverter);
        // Assert size
        assertEquals(expected.size(), result.size(), "Result map size should match expected size");
        // Assert each expected entry
        expected.forEach((key, value) -> assertEquals(value, result.get(key), () -> "Expected key '" + key + "' to have value '" + value + "'"));
    }

    @Test
    void toMap_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> LocaleConversions.toMap(null, sharedConverter), "Calling toMap with a null source should throw NullPointerException");
    }

    @ParameterizedTest(name = "{index}: source={0}")
    @MethodSource("provideInvalidSources")
    void toMap_invalidSource_throwsClassCastException(Object invalidSource) {
        assertThrows(ClassCastException.class, () -> LocaleConversions.toMap(invalidSource, sharedConverter), "Calling toMap with an invalid source type should throw ClassCastException");
    }
}
