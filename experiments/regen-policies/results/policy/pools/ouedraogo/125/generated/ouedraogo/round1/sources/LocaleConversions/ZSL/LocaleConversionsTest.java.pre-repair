package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Locale;
import java.util.Map;

/**
 * Unit tests for {@link LocaleConversions}.
 *
 * These tests exercise both conversion directions:
 *   * {@code toString} – Locale → BCP‑47 language tag
 *   * {@code toMap}   – Locale → Map with keys defined in {@link MapConversions}
 *
 * The {@code Converter} argument is not used by the implementation,
 * but a real instance is supplied to verify that the methods accept it
 * without throwing NPEs.
 */
public class LocaleConversionsTest {

    /** Helper to create a dummy Converter – the implementation does not depend on its behaviour. */
    private static Converter dummyConverter() {
        // ConverterOptions has a public no‑arg constructor according to the supplied API.
        return new Converter(new ConverterOptions());
    }

    /* *********************************************************************
     *                     toString() tests
     * *********************************************************************/

    @Test
    public void testToString_SimpleLanguage() {
        Locale locale = new Locale("en");
        String result = LocaleConversions.toString(locale, dummyConverter());

        // Locale.toLanguageTag() for a simple language is just the language code.
        assertEquals("en", result);
    }

    @Test
    public void testToString_LanguageAndCountry() {
        Locale locale = new Locale("en", "US");
        String result = LocaleConversions.toString(locale, dummyConverter());

        // Expected BCP‑47 tag: language-country
        assertEquals("en-US", result);
    }

    @Test
    public void testToString_FullLocale_WithScriptAndVariant() {
        // Build a locale with language, script, country and variant.
        Locale locale = new Locale.Builder()
                .setLanguage("sr")
                .setScript("Latn")
                .setRegion("RS")
                .setVariant("1994")
                .build();

        String result = LocaleConversions.toString(locale, dummyConverter());

        // Expected tag: sr-Latn-RS-1994
        assertEquals("sr-Latn-RS-1994", result);
    }

    @Test
    public void testToString_NullConverterDoesNotAffectResult() {
        Locale locale = new Locale("fr", "CA");
        // Pass null for the converter – implementation does not dereference it.
        String result = LocaleConversions.toString(locale, null);
        assertEquals("fr-CA", result);
    }

    /* *********************************************************************
     *                     toMap() tests
     * *********************************************************************/

    @Test
    public void testToMap_OnlyLanguage() {
        Locale locale = new Locale("de");
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocaleConversions.toMap(locale, dummyConverter());

        // Language must always be present.
        assertEquals(1, map.size());
        assertEquals("de", map.get(MapConversions.LANGUAGE));

        // No other keys should be present.
        assertFalse(map.containsKey(MapConversions.COUNTRY));
        assertFalse(map.containsKey(MapConversions.SCRIPT));
        assertFalse(map.containsKey(MapConversions.VARIANT));

        // Verify the concrete implementation is a CompactMap (insertion‑order).
        assertTrue(map instanceof CompactMap);
    }

    @Test
    public void testToMap_LanguageAndCountry() {
        Locale locale = new Locale("es", "MX");
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocaleConversions.toMap(locale, dummyConverter());

        assertEquals(2, map.size());
        assertEquals("es", map.get(MapConversions.LANGUAGE));
        assertEquals("MX", map.get(MapConversions.COUNTRY));

        assertFalse(map.containsKey(MapConversions.SCRIPT));
        assertFalse(map.containsKey(MapConversions.VARIANT));

        // Verify insertion order: LANGUAGE first, then COUNTRY.
        assertThat(map.keySet(), contains(MapConversions.LANGUAGE, MapConversions.COUNTRY));
    }

    @Test
    public void testToMap_LanguageScriptCountry() {
        Locale locale = new Locale.Builder()
                .setLanguage("zh")
                .setScript("Hans")
                .setRegion("CN")
                .build();

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocaleConversions.toMap(locale, dummyConverter());

        assertEquals(3, map.size());
        assertEquals("zh", map.get(MapConversions.LANGUAGE));
        assertEquals("CN", map.get(MapConversions.COUNTRY));
        assertEquals("Hans", map.get(MapConversions.SCRIPT));

        assertFalse(map.containsKey(MapConversions.VARIANT));

        // Expected order: LANGUAGE, COUNTRY, SCRIPT
        assertThat(map.keySet(), contains(MapConversions.LANGUAGE, MapConversions.COUNTRY, MapConversions.SCRIPT));
    }

    @Test
    public void testToMap_AllFieldsPresent() {
        Locale locale = new Locale.Builder()
                .setLanguage("sl")
                .setScript("Latn")
                .setRegion("SI")
                .setVariant("rozaj")
                .build();

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocaleConversions.toMap(locale, dummyConverter());

        assertEquals(4, map.size());
        assertEquals("sl", map.get(MapConversions.LANGUAGE));
        assertEquals("SI", map.get(MapConversions.COUNTRY));
        assertEquals("Latn", map.get(MapConversions.SCRIPT));
        assertEquals("rozaj", map.get(MapConversions.VARIANT));

        // Verify insertion order matches the order they were added in the code.
        assertThat(map.keySet(),
                contains(MapConversions.LANGUAGE,
                        MapConversions.COUNTRY,
                        MapConversions.SCRIPT,
                        MapConversions.VARIANT));
    }

    @Test
    public void testToMap_EmptyStringsAreIgnored() {
        // Locale with empty country, script and variant (they are "" internally)
        Locale locale = new Locale.Builder()
                .setLanguage("it")
                .build();

        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocaleConversions.toMap(locale, dummyConverter());

        // Only LANGUAGE should appear.
        assertEquals(1, map.size());
        assertEquals("it", map.get(MapConversions.LANGUAGE));
        assertFalse(map.containsKey(MapConversions.COUNTRY));
        assertFalse(map.containsKey(MapConversions.SCRIPT));
        assertFalse(map.containsKey(MapConversions.VARIANT));
    }

    @Test
    public void testToMap_NullConverterIsHandledGracefully() {
        Locale locale = new Locale("nl", "NL");
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) LocaleConversions.toMap(locale, null);

        // Behaviour should be identical to when a real Converter is supplied.
        assertEquals(2, map.size());
        assertEquals("nl", map.get(MapConversions.LANGUAGE));
        assertEquals("NL", map.get(MapConversions.COUNTRY));
    }

    /* *********************************************************************
     *                     Additional sanity checks
     * *********************************************************************/

    @Test
    public void testStringUtilitiesHasContentBehaviour() {
        // Directly verify the utility method used inside LocaleConversions.
        assertTrue(StringUtilities.hasContent("ABC"));
        assertFalse(StringUtilities.hasContent(""));
        assertFalse(StringUtilities.hasContent(null));
    }
}
