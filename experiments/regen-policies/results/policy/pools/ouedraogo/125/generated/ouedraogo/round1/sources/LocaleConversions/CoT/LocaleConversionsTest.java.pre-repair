package com.cedarsoftware.util.convert;

// ---------------------------------------------------------------------------
// Test class for com.cedarsoftware.util.convert.LocaleConversions
// ---------------------------------------------------------------------------

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.Locale;
import java.util.Map;

public class LocaleConversionsTest {

    /**
     * Helper method that creates a dummy {@link Converter}.  The {@code Converter}
     * instance is not used by {@code LocaleConversions} (the methods ignore it),
     * but the signature requires a non‑null argument.
     */
    private Converter dummyConverter() {
        return new Converter(new ConverterOptions());
    }

    // -----------------------------------------------------------------------
    //  PUBLIC METHODS OF LocaleConversions (extracted)
    // -----------------------------------------------------------------------
    //   static String toString(Object from, Converter converter)
    //   static Map<?,?> toMap(Object from, Converter converter)
    // -----------------------------------------------------------------------

    // --------------------------- toString() tests -------------------------

    @Test
    public void testToStringBasicLocale() {
        Locale locale = Locale.US;                    // en_US
        String tag = LocaleConversions.toString(locale, dummyConverter());
        assertEquals("en-US", tag);
    }

    @Test
    public void testToStringWithScriptAndRegion() {
        // sr-Latn-RS has language, script and region
        Locale locale = Locale.forLanguageTag("sr-Latn-RS");
        String tag = LocaleConversions.toString(locale, dummyConverter());
        assertEquals("sr-Latn-RS", tag);
    }

    @Test
    public void testToStringWithEmptyLanguage() {
        Locale locale = new Locale("", "US");          // language empty, country US
        String tag = LocaleConversions.toString(locale, dummyConverter());
        // According to Locale.toLanguageTag(), an empty language becomes "und"
        assertEquals("und-US", tag);
    }

    @Test
    public void testToStringNullLocaleThrowsNPE() {
        try {
            LocaleConversions.toString(null, dummyConverter());
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testToStringInvalidObjectThrowsClassCastException() {
        try {
            LocaleConversions.toString("not a locale", dummyConverter());
            fail("Expected ClassCastException when source is not a Locale");
        } catch (ClassCastException expected) {
            // expected
        }
    }

    // --------------------------- toMap() tests ---------------------------

    @Test
    public void testToMapAllFieldsPresent() {
        Locale locale = new Locale.Builder()
                .setLanguage("en")
                .setRegion("GB")
                .setScript("Latn")
                .setVariant("POSIX")
                .build();

        Map<?, ?> map = LocaleConversions.toMap(locale, dummyConverter());

        assertThat(map, aMapWithSize(4));
        assertEquals("en",    map.get(MapConversions.LANGUAGE));
        assertEquals("GB",    map.get(MapConversions.COUNTRY));
        assertEquals("Latn",  map.get(MapConversions.SCRIPT));
        assertEquals("POSIX", map.get(MapConversions.VARIANT));
    }

    @Test
    public void testToMapOnlyLanguage() {
        Locale locale = new Locale("fr");            // French, no other fields
        Map<?, ?> map = LocaleConversions.toMap(locale, dummyConverter());

        assertThat(map, aMapWithSize(1));
        assertEquals("fr", map.get(MapConversions.LANGUAGE));
        assertNull(map.get(MapConversions.COUNTRY));
        assertNull(map.get(MapConversions.SCRIPT));
        assertNull(map.get(MapConversions.VARIANT));
    }

    @Test
    public void testToMapEmptyCountryAndVariantOnly() {
        // Country empty, variant non‑empty
        Locale locale = new Locale("en", "", "POSIX");
        Map<?, ?> map = LocaleConversions.toMap(locale, dummyConverter());

        assertThat(map, aMapWithSize(2));
        assertEquals("en",    map.get(MapConversions.LANGUAGE));
        assertEquals("POSIX", map.get(MapConversions.VARIANT));
        assertFalse(map.containsKey(MapConversions.COUNTRY));
        assertFalse(map.containsKey(MapConversions.SCRIPT));
    }

    @Test
    public void testToMapWithScriptOnly() {
        // Locale created via language tag that provides a script but no country/variant
        Locale locale = Locale.forLanguageTag("zh-Hant"); // Chinese Traditional script
        Map<?, ?> map = LocaleConversions.toMap(locale, dummyConverter());

        assertThat(map, aMapWithSize(2));
        assertEquals("zh",   map.get(MapConversions.LANGUAGE));
        assertEquals("Hant", map.get(MapConversions.SCRIPT));
        assertFalse(map.containsKey(MapConversions.COUNTRY));
        assertFalse(map.containsKey(MapConversions.VARIANT));
    }

    @Test
    public void testToMapNullLocaleThrowsNPE() {
        try {
            LocaleConversions.toMap(null, dummyConverter());
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testToMapInvalidObjectThrowsClassCastException() {
        try {
            LocaleConversions.toMap(Integer.valueOf(42), dummyConverter());
            fail("Expected ClassCastException when source is not a Locale");
        } catch (ClassCastException expected) {
            // expected
        }
    }
}
