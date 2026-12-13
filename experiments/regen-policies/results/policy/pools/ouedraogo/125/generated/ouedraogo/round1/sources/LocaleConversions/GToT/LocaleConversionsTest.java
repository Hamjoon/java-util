package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.StringUtilities;
import org.junit.Test;

import java.util.Locale;
import java.util.Map;

import static com.cedarsoftware.util.convert.MapConversions.COUNTRY;
import static com.cedarsoftware.util.convert.MapConversions.LANGUAGE;
import static com.cedarsoftware.util.convert.MapConversions.SCRIPT;
import static com.cedarsoftware.util.convert.MapConversions.VARIANT;
import static org.junit.Assert.*;

public class LocaleConversionsTest {

    // -------------------------------------------------------------------------
    // Helper – a minimal Converter instance required by the API signature.
    // -------------------------------------------------------------------------
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    // -------------------------------------------------------------------------
    // 1. Tests for LocaleConversions.toString(Object, Converter)
    // -------------------------------------------------------------------------

    @Test
    public void testToString_LanguageOnly() {
        Locale locale = new Locale("fr");                     // "fr"
        String result = LocaleConversions.toString(locale, DUMMY_CONVERTER);
        assertEquals("fr", result);
    }

    @Test
    public void testToString_LanguageAndCountry() {
        Locale locale = Locale.US;                            // en-US
        String result = LocaleConversions.toString(locale, DUMMY_CONVERTER);
        assertEquals("en-US", result);
    }

    @Test
    public void testToString_WithScriptAndRegion() {
        Locale locale = new Locale.Builder()
                .setLanguage("zh")
                .setScript("Hant")
                .setRegion("TW")
                .build();                                      // zh-Hant-TW
        String result = LocaleConversions.toString(locale, DUMMY_CONVERTER);
        assertEquals("zh-Hant-TW", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_NullLocale() {
        LocaleConversions.toString(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToString_NotALocale() {
        LocaleConversions.toString("I am not a Locale", DUMMY_CONVERTER);
    }

    // -------------------------------------------------------------------------
    // 2. Tests for LocaleConversions.toMap(Object, Converter)
    // -------------------------------------------------------------------------

    @Test
    public void testToMap_AllFieldsPresent() {
        Locale locale = new Locale.Builder()
                .setLanguage("en")
                .setRegion("US")
                .setScript("Latn")
                .setVariant("POSIX")
                .build();

        Map<?, ?> map = LocaleConversions.toMap(locale, DUMMY_CONVERTER);

        // Verify map type (CompactMap) and insertion order size
        assertTrue(map instanceof CompactMap);
        assertEquals(4, map.size());

        // Verify mandatory language entry
        assertEquals("en", map.get(LANGUAGE));

        // Verify optional entries are present because they have content
        assertEquals("US", map.get(COUNTRY));
        assertEquals("Latn", map.get(SCRIPT));
        assertEquals("POSIX", map.get(VARIANT));
    }

    @Test
    public void testToMap_OnlyLanguage() {
        Locale locale = new Locale("ja");                     // Japanese, no country/script/variant
        Map<?, ?> map = LocaleConversions.toMap(locale, DUMMY_CONVERTER);

        assertTrue(map instanceof CompactMap);
        assertEquals(1, map.size());
        assertEquals("ja", map.get(LANGUAGE));
        assertFalse(map.containsKey(COUNTRY));
        assertFalse(map.containsKey(SCRIPT));
        assertFalse(map.containsKey(VARIANT));
    }

    @Test
    public void testToMap_EmptyOptionalFields() {
        // Locale Builder with empty strings for optional parts
        Locale locale = new Locale.Builder()
                .setLanguage("de")
                .setRegion("")          // empty country
                .setScript("")          // empty script
                .setVariant("")         // empty variant
                .build();

        Map<?, ?> map = LocaleConversions.toMap(locale, DUMMY_CONVERTER);

        assertTrue(map instanceof CompactMap);
        assertEquals(1, map.size());
        assertEquals("de", map.get(LANGUAGE));
        assertFalse(map.containsKey(COUNTRY));
        assertFalse(map.containsKey(SCRIPT));
        assertFalse(map.containsKey(VARIANT));
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullLocale() {
        LocaleConversions.toMap(null, DUMMY_CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_NotALocale() {
        LocaleConversions.toMap(12345, DUMMY_CONVERTER);
    }

    // -------------------------------------------------------------------------
    // 3. Additional edge‑case verification for StringUtilities.hasContent logic
    // -------------------------------------------------------------------------

    @Test
    public void testToMap_StringUtilitiesHasContentBehaviour() {
        // Verify that a locale with a whitespace-only country is treated as “no content”
        Locale locale = new Locale.Builder()
                .setLanguage("es")
                .setRegion("   ")       // whitespace only
                .build();

        Map<?, ?> map = LocaleConversions.toMap(locale, DUMMY_CONVERTER);

        // Language must be present; country must NOT because hasContent returns false for whitespace
        assertEquals(1, map.size());
        assertEquals("es", map.get(LANGUAGE));
        assertFalse(map.containsKey(COUNTRY));
    }
}
