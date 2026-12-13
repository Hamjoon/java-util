package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.util.Locale;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.COUNTRY;
import static com.cedarsoftware.util.convert.MapConversions.LANGUAGE;
import static com.cedarsoftware.util.convert.MapConversions.SCRIPT;
import static com.cedarsoftware.util.convert.MapConversions.VARIANT;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LocaleConversionsTest {

    /**
     * Helper method to create a dummy Converter instance.
     * The Converter is not used by LocaleConversions methods, but a non‑null value
     * satisfies the method signature.
     */
    private static Converter dummyConverter() {
        // ConverterOptions has a public no‑arg constructor according to the provided API.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToStringSimpleLanguageOnly() {
        Locale locale = new Locale("en"); // language only
        String result = LocaleConversions.toString(locale, dummyConverter());

        // Locale.toLanguageTag() for a language‑only locale is just the language code.
        assertEquals("en", result);
    }

    @Test
    public void testToStringWithCountryAndVariant() {
        Locale locale = new Locale("fr", "CA", "POSIX"); // language, country, variant
        String result = LocaleConversions.toString(locale, dummyConverter());

        // Expected language tag: language-country-variant (variant appears after a “-u-variant-”? Actually Locale.toLanguageTag adds variant after a dash)
        // Java's Locale.toLanguageTag() formats variant as a private use subtag prefixed by "x-". For simplicity we rely on the actual method.
        assertEquals(locale.toLanguageTag(), result);
    }

    @Test
    public void testToStringWithScript() {
        Locale locale = new Locale.Builder()
                .setLanguage("sr")
                .setScript("Latn")
                .setRegion("RS")
                .build(); // Serbian, Latin script, Serbia
        String result = LocaleConversions.toString(locale, dummyConverter());

        assertEquals(locale.toLanguageTag(), result);
        // The language tag should contain the script subtag.
        assertTrue(result.contains("-Latn-"));
    }

    @Test
    public void testToMapLanguageOnly() {
        Locale locale = new Locale("de"); // German, no country/script/variant
        Map<?, ?> map = LocaleConversions.toMap(locale, dummyConverter());

        assertTrue(map instanceof CompactLinkedMap);
        assertEquals(1, map.size());
        assertEquals("de", map.get(LANGUAGE));
        assertFalse(map.containsKey(COUNTRY));
        assertFalse(map.containsKey(SCRIPT));
        assertFalse(map.containsKey(VARIANT));
    }

    @Test
    public void testToMapWithCountry() {
        Locale locale = new Locale("es", "MX"); // Spanish, Mexico
        Map<?, ?> map = LocaleConversions.toMap(locale, dummyConverter());

        assertEquals(2, map.size());
        assertEquals("es", map.get(LANGUAGE));
        assertEquals("MX", map.get(COUNTRY));
        assertFalse(map.containsKey(SCRIPT));
        assertFalse(map.containsKey(VARIANT));
    }

    @Test
    public void testToMapWithScriptOnly() {
        Locale locale = new Locale.Builder()
                .setLanguage("zh")
                .setScript("Hans")
                .build(); // Chinese, Simplified script, no region
        Map<?, ?> map = LocaleConversions.toMap(locale, dummyConverter());

        assertEquals(2, map.size());
        assertEquals("zh", map.get(LANGUAGE));
        assertEquals("Hans", map.get(SCRIPT));
        assertFalse(map.containsKey(COUNTRY));
        assertFalse(map.containsKey(VARIANT));
    }

    @Test
    public void testToMapWithVariantOnly() {
        Locale locale = new Locale("en", "", "POSIX"); // English with variant only
        Map<?, ?> map = LocaleConversions.toMap(locale, dummyConverter());

        // Country is empty, script empty → should not appear.
        assertEquals(2, map.size());
        assertEquals("en", map.get(LANGUAGE));
        assertEquals("POSIX", map.get(VARIANT));
        assertFalse(map.containsKey(COUNTRY));
        assertFalse(map.containsKey(SCRIPT));
    }

    @Test
    public void testToMapAllFieldsPresent() {
        Locale locale = new Locale.Builder()
                .setLanguage("sl")
                .setScript("Latn")
                .setRegion("SI")
                .setVariant("rozaj")
                .build(); // Slovenian, Latin script, Slovenia, variant
        Map<?, ?> map = LocaleConversions.toMap(locale, dummyConverter());

        // All four keys should be present.
        assertEquals(4, map.size());
        assertEquals("sl", map.get(LANGUAGE));
        assertEquals("SI", map.get(COUNTRY));
        assertEquals("Latn", map.get(SCRIPT));
        assertEquals("rozaj", map.get(VARIANT));
    }

    @Test
    public void testToMapDoesNotIncludeEmptyValues() {
        // Create a locale where country and script are empty strings,
        // but language and variant are set.
        Locale locale = new Locale("pt", "", "BASIC");
        Map<?, ?> map = LocaleConversions.toMap(locale, dummyConverter());

        // Expect only language and variant entries.
        assertEquals(2, map.size());
        assertEquals("pt", map.get(LANGUAGE));
        assertEquals("BASIC", map.get(VARIANT));
        assertFalse(map.containsKey(COUNTRY));
        assertFalse(map.containsKey(SCRIPT));
    }

    @Test
    public void testMapValuesAreExactlyTheSameInstanceTypes() {
        Locale locale = new Locale.Builder()
                .setLanguage("en")
                .setRegion("GB")
                .setScript("Latn")
                .setVariant("POSIX")
                .build();
        Map<?, ?> map = LocaleConversions.toMap(locale, dummyConverter());

        // Verify that all values are of type String.
        for (Object value : map.values()) {
            assertTrue("Map value should be a String", value instanceof String);
        }
    }

    @Test
    public void testToStringAndToMapConsistency() {
        Locale locale = new Locale.Builder()
                .setLanguage("ru")
                .setScript("Cyrl")
                .setRegion("RU")
                .build();

        String tag = LocaleConversions.toString(locale, dummyConverter());
        Map<?, ?> map = LocaleConversions.toMap(locale, dummyConverter());

        // The language tag must contain language, script, and region.
        assertThat(tag, allOf(containsString("ru"), containsString("Cyrl"), containsString("RU")));

        // Map must contain corresponding entries.
        assertEquals("ru", map.get(LANGUAGE));
        assertEquals("RU", map.get(COUNTRY));
        assertEquals("Cyrl", map.get(SCRIPT));
        assertFalse(map.containsKey(VARIANT));
    }
}
