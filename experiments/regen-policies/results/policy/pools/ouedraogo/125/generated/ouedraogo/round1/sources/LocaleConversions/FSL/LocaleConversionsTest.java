package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.convert.LocaleConversions;
import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;

import java.util.Locale;
import java.util.Map;

import org.junit.Test;
import static org.junit.Assert.*;

public class LocaleConversionsTest {

    /** Helper to create a dummy Converter – the LocaleConversions methods never use it. */
    private static Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------
     *  Tests for toString(Object, Converter)
     * ------------------------------------------------- */

    @Test
    public void toString_simpleLanguage() {
        Locale locale = Locale.ENGLISH;               // "en"
        String tag = LocaleConversions.toString(locale, dummyConverter());
        assertEquals("en", tag);
    }

    @Test
    public void toString_languageAndCountry() {
        Locale locale = new Locale("en", "US");       // "en-US"
        String tag = LocaleConversions.toString(locale, dummyConverter());
        assertEquals("en-US", tag);
    }

    @Test
    public void toString_languageAndScript() {
        Locale locale = Locale.forLanguageTag("zh-Hant"); // "zh-Hant"
        String tag = LocaleConversions.toString(locale, dummyConverter());
        assertEquals("zh-Hant", tag);
    }

    @Test
    public void toString_fullLocale() {
        Locale locale = new Locale.Builder()
                .setLanguage("sr")
                .setScript("Latn")
                .setRegion("RS")
                .setVariant("EURO")
                .build();                               // "sr-Latn-RS-EURO"
        String tag = LocaleConversions.toString(locale, dummyConverter());
        assertEquals("sr-Latn-RS-EURO", tag);
    }

    @Test
    public void toString_rootLocale() {
        Locale locale = Locale.ROOT;                  // empty language tag
        String tag = LocaleConversions.toString(locale, dummyConverter());
        assertEquals("", tag);
    }

    /* -------------------------------------------------
     *  Tests for toMap(Object, Converter)
     * ------------------------------------------------- */

    @Test
    public void toMap_onlyLanguage() {
        Locale locale = Locale.FRENCH;               // language "fr"
        Map<?, ?> map = LocaleConversions.toMap(locale, dummyConverter());

        assertEquals(1, map.size());
        assertEquals("fr", map.get(MapConversions.LANGUAGE));
        assertFalse(map.containsKey(MapConversions.COUNTRY));
        assertFalse(map.containsKey(MapConversions.SCRIPT));
        assertFalse(map.containsKey(MapConversions.VARIANT));
    }

    @Test
    public void toMap_languageAndCountry() {
        Locale locale = new Locale("en", "GB");      // language "en", country "GB"
        Map<?, ?> map = LocaleConversions.toMap(locale, dummyConverter());

        assertEquals(2, map.size());
        assertEquals("en", map.get(MapConversions.LANGUAGE));
        assertEquals("GB", map.get(MapConversions.COUNTRY));
        assertFalse(map.containsKey(MapConversions.SCRIPT));
        assertFalse(map.containsKey(MapConversions.VARIANT));
    }

    @Test
    public void toMap_languageAndScript() {
        Locale locale = Locale.forLanguageTag("zh-Hant"); // language "zh", script "Hant"
        Map<?, ?> map = LocaleConversions.toMap(locale, dummyConverter());

        assertEquals(2, map.size());
        assertEquals("zh", map.get(MapConversions.LANGUAGE));
        assertEquals("Hant", map.get(MapConversions.SCRIPT));
        assertFalse(map.containsKey(MapConversions.COUNTRY));
        assertFalse(map.containsKey(MapConversions.VARIANT));
    }

    @Test
    public void toMap_languageAndVariant() {
        Locale locale = new Locale.Builder()
                .setLanguage("sl")
                .setVariant("rozaj")
                .build();                               // language "sl", variant "rozaj"
        Map<?, ?> map = LocaleConversions.toMap(locale, dummyConverter());

        assertEquals(2, map.size());
        assertEquals("sl", map.get(MapConversions.LANGUAGE));
        assertEquals("rozaj", map.get(MapConversions.VARIANT));
        assertFalse(map.containsKey(MapConversions.COUNTRY));
        assertFalse(map.containsKey(MapConversions.SCRIPT));
    }

    @Test
    public void toMap_allComponentsPresent() {
        Locale locale = new Locale.Builder()
                .setLanguage("sr")
                .setScript("Latn")
                .setRegion("RS")
                .setVariant("EURO")
                .build();                               // language, script, country, variant
        Map<?, ?> map = LocaleConversions.toMap(locale, dummyConverter());

        assertEquals(4, map.size());
        assertEquals("sr", map.get(MapConversions.LANGUAGE));
        assertEquals("RS", map.get(MapConversions.COUNTRY));
        assertEquals("Latn", map.get(MapConversions.SCRIPT));
        assertEquals("EURO", map.get(MapConversions.VARIANT));
    }

    @Test
    public void toMap_rootLocaleHasOnlyLanguageKeyWithEmptyValue() {
        Locale locale = Locale.ROOT;                  // all empty strings
        Map<?, ?> map = LocaleConversions.toMap(locale, dummyConverter());

        // LANGUAGE key is always added, even if empty.
        assertEquals(1, map.size());
        assertTrue(map.containsKey(MapConversions.LANGUAGE));
        assertEquals("", map.get(MapConversions.LANGUAGE));
        assertFalse(map.containsKey(MapConversions.COUNTRY));
        assertFalse(map.containsKey(MapConversions.SCRIPT));
        assertFalse(map.containsKey(MapConversions.VARIANT));
    }

    @Test
    public void toMap_usesCompactMapBuilderInsertionOrder() {
        // Verify that the map returned is indeed a CompactMap (insertion‑order preserving)
        Locale locale = new Locale.Builder()
                .setLanguage("de")
                .setCountry("DE")
                .setScript("Latn")
                .setVariant("1996")
                .build();

        Map<?, ?> map = LocaleConversions.toMap(locale, dummyConverter());

        // The builder used insertion order, so the iteration order should be LANGUAGE, COUNTRY, SCRIPT, VARIANT
        StringBuilder order = new StringBuilder();
        for (Object key : map.keySet()) {
            order.append(key).append('|');
        }
        assertEquals(
                MapConversions.LANGUAGE + "|" +
                MapConversions.COUNTRY + "|" +
                MapConversions.SCRIPT + "|" +
                MapConversions.VARIANT + "|",
                order.toString()
        );
        assertTrue(map instanceof CompactMap);
    }
}
