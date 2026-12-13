package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Locale;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocaleConversions_toMap_Test {

    @Mock
    private Converter // not used by the method but required by the signature
    converter;

    private static Stream<Arguments> countryHandlingProvider() {
        return Stream.of(// non‑empty country
        Arguments.of(new Locale("en", "US"), 2, "US"), // empty country – should be omitted
        Arguments.of(new Locale("en", ""), 1, null));
    }

    private static Stream<Arguments> languageHandlingProvider() {
        return Stream.of(// language only
        Arguments.of(new Locale("fr", ""), 1, "fr", null), // empty language but non‑empty country
        Arguments.of(new Locale("", "US"), 2, "", "US"));
    }

    private static Stream<Arguments> scriptHandlingProvider() {
        return Stream.of(// language tag with script component
        Arguments.of(Locale.forLanguageTag("zh-Hant"), 2, "Hant"));
    }

    private static Stream<Arguments> variantHandlingProvider() {
        return Stream.of(// variant via constructor (already covered elsewhere but kept for completeness)
        Arguments.of(new Locale("en", "", "POSIX"), 2, "POSIX"), // variant via Builder
        Arguments.of(new Locale.Builder().setLanguage("de").setVariant("1996").build(), 2, "1996"));
    }

    @Test
    void toMap_WithOnlyLanguage_ShouldContainOnlyLanguageKey() {
        // given
        // language only
        Locale locale = new Locale("en");
        // when
        Map<?, ?> result = LocaleConversions.toMap(locale, converter);
        // then
        assertNotNull(result);
        assertEquals(1, result.size(), "Map should contain only the language entry");
        assertEquals("en", result.get(LANGUAGE));
        assertFalse(result.containsKey(COUNTRY));
        assertFalse(result.containsKey(SCRIPT));
        assertFalse(result.containsKey(VARIANT));
    }

    @Test
    void toMap_WithLanguageAndCountry_ShouldContainLanguageAndCountry() {
        // given
        // language + country
        Locale locale = new Locale("en", "US");
        // when
        Map<?, ?> result = LocaleConversions.toMap(locale, converter);
        // then
        assertEquals(2, result.size());
        assertEquals("en", result.get(LANGUAGE));
        assertEquals("US", result.get(COUNTRY));
        assertFalse(result.containsKey(SCRIPT));
        assertFalse(result.containsKey(VARIANT));
    }

    @Test
    void toMap_WithLanguageAndScript_ShouldContainLanguageAndScript() {
        // given
        Locale locale = new Locale.Builder().setLanguage("sr").setScript("Latn").// Serbian in Latin script, no country
        build();
        // when
        Map<?, ?> result = LocaleConversions.toMap(locale, converter);
        // then
        assertEquals(2, result.size());
        assertEquals("sr", result.get(LANGUAGE));
        assertEquals("Latn", result.get(SCRIPT));
        assertFalse(result.containsKey(COUNTRY));
        assertFalse(result.containsKey(VARIANT));
    }

    @Test
    void toMap_WithLanguageAndVariant_ShouldContainLanguageAndVariant() {
        // given
        // language + variant
        Locale locale = new Locale("en", "", "POSIX");
        // when
        Map<?, ?> result = LocaleConversions.toMap(locale, converter);
        // then
        assertEquals(2, result.size());
        assertEquals("en", result.get(LANGUAGE));
        assertEquals("POSIX", result.get(VARIANT));
        assertFalse(result.containsKey(COUNTRY));
        assertFalse(result.containsKey(SCRIPT));
    }

    @Test
    void toMap_WithAllFields_ShouldContainAllNonEmptyEntries() {
        // given
        Locale locale = new Locale.Builder().setLanguage("zh").setRegion("CN").setScript("Hans").setVariant("POSIX").build();
        // when
        Map<?, ?> result = LocaleConversions.toMap(locale, converter);
        // then
        assertEquals(4, result.size());
        assertEquals("zh", result.get(LANGUAGE));
        assertEquals("CN", result.get(COUNTRY));
        assertEquals("Hans", result.get(SCRIPT));
        assertEquals("POSIX", result.get(VARIANT));
    }

    @Test
    void toMap_WithEmptyCountryAndScript_ShouldIgnoreEmptyValues() {
        // given
        Locale locale = new Locale.Builder().setLanguage("fr").setRegion(// empty country
        "").setScript(// empty script
        "").build();
        // when
        Map<?, ?> result = LocaleConversions.toMap(locale, converter);
        // then
        // Only language should be present because empty strings are ignored by StringUtilities.hasContent
        assertEquals(1, result.size());
        assertEquals("fr", result.get(LANGUAGE));
        assertFalse(result.containsKey(COUNTRY));
        assertFalse(result.containsKey(SCRIPT));
        assertFalse(result.containsKey(VARIANT));
    }

    /**
     * Country handling **
     */
    @ParameterizedTest(name = "{index}: locale={0}")
    @MethodSource("countryHandlingProvider")
    void toMap_CountryHandling(Locale locale, int expectedSize, String expectedCountry) {
        Map<?, ?> result = LocaleConversions.toMap(locale, converter);
        assertEquals(expectedSize, result.size(), "Map size should match expected number of entries");
        assertEquals(locale.getLanguage(), result.get(LANGUAGE));
        if (expectedCountry != null) {
            assertEquals(expectedCountry, result.get(COUNTRY));
        } else {
            assertFalse(result.containsKey(COUNTRY));
        }
        assertFalse(result.containsKey(SCRIPT));
        assertFalse(result.containsKey(VARIANT));
    }

    /**
     * Language handling **
     */
    @ParameterizedTest(name = "{index}: locale={0}")
    @MethodSource("languageHandlingProvider")
    void toMap_LanguageHandling(Locale locale, int expectedSize, String expectedLanguage, String expectedCountry) {
        Map<?, ?> result = LocaleConversions.toMap(locale, converter);
        assertEquals(expectedSize, result.size(), "Map size should match expected number of entries");
        assertEquals(expectedLanguage, result.get(LANGUAGE));
        if (expectedCountry != null) {
            assertEquals(expectedCountry, result.get(COUNTRY));
        } else {
            assertFalse(result.containsKey(COUNTRY));
        }
        assertFalse(result.containsKey(SCRIPT));
        assertFalse(result.containsKey(VARIANT));
    }

    /**
     * Script handling **
     */
    @ParameterizedTest(name = "{index}: locale={0}")
    @MethodSource("scriptHandlingProvider")
    void toMap_ScriptHandling(Locale locale, int expectedSize, String expectedScript) {
        Map<?, ?> result = LocaleConversions.toMap(locale, converter);
        assertEquals(expectedSize, result.size(), "Map size should match expected number of entries");
        assertEquals(locale.getLanguage(), result.get(LANGUAGE));
        assertEquals(expectedScript, result.get(SCRIPT));
        assertFalse(result.containsKey(COUNTRY));
        assertFalse(result.containsKey(VARIANT));
    }

    /**
     * Variant handling **
     */
    @ParameterizedTest(name = "{index}: locale={0}")
    @MethodSource("variantHandlingProvider")
    void toMap_VariantHandling(Locale locale, int expectedSize, String expectedVariant) {
        Map<?, ?> result = LocaleConversions.toMap(locale, converter);
        assertEquals(expectedSize, result.size(), "Map size should match expected number of entries");
        assertEquals(locale.getLanguage(), result.get(LANGUAGE));
        assertEquals(expectedVariant, result.get(VARIANT));
        assertFalse(result.containsKey(COUNTRY));
        assertFalse(result.containsKey(SCRIPT));
    }

    /**
     * Null source handling **
     */
    @Test
    void toMap_NullSource_ShouldThrowNullPointerException() {
        assertThrows(NullPointerException.class, () -> LocaleConversions.toMap(null, converter), "Passing null as the source should result in NPE");
    }

    /**
     * Invalid source type handling **
     */
    @Test
    void toMap_InvalidSourceType_ShouldThrowClassCastException() {
        Object notALocale = "not a locale";
        assertThrows(ClassCastException.class, () -> LocaleConversions.toMap(notALocale, converter), "Passing a non‑Locale object should cause a ClassCastException");
    }

    /**
     * Converter argument ignored **
     */
    @Test
    void toMap_NonNullConverter_IgnoredByMethod() {
        // given a non‑null stub Converter (using the mock created by Mockito)
        Locale locale = new Locale("es", "MX");
        // when
        Map<?, ?> result = LocaleConversions.toMap(locale, converter);
        // then – same expectations as when a null converter is used
        assertEquals(2, result.size());
        assertEquals("es", result.get(LANGUAGE));
        assertEquals("MX", result.get(COUNTRY));
        assertFalse(result.containsKey(SCRIPT));
        assertFalse(result.containsKey(VARIANT));
    }
}
